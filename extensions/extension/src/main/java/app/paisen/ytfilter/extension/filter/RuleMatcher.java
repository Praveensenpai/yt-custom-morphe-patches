package app.paisen.ytfilter.extension.filter;

import android.util.Log;

import java.util.Locale;

import app.paisen.ytfilter.extension.filter.ElementExtractor.CachedChannel;
import app.paisen.ytfilter.extension.filter.ElementExtractor.ExtractedItem;
import app.paisen.ytfilter.extension.storage.FilterRules.CompiledKeyword;
import app.paisen.ytfilter.extension.storage.FilterRules.FilterSnapshot;

/**
 * Matches extracted YouTube feed metadata and raw Shorts payloads against active filter rules.
 */
final class RuleMatcher {

    private static final String TAG = "YTFilter";

    private interface StringConsumer {
        boolean onString(String text);
    }

    private RuleMatcher() {
    }

    static boolean matchesRules(FilterSnapshot snap, ExtractedItem item, String tag) {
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

    static boolean matchesEntryRawHandlesOrKeywords(FilterSnapshot snap, byte[] buf, int s, int e) {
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
}
