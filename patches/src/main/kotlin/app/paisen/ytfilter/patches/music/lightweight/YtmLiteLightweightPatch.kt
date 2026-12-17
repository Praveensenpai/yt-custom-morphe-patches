package app.paisen.ytfilter.patches.music.lightweight

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed
import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import java.util.logging.Logger

private const val NETWORK_TRIM_CLASS = "Lapp/paisen/ytfilter/extension/music/YtmLiteNetworkTrim;"

@Suppress("unused")
val ytmLiteLightweightPatch = patch(
    name = "YTM Lite Lightweight Trim",
    description = "Short-circuits ad-measurement, telemetry, and video storyboard Cronet requests for lower RAM, battery, and data use.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    extendWith("extensions/extension.mpe")

    finalize {
        val log = Logger.getLogger("YtmLiteLightweightPatch")
        val matches = Fingerprint(
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            returnType = "Lorg/chromium/net/UrlRequest",
            filters = listOf(
                methodCall(
                    opcode = Opcode.INVOKE_VIRTUAL,
                    name = "newUrlRequestBuilder",
                    parameters = listOf(
                        "Ljava/lang/String;",
                        $$"Lorg/chromium/net/UrlRequest$Callback;",
                        "Ljava/util/concurrent/Executor;"
                    )
                )
            )
        ).matchAll()

        if (matches.isEmpty()) {
            log.warning("Cronet newUrlRequestBuilder method not found; lightweight network trim skipped.")
            return@finalize
        }

        matches.forEach { requestMatch ->
            val builderMatch = requestMatch.instructionMatches.first()
            val urlRegister = builderMatch.instruction.registersUsed[1]
            requestMatch.method.addInstructions(
                builderMatch.index,
                """
                    invoke-static { v$urlRegister }, $NETWORK_TRIM_CLASS->filterUrl(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$urlRegister
                """
            )
        }
    }
}
