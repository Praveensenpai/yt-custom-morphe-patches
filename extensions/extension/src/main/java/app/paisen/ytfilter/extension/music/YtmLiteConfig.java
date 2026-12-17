package app.paisen.ytfilter.extension.music;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import app.paisen.ytfilter.extension.filter.MorpheBridge;

/**
 * Applies first-run YTM Lite defaults for Morphe Music and stock YouTube Music preferences.
 */
@SuppressWarnings("unused")
public final class YtmLiteConfig {

    private static final String TAG = "YTMLite";
    private static final String PREFS_NAME = "paisen_ytm_lite";
    private static final String KEY_DEFAULTS_APPLIED = "defaults_applied_v1";
    private static final String KEY_AUDIO_QUALITY_APPLIED = "audio_quality_defaults_v2";
    private static final String DEFAULT_DOWNLOADER_PACKAGE = "com.deniscerri.ytdl";

    private static final String DOWNLOAD_MODE_CLASS =
            "app.morphe.extension.shared.patches.DownloadMode";
    private static final String THEME_COLOR_DARK_CLASS =
            "app.morphe.extension.shared.theme.ThemeColorPatch$ThemeColorDark";

    private static volatile boolean appliedThisSession;
    private static volatile String configuredDownloaderPackage = DEFAULT_DOWNLOADER_PACKAGE;

    private YtmLiteConfig() {
    }

    /**
     * Optional override injected at patch time if the user customizes downloader package.
     */
    public static void setConfiguredDownloaderPackage(String pkg) {
        if (pkg != null && !pkg.isEmpty()) {
            configuredDownloaderPackage = pkg;
        }
    }

    /**
     * Injection point hooked on MusicActivityHook.onMainActivityCreate().
     */
    public static void applyDefaultsIfNeeded() {
        if (appliedThisSession) {
            return;
        }
        appliedThisSession = true;

        try {
            Context ctx = MorpheBridge.getAppContext();
            if (ctx == null) {
                return;
            }
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            if (!prefs.getBoolean(KEY_DEFAULTS_APPLIED, false)) {
                applyMorpheDefaults();
                applyStockMusicDefaults(ctx);
                prefs.edit().putBoolean(KEY_DEFAULTS_APPLIED, true).apply();
                Log.i(TAG, "Applied initial YTM Lite defaults");
            }
            if (!prefs.getBoolean(KEY_AUDIO_QUALITY_APPLIED, false)) {
                applyStockMusicDefaults(ctx);
                prefs.edit().putBoolean(KEY_AUDIO_QUALITY_APPLIED, true).apply();
                Log.i(TAG, "Applied YTM Lite audio bitrate defaults");
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed to apply YTM Lite defaults", t);
        }
    }

    private static void applyMorpheDefaults() {
        // Ads & Premium promos
        YtmLiteBridge.saveSetting("HIDE_GET_PREMIUM_LABEL", Boolean.TRUE);
        YtmLiteBridge.saveSetting("HIDE_MUSIC_PREMIUM_PROMOTIONS", Boolean.TRUE);
        YtmLiteBridge.saveSetting("HIDE_VIDEO_ADS", Boolean.TRUE);
        YtmLiteBridge.saveSetting("HIDE_FULLSCREEN_ADS", Boolean.TRUE);

        // Audio-only & no video switch
        YtmLiteBridge.saveSetting("HIDE_AUDIO_VIDEO_TOGGLE", Boolean.TRUE);
        YtmLiteBridge.saveSetting("PLAY_ALBUMS_SONGS", Boolean.TRUE);
        YtmLiteBridge.saveSetting("ENABLE_AUDIO_VIDEO_SWITCH", Boolean.FALSE);

        // Navigation & toolbar clutter (keep Home, Explore, Library; drop Samples, Upgrade, Cast)
        YtmLiteBridge.saveSetting("HIDE_NAVIGATION_BAR_SAMPLES_BUTTON", Boolean.TRUE);
        YtmLiteBridge.saveSetting("HIDE_NAVIGATION_BAR_UPGRADE_BUTTON", Boolean.TRUE);
        YtmLiteBridge.saveSetting("HIDE_SAMPLES_BUTTON", Boolean.TRUE);
        YtmLiteBridge.saveSetting("HIDE_CAST_BUTTON", Boolean.TRUE);

        // Player action bar (keep Like/Dislike, Lyrics, Save, Share, Download; hide Comments & Live Chat)
        YtmLiteBridge.saveSetting("HIDE_COMMENTS_BUTTON", Boolean.TRUE);
        YtmLiteBridge.saveSetting("HIDE_LIVE_CHAT_REPLAY_BUTTON", Boolean.TRUE);
        YtmLiteBridge.saveSetting("HIDE_COMMENTS_INFO_BUTTON", Boolean.TRUE);

        // Feed & flyout declutter
        YtmLiteBridge.saveSetting("HIDE_ASK_FOR_MUSIC_SHELF", Boolean.TRUE);
        YtmLiteBridge.saveSetting("HIDE_YOU_MAY_ALSO_LIKE_SECTION", Boolean.TRUE);
        YtmLiteBridge.saveSetting("HIDE_DOWNLOAD_BUTTON_IN_PODCAST", Boolean.TRUE);
        YtmLiteBridge.saveSetting("HIDE_FLYOUT_MENU_GO_TO_PODCAST", Boolean.TRUE);
        YtmLiteBridge.saveSetting("HIDE_FLYOUT_MENU_GO_TO_EPISODE", Boolean.TRUE);
        YtmLiteBridge.saveSetting("HIDE_FLYOUT_MENU_MARK_EPISODE_AS_PLAYED", Boolean.TRUE);

        // Visuals: AMOLED black + ambient blur kept + no animated Canvas video loops
        YtmLiteBridge.saveEnumSetting("THEME_COLOR_DARK", THEME_COLOR_DARK_CLASS, "PURE_BLACK");
        YtmLiteBridge.saveSetting("DISABLE_PLAYER_BACKGROUND_GRADIENT", Boolean.FALSE);
        YtmLiteBridge.saveSetting("APPLE_MUSIC_ARTWORK", Boolean.FALSE);
        YtmLiteBridge.saveSetting("SPOTIFY_CANVAS", Boolean.FALSE);
        YtmLiteBridge.saveSetting("YANDEX_MUSIC_VIDEO_SHOT", Boolean.FALSE);

        // External downloader hook (YTDLnis default, configurable)
        YtmLiteBridge.saveEnumSetting("DOWNLOAD_MODE", DOWNLOAD_MODE_CLASS, "EXTERNAL");
        YtmLiteBridge.saveSetting("EXTERNAL_DOWNLOADER_MENU", Boolean.TRUE);
        YtmLiteBridge.saveSetting("EXTERNAL_DOWNLOADER_PACKAGE_NAME", configuredDownloaderPackage);

        // Core quality, privacy & UX
        YtmLiteBridge.saveSetting("FORCE_ORIGINAL_AUDIO", Boolean.TRUE);
        YtmLiteBridge.saveSetting("PRIORITIZE_VIDEO_QUALITY", Boolean.TRUE);
        YtmLiteBridge.saveSetting("SANITIZE_SHARING_LINKS", Boolean.TRUE);
        YtmLiteBridge.saveSetting("SB_ENABLED", Boolean.TRUE);
        YtmLiteBridge.saveSetting("ENABLE_SWIPE_TO_DISMISS_MINIPLAYER", Boolean.TRUE);
    }

    private static void applyStockMusicDefaults(Context ctx) {
        SharedPreferences ytPrefs = ctx.getSharedPreferences("youtube", Context.MODE_PRIVATE);
        ytPrefs.edit()
                .putString("BitrateAudioMobile", "High")
                .putString("BitrateAudioWiFi", "High")
                .putBoolean("pref_key_dont_play_video", true)
                .putBoolean("pref_key_dont_play_nma_video", true)
                .putBoolean("limit_mobile_data_usage", false)
                .apply();
    }
}
