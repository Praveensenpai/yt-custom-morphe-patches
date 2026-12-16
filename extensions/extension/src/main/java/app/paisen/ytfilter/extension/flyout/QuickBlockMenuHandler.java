package app.paisen.ytfilter.extension.flyout;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.util.Pair;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import app.paisen.ytfilter.extension.filter.ElementExtractor;
import app.paisen.ytfilter.extension.filter.ElementExtractor.CachedChannel;
import app.paisen.ytfilter.extension.filter.MorpheBridge;
import app.paisen.ytfilter.extension.storage.FilterRuleStore;
import app.paisen.ytfilter.extension.storage.FilterRules.BlockedChannel;
import app.paisen.ytfilter.extension.storage.FilterRules.FilterSnapshot;

/**
 * Adds quick "Block channel" / "Unblock channel" buttons to:
 * 1) Feed, Search, Up Next, and Player video 3-dot flyout menus.
 * 2) Shorts player 3-dot flyout menu.
 * 3) Channel page top-right 3-dot overflow bottom sheet.
 */
@SuppressWarnings("unused")
public final class QuickBlockMenuHandler {

    private static final String TAG = "YTFilter";
    private static final String BROWSE_ENDPOINT =
            "https://www.youtube.com/youtubei/v1/browse"
                    + "?prettyPrint=false&fields=metadata.channelMetadataRenderer(title,vanityChannelUrl)";

    private static final ExecutorService EXECUTOR = Executors.newCachedThreadPool();

    private QuickBlockMenuHandler() {
    }

    public static int addVideoOrChannelFlyoutButton(Object flyoutPanel, int nextButtonIndex) {
        try {
            Context ctx = resolveContext();
            if (ctx == null) {
                return nextButtonIndex;
            }

            String flyoutVideoId = MorpheFlyoutBridge.getFlyoutVideoId();
            boolean isTopPlayerMenu = MorpheFlyoutBridge.isTopFlyoutMenuVisible();
            String effectiveVideoId = !flyoutVideoId.isEmpty()
                    ? flyoutVideoId
                    : (isTopPlayerMenu ? MorpheFlyoutBridge.getCurrentVideoId() : "");

            if (!effectiveVideoId.isEmpty()) {
                return injectVideoBlockButton(ctx, flyoutPanel, nextButtonIndex);
            }

            // No videoId: check if this is the Channel Page top-right 3-dot overflow sheet.
            if (isChannelOverflowSheet(flyoutPanel)) {
                String channelId = MorpheBridge.getCurrentChannelBrowseId();
                if (!channelId.isEmpty()) {
                    return injectChannelPageBlockButton(ctx, flyoutPanel, nextButtonIndex, channelId);
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "addVideoOrChannelFlyoutButton error", t);
        }
        return nextButtonIndex;
    }

    public static int addShortsFlyoutButton(Object flyoutPanel, int nextButtonIndex) {
        try {
            Context ctx = resolveContext();
            if (ctx == null) {
                return nextButtonIndex;
            }
            return injectVideoBlockButton(ctx, flyoutPanel, nextButtonIndex);
        } catch (Throwable t) {
            Log.e(TAG, "addShortsFlyoutButton error", t);
            return nextButtonIndex;
        }
    }

    private static int injectVideoBlockButton(Context ctx, Object flyoutPanel, int nextButtonIndex) {
        Object request = MorpheFlyoutBridge.getFlyoutChannelIdRequest();

        if (request == null) {
            String channelId = MorpheFlyoutBridge.getCurrentVideoChannelId();
            String channelName = MorpheFlyoutBridge.getCurrentVideoChannelName();
            if (channelId.isEmpty()) {
                return nextButtonIndex;
            }
            boolean blocked = isChannelBlocked(ctx, channelId);
            Drawable icon = MorpheFlyoutBridge.getBlockChannelIconDrawable(ctx, blocked);
            String label = buildButtonLabel(blocked, channelName, "");
            return MorpheFlyoutBridge.addFlyoutButton(
                    flyoutPanel,
                    icon,
                    label,
                    v -> {
                        toggleChannelAndEnrich(ctx, channelId, channelName);
                        MorpheFlyoutBridge.dismissFlyout();
                    },
                    nextButtonIndex
            );
        }

        Future<?> future = MorpheFlyoutBridge.getRequestFuture(request);
        if (future == null) {
            return nextButtonIndex;
        }

        Drawable initialIcon = MorpheFlyoutBridge.getBlockChannelIconDrawable(ctx, false);
        return MorpheFlyoutBridge.addFlyoutButtonAsync(
                flyoutPanel,
                initialIcon,
                "Block channel",
                v -> {
                    Pair<String, String> info = MorpheFlyoutBridge.getRequestChannelInfo(request);
                    if (info != null && info.second != null && !info.second.isEmpty()) {
                        toggleChannelAndEnrich(ctx, info.second, info.first != null ? info.first : "");
                    } else {
                        MorpheFlyoutBridge.notifyUser(ctx, "Channel info unavailable");
                    }
                    MorpheFlyoutBridge.dismissFlyout();
                },
                nextButtonIndex,
                future,
                textView -> {
                    Pair<String, String> info = MorpheFlyoutBridge.getRequestChannelInfo(request);
                    if (info == null || info.second == null || info.second.isEmpty()) {
                        return false;
                    }
                    String channelId = info.second;
                    String channelName = info.first != null ? info.first : "";
                    boolean blocked = isChannelBlocked(ctx, channelId);
                    if (textView != null) {
                        textView.setText(buildButtonLabel(blocked, channelName, ""));
                        MorpheFlyoutBridge.updateFlyoutRowIcon(textView, ctx, blocked);
                    }
                    return true;
                }
        );
    }

    private static int injectChannelPageBlockButton(
            Context ctx,
            Object flyoutPanel,
            int nextButtonIndex,
            String channelId
    ) {
        CachedChannel cached = ElementExtractor.getCachedChannel(channelId);
        String cachedName = cached != null ? cached.displayName : "";
        String cachedHandle = cached != null ? cached.handle : "";
        boolean blocked = isChannelBlocked(ctx, channelId);
        Drawable icon = MorpheFlyoutBridge.getBlockChannelIconDrawable(ctx, blocked);
        String label = buildButtonLabel(blocked, cachedName, cachedHandle);

        return MorpheFlyoutBridge.addFlyoutButton(
                flyoutPanel,
                icon,
                label,
                v -> {
                    toggleChannelAndEnrich(ctx, channelId, cachedName);
                    MorpheFlyoutBridge.dismissFlyout();
                },
                nextButtonIndex
        );
    }

    private static boolean isChannelOverflowSheet(Object flyoutPanel) {
        if (!(flyoutPanel instanceof Dialog dialog)) {
            return false;
        }
        if (!MorpheFlyoutBridge.getFlyoutPlaylistId().isEmpty()
                || MorpheFlyoutBridge.isShortsOpen()
                || MorpheFlyoutBridge.hasOpenShortsPanel()) {
            return false;
        }
        String channelBrowseId = MorpheBridge.getCurrentChannelBrowseId();
        if (channelBrowseId.isEmpty()) {
            return false;
        }
        if (MorpheFlyoutBridge.hasVisibleFlyoutButton("INFO")
                || MorpheFlyoutBridge.hasVisibleFlyoutButton("FLAG")
                || MorpheFlyoutBridge.hasVisibleFlyoutButton("HIDE_USER")) {
            return true;
        }
        if (dialog.getWindow() != null) {
            View decor = dialog.getWindow().getDecorView();
            return containsChannelOverflowText(decor);
        }
        return false;
    }

    private static boolean containsChannelOverflowText(View view) {
        if (view instanceof TextView tv) {
            CharSequence cs = tv.getText();
            if (cs != null) {
                String text = cs.toString();
                if (text.equals("About channel") || text.equals("Hide user from my channel")) {
                    return true;
                }
            }
        } else if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                if (containsChannelOverflowText(group.getChildAt(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isChannelBlocked(Context ctx, String channelId) {
        FilterSnapshot snap = FilterRuleStore.getSnapshot(ctx);
        if (snap.blockedIds.contains(channelId)) {
            return true;
        }
        CachedChannel cached = ElementExtractor.getCachedChannel(channelId);
        return cached != null && !cached.handle.isEmpty() && snap.blockedHandles.contains(cached.handle);
    }

    private static void toggleChannelAndEnrich(Context ctx, String channelId, String initialName) {
        FilterSnapshot snap = FilterRuleStore.getSnapshot(ctx);
        if (isChannelBlocked(ctx, channelId)) {
            CachedChannel cached = ElementExtractor.getCachedChannel(channelId);
            String handle = cached != null ? cached.handle : "";
            for (BlockedChannel existing : snap.channels) {
                if (channelId.equals(existing.channelId)
                        || (!handle.isEmpty() && handle.equals(existing.handle))) {
                    FilterRuleStore.removeChannel(ctx, existing);
                }
            }
            String display = !initialName.isEmpty() ? initialName : (!handle.isEmpty() ? handle : channelId);
            MorpheFlyoutBridge.notifyUser(ctx, "Unblocked " + display);
            return;
        }

        CachedChannel cached = ElementExtractor.getCachedChannel(channelId);
        String handle = cached != null ? cached.handle : "";
        String name = !initialName.isEmpty() ? initialName : (cached != null ? cached.displayName : "");
        BlockedChannel initialEntry = new BlockedChannel(
                channelId,
                handle,
                name,
                System.currentTimeMillis()
        );
        FilterRuleStore.addChannel(ctx, initialEntry);
        MorpheFlyoutBridge.notifyUser(ctx, "Blocked " + initialEntry.primaryLabel());

        if (handle.isEmpty() || name.isEmpty()) {
            EXECUTOR.execute(() -> enrichChannelFromBrowse(ctx, channelId, name, handle));
        }
    }

    private static void enrichChannelFromBrowse(
            Context ctx,
            String channelId,
            String fallbackName,
            String fallbackHandle
    ) {
        try {
            Locale locale = Locale.getDefault();
            JSONObject client = new JSONObject();
            client.put("clientName", "WEB");
            client.put("clientVersion", "2.20260101.00.00");
            client.put("hl", locale.getLanguage().isEmpty() ? "en" : locale.getLanguage());
            client.put("gl", locale.getCountry().isEmpty() ? "US" : locale.getCountry());

            JSONObject context = new JSONObject();
            context.put("client", client);

            JSONObject body = new JSONObject();
            body.put("context", context);
            body.put("browseId", channelId);

            HttpURLConnection conn = (HttpURLConnection) new URL(BROWSE_ENDPOINT).openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(8_000);
            conn.setReadTimeout(8_000);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            try {
                try (OutputStream out = conn.getOutputStream()) {
                    out.write(body.toString().getBytes(StandardCharsets.UTF_8));
                }
                if (conn.getResponseCode() < 200 || conn.getResponseCode() >= 300) {
                    return;
                }
                ByteArrayOutputStream res = new ByteArrayOutputStream();
                try (InputStream in = conn.getInputStream()) {
                    byte[] buf = new byte[4096];
                    int read;
                    while ((read = in.read(buf)) != -1) {
                        res.write(buf, 0, read);
                    }
                }
                JSONObject json = new JSONObject(res.toString(StandardCharsets.UTF_8.name()));
                JSONObject meta = json.optJSONObject("metadata");
                if (meta == null) {
                    return;
                }
                JSONObject cmr = meta.optJSONObject("channelMetadataRenderer");
                if (cmr == null) {
                    return;
                }
                String title = cmr.optString("title", "").trim();
                String vanity = cmr.optString("vanityChannelUrl", "").trim();
                String resolvedHandle = fallbackHandle;
                int idx = vanity.indexOf("/@");
                if (idx >= 0) {
                    resolvedHandle = vanity.substring(idx + 1).toLowerCase(Locale.ROOT);
                }
                String resolvedName = !title.isEmpty() ? title : fallbackName;

                FilterSnapshot snap = FilterRuleStore.getSnapshot(ctx);
                if (snap.blockedIds.contains(channelId)) {
                    FilterRuleStore.addChannel(ctx, new BlockedChannel(
                            channelId,
                            resolvedHandle,
                            resolvedName,
                            System.currentTimeMillis()
                    ));
                }
            } finally {
                conn.disconnect();
            }
        } catch (Throwable ignored) {
        }
    }

    private static String buildButtonLabel(boolean blocked, String name, String handle) {
        String suffix;
        if (name != null && !name.isEmpty()) {
            suffix = name;
        } else if (handle != null && !handle.isEmpty()) {
            suffix = handle;
        } else {
            suffix = "channel";
        }
        return (blocked ? "Unblock " : "Block ") + suffix;
    }

    private static Context resolveContext() {
        Context ctx = MorpheFlyoutBridge.getActivity();
        return ctx != null ? ctx : MorpheBridge.getAppContext();
    }
}
