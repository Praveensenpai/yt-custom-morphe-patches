package app.paisen.ytfilter.patches.music.audio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.cloneParameters
import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.util.logging.Logger

private const val AUDIO_ENGINE_CLASS = "Lapp/paisen/ytfilter/extension/music/YtmLiteAudioEngine;"
private const val MORPHE_VIDEO_FORMAT_CLASS =
    "Lapp/morphe/extension/shared/patches/VideoFormat;"

@Suppress("unused")
val ytmLiteAudioOnlyPatch = patch(
    name = "YTM Lite Audio-Only & Quality",
    description = "Drops video adaptive streams when audio streams exist, prioritizes highest-bitrate audio formats, and seeds account-scoped audio-only and high-quality Data Saving defaults.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    extendWith("extensions/extension.mpe")

    finalize {
        val log = Logger.getLogger("YtmLiteAudioOnlyPatch")

        // 1. Strip video adaptive formats & rank audio itags.
        val formatMatch = Fingerprint(
            definingClass = MORPHE_VIDEO_FORMAT_CLASS,
            name = "hookAdaptiveFormats",
            parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
            returnType = "Ljava/util/List;"
        ).matchOrNull()

        if (formatMatch != null) {
            formatMatch.method.cloneParameters().apply {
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
                            invoke-static { v$reg }, $AUDIO_ENGINE_CLASS->filterAndPrioritizeFormats(Ljava/util/List;)Ljava/util/List;
                            move-result-object v$reg
                        """
                    )
                }
            }
        } else {
            log.warning("Morphe VideoFormat.hookAdaptiveFormats not found; adaptive stream filter skipped.")
        }

        // 2. Hook YouTube Music's account-scoped SharedPreferences wrapper (pref_key_dont_play_video, BitrateAudioWiFi/Mobile).
        val accountPrefsKeyMapper = Fingerprint(
            returnType = "Ljava/lang/String;",
            parameters = listOf("Ljava/lang/String;"),
            filters = listOf(
                string("_"),
                methodCall(smali = "Landroid/text/TextUtils;->concat([Ljava/lang/CharSequence;)Ljava/lang/CharSequence;")
            ),
            custom = { _, classDef ->
                classDef.interfaces.contains("Landroid/content/SharedPreferences;")
            }
        ).matchOrNull()

        if (accountPrefsKeyMapper == null) {
            log.warning("Account-scoped SharedPreferences wrapper not found; Data Saving auto-seeding skipped.")
            return@finalize
        }

        val prefsClassType = accountPrefsKeyMapper.classDef.type

        Fingerprint(
            definingClass = prefsClassType,
            name = "getBoolean",
            parameters = listOf("Ljava/lang/String;", "Z"),
            returnType = "Z"
        ).matchOrNull()?.method?.cloneParameters()?.apply {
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
                        invoke-static { p0, p1, v$reg }, $AUDIO_ENGINE_CLASS->resolveBooleanPref(Landroid/content/SharedPreferences;Ljava/lang/String;Z)Z
                        move-result v$reg
                    """
                )
            }
        }

        Fingerprint(
            definingClass = prefsClassType,
            name = "getString",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            returnType = "Ljava/lang/String;"
        ).matchOrNull()?.method?.cloneParameters()?.apply {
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
                        invoke-static { p0, p1, v$reg }, $AUDIO_ENGINE_CLASS->resolveStringPref(Landroid/content/SharedPreferences;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$reg
                    """
                )
            }
        }
    }
}
