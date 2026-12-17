package app.paisen.ytfilter.extension.music;

/**
 * Drops ad-measurement, telemetry, and video storyboard requests at the Cronet request builder boundary.
 * Preserves playback, watch history, Browse/Search, album art, Lyrics, and SponsorBlock requests.
 */
@SuppressWarnings("unused")
public final class YtmLiteNetworkTrim {

    private static final String LOOPBACK_DROP_URL = "http://127.0.0.1:1/";

    private static final String[] BLOCKED_URL_SUBSTRINGS = {
            "pagead2.googlesyndication.com",
            "googleads.g.doubleclick.net",
            "www.googleadservices.com",
            "/pagead/",
            "/api/stats/ads",
            "/api/stats/atr",
            "/pcs/activeview",
            "i.ytimg.com/sb/",
            "youtubei/v1/log_event"
    };

    private YtmLiteNetworkTrim() {
    }

    /**
     * Hooked right before CronetEngine.newUrlRequestBuilder(url, callback, executor).
     */
    public static String filterUrl(String url) {
        if (url == null || url.isEmpty()) {
            return url;
        }
        for (String blocked : BLOCKED_URL_SUBSTRINGS) {
            if (url.contains(blocked)) {
                return LOOPBACK_DROP_URL;
            }
        }
        return url;
    }
}
