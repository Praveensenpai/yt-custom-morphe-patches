package app.paisen.ytfilter.extension.search;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Queries YouTube's unauthenticated InnerTube search endpoint filtered to channels.
 * Works identically whether the user is signed in or logged out.
 */
public final class YouTubeChannelSearchClient {

    private static final String SEARCH_ENDPOINT =
            "https://www.youtube.com/youtubei/v1/search?prettyPrint=false";
    private static final String CHANNEL_FILTER_PARAMS = "EgIQAg==";
    private static final String WEB_CLIENT_VERSION = "2.20260101.00.00";
    private static final int TIMEOUT_MS = 10_000;
    private static final int MAX_RESULTS = 20;

    public static final class ChannelResult {
        public final String channelId;
        public final String handle;
        public final String displayName;
        public final String subscriberText;
        public final String avatarUrl;

        public ChannelResult(
                String channelId,
                String handle,
                String displayName,
                String subscriberText,
                String avatarUrl
        ) {
            this.channelId = channelId;
            this.handle = handle;
            this.displayName = displayName;
            this.subscriberText = subscriberText;
            this.avatarUrl = avatarUrl;
        }
    }

    private YouTubeChannelSearchClient() {
    }

    public static List<ChannelResult> searchChannels(String query) throws IOException {
        String trimmed = query == null ? "" : query.trim();
        if (trimmed.isEmpty()) {
            return new ArrayList<>();
        }

        String payload = buildRequestPayload(trimmed);
        String responseText = postJson(SEARCH_ENDPOINT, payload);
        return parseChannelResults(responseText);
    }

    private static String buildRequestPayload(String query) {
        try {
            Locale locale = Locale.getDefault();
            String hl = locale.getLanguage().isEmpty() ? "en" : locale.getLanguage();
            String gl = locale.getCountry().isEmpty() ? "US" : locale.getCountry();

            JSONObject client = new JSONObject();
            client.put("clientName", "WEB");
            client.put("clientVersion", WEB_CLIENT_VERSION);
            client.put("hl", hl);
            client.put("gl", gl);

            JSONObject context = new JSONObject();
            context.put("client", client);

            JSONObject root = new JSONObject();
            root.put("context", context);
            root.put("query", query);
            root.put("params", CHANNEL_FILTER_PARAMS);
            return root.toString();
        } catch (Exception e) {
            return "{}";
        }
    }

    private static String postJson(String endpoint, String body) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(endpoint).openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setConnectTimeout(TIMEOUT_MS);
        conn.setReadTimeout(TIMEOUT_MS);
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setRequestProperty(
                "User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                        + "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
        );
        try {
            try (OutputStream out = conn.getOutputStream()) {
                out.write(body.getBytes(StandardCharsets.UTF_8));
            }
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new IOException("YouTube search failed (HTTP " + code + ")");
            }
            try (InputStream in = conn.getInputStream();
                 ByteArrayOutputStream res = new ByteArrayOutputStream()) {
                byte[] buf = new byte[4096];
                int read;
                while ((read = in.read(buf)) != -1) {
                    res.write(buf, 0, read);
                }
                return res.toString(StandardCharsets.UTF_8.name());
            }
        } finally {
            conn.disconnect();
        }
    }

    private static List<ChannelResult> parseChannelResults(String jsonText) throws IOException {
        try {
            JSONObject root = new JSONObject(jsonText);
            Map<String, ChannelResult> deduped = new LinkedHashMap<>();
            collectRenderers(root, deduped);
            return new ArrayList<>(deduped.values());
        } catch (Exception e) {
            throw new IOException("Failed to parse channel search response.", e);
        }
    }

    private static void collectRenderers(Object node, Map<String, ChannelResult> out) {
        if (out.size() >= MAX_RESULTS || node == null) {
            return;
        }
        if (node instanceof JSONObject obj) {
            JSONObject renderer = obj.optJSONObject("channelRenderer");
            if (renderer != null) {
                ChannelResult parsed = parseRenderer(renderer);
                if (parsed != null && !out.containsKey(parsed.channelId)) {
                    out.put(parsed.channelId, parsed);
                }
                return;
            }
            JSONArray names = obj.names();
            if (names != null) {
                for (int i = 0; i < names.length() && out.size() < MAX_RESULTS; i++) {
                    String key = names.optString(i);
                    collectRenderers(obj.opt(key), out);
                }
            }
        } else if (node instanceof JSONArray arr) {
            for (int i = 0; i < arr.length() && out.size() < MAX_RESULTS; i++) {
                collectRenderers(arr.opt(i), out);
            }
        }
    }

    private static ChannelResult parseRenderer(JSONObject r) {
        String channelId = r.optString("channelId", "").trim();
        if (channelId.isEmpty()) {
            return null;
        }

        String displayName = readText(r.optJSONObject("title"));
        String canonical = "";
        JSONObject nav = r.optJSONObject("navigationEndpoint");
        if (nav != null) {
            JSONObject browse = nav.optJSONObject("browseEndpoint");
            if (browse != null) {
                canonical = browse.optString("canonicalBaseUrl", "").trim();
            }
        }

        String subField = readText(r.optJSONObject("subscriberCountText"));
        String vidField = readText(r.optJSONObject("videoCountText"));

        String handle = "";
        if (canonical.startsWith("/@")) {
            handle = canonical.substring(1).toLowerCase(Locale.ROOT);
        } else if (subField.startsWith("@")) {
            handle = subField.toLowerCase(Locale.ROOT);
        }

        String subscriberText = "";
        if (!vidField.isEmpty() && !vidField.startsWith("@")) {
            subscriberText = vidField;
        } else if (!subField.isEmpty() && !subField.startsWith("@")) {
            subscriberText = subField;
        }

        String avatarUrl = "";
        JSONObject thumbObj = r.optJSONObject("thumbnail");
        if (thumbObj != null) {
            JSONArray thumbs = thumbObj.optJSONArray("thumbnails");
            if (thumbs != null && thumbs.length() > 0) {
                JSONObject last = thumbs.optJSONObject(thumbs.length() - 1);
                if (last != null) {
                    avatarUrl = last.optString("url", "").trim();
                    if (avatarUrl.startsWith("//")) {
                        avatarUrl = "https:" + avatarUrl;
                    }
                }
            }
        }

        return new ChannelResult(channelId, handle, displayName, subscriberText, avatarUrl);
    }

    private static String readText(JSONObject textObj) {
        if (textObj == null) {
            return "";
        }
        String simple = textObj.optString("simpleText", "").trim();
        if (!simple.isEmpty()) {
            return simple;
        }
        JSONArray runs = textObj.optJSONArray("runs");
        if (runs == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < runs.length(); i++) {
            JSONObject run = runs.optJSONObject(i);
            if (run != null) {
                sb.append(run.optString("text", ""));
            }
        }
        return sb.toString().trim();
    }
}
