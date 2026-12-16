package app.paisen.ytfilter.extension.filter;

import android.content.Context;
import android.util.Log;

import java.util.List;
import java.util.Locale;

import app.paisen.ytfilter.extension.filter.ElementExtractor.CachedChannel;
import app.paisen.ytfilter.extension.filter.ElementExtractor.ExtractedItem;
import app.paisen.ytfilter.extension.storage.FilterRuleStore;
import app.paisen.ytfilter.extension.storage.FilterRules.CompiledKeyword;
import app.paisen.ytfilter.extension.storage.FilterRules.FilterSnapshot;

/**
 * Runtime entry points hooked into YouTube's Litho, Element, and Shorts pipelines.
 */
@SuppressWarnings("unused")
public final class FeedFilterEngine {

    private static final String TAG = "YTFilter";

    private static final String[] CARD_START_PREFIXES = {
            "home_video_with_context.e",
            "search_video_with_context.e",
            "video_with_context.e",
            "related_video_with_context.e",
            "video_lockup_with_attachment.e",
            "compact_video.e",
            "lockup.e",
            "inline_shorts",
            "shorts_video_cell",
            "shorts_pivot_item.e"
    };

    private static final String[] CARD_CONTAINS = {
            "modern_type_shelf_header_content.e",
            "shorts_lockup_cell.e",
            "video_card.e"
    };

    private static final String[] POST_ROOT_COMPONENTS = {
            "images_post_responsive_root.e",
            "images_post_root_slim.e",
            "options_post_responsive_root.e",
            "options_post_root.e",
            "post_base_wrapper_slim.e",
            "shared_post_root.e",
            "text_post_root_slim.e",
            "videos_post_responsive_root.e",
            "videos_post_root.e"
    };

    private static final String[] PATH_EXCEPTIONS = {
            "metadata.e",
            "thumbnail.e",
            "avatar.e",
            "overflow_button.e"
    };

    private FeedFilterEngine() {
    }

    /**
     * Hooked at the start of Morphe's LithoFilterPatch.isFiltered(...).
     */
    public static boolean onLithoFilter(
            Object contextInterface,
            Object element,
            String accessibilityId,
            String accessibilityText
    ) {
        try {
            Context ctx = MorpheBridge.getAppContext();
            if (ctx == null) {
                return false;
            }
            FilterSnapshot snap = FilterRuleStore.getSnapshot(ctx);
            boolean hasRules = snap.surfaces.enabled && (!snap.channels.isEmpty() || !snap.keywords.isEmpty());

            String identifier = MorpheBridge.getIdentifier(contextInterface);
            StringBuilder pathBuilder = MorpheBridge.getPathBuilder(contextInterface);
            if (identifier.isEmpty() || pathBuilder == null || pathBuilder.length() == 0) {
                return false;
            }
            String path = pathBuilder.toString();

            if (containsAny(path, PATH_EXCEPTIONS)) {
                return false;
            }

            if (!hasRules) {
                // Still capture seen channels from root video cards for the Recently Seen picker.
                if (startsWithAny(path, CARD_START_PREFIXES) && isRootElementPath(identifier, path)) {
                    byte[] buffer = MorpheBridge.getElementBytes(element);
                    if (buffer != null && buffer.length > 0) {
                        ElementExtractor.extractFromElement(buffer);
                    }
                }
                return false;
            }

            boolean isPost = isRootComponent(path, POST_ROOT_COMPONENTS);
            boolean isHorizontalShelf = isRootComponent(path, new String[]{"horizontal_shelf.e"});
            boolean isShortsShelf = isRootComponent(path, new String[]{"shorts_shelf.e"});
            boolean isCard = startsWithAny(path, CARD_START_PREFIXES) || containsAny(path, CARD_CONTAINS);

            if (!isPost && !isHorizontalShelf && !isShortsShelf && !isCard) {
                return false;
            }

            if (isPost && (!snap.surfaces.posts || MorpheBridge.isPostsOrChannelPage())) {
                return false;
            }

            boolean searchActive = !MorpheBridge.isPlayerMaximizedOrFullscreen()
                    && MorpheBridge.isSearchBarActive();

            if ((isHorizontalShelf || isShortsShelf) && !searchActive) {
                return false;
            }

            byte[] buffer = MorpheBridge.getElementBytes(element);
            if (buffer == null || buffer.length == 0) {
                return false;
            }

            boolean hide;
            if (isHorizontalShelf) {
                hide = shouldHideHorizontalShelf(snap, buffer, searchActive);
            } else {
                ExtractedItem item = ElementExtractor.extractFromElement(buffer);
                if (!isSurfaceActive(snap, item, path, isPost, isShortsShelf, searchActive)) {
                    return false;
                }
                hide = matchesRules(snap, item, searchActive || isPost ? "Litho" : "Feed");
            }

            if (hide) {
                if (isRootElementPath(identifier, path)) {
                    MorpheBridge.removeFilteredElementListItem(contextInterface);
                }
                return true;
            }
        } catch (Throwable t) {
            Log.e(TAG, "onLithoFilter error", t);
        }
        return false;
    }

    /**
     * Hooked at the end of NewElementProtoParser to intercept compact_channel.e search cards
     * and populate the channel ID cache.
     */
    public static byte[] onElementLoaded(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return bytes;
        }
        try {
            Context ctx = MorpheBridge.getAppContext();
            if (ctx == null) {
                return bytes;
            }
            // Fast ASCII check before parsing proto bytes.
            if (containsAscii(bytes, "compact_channel.e")) {
                ExtractedItem item = ElementExtractor.extractFromElement(bytes);
                FilterSnapshot snap = FilterRuleStore.getSnapshot(ctx);
                if (snap.surfaces.enabled && snap.surfaces.search && matchesRules(snap, item, "ChannelCard")) {
                    return new byte[0];
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "onElementLoaded error", t);
        }
        return bytes;
    }

    /**
     * Hooked at the exit of Morphe's ShortsFilter.filterSequenceResponse(MessageLite).
     */
    public static byte[] filterShortsSequence(Object originalMessageLite, byte[] morpheBytes) {
        try {
            Context ctx = MorpheBridge.getAppContext();
            if (ctx == null) {
                return morpheBytes;
            }
            FilterSnapshot snap = FilterRuleStore.getSnapshot(ctx);
            if (!snap.surfaces.enabled || !snap.surfaces.shorts
                    || (snap.channels.isEmpty() && snap.keywords.isEmpty())) {
                return morpheBytes;
            }

            byte[] sourceBytes = morpheBytes != null
                    ? morpheBytes
                    : MorpheBridge.messageToByteArray(originalMessageLite);
            if (sourceBytes == null || sourceBytes.length == 0) {
                return morpheBytes;
            }

            byte[] filtered = ProtoReader.dropTopLevelFields(sourceBytes, (fieldNumber, buf, s, e) -> {
                if (fieldNumber != 2 && fieldNumber != 4) {
                    return false;
                }
                ExtractedItem item = new ExtractedItem();
                item.isShortsContent = true;
                // Entry -> 1 (InnertubeCommand) -> 139608561 (ReelWatchEndpoint)
                ProtoReader.visitPath(buf, s, e, new int[]{1, 139608561}, 0, (ef, ew, es, ee) -> {
                    ElementExtractor.extractReelWatchEndpoint(buf, es, ee, item);
                    return true;
                });
                if (matchesRules(snap, item, "ShortsSequence")) {
                    return true;
                }
                // Fallback: scan UTF-8 text strings in the entry payload for blocked handles/names.
                return matchesEntryRawHandlesOrKeywords(snap, buf, s, e);
            });

            return filtered != null ? filtered : morpheBytes;
        } catch (Throwable t) {
            Log.e(TAG, "filterShortsSequence error", t);
            return morpheBytes;
        }
    }

    private static boolean shouldHideHorizontalShelf(FilterSnapshot snap, byte[] buffer, boolean searchActive) {
        List<ExtractedItem> items = ElementExtractor.extractHorizontalShelfItems(buffer);
        if (items == null || items.isEmpty()) {
            return false;
        }
        for (ExtractedItem item : items) {
            if (!isSurfaceActive(snap, item, "", false, false, searchActive)) {
                return false;
            }
            if (!matchesRules(snap, item, "ShelfItem")) {
                return false;
            }
        }
        return true;
    }

    private static boolean isSurfaceActive(
            FilterSnapshot snap,
            ExtractedItem item,
            String path,
            boolean isPost,
            boolean isShortsShelf,
            boolean searchActive
    ) {
        if (isPost) {
            return snap.surfaces.posts;
        }
        if (isShortsShelf || item.isShortsContent || isShortsPath(path)) {
            return snap.surfaces.shorts;
        }
        if (searchActive) {
            return snap.surfaces.search;
        }
        return snap.surfaces.homeAndUpNext;
    }

    private static boolean matchesRules(FilterSnapshot snap, ExtractedItem item, String tag) {
        for (String id : item.channelIds) {
            if (snap.blockedIds.contains(id)) {
                Log.d(TAG, "[" + tag + "] Hid by channelId: " + id);
                return true;
            }
            CachedChannel cached = ElementExtractor.getCachedChannel(id);
            if (cached != null) {
                if (!cached.handle.isEmpty() && snap.blockedHandles.contains(cached.handle)) {
                    Log.d(TAG, "[" + tag + "] Hid by cached handle: " + cached.handle);
                    return true;
                }
                if (!cached.displayName.isEmpty() && matchesChannelText(snap, cached.displayName)) {
                    Log.d(TAG, "[" + tag + "] Hid by cached name: " + cached.displayName);
                    return true;
                }
            }
        }

        for (String handle : item.channelHandles) {
            if (snap.blockedHandles.contains(handle.toLowerCase(Locale.ROOT))) {
                Log.d(TAG, "[" + tag + "] Hid by handle: " + handle);
                return true;
            }
        }

        for (String chText : item.channelTexts) {
            if (matchesChannelText(snap, chText)) {
                Log.d(TAG, "[" + tag + "] Hid by channel text: " + chText);
                return true;
            }
        }

        for (String title : item.titles) {
            for (CompiledKeyword kw : snap.compiledKeywords) {
                if (kw.rule.matchTitle && kw.matchesText(title)) {
                    Log.d(TAG, "[" + tag + "] Hid by title keyword: " + kw.rule.pattern);
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean matchesChannelText(FilterSnapshot snap, String channelText) {
        if (channelText == null || channelText.isEmpty()) {
            return false;
        }
        String lower = channelText.toLowerCase(Locale.ROOT);
        for (String blockedName : snap.blockedNamesLower) {
            if (lower.equals(blockedName)
                    || lower.startsWith(blockedName + " •")
                    || lower.startsWith(blockedName + " ·")
                    || lower.contains("• " + blockedName)
                    || lower.contains("· " + blockedName)) {
                return true;
            }
        }
        for (String blockedHandle : snap.blockedHandles) {
            if (lower.contains(blockedHandle)) {
                return true;
            }
        }
        for (CompiledKeyword kw : snap.compiledKeywords) {
            if (kw.rule.matchChannel && kw.matchesText(channelText)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesEntryRawHandlesOrKeywords(FilterSnapshot snap, byte[] buf, int s, int e) {
        boolean[] matched = {false};
        scanUtf8Strings(buf, s, e, 0, text -> {
            String lower = text.toLowerCase(Locale.ROOT);
            for (String handle : snap.blockedHandles) {
                if (lower.contains(handle)) {
                    matched[0] = true;
                    return false;
                }
            }
            for (String id : snap.blockedIds) {
                if (text.equals(id)) {
                    matched[0] = true;
                    return false;
                }
            }
            return true;
        });
        return matched[0];
    }

    private interface StringConsumer {
        boolean onString(String text);
    }

    private static void scanUtf8Strings(byte[] buf, int start, int end, int depth, StringConsumer consumer) {
        if (depth > 8) {
            return;
        }
        ProtoReader.visit(buf, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED || e <= s) {
                return true;
            }
            if (looksPrintableUtf8(buf, s, e)) {
                if (!consumer.onString(ProtoReader.readString(buf, s, e))) {
                    return false;
                }
            }
            scanUtf8Strings(buf, s, e, depth + 1, consumer);
            return true;
        });
    }

    private static boolean looksPrintableUtf8(byte[] buf, int s, int e) {
        int len = e - s;
        if (len < 2 || len > 256) {
            return false;
        }
        for (int i = s; i < e; i++) {
            int b = buf[i] & 0xFF;
            if (b < 0x20 && b != '\n' && b != '\t') {
                return false;
            }
        }
        return true;
    }

    private static boolean isShortsPath(String path) {
        return path.startsWith("inline_shorts")
                || path.startsWith("shorts_video_cell")
                || path.startsWith("shorts_pivot_item.e")
                || path.contains("shorts_lockup_cell.e");
    }

    private static boolean isRootComponent(String path, String[] prefixes) {
        return path.endsWith("|CellType|") && startsWithAny(path, prefixes);
    }

    private static boolean isRootElementPath(String identifier, String path) {
        int idLen = identifier.length();
        int pathLen = path.length();
        if (pathLen <= idLen || path.charAt(idLen) != '|' || !path.startsWith(identifier)) {
            return false;
        }
        int nextSep = path.indexOf('|', idLen + 1);
        return nextSep < 0 ? pathLen == idLen + 1 : nextSep == pathLen - 1;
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

    private static boolean containsAscii(byte[] haystack, String asciiNeedle) {
        int nLen = asciiNeedle.length();
        if (haystack.length < nLen) {
            return false;
        }
        outer:
        for (int i = 0; i <= haystack.length - nLen; i++) {
            for (int j = 0; j < nLen; j++) {
                if ((haystack[i + j] & 0xFF) != asciiNeedle.charAt(j)) {
                    continue outer;
                }
            }
            return true;
        }
        return false;
    }
}
