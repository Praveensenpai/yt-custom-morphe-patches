package app.paisen.ytfilter.patches.music.defaults

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import java.util.logging.Logger

private const val CONFIG_CLASS = "Lapp/paisen/ytfilter/extension/music/YtmLiteConfig;"
private const val MORPHE_MUSIC_HOOK_CLASS =
    "Lapp/morphe/extension/music/settings/MusicActivityHook;"

@Suppress("unused")
val ytmLiteDefaultsPatch = patch(
    name = "YTM Lite Defaults",
    description = "Applies audio-only, AMOLED, SponsorBlock, external downloader, and decluttered UI defaults on first launch.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    extendWith("extensions/extension.mpe")

    val externalDownloaderPackage by stringOption(
        key = "externalDownloaderPackage",
        default = "com.deniscerri.ytdl",
        title = "External downloader package",
        description = "Android package name used when tapping Download (e.g. YTDLnis or Seal)."
    )

    finalize {
        val log = Logger.getLogger("YtmLiteDefaultsPatch")
        val match = Fingerprint(
            definingClass = MORPHE_MUSIC_HOOK_CLASS,
            name = "onMainActivityCreate",
            parameters = emptyList(),
            returnType = "V"
        ).matchOrNull()

        if (match == null) {
            log.warning("Morphe MusicActivityHook.onMainActivityCreate not found; YTM Lite defaults skipped.")
            return@finalize
        }

        val escapedPkg = (externalDownloaderPackage ?: "com.deniscerri.ytdl")
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")

        match.method.addInstructions(
            0,
            """
                const-string v0, "$escapedPkg"
                invoke-static { v0 }, $CONFIG_CLASS->setConfiguredDownloaderPackage(Ljava/lang/String;)V
                invoke-static { }, $CONFIG_CLASS->applyDefaultsIfNeeded()V
            """
        )
    }
}
