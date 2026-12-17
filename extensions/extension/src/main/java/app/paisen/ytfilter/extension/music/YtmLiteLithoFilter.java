package app.paisen.ytfilter.extension.music;

import android.util.Log;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.paisen.ytfilter.extension.filter.MorpheBridge;
import app.paisen.ytfilter.extension.filter.ProtoReader;

/**
 * Targeted Litho component and shelf declutter filter for YouTube Music Lite.
 * Strips podcasts, video/Shorts shelves, comments, ticketing/merch cards, and promo banners
 * while keeping Home, Explore, Library, Quick picks, Listen again, mood chips, and Related intact.
 */
@SuppressWarnings("unused")
public final class YtmLiteLithoFilter {

    private static final String LOG_TAG = "YTMLiteLitho";

    private static final String[] ALLOWLIST_SUBSTRINGS = {
            "timed_lyrics",
            "lyric_line",
            "video_action_bar",
            "music_watch_lyrics_panel",
            "avatar.e",
            "overflow_button.e",
            "music_thumbnail.e"
    };

    private static final String[] DIRECT_BLOCK_SUBSTRINGS = {
            "thumbnail_overlay_ticketing.e",
            "comments_entry_point_button.e",
            "comment-item-section",
            "comment.e",
            "comment_composer.e",
            "comment_filter_context.e",
            "community_guidelines.e",
            "shorts_shelf",
            "shorts_video_cell",
            "shorts_lockup_cell",
            "inline_shorts",
            "reel_shelf",
            "music_action_card_shelf.e",
            "music_suggestion_card_carousel.e",
            "entry_point_button_shelf.e",
            "music_message.e",
            "alert_banner_promo",
            "music_paid_content_overlay",
            "statement_banner",
            "music_ghost_state_shelf.e",
            "shopping_item_card",
            "merch_shelf",
            "product_carousel"
    };

    private static final String[] SHELF_PREFIXES = {
            "music_horizontal_shelf.e",
            "music_list_item_carousel.e",
            "music_grid_item_carousel.e",
            "music_container_card_shelf.e",
            "music_downloads_shelf.e",
            "music_compact_banner.e",
            "horizontal_shelf.e",
            "grid_shelf.e"
    };

    private static final String[] ITEM_PREFIXES = {
            "music_list_item.e",
            "music_list_item_shelf.e",
            "music_list_item_wrapper.e",
            "music_grid_item.e"
    };

    private static final byte[][] PODCAST_AND_CLUTTER_MARKERS = {
            "MUSIC_VIDEO_TYPE_PODCAST_EPISODE".getBytes(StandardCharsets.US_ASCII),
            "yt_outline_podcast".getBytes(StandardCharsets.US_ASCII),
            "yt_fill_podcast".getBytes(StandardCharsets.US_ASCII),
            "SPpodcasts".getBytes(StandardCharsets.US_ASCII),
            "SPunlimited".getBytes(StandardCharsets.US_ASCII),
            "FEmusic_podcasts".getBytes(StandardCharsets.US_ASCII),
            "FEmusic_non_music_audio".getBytes(StandardCharsets.US_ASCII),
            "FEmusic_immersive".getBytes(StandardCharsets.US_ASCII),
            "Podcast \u2022 ".getBytes(StandardCharsets.UTF_8),
            "Episode \u2022 ".getBytes(StandardCharsets.UTF_8),
            "\u30dd\u30c3\u30c9\u30ad\u30e3\u30b9\u30c8 \u2022 ".getBytes(StandardCharsets.UTF_8),
            "\u30a8\u30d4\u30bd\u30fc\u30c9 \u2022 ".getBytes(StandardCharsets.UTF_8),
            "thumbnail_overlay_ticketing".getBytes(StandardCharsets.US_ASCII),
            "smart_downloads_promo".getBytes(StandardCharsets.US_ASCII),
            "YouTube Music Premium".getBytes(StandardCharsets.US_ASCII),
            "Music Premium".getBytes(StandardCharsets.US_ASCII),
            "tunemymusic".getBytes(StandardCharsets.US_ASCII),
            "shopping_item_card".getBytes(StandardCharsets.US_ASCII),
            "merch_shelf".getBytes(StandardCharsets.US_ASCII)
    };

    private static final Set<String> BLOCKED_SHELF_TITLES = new HashSet<>();
    private static final Set<String> BLOCKED_CHIP_TITLES = new HashSet<>();

    static {
        // English & Japanese shelf headers
        BLOCKED_SHELF_TITLES.add("podcasts");
        BLOCKED_SHELF_TITLES.add("popular episodes");
        BLOCKED_SHELF_TITLES.add("new episodes");
        BLOCKED_SHELF_TITLES.add("podcasts for you");
        BLOCKED_SHELF_TITLES.add("shows & podcasts");
        BLOCKED_SHELF_TITLES.add("episodes");
        BLOCKED_SHELF_TITLES.add("your episodes");
        BLOCKED_SHELF_TITLES.add("music videos");
        BLOCKED_SHELF_TITLES.add("new music videos");
        BLOCKED_SHELF_TITLES.add("music videos for you");
        BLOCKED_SHELF_TITLES.add("live performances");
        BLOCKED_SHELF_TITLES.add("shorts");
        BLOCKED_SHELF_TITLES.add("samples");
        BLOCKED_SHELF_TITLES.add("trending videos");
        BLOCKED_SHELF_TITLES.add("merch");
        BLOCKED_SHELF_TITLES.add("tickets");
        BLOCKED_SHELF_TITLES.add("on tour");
        BLOCKED_SHELF_TITLES.add("concerts");
        BLOCKED_SHELF_TITLES.add("ポッドキャスト");
        BLOCKED_SHELF_TITLES.add("人気のエピソード");
        BLOCKED_SHELF_TITLES.add("新着エピソード");
        BLOCKED_SHELF_TITLES.add("おすすめのポッドキャスト");
        BLOCKED_SHELF_TITLES.add("エピソード");
        BLOCKED_SHELF_TITLES.add("ミュージック ビデオ");
        BLOCKED_SHELF_TITLES.add("新着ミュージック ビデオ");
        BLOCKED_SHELF_TITLES.add("ライブ パフォーマンス");
        BLOCKED_SHELF_TITLES.add("ショート");
        BLOCKED_SHELF_TITLES.add("サンプル");
        BLOCKED_SHELF_TITLES.add("グッズ");
        BLOCKED_SHELF_TITLES.add("チケット");
        BLOCKED_SHELF_TITLES.add("コンサート");

        BLOCKED_CHIP_TITLES.add("podcasts");
        BLOCKED_CHIP_TITLES.add("samples");
        BLOCKED_CHIP_TITLES.add("shorts");
        BLOCKED_CHIP_TITLES.add("videos");
        BLOCKED_CHIP_TITLES.add("ポッドキャスト");
        BLOCKED_CHIP_TITLES.add("サンプル");
        BLOCKED_CHIP_TITLES.add("ショート");
        BLOCKED_CHIP_TITLES.add("動画");
    }

    private YtmLiteLithoFilter() {
    }

    /**
     * Hooked at the start of Morphe's LithoFilterPatch.isFiltered(...) inside YouTube Music.
     */
    public static boolean onLithoFilter(
            Object contextInterface,
            Object element,
            String accessibilityId,
            String accessibilityText
    ) {
        try {
            StringBuilder pathBuilder = MorpheBridge.getPathBuilder(contextInterface);
            if (pathBuilder == null || pathBuilder.length() == 0) {
                return false;
            }
            String path = pathBuilder.toString();

            if (containsAny(path, ALLOWLIST_SUBSTRINGS)) {
                return false;
            }

            if (containsAny(path, DIRECT_BLOCK_SUBSTRINGS)) {
                return true;
            }

            String id = MorpheBridge.getIdentifier(contextInterface);
            boolean isChip = isLeafComponent(path, "chip.e")
                    || ("CellType|".equals(path) && id != null && id.startsWith("chip_bar"));
            boolean isShelf = !isChip && startsWithAny(path, SHELF_PREFIXES) && !hasNestedComponent(path);
            boolean isItem = !isChip && !isShelf && startsWithAny(path, ITEM_PREFIXES) && !hasNestedComponent(path);
            boolean isBanner = !isChip && !isShelf && !isItem && path.contains("banner") && !hasNestedComponent(path);

            boolean debugLog = isDebugLogEnabled();
            if (!isChip && !isShelf && !isItem && !isBanner) {
                if (debugLog && (!hasNestedComponent(path) || path.contains("chip") || (id != null && id.contains("chip")))) {
                    byte[] dbgBuf = MorpheBridge.getElementBytes(element);
                    List<String> dbgStrs = dbgBuf != null ? collectProtoStrings(dbgBuf, 4) : null;
                    logDebug("node path=" + path + " id=" + id + " strs=" + dbgStrs);
                }
                return false;
            }

            byte[] buffer = MorpheBridge.getElementBytes(element);
            if (buffer == null || buffer.length == 0) {
                return false;
            }

            if (debugLog && (isChip || isShelf || isBanner)) {
                List<String> preview = collectProtoStrings(buffer, 6);
                logDebug("inspect path=" + path + " id=" + id + " strs=" + preview);
            }

            for (byte[] marker : PODCAST_AND_CLUTTER_MARKERS) {
                if (containsBytes(buffer, marker)) {
                    return true;
                }
            }

            Set<String> targetTitles = isChip
                    ? BLOCKED_CHIP_TITLES
                    : ((isShelf || isBanner) ? BLOCKED_SHELF_TITLES : null);
            if (targetTitles != null && containsExactProtoString(buffer, targetTitles)) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static boolean isDebugLogEnabled() {
        try {
            return Log.isLoggable(LOG_TAG, Log.DEBUG);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void logDebug(String msg) {
        try {
            Log.d(LOG_TAG, msg);
        } catch (Throwable ignored) {
        }
    }

    private static boolean isLeafComponent(String path, String suffix) {
        int idx = path.indexOf(suffix);
        if (idx < 0) {
            return false;
        }
        int after = idx + suffix.length();
        return path.indexOf(".e", after) < 0;
    }

    private static boolean hasNestedComponent(String path) {
        int pipe = path.indexOf('|');
        return pipe > 0 && path.indexOf(".e", pipe) > pipe;
    }

    private static boolean containsExactProtoString(byte[] bytes, Set<String> targets) {
        boolean[] matched = new boolean[1];
        scanProtoStrings(bytes, 0, bytes.length, 0, targets, matched, null, 0);
        return matched[0];
    }

    private static List<String> collectProtoStrings(byte[] bytes, int limit) {
        List<String> out = new ArrayList<>(limit);
        scanProtoStrings(bytes, 0, bytes.length, 0, null, new boolean[1], out, limit);
        return out;
    }

    private static void scanProtoStrings(
            byte[] bytes,
            int start,
            int end,
            int depth,
            Set<String> targets,
            boolean[] matched,
            List<String> collector,
            int collectorLimit
    ) {
        if (depth > 8 || matched[0]) {
            return;
        }
        if (collector != null && collector.size() >= collectorLimit) {
            return;
        }
        ProtoReader.visit(bytes, start, end, (fieldNumber, wireType, valueStart, valueEnd) -> {
            if (matched[0]) {
                return false;
            }
            if (collector != null && collector.size() >= collectorLimit) {
                return false;
            }
            if (wireType != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            int len = valueEnd - valueStart;
            if (len >= 3 && len <= 64 && isLikelyText(bytes, valueStart, valueEnd)) {
                String raw = new String(bytes, valueStart, len, StandardCharsets.UTF_8).trim();
                if (collector != null && !raw.isEmpty()) {
                    collector.add(raw);
                }
                if (targets != null && targets.contains(raw.toLowerCase(Locale.ROOT))) {
                    matched[0] = true;
                    return false;
                }
            }
            if (len > 4) {
                scanProtoStrings(bytes, valueStart, valueEnd, depth + 1, targets, matched, collector, collectorLimit);
            }
            return !matched[0];
        });
    }

    private static boolean isLikelyText(byte[] bytes, int start, int end) {
        for (int i = start; i < end; i++) {
            int b = bytes[i] & 0xFF;
            if (b < 0x20 && b != '\t') {
                return false;
            }
        }
        return true;
    }

    private static boolean containsBytes(byte[] haystack, byte[] needle) {
        if (needle.length == 0 || haystack.length < needle.length) {
            return false;
        }
        int limit = haystack.length - needle.length;
        byte first = needle[0];
        outer:
        for (int i = 0; i <= limit; i++) {
            if (haystack[i] != first) {
                continue;
            }
            for (int j = 1; j < needle.length; j++) {
                if (haystack[i + j] != needle[j]) {
                    continue outer;
                }
            }
            return true;
        }
        return false;
    }

    private static boolean startsWithAny(String value, String[] prefixes) {
        for (String prefix : prefixes) {
            if (value.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsAny(String value, String[] needles) {
        for (String needle : needles) {
            if (value.contains(needle)) {
                return true;
            }
        }
        return false;
    }
}
