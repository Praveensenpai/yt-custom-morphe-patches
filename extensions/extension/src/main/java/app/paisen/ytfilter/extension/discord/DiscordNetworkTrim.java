package app.paisen.ytfilter.extension.discord;

import app.paisen.ytfilter.extension.shared.UrlFilterUtils;

/**
 * Blocks third-party ad/attribution trackers and first-party science/metrics endpoints
 * in Discord while preserving gateway, REST chat APIs, media CDNs, and voice calls.
 */
@SuppressWarnings("unused")
public final class DiscordNetworkTrim {

    private static final String[] BLOCKED_HOSTS = {
            "appsflyer.com",
            "appsflyersdk.com",
            "sentry.io",
            "adjust.com",
            "branch.io"
    };

    private static final String[] DISCORD_HOSTS = {
            "discord.com",
            "discordapp.com"
    };

    private static final String[] BLOCKED_API_PATH_MARKERS = {
            "/api/v9/science",
            "/api/v10/science",
            "/api/science",
            "/api/v9/track",
            "/api/v10/track",
            "/api/v9/metrics",
            "/api/v10/metrics"
    };

    private DiscordNetworkTrim() {
    }

    /**
     * Hooked before OkHttp Request.Builder URL assignment.
     */
    public static String filterUrl(String url) {
        return UrlFilterUtils.filterHostOrApiPathUrl(
                url,
                BLOCKED_HOSTS,
                DISCORD_HOSTS,
                BLOCKED_API_PATH_MARKERS
        );
    }
}
