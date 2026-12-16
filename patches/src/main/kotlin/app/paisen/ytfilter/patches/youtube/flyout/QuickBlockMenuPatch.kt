package app.paisen.ytfilter.patches.youtube.flyout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.cloneParameters
import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_YOUTUBE
import app.paisen.ytfilter.patches.youtube.filter.feedFilterEnginePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.util.logging.Logger

private const val HANDLER_CLASS = "Lapp/paisen/ytfilter/extension/flyout/QuickBlockMenuHandler;"
private const val MORPHE_FLYOUT_UTILS_CLASS =
    "Lapp/morphe/extension/youtube/patches/utils/FlyoutUtils;"

private fun hookFlyoutReturn(methodName: String, targetMethod: String, log: Logger) {
    val match = Fingerprint(
        definingClass = MORPHE_FLYOUT_UTILS_CLASS,
        name = methodName,
        parameters = listOf("Ljava/lang/Object;", "I"),
        returnType = "I"
    ).matchOrNull()

    if (match == null) {
        log.warning("Morphe FlyoutUtils.$methodName not found; $targetMethod skipped.")
        return
    }

    match.method.cloneParameters().apply {
        val returnIndices = implementation!!.instructions
            .mapIndexedNotNull { idx, insn ->
                if (insn.opcode == Opcode.RETURN) idx else null
            }
            .asReversed()
        returnIndices.forEach { retIndex ->
            val reg = getInstruction<OneRegisterInstruction>(retIndex).registerA
            addInstructionsAtControlFlowLabel(
                retIndex,
                """
                    invoke-static { p0, v$reg }, $HANDLER_CLASS->$targetMethod(Ljava/lang/Object;I)I
                    move-result v$reg
                """
            )
        }
    }
}

@Suppress("unused")
val quickBlockMenuPatch = patch(
    name = "Custom Quick Block Menu",
    description = "Adds Block/Unblock channel to video and channel page three-dot menus.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(feedFilterEnginePatch)

    extendWith("extensions/extension.mpe")

    finalize {
        val log = Logger.getLogger("QuickBlockMenuPatch")
        hookFlyoutReturn("addVideoFlyoutButtons", "addVideoOrChannelFlyoutButton", log)
        hookFlyoutReturn("addShortsPlayerFlyoutButtons", "addShortsFlyoutButton", log)
    }
}
