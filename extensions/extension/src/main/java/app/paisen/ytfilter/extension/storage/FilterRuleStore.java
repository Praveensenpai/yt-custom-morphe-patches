package app.paisen.ytfilter.extension.storage;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import app.paisen.ytfilter.extension.storage.FilterRules.BlockedChannel;
import app.paisen.ytfilter.extension.storage.FilterRules.BlockedKeyword;
import app.paisen.ytfilter.extension.storage.FilterRules.FilterSnapshot;
import app.paisen.ytfilter.extension.storage.FilterRules.ImportResult;
import app.paisen.ytfilter.extension.storage.FilterRules.SurfaceConfig;

/**
 * Thread-safe persistent store for filter rules, backed by a JSON file in app internal files.
 */
public final class FilterRuleStore {

    private static final String RULES_FILE_NAME = "paisen_ytfilter_rules.json";
    private static final int SCHEMA_VERSION = 1;

    private static final Object LOCK = new Object();
    private static volatile FilterSnapshot cachedSnapshot;
    private static File cachedRulesFile;

    private FilterRuleStore() {
    }

    public static FilterSnapshot getSnapshot(Context context) {
        FilterSnapshot snap = cachedSnapshot;
        if (snap != null) {
            return snap;
        }
        synchronized (LOCK) {
            if (cachedSnapshot == null) {
                cachedSnapshot = loadFromDisk(resolveFile(context));
            }
            return cachedSnapshot;
        }
    }

    public static FilterSnapshot updateSurfaces(Context context, SurfaceConfig surfaces) {
        synchronized (LOCK) {
            FilterSnapshot cur = getSnapshot(context);
            return saveSnapshot(context, new FilterSnapshot(
                    surfaces,
                    cur.channels,
                    cur.keywords,
                    cur.remoteUrls
            ));
        }
    }

    public static boolean addChannel(Context context, BlockedChannel channel) {
        if (channel == null || channel.primaryLabel().isEmpty()) {
            return false;
        }
        synchronized (LOCK) {
            FilterSnapshot cur = getSnapshot(context);
            Map<String, BlockedChannel> map = new LinkedHashMap<>();
            for (BlockedChannel existing : cur.channels) {
                map.put(existing.dedupeKey(), existing);
            }
            String key = channel.dedupeKey();
            boolean isNew = !map.containsKey(key);
            map.put(key, channel);
            saveSnapshot(context, new FilterSnapshot(
                    cur.surfaces,
                    new ArrayList<>(map.values()),
                    cur.keywords,
                    cur.remoteUrls
            ));
            return isNew;
        }
    }

    public static boolean removeChannel(Context context, BlockedChannel channel) {
        if (channel == null) {
            return false;
        }
        synchronized (LOCK) {
            FilterSnapshot cur = getSnapshot(context);
            String targetKey = channel.dedupeKey();
            List<BlockedChannel> updated = new ArrayList<>(cur.channels.size());
            boolean removed = false;
            for (BlockedChannel existing : cur.channels) {
                if (existing.dedupeKey().equals(targetKey)) {
                    removed = true;
                } else {
                    updated.add(existing);
                }
            }
            if (removed) {
                saveSnapshot(context, new FilterSnapshot(
                        cur.surfaces,
                        updated,
                        cur.keywords,
                        cur.remoteUrls
                ));
            }
            return removed;
        }
    }

    public static String validateKeywordError(String pattern, boolean isRegex) {
        String cleaned = FilterRules.clean(pattern);
        if (cleaned.isEmpty()) {
            return "Keyword cannot be empty.";
        }
        if (isRegex) {
            try {
                Pattern.compile(cleaned);
            } catch (PatternSyntaxException e) {
                return "Invalid regex: " + e.getDescription();
            }
        }
        return null;
    }

    public static boolean addKeyword(Context context, BlockedKeyword keyword) {
        if (keyword == null || keyword.pattern.isEmpty()) {
            return false;
        }
        synchronized (LOCK) {
            FilterSnapshot cur = getSnapshot(context);
            Map<String, BlockedKeyword> map = new LinkedHashMap<>();
            for (BlockedKeyword existing : cur.keywords) {
                map.put(existing.dedupeKey(), existing);
            }
            String key = keyword.dedupeKey();
            boolean isNew = !map.containsKey(key);
            map.put(key, keyword);
            saveSnapshot(context, new FilterSnapshot(
                    cur.surfaces,
                    cur.channels,
                    new ArrayList<>(map.values()),
                    cur.remoteUrls
            ));
            return isNew;
        }
    }

    public static boolean removeKeyword(Context context, BlockedKeyword keyword) {
        if (keyword == null) {
            return false;
        }
        synchronized (LOCK) {
            FilterSnapshot cur = getSnapshot(context);
            String targetKey = keyword.dedupeKey();
            List<BlockedKeyword> updated = new ArrayList<>(cur.keywords.size());
            boolean removed = false;
            for (BlockedKeyword existing : cur.keywords) {
                if (existing.dedupeKey().equals(targetKey)) {
                    removed = true;
                } else {
                    updated.add(existing);
                }
            }
            if (removed) {
                saveSnapshot(context, new FilterSnapshot(
                        cur.surfaces,
                        cur.channels,
                        updated,
                        cur.remoteUrls
                ));
            }
            return removed;
        }
    }

    public static void addRemoteUrl(Context context, String url) {
        String cleanUrl = FilterRules.clean(url);
        if (cleanUrl.isEmpty()) {
            return;
        }
        synchronized (LOCK) {
            FilterSnapshot cur = getSnapshot(context);
            Set<String> urls = new LinkedHashSet<>(cur.remoteUrls);
            urls.add(cleanUrl);
            saveSnapshot(context, new FilterSnapshot(
                    cur.surfaces,
                    cur.channels,
                    cur.keywords,
                    new ArrayList<>(urls)
            ));
        }
    }

    public static String exportToJson(Context context) {
        FilterSnapshot snap = getSnapshot(context);
        try {
            return serializeSnapshot(snap).toString(2);
        } catch (JSONException e) {
            return "{}";
        }
    }

    public static ImportResult importFromJson(Context context, String rawJson, boolean merge) {
        if (rawJson == null || rawJson.trim().isEmpty()) {
            return new ImportResult(false, 0, 0, "JSON input is empty.");
        }
        try {
            JSONObject root = new JSONObject(rawJson);
            FilterSnapshot incoming = deserializeSnapshot(root);

            synchronized (LOCK) {
                FilterSnapshot cur = getSnapshot(context);
                if (!merge) {
                    saveSnapshot(context, incoming);
                    return new ImportResult(
                            true,
                            incoming.channels.size(),
                            incoming.keywords.size(),
                            null
                    );
                }

                Map<String, BlockedChannel> mergedChannels = new LinkedHashMap<>();
                for (BlockedChannel ch : cur.channels) {
                    mergedChannels.put(ch.dedupeKey(), ch);
                }
                int channelsAdded = 0;
                for (BlockedChannel ch : incoming.channels) {
                    if (!mergedChannels.containsKey(ch.dedupeKey())) {
                        channelsAdded++;
                    }
                    mergedChannels.put(ch.dedupeKey(), ch);
                }

                Map<String, BlockedKeyword> mergedKeywords = new LinkedHashMap<>();
                for (BlockedKeyword kw : cur.keywords) {
                    mergedKeywords.put(kw.dedupeKey(), kw);
                }
                int keywordsAdded = 0;
                for (BlockedKeyword kw : incoming.keywords) {
                    if (!mergedKeywords.containsKey(kw.dedupeKey())) {
                        keywordsAdded++;
                    }
                    mergedKeywords.put(kw.dedupeKey(), kw);
                }

                Set<String> mergedUrls = new LinkedHashSet<>(cur.remoteUrls);
                mergedUrls.addAll(incoming.remoteUrls);

                saveSnapshot(context, new FilterSnapshot(
                        cur.surfaces,
                        new ArrayList<>(mergedChannels.values()),
                        new ArrayList<>(mergedKeywords.values()),
                        new ArrayList<>(mergedUrls)
                ));

                return new ImportResult(true, channelsAdded, keywordsAdded, null);
            }
        } catch (JSONException e) {
            return new ImportResult(false, 0, 0, "Invalid JSON: " + e.getMessage());
        }
    }

    private static File resolveFile(Context context) {
        if (cachedRulesFile == null) {
            Context appContext = context.getApplicationContext();
            cachedRulesFile = new File(appContext.getFilesDir(), RULES_FILE_NAME);
        }
        return cachedRulesFile;
    }

    private static FilterSnapshot saveSnapshot(Context context, FilterSnapshot snapshot) {
        cachedSnapshot = snapshot;
        File file = resolveFile(context);
        File tempFile = new File(file.getParentFile(), RULES_FILE_NAME + ".tmp");
        try {
            String json = serializeSnapshot(snapshot).toString(2);
            try (FileOutputStream out = new FileOutputStream(tempFile)) {
                out.write(json.getBytes(StandardCharsets.UTF_8));
                out.getFD().sync();
            }
            if (!tempFile.renameTo(file)) {
                try (FileOutputStream out = new FileOutputStream(file)) {
                    out.write(json.getBytes(StandardCharsets.UTF_8));
                }
            }
        } catch (Exception ignored) {
        }
        return snapshot;
    }

    private static FilterSnapshot loadFromDisk(File file) {
        if (file == null || !file.exists()) {
            return new FilterSnapshot(
                    SurfaceConfig.defaults(),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>()
            );
        }
        try (FileInputStream in = new FileInputStream(file);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int read;
            while ((read = in.read(buf)) != -1) {
                out.write(buf, 0, read);
            }
            String text = out.toString(StandardCharsets.UTF_8.name());
            return deserializeSnapshot(new JSONObject(text));
        } catch (Exception e) {
            return new FilterSnapshot(
                    SurfaceConfig.defaults(),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>()
            );
        }
    }

    private static JSONObject serializeSnapshot(FilterSnapshot snap) throws JSONException {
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

    private static FilterSnapshot deserializeSnapshot(JSONObject root) {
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

        List<BlockedChannel> channels = new ArrayList<>();
        JSONArray chArr = root.optJSONArray("channels");
        if (chArr != null) {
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
        }

        List<BlockedKeyword> keywords = new ArrayList<>();
        JSONArray kwArr = root.optJSONArray("keywords");
        if (kwArr != null) {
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
        }

        List<String> urls = new ArrayList<>();
        JSONArray urlArr = root.optJSONArray("remoteUrls");
        if (urlArr != null) {
            for (int i = 0; i < urlArr.length(); i++) {
                String url = FilterRules.clean(urlArr.optString(i, ""));
                if (!url.isEmpty()) {
                    urls.add(url);
                }
            }
        }

        return new FilterSnapshot(surfaces, channels, keywords, urls);
    }
}
