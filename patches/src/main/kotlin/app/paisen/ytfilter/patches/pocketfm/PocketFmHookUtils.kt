package app.paisen.ytfilter.patches.pocketfm

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import java.util.logging.Logger

private fun findConcreteMatch(
    log: Logger,
    definingClass: String,
    methodName: String,
    parameters: List<String>?,
    returnType: String,
    required: Boolean
) = Fingerprint(
    definingClass = definingClass,
    name = methodName,
    parameters = parameters,
    returnType = returnType
).matchOrNull()?.takeIf { it.method.implementation != null } ?: run {
    val msg = "$definingClass.$methodName($returnType) not concrete/found; hook skipped."
    if (required) log.warning(msg) else log.fine(msg)
    null
}

internal fun stubVoidMethod(
    log: Logger,
    definingClass: String,
    methodName: String,
    parameters: List<String>? = null,
    required: Boolean = false
) {
    val match = findConcreteMatch(log, definingClass, methodName, parameters, "V", required) ?: return
    match.method.addInstructions(0, "return-void")
}

internal fun stubBooleanFalseMethod(
    log: Logger,
    definingClass: String,
    methodName: String,
    parameters: List<String>? = null,
    required: Boolean = false
) {
    val match = findConcreteMatch(log, definingClass, methodName, parameters, "Z", required) ?: return
    match.method.addInstructions(
        0,
        """
            const/4 v0, 0x0
            return v0
        """
    )
}

internal fun stubStringMethod(
    log: Logger,
    definingClass: String,
    methodName: String,
    value: String,
    parameters: List<String>? = emptyList()
) {
    val match = findConcreteMatch(
        log,
        definingClass,
        methodName,
        parameters,
        "Ljava/lang/String;",
        required = false
    ) ?: return

    val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"")
    match.method.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            return-object v0
        """
    )
}
