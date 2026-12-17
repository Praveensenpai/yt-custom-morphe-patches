package app.paisen.ytfilter.extension.music;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import app.paisen.ytfilter.extension.filter.MorpheBridge;

/**
 * Enforces audio-only adaptive stream selection, highest audio quality itag ranking,
 * and first-run account-scoped Data Saving defaults (audio-only + high bitrate).
 */
@SuppressWarnings("unused")
public final class YtmLiteAudioEngine {

    private static final String LITE_PREFS = "paisen_ytm_lite";
    private static final String KEY_DONT_PLAY_VIDEO = "pref_key_dont_play_video";
    private static final String KEY_DONT_PLAY_NMA_VIDEO = "pref_key_dont_play_nma_video";
    private static final String KEY_LIMIT_MOBILE_DATA = "limit_mobile_data_usage";
    private static final String KEY_BITRATE_WIFI = "BitrateAudioWiFi";
    private static final String KEY_BITRATE_MOBILE = "BitrateAudioMobile";
    private static final String QUALITY_HIGH = "High";

    private static final ThreadLocal<Boolean> IN_PREF_HOOK = new ThreadLocal<>();

    private YtmLiteAudioEngine() {
    }

    /**
     * Hooked after VideoFormat.hookAdaptiveFormats(String, List).
     * Drops video/* formats whenever at least one audio/* format is present,
     * and orders audio formats by descending bitrate/codec priority.
     */
    public static List<Object> filterAndPrioritizeFormats(List<Object> adaptiveFormats) {
        if (adaptiveFormats == null || adaptiveFormats.isEmpty()) {
            return adaptiveFormats;
        }

        List<Object> audioOnly = new ArrayList<>(adaptiveFormats.size());
        for (Object format : adaptiveFormats) {
            String mimeType = YtmLiteBridge.getFormatMimeType(format);
            if (mimeType != null && mimeType.startsWith("audio/")) {
                audioOnly.add(format);
            }
        }

        if (audioOnly.isEmpty()) {
            return adaptiveFormats;
        }

        Collections.sort(audioOnly, new Comparator<Object>() {
            @Override
            public int compare(Object a, Object b) {
                return Integer.compare(audioRank(b), audioRank(a));
            }
        });
        return audioOnly;
    }

    /**
     * Hooked at return of YouTube Music's account-scoped SharedPreferences.getBoolean(String, boolean).
     */
    public static boolean resolveBooleanPref(SharedPreferences prefs, String key, boolean current) {
        if (prefs == null || key == null || Boolean.TRUE.equals(IN_PREF_HOOK.get())) {
            return current;
        }
        boolean targetValue;
        if (KEY_DONT_PLAY_VIDEO.equals(key) || KEY_DONT_PLAY_NMA_VIDEO.equals(key)) {
            targetValue = true;
        } else if (KEY_LIMIT_MOBILE_DATA.equals(key)) {
            targetValue = false;
        } else {
            return current;
        }

        try {
            IN_PREF_HOOK.set(Boolean.TRUE);
            if (shouldSeedAccountPref(key)) {
                prefs.edit().putBoolean(key, targetValue).apply();
                return targetValue;
            }
        } catch (Throwable ignored) {
        } finally {
            IN_PREF_HOOK.remove();
        }
        return current;
    }

    /**
     * Hooked at return of YouTube Music's account-scoped SharedPreferences.getString(String, String).
     */
    public static String resolveStringPref(SharedPreferences prefs, String key, String current) {
        if (prefs == null || key == null || Boolean.TRUE.equals(IN_PREF_HOOK.get())) {
            return current;
        }
        if (!KEY_BITRATE_WIFI.equals(key) && !KEY_BITRATE_MOBILE.equals(key)) {
            return current;
        }

        try {
            IN_PREF_HOOK.set(Boolean.TRUE);
            if (shouldSeedAccountPref(key)) {
                prefs.edit().putString(key, QUALITY_HIGH).apply();
                return QUALITY_HIGH;
            }
        } catch (Throwable ignored) {
        } finally {
            IN_PREF_HOOK.remove();
        }
        return current;
    }

    private static boolean shouldSeedAccountPref(String key) {
        Context ctx = MorpheBridge.getAppContext();
        if (ctx == null) {
            return false;
        }
        SharedPreferences litePrefs = ctx.getSharedPreferences(LITE_PREFS, Context.MODE_PRIVATE);
        String marker = "seeded_pref_" + key + "_v1";
        if (litePrefs.getBoolean(marker, false)) {
            return false;
        }
        litePrefs.edit().putBoolean(marker, true).apply();
        return true;
    }

    private static int audioRank(Object format) {
        int itag = YtmLiteBridge.getFormatItag(format);
        switch (itag) {
            case 774: return 100; // Opus 256kbps (Premium)
            case 141: return 95;  // AAC 256kbps (Premium)
            case 251: return 80;  // Opus ~160kbps (best free tier)
            case 140: return 70;  // AAC ~128kbps
            case 250: return 50;  // Opus ~70kbps
            case 249: return 40;  // Opus ~50kbps
            case 139: return 30;  // AAC ~48kbps
            default:
                String mime = YtmLiteBridge.getFormatMimeType(format);
                return mime != null && mime.contains("opus") ? 65 : 60;
        }
    }
}
