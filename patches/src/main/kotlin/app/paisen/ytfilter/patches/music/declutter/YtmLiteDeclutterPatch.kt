package app.paisen.ytfilter.patches.music.declutter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import java.util.logging.Logger

private const val FILTER_CLASS = "Lapp/paisen/ytfilter/extension/music/YtmLiteLithoFilter;"
private const val MORPHE_LITHO_FILTER_CLASS =
    "Lapp/morphe/extension/shared/patches/components/LithoFilterPatch;"

@Suppress("unused")
val ytmLiteDeclutterPatch = patch(
    name = "YTM Lite Feed Declutter",
    description = "Hides podcasts, music video/Shorts shelves, comments, ticketing/merch cards, and promo banners while keeping Home, Explore, Library, and Related.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    extendWith("extensions/extension.mpe")

    finalize {
        val log = Logger.getLogger("YtmLiteDeclutterPatch")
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

        if (lithoMatch == null) {
            log.warning("Morphe LithoFilterPatch.isFiltered not found; YTM Lite declutter skipped.")
            return@finalize
        }

        lithoMatch.method.addInstructions(
            0,
            """
                invoke-static { p0, p1, p2, p3 }, $FILTER_CLASS->onLithoFilter(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :continue_morphe_litho
                const/4 v0, 0x1
                return v0
                :continue_morphe_litho
                nop
            """
        )
    }
}
