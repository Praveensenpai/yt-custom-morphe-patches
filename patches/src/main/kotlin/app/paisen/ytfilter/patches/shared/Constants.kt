package app.paisen.ytfilter.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_YOUTUBE = Compatibility(
        name = "YouTube",
        packageName = "com.google.android.youtube",
        apkFileType = ApkFileType.APK_REQUIRED,
        appIconColor = 0xFF0033,
        signatures = setOf(
            "5aad2bee6db95d17e05a08d7d1e64c10a1511879154483916b6ae6c7fd9cb0c6",
            "3d7a1223019aa39d9ea0e3436ab7c0896bfb4fb679f4de5fe7c23f326c8f994a"
        ),
        targets = listOf(
            AppTarget(
                version = null,
                isExperimental = true
            ),
            AppTarget(
                version = "21.35.448",
                minSdk = 29
            )
        )
    )

    val COMPATIBILITY_YOUTUBE_MUSIC = Compatibility(
        name = "YouTube Music",
        packageName = "com.google.android.apps.youtube.music",
        apkFileType = ApkFileType.APK_REQUIRED,
        appIconColor = 0xFF0000,
        signatures = setOf(
            // Android 13+
            "6a2f65ec694a6a632acdcb5080912a565f903d4b8d83f0eb8e44fbdf2660d8e1",
            // Android 7+
            "a2a1ad7ba7f41dfca4514e2afeb90691719af6d0fdbed4b09bbf0ed897701ceb"
        ),
        targets = listOf(
            AppTarget(
                version = "9.50.51",
                minSdk = 28,
                isExperimental = true
            ),
            AppTarget(
                version = "9.49.54",
                minSdk = 28,
                isExperimental = true
            ),
            AppTarget(
                version = "9.44.56",
                minSdk = 26,
                isExperimental = true
            ),
            AppTarget(
                version = "9.35.54",
                minSdk = 26
            ),
            AppTarget(
                version = "9.15.51",
                minSdk = 26
            )
        )
    )

    val COMPATIBILITY_POCKETFM = Compatibility(
        name = "Pocket FM",
        packageName = "com.radio.pocketfm",
        apkFileType = ApkFileType.APK_REQUIRED,
        appIconColor = 0xE50914,
        signatures = setOf(
            "9ab3ed8e452c63fb3ec8ab904574ea14be3baba00736171fae420ee30c97420f"
        ),
        targets = listOf(
            AppTarget(
                version = null,
                isExperimental = true
            ),
            AppTarget(
                version = "9.16.3",
                minSdk = 24
            )
        )
    )

    val COMPATIBILITY_DISCORD = Compatibility(
        name = "Discord",
        packageName = "com.discord",
        apkFileType = ApkFileType.APK_REQUIRED,
        appIconColor = 0x5865F2,
        targets = listOf(
            AppTarget(
                version = null,
                isExperimental = true
            ),
            AppTarget(
                version = "351.11 - Stable",
                minSdk = 26
            )
        )
    )
}
