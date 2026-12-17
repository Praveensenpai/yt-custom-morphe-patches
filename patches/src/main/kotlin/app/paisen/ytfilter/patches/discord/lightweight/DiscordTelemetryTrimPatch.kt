package app.paisen.ytfilter.patches.discord.lightweight

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_DISCORD
import app.paisen.ytfilter.patches.shared.findConcreteMatch
import app.paisen.ytfilter.patches.shared.hookOkHttpUrlFilter
import app.paisen.ytfilter.patches.shared.stubVoidMethod
import java.util.logging.Logger

private const val ADS_MODULE = "Lcom/discord/ads/AdsModule;"
private const val TOUCH_ANALYTICS_MODULE =
    "Lcom/discord/analytics/touch/TouchEventAnalyticsModule;"
private const val TELEMETRY_RING_MODULE = "Lcom/discord/crash_reporting/TelemetryRingModule;"
private const val INSTALL_REFERRER_MODULE = "Lcom/discord/analytics/InstallReferrerModule;"
private const val DISCORD_NETWORK_TRIM_CLASS =
    "Lapp/paisen/ytfilter/extension/discord/DiscordNetworkTrim;"
private const val PROMISE_TYPE = "Lcom/facebook/react/bridge/Promise;"

@Suppress("unused")
val discordTelemetryTrimPatch = patch(
    name = "Discord Telemetry & Ad-ID Trim",
    description = "Returns a null Google Advertising ID, disables touch-event and ring telemetry, clears install referrer tracking, and blocks science/tracker endpoints over OkHttp.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    extendWith("extensions/extension.mpe")

    finalize {
        val log = Logger.getLogger("DiscordTelemetryTrimPatch")
        stubAdvertisingId(log)
        stubInstallReferrer(log)
        stubTouchAndRingTelemetry(log)
        hookOkHttpUrlFilter(log, DISCORD_NETWORK_TRIM_CLASS)
    }
}

private fun stubAdvertisingId(log: Logger) {
    val match = findConcreteMatch(
        log = log,
        definingClass = ADS_MODULE,
        methodName = "getGoogleAdvertisingId",
        parameters = listOf(PROMISE_TYPE),
        returnType = "V",
        required = false
    ) ?: return

    match.method.addInstructions(
        0,
        """
            invoke-static {}, Lcom/facebook/react/bridge/Arguments;->createMap()Lcom/facebook/react/bridge/WritableMap;
            move-result-object v0
            const-string v1, "googleAdvertisingId"
            invoke-interface { v0, v1 }, Lcom/facebook/react/bridge/WritableMap;->putNull(Ljava/lang/String;)V
            const-string v1, "isLimitAdTrackingEnabled"
            const/4 v2, 0x1
            invoke-interface { v0, v1, v2 }, Lcom/facebook/react/bridge/WritableMap;->putBoolean(Ljava/lang/String;Z)V
            invoke-interface { p1, v0 }, $PROMISE_TYPE->resolve(Ljava/lang/Object;)V
            return-void
        """
    )
}

private fun stubInstallReferrer(log: Logger) {
    val match = findConcreteMatch(
        log = log,
        definingClass = INSTALL_REFERRER_MODULE,
        methodName = "get",
        parameters = listOf(PROMISE_TYPE),
        returnType = "V",
        required = false
    ) ?: return

    match.method.addInstructions(
        0,
        """
            const/4 v0, 0x0
            invoke-interface { p1, v0 }, $PROMISE_TYPE->resolve(Ljava/lang/Object;)V
            return-void
        """
    )
}

private fun stubTouchAndRingTelemetry(log: Logger) {
    stubVoidMethod(log, TOUCH_ANALYTICS_MODULE, "enableTouchLogging", emptyList())
    stubVoidMethod(
        log,
        TOUCH_ANALYTICS_MODULE,
        "onEventRecognized",
        listOf("Lcom/discord/analytics/touch/TouchEventDetails;")
    )
    stubVoidMethod(log, TELEMETRY_RING_MODULE, "append")
}
