package app.paisen.ytfilter.extension.pocketfm;

/**
 * Redirects third-party ad-network, offerwall, in-app promo, and analytics URLs
 * to an unroutable loopback port while leaving Pocket FM audio, DRM, and auth intact.
 */
@SuppressWarnings("unused")
public final class PocketFmNetworkTrim {

    private static final String LOOPBACK_DROP_URL = "https://127.0.0.1:1/";

    private static final String[] BLOCKED_HOST_SUBSTRINGS = {
            "applovin.com",
            "applvn.com",
            "doubleclick.net",
            "googlesyndication.com",
            "googleadservices.com",
            "admob.com",
            "imasdk.googleapis.com",
            "pangle.io",
            "pangolin-sdk",
            "byteoversea.com",
            "ibytedtos.com",
            "mbridge.com",
            "rayjump.com",
            "inmobi.com",
            "inmobicdn.net",
            "vungle.com",
            "chartboost.com",
            "unityads.unity3d.com",
            "bidmachine.io",
            "explorestack.com",
            "moloco.com",
            "ogury.com",
            "pubmatic.com",
            "pubnative.net",
            "bigo.sg",
            "mobilefuse.com",
            "aps.amazon.com",
            "amazon-adsystem.com",
            "an.facebook.com",
            "appsflyer.com",
            "appsflyersdk.com",
            "sentry.io",
            "adjoe.io",
            "tapjoy.com",
            "moengage.com",
            "branch.io",
            "boltive.com",
            "criteo.com",
            "criteo.net",
            "fyber.com",
            "inner-active.mobi",
            "sourcepoint.com",
            "sp-prod.net",
            "omid.com",
            "crackle.tech"
    };

    private PocketFmNetworkTrim() {
    }

    /**
     * Hooked before OkHttp Request.Builder.url(String).
     */
    public static String filterUrl(String url) {
        if (url == null || url.isEmpty()) {
            return url;
        }
        String host = extractHostLower(url);
        if (host.isEmpty()) {
            return url;
        }
        for (String blocked : BLOCKED_HOST_SUBSTRINGS) {
            if (host.equals(blocked) || host.endsWith("." + blocked)) {
                return LOOPBACK_DROP_URL;
            }
        }
        return url;
    }

    private static String extractHostLower(String url) {
        int schemeEnd = url.indexOf("://");
        int start = schemeEnd >= 0 ? schemeEnd + 3 : 0;
        if (start >= url.length()) {
            return "";
        }
        int end = url.length();
        for (int i = start; i < end; i++) {
            char c = url.charAt(i);
            if (c == '/' || c == '?' || c == '#' || c == ':') {
                end = i;
                break;
            }
        }
        return end > start ? url.substring(start, end).toLowerCase(java.util.Locale.ROOT) : "";
    }
}
