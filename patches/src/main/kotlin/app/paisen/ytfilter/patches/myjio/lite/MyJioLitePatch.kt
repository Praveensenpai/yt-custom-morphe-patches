package app.paisen.ytfilter.patches.myjio.lite

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val FILTER = "Lapp/paisen/myjiolite/extension/MyJioLiteFilter;"
private const val HOME = "Lcom/jio/myjio/dashboard/pojo/home/"
private const val PIE = "Lcom/jio/myjio/myjionavigation/ui/feature/pie/datalayer/model/home/"
private const val NAV = "Lcom/jio/myjio/myjionavigation/ui/topnavigation/data/navigation/NavigationBean;"
private const val LIST = "Ljava/util/List;"

private val myJioCompatibility = Compatibility(
    name = "MyJio",
    packageName = "com.jio.myjio",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0x357DDB,
    signatures = setOf("fbbd7cc8e99bf58cdc03d6fc006b9dabfb5d2b7aea00b69dbcbc783a15aa455b"),
    targets = listOf(AppTarget(version = "8.0.53", minSdk = 26, isExperimental = true))
)

private fun hookList(owner: String, getter: String, filter: String) {
    val method = Fingerprint(
        definingClass = owner,
        name = getter,
        parameters = emptyList(),
        returnType = LIST
    ).matchOrNull()?.method ?: throw PatchException("MyJio display getter missing: $owner->$getter")
    val implementation = method.implementation
        ?: throw PatchException("MyJio display getter has no implementation: $getter")
    val returns = implementation.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
    if (returns.isEmpty()) throw PatchException("MyJio display getter has no return: $getter")
    for ((index, instruction) in returns.asReversed()) {
        val register = (instruction as OneRegisterInstruction).registerA
        method.addInstructions(index, """
            invoke-static/range {v$register .. v$register}, $FILTER->$filter($LIST)$LIST
            move-result-object v$register
        """.trimIndent())
    }
}

val myJioLitePatch = patch(
    name = "MyJio Mobile Focus (experimental)",
    description = "Collapses verified home display banners and filters known non-telecom home/navigation labels and news briefs. Native account, recharge and payment flows remain untouched.",
    default = false
) {
    compatibleWith(myJioCompatibility)
    extendWith("extensions/myjio-lite.mpe")

    execute {
        listOf("dummy_homepage_display_ad", "row_item_home_ad", "row_item_home_ad_med").forEach { name ->
            resourceXml("res/layout/$name.xml").use { xml ->
                xml.root.setAttribute("android:visibility", "gone")
                xml.root.setAttribute("android:layout_height", "0dp")
                xml.root.setAttribute("android:importantForAccessibility", "noHideDescendants")
            }
        }
    }

    finalize {
        hookList("${HOME}HomeDashboardData;", "a", "filterDisplayList")
        hookList("${HOME}HomeCommonBeanWithSubItems;", "getItems", "filterDisplayList")
        hookList("${PIE}PageResponseEntityNew;", "getItems", "filterDisplayList")
        hookList(NAV, "d0", "filterDisplayList")
        hookList("${PIE}PageResponseEntity;", "getTopNewsBriefs", "hideNewsBriefs")
        hookList("${PIE}PageResponseEntity;", "getBottomNewsBriefs", "hideNewsBriefs")
        hookList("${PIE}PageResponseEntityNew;", "getBottomNewsBriefs", "hideNewsBriefs")
    }
}
