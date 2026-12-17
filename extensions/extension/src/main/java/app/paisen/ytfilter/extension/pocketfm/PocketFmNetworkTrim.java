package app.paisen.ytfilter.extension.pocketfm;

import app.paisen.ytfilter.extension.shared.UrlFilterUtils;

/**
 * Redirects third-party ad-network, offerwall, in-app promo, and analytics URLs
 * to an unroutable loopback port while leaving Pocket FM audio, DRM, and auth intact.
 */
@SuppressWarnings("unused")
public final class PocketFmNetworkTrim {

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
        return UrlFilterUtils.filterHostUrl(url, BLOCKED_HOST_SUBSTRINGS);
    }
}
