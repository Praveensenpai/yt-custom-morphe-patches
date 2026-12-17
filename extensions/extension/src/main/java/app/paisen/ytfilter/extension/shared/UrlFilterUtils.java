package app.paisen.ytfilter.extension.shared;

import java.util.Locale;

/**
 * Shared OkHttp URL inspection utilities used to drop ad, analytics, and telemetry hosts/paths.
 */
public final class UrlFilterUtils {

    private static final String LOOPBACK_DROP_URL = "https://127.0.0.1:1/";

    private UrlFilterUtils() {
    }

    /**
     * Redirects URLs whose host matches any entry in blockedHosts (exact or subdomain).
     */
    public static String filterHostUrl(String url, String[] blockedHosts) {
        if (url == null || url.isEmpty()) {
            return url;
        }
        String host = extractHostLower(url);
        if (host.isEmpty()) {
            return url;
        }
        if (matchesBlockedHost(host, blockedHosts)) {
            return LOOPBACK_DROP_URL;
        }
        return url;
    }

    /**
     * Redirects URLs matching blockedHosts OR matching blockedApiPaths on allowed first-party hosts.
     */
    public static String filterHostOrApiPathUrl(
            String url,
            String[] blockedHosts,
            String[] apiPathHosts,
            String[] blockedApiPathMarkers
    ) {
        if (url == null || url.isEmpty()) {
            return url;
        }
        String host = extractHostLower(url);
        if (host.isEmpty()) {
            return url;
        }
        if (matchesBlockedHost(host, blockedHosts)) {
            return LOOPBACK_DROP_URL;
        }
        if (matchesBlockedHost(host, apiPathHosts)) {
            String path = extractPathLower(url);
            for (String marker : blockedApiPathMarkers) {
                if (path.contains(marker)) {
                    return LOOPBACK_DROP_URL;
                }
            }
        }
        return url;
    }

    private static boolean matchesBlockedHost(String host, String[] domains) {
        for (String domain : domains) {
            if (host.equals(domain) || host.endsWith("." + domain)) {
                return true;
            }
        }
        return false;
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
        return end > start ? url.substring(start, end).toLowerCase(Locale.ROOT) : "";
    }

    private static String extractPathLower(String url) {
        int schemeEnd = url.indexOf("://");
        int searchFrom = schemeEnd >= 0 ? schemeEnd + 3 : 0;
        int pathStart = url.indexOf('/', searchFrom);
        if (pathStart < 0) {
            return "";
        }
        return url.substring(pathStart).toLowerCase(Locale.ROOT);
    }
}
