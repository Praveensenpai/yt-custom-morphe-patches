package app.paisen.ytfilter.patches.discord.declutter

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_DISCORD
import app.paisen.ytfilter.patches.shared.findConcreteMatch
import app.paisen.ytfilter.patches.shared.stubVoidMethod
import java.util.logging.Logger

private const val APP_RATING_MODULE = "Lcom/discord/appreview/AppRatingRequestModule;"
private const val APP_RATING_REQUESTER = "Lcom/discord/appreview/AppRatingRequester;"
private const val EMOJI_ADAPTER = "Lcom/discord/emoji_picker/EmojiPickerViewAdapter;"
private const val EMOJI_UPSELL_BG =
    "Lcom/discord/emoji_picker/EmojiPickerPremiumUpsellGradientBackground;"
private const val PROMISE_TYPE = "Lcom/facebook/react/bridge/Promise;"

@Suppress("unused")
val discordUpsellDeclutterPatch = patch(
    name = "Discord Nag & Emoji Upsell Declutter",
    description = "Suppresses Google Play rating prompts and disables Tier-0 Nitro upsell banners inside the native emoji picker.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    finalize {
        val log = Logger.getLogger("DiscordUpsellDeclutterPatch")
        suppressAppRatingPrompts(log)
        disableEmojiTier0Upsell(log)
    }
}

private fun suppressAppRatingPrompts(log: Logger) {
    stubVoidMethod(log, APP_RATING_REQUESTER, "executeRequest", emptyList())

    val requestRatingMatch = findConcreteMatch(
        log = log,
        definingClass = APP_RATING_MODULE,
        methodName = "requestRating",
        parameters = listOf(PROMISE_TYPE),
        returnType = "V",
        required = false
    ) ?: return

    // Resolve with code 0 (SUCCESS) so React Native callers never hang awaiting rating dismissal.
    requestRatingMatch.method.addInstructions(
        0,
        """
            const/4 v0, 0x0
            invoke-static { v0 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v0
            invoke-interface { p1, v0 }, $PROMISE_TYPE->resolve(Ljava/lang/Object;)V
            return-void
        """
    )
}

private fun disableEmojiTier0Upsell(log: Logger) {
    val adapterMatch = findConcreteMatch(
        log = log,
        definingClass = EMOJI_ADAPTER,
        methodName = "setUseTier0UpsellContent",
        parameters = listOf("Z"),
        returnType = "V",
        required = false
    )
    adapterMatch?.method?.addInstructions(0, "const/4 p1, 0x0")

    val bgInitMatch = findConcreteMatch(
        log = log,
        definingClass = EMOJI_UPSELL_BG,
        methodName = "<init>",
        parameters = listOf("Landroid/content/Context;", "Z"),
        returnType = "V",
        required = false
    )
    bgInitMatch?.method?.addInstructions(0, "const/4 p2, 0x0")

    stubVoidMethod(log, EMOJI_UPSELL_BG, "drawGradient")
    stubVoidMethod(log, EMOJI_UPSELL_BG, "onDraw")
}
