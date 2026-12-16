package app.paisen.ytfilter.extension.flyout;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.util.Pair;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.concurrent.Future;
import java.util.function.Predicate;

/**
 * Cached reflection bridge into Morphe's FlyoutUtils, ChannelIdRequest, and VideoInformation.
 */
final class MorpheFlyoutBridge {

    private static volatile boolean initialized;

    private static Method getFlyoutVideoIdMethod;
    private static Method getFlyoutPlaylistIdMethod;
    private static Method getFlyoutChannelIdRequestMethod;
    private static Method hasVisibleFlyoutButtonMethod;
    private static Method dismissFlyoutMethod;
    private static Method addFlyoutButton5Method;
    private static Method addFlyoutButton6Method;
    private static Constructor<?> flyoutButtonResourceCtor;

    private static Method channelIdGetFutureMethod;
    private static Method channelIdGetInfoMethod;

    private static Method videoInfoGetVideoIdMethod;
    private static Method videoInfoGetChannelIdMethod;
    private static Method videoInfoGetChannelNameMethod;

    private static Method getTopFlyoutVisibleMethod;
    private static Method shortsIsOpenMethod;
    private static Method getLastOpenedShortsPanelIdMethod;

    private static Method getDrawableMethod;
    private static Method getActivityMethod;
    private static Method showSnackbarShortMethod;

    private MorpheFlyoutBridge() {
    }

    private static void ensureInit() {
        if (initialized) {
            return;
        }
        synchronized (MorpheFlyoutBridge.class) {
            if (initialized) {
                return;
            }
            try {
                Class<?> flyoutUtils = Class.forName(
                        "app.morphe.extension.youtube.patches.utils.FlyoutUtils");
                Class<?> flyoutRes = Class.forName(
                        "app.morphe.extension.youtube.patches.utils.FlyoutUtils$FlyoutButtonResource");
                getFlyoutVideoIdMethod = flyoutUtils.getMethod("getFlyoutVideoId");
                getFlyoutPlaylistIdMethod = flyoutUtils.getMethod("getFlyoutPlaylistId");
                getFlyoutChannelIdRequestMethod = flyoutUtils.getMethod("getFlyoutChannelIdRequest");
                hasVisibleFlyoutButtonMethod = flyoutUtils.getMethod("hasVisibleFlyoutButton", String.class);
                dismissFlyoutMethod = flyoutUtils.getMethod("dismissFlyout");
                addFlyoutButton5Method = flyoutUtils.getMethod(
                        "addFlyoutButton",
                        Object.class, Drawable.class, String.class,
                        View.OnClickListener.class, int.class
                );
                addFlyoutButton6Method = flyoutUtils.getMethod(
                        "addFlyoutButton",
                        Object.class, Drawable.class, String.class,
                        View.OnClickListener.class, int.class, flyoutRes
                );
                flyoutButtonResourceCtor = flyoutRes.getConstructor(Future.class, Predicate.class);
            } catch (Throwable ignored) {
            }

            try {
                Class<?> chReq = Class.forName(
                        "app.morphe.extension.youtube.patches.utils.requests.ChannelIdRequest");
                channelIdGetFutureMethod = chReq.getMethod("getFuture");
                channelIdGetInfoMethod = chReq.getMethod("getChannelInfo");
            } catch (Throwable ignored) {
            }

            try {
                Class<?> vidInfo = Class.forName(
                        "app.morphe.extension.youtube.patches.VideoInformation");
                videoInfoGetVideoIdMethod = vidInfo.getMethod("getVideoId");
                videoInfoGetChannelIdMethod = vidInfo.getMethod("getChannelId");
                videoInfoGetChannelNameMethod = vidInfo.getMethod("getChannelName");
            } catch (Throwable ignored) {
            }

            try {
                Class<?> playerFlyout = Class.forName(
                        "app.morphe.extension.youtube.patches.components.PlayerFlyoutMenuComponentsFilter");
                getTopFlyoutVisibleMethod = playerFlyout.getMethod("getTopFlyoutMenuVisible");
            } catch (Throwable ignored) {
            }

            try {
                Class<?> shortsState = Class.forName(
                        "app.morphe.extension.youtube.shared.ShortsPlayerState");
                shortsIsOpenMethod = shortsState.getMethod("isOpen");
            } catch (Throwable ignored) {
            }

            try {
                Class<?> panel = Class.forName(
                        "app.morphe.extension.youtube.shared.EngagementPanel");
                getLastOpenedShortsPanelIdMethod = panel.getMethod("getLastOpenedShortsPanelId");
            } catch (Throwable ignored) {
            }

            try {
                Class<?> resUtils = Class.forName("app.morphe.extension.shared.ResourceUtils");
                getDrawableMethod = resUtils.getMethod("getDrawable", String.class);
            } catch (Throwable ignored) {
            }

            try {
                Class<?> utils = Class.forName("app.morphe.extension.shared.Utils");
                getActivityMethod = utils.getMethod("getActivity");
                showSnackbarShortMethod = utils.getMethod("showSnackbarShort", String.class);
            } catch (Throwable ignored) {
            }

            initialized = true;
        }
    }

    static String getFlyoutVideoId() {
        return invokeString(getFlyoutVideoIdMethod);
    }

    static String getFlyoutPlaylistId() {
        return invokeString(getFlyoutPlaylistIdMethod);
    }

    static Object getFlyoutChannelIdRequest() {
        ensureInit();
        if (getFlyoutChannelIdRequestMethod == null) {
            return null;
        }
        try {
            return getFlyoutChannelIdRequestMethod.invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }

    static boolean hasVisibleFlyoutButton(String buttonName) {
        ensureInit();
        if (hasVisibleFlyoutButtonMethod == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(hasVisibleFlyoutButtonMethod.invoke(null, buttonName));
        } catch (Throwable t) {
            return false;
        }
    }

    static void dismissFlyout() {
        ensureInit();
        if (dismissFlyoutMethod == null) {
            return;
        }
        try {
            dismissFlyoutMethod.invoke(null);
        } catch (Throwable ignored) {
        }
    }

    static Future<?> getRequestFuture(Object request) {
        ensureInit();
        if (request == null || channelIdGetFutureMethod == null) {
            return null;
        }
        try {
            return (Future<?>) channelIdGetFutureMethod.invoke(request);
        } catch (Throwable t) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    static Pair<String, String> getRequestChannelInfo(Object request) {
        ensureInit();
        if (request == null || channelIdGetInfoMethod == null) {
            return null;
        }
        try {
            Object res = channelIdGetInfoMethod.invoke(request);
            return res instanceof Pair ? (Pair<String, String>) res : null;
        } catch (Throwable t) {
            return null;
        }
    }

    static String getCurrentVideoId() {
        return invokeString(videoInfoGetVideoIdMethod);
    }

    static String getCurrentVideoChannelId() {
        return invokeString(videoInfoGetChannelIdMethod);
    }

    static String getCurrentVideoChannelName() {
        return invokeString(videoInfoGetChannelNameMethod);
    }

    static boolean isTopFlyoutMenuVisible() {
        return invokeBool(getTopFlyoutVisibleMethod);
    }

    static boolean isShortsOpen() {
        return invokeBool(shortsIsOpenMethod);
    }

    static boolean hasOpenShortsPanel() {
        ensureInit();
        if (getLastOpenedShortsPanelIdMethod == null) {
            return false;
        }
        try {
            return getLastOpenedShortsPanelIdMethod.invoke(null) != null;
        } catch (Throwable t) {
            return false;
        }
    }

    static Activity getActivity() {
        ensureInit();
        if (getActivityMethod == null) {
            return null;
        }
        try {
            return (Activity) getActivityMethod.invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }

    static Drawable getBlockChannelIconDrawable(Context fallbackContext, boolean blocked) {
        if (blocked) {
            return resolveDrawable(
                    fallbackContext,
                    "yt_outline_experimental_eye_vd_theme_24",
                    "yt_outline_eye_black_24",
                    "paisen_unblock_channel_icon",
                    "paisen_filter_icon"
            );
        }
        return resolveDrawable(
                fallbackContext,
                "yt_outline_experimental_eye_slash_vd_theme_24",
                "yt_outline_eye_slash_black_24",
                "paisen_block_channel_icon",
                "paisen_filter_icon"
        );
    }

    static void updateFlyoutRowIcon(TextView textView, Context fallbackContext, boolean blocked) {
        if (textView == null || !(textView.getParent() instanceof ViewGroup parent)) {
            return;
        }
        try {
            Context ctx = fallbackContext != null ? fallbackContext : textView.getContext();
            int iconId = ctx.getResources().getIdentifier(
                    "list_item_icon_primary",
                    "id",
                    ctx.getApplicationInfo().packageName
            );
            if (iconId == 0) {
                return;
            }
            View found = parent.findViewById(iconId);
            if (!(found instanceof ImageView iconView)) {
                return;
            }
            Drawable icon = getBlockChannelIconDrawable(ctx, blocked);
            if (icon != null) {
                iconView.setImageDrawable(icon);
                iconView.setImageTintList(ColorStateList.valueOf(textView.getCurrentTextColor()));
            }
        } catch (Throwable ignored) {
        }
    }

    private static Drawable resolveDrawable(Context fallbackContext, String... names) {
        ensureInit();
        for (String name : names) {
            if (getDrawableMethod != null) {
                try {
                    Drawable d = (Drawable) getDrawableMethod.invoke(null, name);
                    if (d != null) {
                        return d;
                    }
                } catch (Throwable ignored) {
                }
            }
            if (fallbackContext != null) {
                try {
                    int id = fallbackContext.getResources().getIdentifier(
                            name,
                            "drawable",
                            fallbackContext.getApplicationInfo().packageName
                    );
                    if (id != 0) {
                        Drawable d = fallbackContext.getDrawable(id);
                        if (d != null) {
                            return d;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    static int addFlyoutButton(
            Object flyoutPanel,
            Drawable icon,
            String text,
            View.OnClickListener clickListener,
            int index
    ) {
        ensureInit();
        if (addFlyoutButton5Method == null) {
            return index;
        }
        try {
            Object res = addFlyoutButton5Method.invoke(null, flyoutPanel, icon, text, clickListener, index);
            return res instanceof Integer ? (Integer) res : index;
        } catch (Throwable t) {
            return index;
        }
    }

    static int addFlyoutButtonAsync(
            Object flyoutPanel,
            Drawable icon,
            String initialText,
            View.OnClickListener clickListener,
            int index,
            Future<?> future,
            Predicate<TextView> onLoaded
    ) {
        ensureInit();
        if (addFlyoutButton6Method == null || flyoutButtonResourceCtor == null || future == null) {
            return addFlyoutButton(flyoutPanel, icon, initialText, clickListener, index);
        }
        try {
            Object resObj = flyoutButtonResourceCtor.newInstance(future, onLoaded);
            Object res = addFlyoutButton6Method.invoke(
                    null, flyoutPanel, icon, initialText, clickListener, index, resObj
            );
            return res instanceof Integer ? (Integer) res : index;
        } catch (Throwable t) {
            return addFlyoutButton(flyoutPanel, icon, initialText, clickListener, index);
        }
    }

    static void notifyUser(Context context, String message) {
        ensureInit();
        if (showSnackbarShortMethod != null) {
            try {
                showSnackbarShortMethod.invoke(null, message);
                return;
            } catch (Throwable ignored) {
            }
        }
        if (context != null) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        }
    }

    private static String invokeString(Method m) {
        ensureInit();
        if (m == null) {
            return "";
        }
        try {
            Object res = m.invoke(null);
            return res instanceof String ? (String) res : "";
        } catch (Throwable t) {
            return "";
        }
    }

    private static boolean invokeBool(Method m) {
        ensureInit();
        if (m == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(m.invoke(null));
        } catch (Throwable t) {
            return false;
        }
    }
}
