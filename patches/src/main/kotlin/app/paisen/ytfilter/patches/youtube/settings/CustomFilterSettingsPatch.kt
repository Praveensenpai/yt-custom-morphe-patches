package app.paisen.ytfilter.patches.youtube.settings

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.resourceXmlOrNull
import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_YOUTUBE

private const val SETTINGS_ACTION = "app.paisen.ytfilter.OPEN_SETTINGS"
private const val SETTINGS_ACTIVITY_CLASS = "app.paisen.ytfilter.extension.settings.FilterSettingsActivity"
private const val FILTER_ICON_DRAWABLE = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="?android:attr/textColorPrimary"
        android:fillType="evenOdd"
        android:pathData="M4.2,4.5C3.5,4.5 3.1,5.3 3.55,5.85L9.7,13.1V18.6C9.7,19.1 10.2,19.45 10.7,19.25L13.7,18.05C14.05,17.9 14.3,17.55 14.3,17.15V13.1L20.45,5.85C20.9,5.3 20.5,4.5 19.8,4.5H4.2ZM5.9,6.1H18.1L12.7,12.5V16.65L11.3,17.2V12.5L5.9,6.1Z" />
</vector>
"""

private const val BLOCK_CHANNEL_ICON_DRAWABLE = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="?android:attr/textColorPrimary"
        android:pathData="M12,6.5c3.79,0 7.17,2.13 8.82,5.5 -0.59,1.22 -1.42,2.27 -2.41,3.12l1.41,1.41c1.39,-1.23 2.49,-2.77 3.18,-4.53C21.27,7.61 17,4.5 12,4.5c-1.77,0 -3.45,0.4 -4.96,1.11l1.52,1.52C9.62,6.72 10.79,6.5 12,6.5zM2.01,3.87l2.68,2.68C3.06,7.83 1.77,9.53 1,11.5 2.73,15.89 7,19 12,19c1.52,0 2.98,-0.29 4.32,-0.82l3.42,3.42 1.41,-1.41L3.42,2.45 2.01,3.87zM7.5,11.5c0,-0.46 0.08,-0.9 0.21,-1.31l1.57,1.57c-0.01,0.08 -0.03,0.16 -0.03,0.24 0,1.52 1.23,2.75 2.75,2.75 0.08,0 0.16,-0.02 0.24,-0.03l1.57,1.57c-0.41,0.13 -0.85,0.21 -1.31,0.21 -2.48,0 -4.5,-2.02 -4.5,-4.5zM14.74,11.96c-0.19,-1.22 -1.18,-2.21 -2.4,-2.4l2.4,2.4z" />
</vector>
"""

private const val UNBLOCK_CHANNEL_ICON_DRAWABLE = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="?android:attr/textColorPrimary"
        android:pathData="M12,6.5c3.79,0 7.17,2.13 8.82,5.5 -1.65,3.37 -5.02,5.5 -8.82,5.5S4.83,15.37 3.18,12C4.83,8.63 8.21,6.5 12,6.5zM12,4.5C7,4.5 2.73,7.61 1,12c1.73,4.39 6,7.5 11,7.5s9.27,-3.11 11,-7.5c-1.73,-4.39 -6,-7.5 -11,-7.5zM12,9.5c1.38,0 2.5,1.12 2.5,2.5s-1.12,2.5 -2.5,2.5 -2.5,-1.12 -2.5,-2.5 1.12,-2.5 2.5,-2.5zM12,7.5c-2.48,0 -4.5,2.02 -4.5,4.5s2.02,4.5 4.5,4.5 4.5,-2.02 4.5,-4.5 -2.02,-4.5 -4.5,-4.5z" />
</vector>
"""

@Suppress("unused")
val customFilterSettingsPatch = patch(
    name = "Custom Feed Filter Settings",
    description = "Adds a separate Feed Filter Settings hub to YouTube Settings.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    extendWith("extensions/extension.mpe")

    execute {
        resourceFile("res/drawable/paisen_filter_icon.xml", copy = false).apply {
            parentFile?.mkdirs()
            writeText(FILTER_ICON_DRAWABLE)
        }
        resourceFile("res/drawable/paisen_block_channel_icon.xml", copy = false).apply {
            parentFile?.mkdirs()
            writeText(BLOCK_CHANNEL_ICON_DRAWABLE)
        }
        resourceFile("res/drawable/paisen_unblock_channel_icon.xml", copy = false).apply {
            parentFile?.mkdirs()
            writeText(UNBLOCK_CHANNEL_ICON_DRAWABLE)
        }

        // Register standalone settings activity inside the app manifest.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()
            application.appendChild("activity") {
                setAttribute("android:name", SETTINGS_ACTIVITY_CLASS)
                setAttribute("android:exported", "false")
                setAttribute("android:configChanges", "orientation|screenSize|keyboardHidden")
                setAttribute("android:theme", "@style/Theme.YouTube.Settings.Dark")
                appendChild("intent-filter") {
                    appendChild("action") {
                        setAttribute("android:name", SETTINGS_ACTION)
                    }
                    appendChild("category") {
                        setAttribute("android:name", "android.intent.category.DEFAULT")
                    }
                }
            }
        }

        // Inject entry into legacy settings screen if present.
        resourceXmlOrNull("res/xml/settings_fragment.xml")?.use { xml ->
            xml.elements("PreferenceScreen").firstOrNull()?.insertChild(0, "Preference") {
                setAttribute("android:key", "paisen_filter_settings")
                setAttribute("android:title", "Feed Filter Settings")
                setAttribute("android:summary", "Channel & keyword blocking")
                appendChild("intent") {
                    setAttribute("android:action", SETTINGS_ACTION)
                }
            }
        }

        // Inject entry into modern Cairo settings screen if present.
        resourceXmlOrNull("res/xml/settings_fragment_cairo.xml")?.use { xml ->
            xml.elements("PreferenceScreen").firstOrNull()?.insertChild(0, "PreferenceCategory") {
                setAttribute("android:title", "Feed Filter")
                setAttribute("android:layout", "@layout/preference_group_title")
                appendChild("Preference") {
                    setAttribute("android:key", "paisen_filter_settings")
                    setAttribute("android:title", "Feed Filter Settings")
                    setAttribute("android:summary", "Channel & keyword blocking")
                    setAttribute("android:icon", "@drawable/paisen_filter_icon")
                    setAttribute("android:layout", "@layout/preference_with_icon")
                    appendChild("intent") {
                        setAttribute("android:action", SETTINGS_ACTION)
                    }
                }
            }
        }
    }
}
