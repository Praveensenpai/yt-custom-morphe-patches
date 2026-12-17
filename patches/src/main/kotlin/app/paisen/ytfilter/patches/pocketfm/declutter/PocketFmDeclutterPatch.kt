package app.paisen.ytfilter.patches.pocketfm.declutter

import app.morphe.patcher.patch.patch
import app.paisen.ytfilter.patches.pocketfm.stubVoidMethod
import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_POCKETFM
import java.util.logging.Logger

private const val APP_RATING_VM =
    "Lcom/radio/pocketfm/aural/apprating/ui/screens/popup/viewmodel/AppRatingViewModel;"
private const val PURCHASE_SURVEY_MANAGER =
    "Lcom/radio/pocketfm/app/mobile/ui/bottomsheet/survey/PurchaseSurveyManager;"
private const val MOE_IN_APP_HELPER = "Lcom/moengage/inapp/MoEInAppHelper;"

@Suppress("unused")
val pocketFmDeclutterPatch = patch(
    name = "Pocket FM Popup & Nag Declutter",
    description = "Suppresses rate-app bottom sheets, feedback/purchase surveys, and MoEngage promotional popups.",
    default = true
) {
    compatibleWith(COMPATIBILITY_POCKETFM)

    finalize {
        val log = Logger.getLogger("PocketFmDeclutterPatch")

        stubVoidMethod(log, APP_RATING_VM, "handleShowSheet")
        stubVoidMethod(log, PURCHASE_SURVEY_MANAGER, "showPurchaseSurveyPopup", listOf("Z"))
        stubVoidMethod(log, PURCHASE_SURVEY_MANAGER, "fetchSurveyDetailsOnlyQuestions", emptyList())
        stubVoidMethod(log, PURCHASE_SURVEY_MANAGER, "fetchSurveyDetailsWithPlan", emptyList())
        stubVoidMethod(
            log,
            MOE_IN_APP_HELPER,
            "showInApp",
            listOf("Landroid/content/Context;", "Ljava/lang/String;")
        )
    }
}
