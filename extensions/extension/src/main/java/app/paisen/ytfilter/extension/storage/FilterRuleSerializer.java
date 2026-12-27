package app.paisen.ytfilter.extension.storage;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import app.paisen.ytfilter.extension.storage.FilterRules.BlockedChannel;
import app.paisen.ytfilter.extension.storage.FilterRules.BlockedKeyword;
import app.paisen.ytfilter.extension.storage.FilterRules.FilterSnapshot;
import app.paisen.ytfilter.extension.storage.FilterRules.SurfaceConfig;

/**
 * Serializes and deserializes FilterSnapshot objects to/from JSON.
 */
final class FilterRuleSerializer {

    private static final int SCHEMA_VERSION = 1;

    private FilterRuleSerializer() {
    }

    static JSONObject serializeSnapshot(FilterSnapshot snap) throws JSONException {
        JSONObject root = new JSONObject();
        root.put("schemaVersion", SCHEMA_VERSION);

        JSONObject surfaces = new JSONObject();
        surfaces.put("enabled", snap.surfaces.enabled);
        surfaces.put("homeAndUpNext", snap.surfaces.homeAndUpNext);
        surfaces.put("search", snap.surfaces.search);
        surfaces.put("shorts", snap.surfaces.shorts);
        surfaces.put("posts", snap.surfaces.posts);
        root.put("surfaces", surfaces);

        JSONArray channelsArr = new JSONArray();
        for (BlockedChannel ch : snap.channels) {
            JSONObject obj = new JSONObject();
            obj.put("channelId", ch.channelId);
            obj.put("handle", ch.handle);
            obj.put("displayName", ch.displayName);
            obj.put("addedAt", ch.addedAt);
            channelsArr.put(obj);
        }
        root.put("channels", channelsArr);

        JSONArray keywordsArr = new JSONArray();
        for (BlockedKeyword kw : snap.keywords) {
            JSONObject obj = new JSONObject();
            obj.put("pattern", kw.pattern);
            obj.put("isRegex", kw.isRegex);
            obj.put("matchTitle", kw.matchTitle);
            obj.put("matchChannel", kw.matchChannel);
            obj.put("addedAt", kw.addedAt);
            keywordsArr.put(obj);
        }
        root.put("keywords", keywordsArr);

        JSONArray urlsArr = new JSONArray();
        for (String url : snap.remoteUrls) {
            urlsArr.put(url);
        }
        root.put("remoteUrls", urlsArr);

        return root;
    }

    static FilterSnapshot deserializeSnapshot(JSONObject root) {
        SurfaceConfig surfaces = SurfaceConfig.defaults();
        JSONObject sObj = root.optJSONObject("surfaces");
        if (sObj != null) {
            surfaces = new SurfaceConfig(
                    sObj.optBoolean("enabled", true),
                    sObj.optBoolean("homeAndUpNext", true),
                    sObj.optBoolean("search", true),
                    sObj.optBoolean("shorts", true),
                    sObj.optBoolean("posts", true)
            );
        }

        List<BlockedChannel> channels = parseChannels(root.optJSONArray("channels"));
        List<BlockedKeyword> keywords = parseKeywords(root.optJSONArray("keywords"));
        List<String> urls = parseUrls(root.optJSONArray("remoteUrls"));
        return new FilterSnapshot(surfaces, channels, keywords, urls);
    }

    private static List<BlockedChannel> parseChannels(JSONArray chArr) {
        List<BlockedChannel> channels = new ArrayList<>();
        if (chArr == null) {
            return channels;
        }
        for (int i = 0; i < chArr.length(); i++) {
            JSONObject item = chArr.optJSONObject(i);
            if (item != null) {
                BlockedChannel ch = new BlockedChannel(
                        item.optString("channelId", ""),
                        item.optString("handle", ""),
                        item.optString("displayName", ""),
                        item.optLong("addedAt", 0L)
                );
                if (!ch.primaryLabel().isEmpty()) {
                    channels.add(ch);
                }
            } else {
                String raw = chArr.optString(i, "");
                if (!raw.isEmpty()) {
                    channels.add(FilterRules.parseChannelInput(raw, ""));
                }
            }
        }
        return channels;
    }

    private static List<BlockedKeyword> parseKeywords(JSONArray kwArr) {
        List<BlockedKeyword> keywords = new ArrayList<>();
        if (kwArr == null) {
            return keywords;
        }
        for (int i = 0; i < kwArr.length(); i++) {
            JSONObject item = kwArr.optJSONObject(i);
            if (item != null) {
                BlockedKeyword kw = new BlockedKeyword(
                        item.optString("pattern", ""),
                        item.optBoolean("isRegex", false),
                        item.optBoolean("matchTitle", true),
                        item.optBoolean("matchChannel", true),
                        item.optLong("addedAt", 0L)
                );
                if (!kw.pattern.isEmpty()) {
                    keywords.add(kw);
                }
            } else {
                String raw = kwArr.optString(i, "");
                if (!raw.isEmpty()) {
                    keywords.add(new BlockedKeyword(raw, false, true, true, 0L));
                }
            }
        }
        return keywords;
    }

    private static List<String> parseUrls(JSONArray urlArr) {
        List<String> urls = new ArrayList<>();
        if (urlArr == null) {
            return urls;
        }
        for (int i = 0; i < urlArr.length(); i++) {
            String url = FilterRules.clean(urlArr.optString(i, ""));
            if (!url.isEmpty()) {
                urls.add(url);
            }
        }
        return urls;
    }
}
