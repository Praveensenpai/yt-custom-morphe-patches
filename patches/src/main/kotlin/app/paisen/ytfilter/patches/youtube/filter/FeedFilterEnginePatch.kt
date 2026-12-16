package app.paisen.ytfilter.patches.youtube.filter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.cloneParameters
import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_YOUTUBE
import app.paisen.ytfilter.patches.youtube.settings.customFilterSettingsPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.util.logging.Logger

private const val ENGINE_CLASS = "Lapp/paisen/ytfilter/extension/filter/FeedFilterEngine;"

private const val MORPHE_LITHO_FILTER_CLASS =
    "Lapp/morphe/extension/shared/patches/components/LithoFilterPatch;"

private const val MORPHE_ELEMENT_PROTO_PARSER_CLASS =
    "Lapp/morphe/extension/shared/patches/ElementProtoParserPatch;"

private const val MORPHE_SHORTS_FILTER_CLASS =
    "Lapp/morphe/extension/youtube/patches/components/ShortsFilter;"

@Suppress("unused")
val feedFilterEnginePatch = patch(
    name = "Custom Feed Filter Engine",
    description = "Hides videos, Search results, Shorts, and Community Posts matching your custom blocklist.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(customFilterSettingsPatch)

    extendWith("extensions/extension.mpe")

    finalize {
        val log = Logger.getLogger("FeedFilterEnginePatch")

        // 1. Hook Morphe's LithoFilterPatch.isFiltered(...) at entry.
        val lithoMatch = Fingerprint(
            definingClass = MORPHE_LITHO_FILTER_CLASS,
            name = "isFiltered",
            parameters = listOf(
                "Lapp/morphe/extension/shared/patches/components/ContextInterface;",
                "Ljava/lang/Object;",
                "Ljava/lang/String;",
                "Ljava/lang/String;"
            ),
            returnType = "Z"
        ).matchOrNull()

        if (lithoMatch != null) {
            lithoMatch.method.addInstructions(
                0,
                """
                    invoke-static { p0, p1, p2, p3 }, $ENGINE_CLASS->onLithoFilter(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :continue_morphe_litho
                    const/4 v0, 0x1
                    return v0
                    :continue_morphe_litho
                    nop
                """
            )
        } else {
            log.warning("Morphe LithoFilterPatch.isFiltered not found; feed/search/post Litho filtering skipped.")
        }

        // 2. Hook right before ElementProtoParserPatch.setHookedElement([B[B)V for channel cards & cache.
        val elementParserMatch = Fingerprint(
            parameters = listOf("L"),
            returnType = "[B",
            filters = listOf(
                methodCall(
                    definingClass = MORPHE_ELEMENT_PROTO_PARSER_CLASS,
                    name = "setHookedElement"
                )
            )
        ).matchOrNull()

        if (elementParserMatch != null) {
            val insertIndex = elementParserMatch.instructionMatches.first().index
            elementParserMatch.method.addInstructions(
                insertIndex,
                """
                    invoke-static { p0 }, $ENGINE_CLASS->onElementLoaded([B)[B
                    move-result-object p0
                """
            )
        } else {
            log.warning("Morphe ElementProtoParserPatch hook not found; compact_channel filtering skipped.")
        }

        // 3. Hook ShortsFilter.filterSequenceResponse(MessageLite)[B before every return.
        val shortsMatch = Fingerprint(
            definingClass = MORPHE_SHORTS_FILTER_CLASS,
            name = "filterSequenceResponse",
            parameters = listOf("Lcom/google/protobuf/MessageLite;"),
            returnType = "[B"
        ).matchOrNull()

        if (shortsMatch != null) {
            shortsMatch.method.cloneParameters().apply {
                val returnIndices = implementation!!.instructions
                    .mapIndexedNotNull { idx, insn ->
                        if (insn.opcode == Opcode.RETURN_OBJECT) idx else null
                    }
                    .asReversed()
                returnIndices.forEach { retIndex ->
                    val reg = getInstruction<OneRegisterInstruction>(retIndex).registerA
                    addInstructionsAtControlFlowLabel(
                        retIndex,
                        """
                            invoke-static { p0, v$reg }, $ENGINE_CLASS->filterShortsSequence(Ljava/lang/Object;[B)[B
                            move-result-object v$reg
                        """
                    )
                }
            }
        } else {
            log.warning("Morphe ShortsFilter.filterSequenceResponse not found; Shorts sequence filtering skipped.")
        }
    }
}
