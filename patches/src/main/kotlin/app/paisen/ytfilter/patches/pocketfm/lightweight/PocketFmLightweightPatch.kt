package app.paisen.ytfilter.patches.pocketfm.lightweight

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.paisen.ytfilter.patches.pocketfm.stubVoidMethod
import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_POCKETFM
import java.util.logging.Logger

private const val LEGACY_RELAY_MANAGER = "Lcom/radio/pocketfm/app/ads/AdsSDKInitRelayManager;"
private const val AURAL_RELAY_MANAGER = "LsdkInit/AdsSDKInitRelayManager;"
private const val POCKET_ADS_MANAGER_IMPL = "Lcommon/manager/PocketAdsManagerImpl;"
private const val RADIOLY_APP = "Lcom/radio/pocketfm/app/RadioLyApplication;"
private const val UNITY_ADS = "Lcom/unity3d/ads/UnityAds;"
private const val UNITY_SERVICES = "Lcom/unity3d/services/UnityServices;"
private const val ADJOE_PLAYTIME = "Lio/adjoe/sdk/Playtime;"
private const val OKHTTP_REQUEST_BUILDER = "Lokhttp3/Request\$Builder;"
private const val NETWORK_TRIM_CLASS =
    "Lapp/paisen/ytfilter/extension/pocketfm/PocketFmNetworkTrim;"

@Suppress("unused")
val pocketFmLightweightPatch = patch(
    name = "Pocket FM Lightweight Trim",
    description = "Disables heavy ad-SDK background initialization and blocks ad, offerwall, and analytics trackers over OkHttp.",
    default = true
) {
    compatibleWith(COMPATIBILITY_POCKETFM)

    extendWith("extensions/extension.mpe")

    finalize {
        val log = Logger.getLogger("PocketFmLightweightPatch")
        stubRelayManagers(log)
        stubThirdPartyInitSdks(log)
        hookNetworkTrim(log)
    }
}

private fun stubRelayManagers(log: Logger) {
    val legacyMethods = listOf(
        "doAdsInitWork",
        "callInitAdsSDK",
        "checkForGdprComplianceAndStartSdkInitialization",
        "loadGdprFirstLayer",
        "populateGdprInstanceIfNull",
        "handleGDPRConsent",
        "resolveSdkAndInitialize",
        "triggerSdkInitialization",
        "enforceAdSdkInitialization",
    )
    legacyMethods.forEach { method -> stubVoidMethod(log, LEGACY_RELAY_MANAGER, method) }

    val auralMethods = listOf(
        "doAdsInitWork",
        "callInitAdsSDK",
        "enforceAdSdkInitialization",
        "resolveSdkAndInitialize",
        "handleGDPRConsent",
        "populateGdprInstanceIfNull",
    )
    auralMethods.forEach { method -> stubVoidMethod(log, AURAL_RELAY_MANAGER, method) }

    stubVoidMethod(log, POCKET_ADS_MANAGER_IMPL, "initialiseAdSdks")
    stubVoidMethod(log, POCKET_ADS_MANAGER_IMPL, "enforceAdSdkInitialization")
}

private fun stubThirdPartyInitSdks(log: Logger) {
    stubVoidMethod(log, RADIOLY_APP, "initAppsFlyer", emptyList())

    val unityInitSignatures = listOf(
        listOf("Landroid/content/Context;", "Ljava/lang/String;"),
        listOf("Landroid/content/Context;", "Ljava/lang/String;", "Lcom/unity3d/ads/IUnityAdsInitializationListener;"),
        listOf("Landroid/content/Context;", "Ljava/lang/String;", "Z"),
        listOf(
            "Landroid/content/Context;",
            "Ljava/lang/String;",
            "Z",
            "Lcom/unity3d/ads/IUnityAdsInitializationListener;"
        ),
        listOf("Lcom/unity3d/ads/InitializationConfiguration;", "Lcom/unity3d/ads/InitializationListener;"),
    )
    unityInitSignatures.forEach { params -> stubVoidMethod(log, UNITY_ADS, "initialize", params) }

    val unityServicesInitSignatures = listOf(
        listOf(
            "Landroid/content/Context;",
            "Ljava/lang/String;",
            "Z",
            "Lcom/unity3d/ads/InitializationConfiguration;",
            "Lcom/unity3d/ads/IUnityAdsInitializationListener;"
        ),
        listOf(
            "Landroid/content/Context;",
            "Ljava/lang/String;",
            "Z",
            "Lcom/unity3d/ads/InitializationConfiguration;",
            "Lcom/unity3d/ads/InitializationListener;"
        ),
    )
    unityServicesInitSignatures.forEach { params -> stubVoidMethod(log, UNITY_SERVICES, "initialize", params) }

    val playtimeInitSignatures = listOf(
        listOf("Landroid/content/Context;", "Ljava/lang/String;", "Lio/adjoe/sdk/PlaytimeInitialisationListener;"),
        listOf(
            "Landroid/content/Context;",
            "Ljava/lang/String;",
            "Lio/adjoe/sdk/PlaytimeOptions;",
            "Lio/adjoe/sdk/PlaytimeInitialisationListener;"
        ),
    )
    playtimeInitSignatures.forEach { params -> stubVoidMethod(log, ADJOE_PLAYTIME, "init", params) }
}

private fun hookNetworkTrim(log: Logger) {
    val requestUrlMatch = Fingerprint(
        definingClass = OKHTTP_REQUEST_BUILDER,
        name = "url",
        parameters = listOf("Ljava/lang/String;")
    ).matchOrNull()

    if (requestUrlMatch == null) {
        log.warning("OkHttp Request\$Builder.url(String) not found; tracker trim skipped.")
        return
    }

    requestUrlMatch.method.addInstructions(
        0,
        """
            invoke-static { p1 }, $NETWORK_TRIM_CLASS->filterUrl(Ljava/lang/String;)Ljava/lang/String;
            move-result-object p1
        """
    )
}
