package app.paisen.ytfilter.patches.pocketfm.ad

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.paisen.ytfilter.patches.pocketfm.stubBooleanFalseMethod
import app.paisen.ytfilter.patches.pocketfm.stubStringMethod
import app.paisen.ytfilter.patches.pocketfm.stubVoidMethod
import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_POCKETFM
import java.util.logging.Logger

private const val POCKET_ADS_MANAGER_IMPL = "Lcommon/manager/PocketAdsManagerImpl;"
private const val LEGACY_ORCHESTRATOR =
    "Lcom/radio/pocketfm/app/ads/episode_boundary/LegacyAdFlowOrchestrator;"
private const val LEGACY_HOST =
    "Lcom/radio/pocketfm/app/ads/episode_boundary/LegacyAdFlowHost;"
private const val ADS_PLAYER_CONTROLLER =
    "Lcom/radio/pocketfm/app/ads/instream_ads/controller/AdsPlayerController;"
private const val BANNER_VIEW_MODEL =
    "Lcom/radio/pocketfm/aural/fmadsclient/ui/banner/BannerAdsViewModel;"
private const val NATIVE_ADS_FLOW =
    "Lcom/radio/pocketfm/aural/fmadsclient/domain/native/NativeAdsFlowManager;"
private const val SPONSORED_SERIES =
    "Lcom/radio/pocketfm/aural/fmadsclient/domain/sponsored/SponsoredSeriesAdManager;"
private const val NATIVE_APP_OPEN =
    "Lcom/radio/pocketfm/app/aural/ui/appopen/NativeAppOpenPlacementController;"

@Suppress("unused")
val pocketFmHideAdsPatch = patch(
    name = "Pocket FM Hide Ads",
    description = "Blocks app-open, pre-roll, mid-roll, post-roll, episode-boundary, banner, native, and sponsored-series ads while preserving uninterrupted episode playback.",
    default = true
) {
    compatibleWith(COMPATIBILITY_POCKETFM)

    finalize {
        val log = Logger.getLogger("PocketFmHideAdsPatch")

        // App-open ads (cold launch & foreground resume).
        stubBooleanFalseMethod(log, POCKET_ADS_MANAGER_IMPL, "willLoadAppOpenAd", emptyList())
        stubVoidMethod(log, POCKET_ADS_MANAGER_IMPL, "loadAppOpenAdForNextForeground")
        stubVoidMethod(log, POCKET_ADS_MANAGER_IMPL, "showAppOpenAdIfEligible")
        stubVoidMethod(log, NATIVE_APP_OPEN, "prefetch")
        stubStringMethod(log, NATIVE_APP_OPEN, "userFlowSkipReason", "ad_blocked", emptyList())

        // Episode-boundary pre-roll, mid-roll, fallback interstitials, and instream player ads.
        stubVoidMethod(log, LEGACY_ORCHESTRATOR, "tryPreRoll", emptyList())
        stubVoidMethod(log, LEGACY_ORCHESTRATOR, "tryMidRoll", listOf("J"))
        stubVoidMethod(log, LEGACY_ORCHESTRATOR, "tryInstreamFallbackInterstitial", emptyList())
        stubBooleanFalseMethod(log, LEGACY_ORCHESTRATOR, "fireInstreamFallbackNow", listOf("Z"))
        hookTryPostRollAdvanceNext(log)

        stubBooleanFalseMethod(log, ADS_PLAYER_CONTROLLER, "requestAndPlayAd")
        stubVoidMethod(log, ADS_PLAYER_CONTROLLER, "loadInstreamAd")
        stubVoidMethod(log, ADS_PLAYER_CONTROLLER, "startBackgroundCaching")
        stubBooleanFalseMethod(log, POCKET_ADS_MANAGER_IMPL, "startInstreamAd")

        // Feed/player banners, native feed cards, and sponsored series promos.
        stubVoidMethod(log, BANNER_VIEW_MODEL, "startLoadingBannerAds")
        stubVoidMethod(log, BANNER_VIEW_MODEL, "fetchBannerConfig")
        stubVoidMethod(log, BANNER_VIEW_MODEL, "refreshBannerFromCache")

        stubBooleanFalseMethod(log, NATIVE_ADS_FLOW, "show")
        stubVoidMethod(log, NATIVE_ADS_FLOW, "replenishNativeAdCache")
        stubBooleanFalseMethod(log, POCKET_ADS_MANAGER_IMPL, "isNativeAdReady")
        stubVoidMethod(log, POCKET_ADS_MANAGER_IMPL, "prefetchNativeAds")

        stubBooleanFalseMethod(log, SPONSORED_SERIES, "show")
    }
}

private fun hookTryPostRollAdvanceNext(log: Logger) {
    val postRollMatch = Fingerprint(
        definingClass = LEGACY_ORCHESTRATOR,
        name = "tryPostRoll",
        parameters = listOf("Z"),
        returnType = "V"
    ).matchOrNull()

    if (postRollMatch == null) {
        log.fine("LegacyAdFlowOrchestrator.tryPostRoll not found; post-roll advance skipped.")
        return
    }

    // Advance immediately to the next episode using the exact no-ad host path.
    postRollMatch.method.addInstructions(
        0,
        """
            iget-object v0, p0, $LEGACY_ORCHESTRATOR->host:$LEGACY_HOST
            invoke-interface { v0, p1 }, $LEGACY_HOST->setNextPlayableSource(Z)V
            return-void
        """
    )
}
