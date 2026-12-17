package app.paisen.ytfilter.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import java.util.logging.Logger

private const val OKHTTP_REQUEST_BUILDER = "Lokhttp3/Request\$Builder;"

internal fun findConcreteMatch(
    log: Logger,
    definingClass: String,
    methodName: String?,
    parameters: List<String>?,
    returnType: String?,
    required: Boolean,
    strings: List<String> = emptyList()
) = Fingerprint(
    definingClass = definingClass,
    name = methodName,
    parameters = parameters,
    returnType = returnType,
    strings = strings
).matchOrNull()?.takeIf { it.method.implementation != null } ?: run {
    val label = methodName ?: strings.joinToString("/")
    val msg = "$definingClass.$label not concrete/found; hook skipped."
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

internal fun hookOkHttpUrlFilter(log: Logger, filterClassDescriptor: String) {
    val stringParams = listOf("Ljava/lang/String;")
    val match = findConcreteMatch(
        log = log,
        definingClass = OKHTTP_REQUEST_BUILDER,
        methodName = "url",
        parameters = stringParams,
        returnType = null,
        required = false
    ) ?: findConcreteMatch(
        log = log,
        definingClass = OKHTTP_REQUEST_BUILDER,
        methodName = null,
        parameters = stringParams,
        returnType = null,
        required = false,
        strings = listOf("url", "ws:")
    )

    if (match == null) {
        log.warning("OkHttp Request\$Builder.url(String) not found; network trim skipped.")
        return
    }

    match.method.addInstructions(
        0,
        """
            invoke-static { p1 }, $filterClassDescriptor->filterUrl(Ljava/lang/String;)Ljava/lang/String;
            move-result-object p1
        """
    )
}
