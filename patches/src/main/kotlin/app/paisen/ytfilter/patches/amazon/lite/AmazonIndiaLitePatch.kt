package app.paisen.ytfilter.patches.amazon.lite

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.paisen.ytfilter.patches.shared.findConcreteMatch
import java.util.logging.Logger

private const val SEARCH_BAR_STATE = "Lcom/amazon/mShop/storemodes/compose/SearchBarState;"
private const val ALEXA_RING = "Lcom/amazon/mShop/chrome/bottomtabs/AlexaRingCueController;"
private const val SAVX_TAB = "Lcom/amazon/mShop/chrome/bottomtabs/SavXTabController;"
private const val SAVX_SERVICE = "Lcom/amazon/mShop/savX/service/SavXTabBarService;"
private const val SECTION = "Lcom/amazon/mShop/menu/rdc/model/Section;"
private const val ITEM = "Lcom/amazon/mShop/menu/rdc/model/Item;"
private const val PRIME_VIDEO_TILE_URI =
    "https://www.amazon.in/gp/video/ssoredirect/?ru=https://www.primevideo.com"

private val compatibility = Compatibility(
    name = "Amazon India",
    packageName = "in.amazon.mShop.android.shopping",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0xFF9900,
    signatures = setOf("2f19adeb284eb36f7f07786152b9a1d14b21653203ad0b04ebbf9c73ab6d7625"),
    targets = listOf(AppTarget(version = "32.20.2.300", minSdk = 31, isExperimental = true))
)

@Suppress("unused")
val amazonIndiaLitePatch = patch(
    name = "Amazon India Lite",
    description = "Hides native Alexa shopping assistant buttons and cues and the verified video shortcut. Retains Rufus, shopping categories, Pay, Now, Fresh, and account flows.",
    default = false
) {
    compatibleWith(compatibility)

    finalize {
        val log = Logger.getLogger("AmazonIndiaLitePatch")
        hideAlexaSearchButton(log)
        hideAlexaRingCue(log)
        hideOnlyAlexaTab(log)
        hideVideoTile(log)
    }
}

private fun hideAlexaSearchButton(log: Logger) {
    // The Compose renderer calls this UI-state accessor before creating the AFS button.
    val match = requireNotNull(findConcreteMatch(log, SEARCH_BAR_STATE, "getShowAfsButton", emptyList(), "Z", true))
    match.method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
}

private fun hideAlexaRingCue(log: Logger) {
    // This method only installs the native proactive-cue drawable and animation.
    val match = requireNotNull(findConcreteMatch(log, ALEXA_RING, "start", listOf(
        "Landroid/view/ViewGroup;", "Landroid/view/View;", "Ljava/lang/String;"
    ), "V", true))
    match.method.addInstructions(0, "return-void")
}

private fun hideOnlyAlexaTab(log: Logger) {
    // SavX renders either Alexa or Rufus. Keep original behavior for Rufus and null services.
    val match = requireNotNull(findConcreteMatch(log, SAVX_TAB, "isEnabled", emptyList(), "Z", true))
    match.method.addInstructions(0, """
        invoke-static {}, $SAVX_TAB->getTabBarService()$SAVX_SERVICE
        move-result-object t0
        if-eqz t0, :original
        invoke-interface {t0}, $SAVX_SERVICE->isBlueHeronEnabled()Z
        move-result t0
        if-eqz t0, :original
        const/4 t0, 0x0
        return t0
    """.trimIndent(), ExternalLabel("original", 0))
}

private fun hideVideoTile(log: Logger) {
    // In all bundled India locales the native tiles_nav entry prime_video uses this exact URI.
    // Filter only this presentation entry; other destinations, including video playback, are untouched.
    val match = requireNotNull(findConcreteMatch(log, SECTION, "addMenuItem", listOf(ITEM), "V", true))
    match.method.addInstructions(0, """
        if-eqz p1, :original
        invoke-virtual {p0}, $SECTION->getItemId()Ljava/lang/String;
        move-result-object t0
        const-string t1, "tiles_nav"
        invoke-virtual {t1, t0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result t0
        if-eqz t0, :original
        invoke-virtual {p1}, $ITEM->getItemId()Ljava/lang/String;
        move-result-object t0
        const-string t1, "prime_video"
        invoke-virtual {t1, t0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result t0
        if-eqz t0, :original
        invoke-virtual {p1}, $ITEM->getUri()Ljava/lang/String;
        move-result-object t0
        const-string t1, "$PRIME_VIDEO_TILE_URI"
        invoke-virtual {t1, t0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result t0
        if-eqz t0, :original
        return-void
    """.trimIndent(), ExternalLabel("original", 0))
}
