package app.paisen.ytfilter.extension.filter;

import android.app.Application;
import android.content.Context;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Cached reflection bridge into Morphe's runtime classes and Android Application context.
 * Degrades gracefully if any Morphe class or patch is not included in the build.
 */
public final class MorpheBridge {

    private static volatile boolean initialized;

    private static Method getIdentifierMethod;
    private static Method getPathBuilderMethod;
    private static Method getElementBytesMethod;
    private static Method removeFilteredListItemMethod;

    private static Method isSearchBarActiveMethod;
    private static Method playerTypeCurrentMethod;
    private static Method playerTypeMaximizedMethod;

    private static Field browseIdField;
    private static Method isCommunityPostPageMethod;

    private static Method toByteArrayMethod;
    private static volatile Context cachedContext;

    private MorpheBridge() {
    }

    public static Context getAppContext() {
        Context ctx = cachedContext;
        if (ctx != null) {
            return ctx;
        }
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Application app = (Application) at.getMethod("currentApplication").invoke(null);
            if (app != null) {
                cachedContext = app.getApplicationContext();
                return cachedContext;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void ensureInit() {
        if (initialized) {
            return;
        }
        synchronized (MorpheBridge.class) {
            if (initialized) {
                return;
            }
            try {
                Class<?> ctxIf = Class.forName(
                        "app.morphe.extension.shared.patches.components.ContextInterface");
                getIdentifierMethod = ctxIf.getMethod("patch_getIdentifier");
                getPathBuilderMethod = ctxIf.getMethod("patch_getPathBuilder");

                Class<?> bytesIf = Class.forName(
                        "app.morphe.extension.shared.patches.components.LithoFilterPatch$ElementBytesInterface");
                getElementBytesMethod = bytesIf.getMethod("patch_getElementBytes");

                Class<?> lithoPatch = Class.forName(
                        "app.morphe.extension.shared.patches.components.LithoFilterPatch");
                removeFilteredListItemMethod = lithoPatch.getMethod(
                        "removeFilteredElementListItem", ctxIf);
            } catch (Throwable ignored) {
            }

            try {
                Class<?> navBar = Class.forName(
                        "app.morphe.extension.youtube.shared.NavigationBar");
                isSearchBarActiveMethod = navBar.getMethod("isSearchBarActive");
            } catch (Throwable ignored) {
            }

            try {
                Class<?> playerType = Class.forName(
                        "app.morphe.extension.youtube.shared.PlayerType");
                playerTypeCurrentMethod = playerType.getMethod("getCurrent");
                playerTypeMaximizedMethod = playerType.getMethod("isMaximizedOrFullscreen");
            } catch (Throwable ignored) {
            }

            try {
                Class<?> layoutFilter = Class.forName(
                        "app.morphe.extension.youtube.patches.components.LayoutComponentsFilter");
                browseIdField = layoutFilter.getDeclaredField("browseId");
                browseIdField.setAccessible(true);
                isCommunityPostPageMethod = layoutFilter.getDeclaredMethod("isCommunityPostPage");
                isCommunityPostPageMethod.setAccessible(true);
            } catch (Throwable ignored) {
            }

            try {
                Class<?> msgLite = Class.forName("com.google.protobuf.MessageLite");
                toByteArrayMethod = msgLite.getMethod("toByteArray");
            } catch (Throwable ignored) {
            }

            initialized = true;
        }
    }

    public static String getIdentifier(Object contextInterface) {
        ensureInit();
        if (contextInterface == null || getIdentifierMethod == null) {
            return "";
        }
        try {
            Object res = getIdentifierMethod.invoke(contextInterface);
            return res instanceof String ? (String) res : "";
        } catch (Throwable t) {
            return "";
        }
    }

    public static StringBuilder getPathBuilder(Object contextInterface) {
        ensureInit();
        if (contextInterface == null || getPathBuilderMethod == null) {
            return null;
        }
        try {
            Object res = getPathBuilderMethod.invoke(contextInterface);
            return res instanceof StringBuilder ? (StringBuilder) res : null;
        } catch (Throwable t) {
            return null;
        }
    }

    public static byte[] getElementBytes(Object element) {
        ensureInit();
        if (element == null || getElementBytesMethod == null) {
            return null;
        }
        try {
            if (!getElementBytesMethod.getDeclaringClass().isInstance(element)) {
                return null;
            }
            Object res = getElementBytesMethod.invoke(element);
            return res instanceof byte[] ? (byte[]) res : null;
        } catch (Throwable t) {
            return null;
        }
    }

    static void removeFilteredElementListItem(Object contextInterface) {
        ensureInit();
        if (contextInterface == null || removeFilteredListItemMethod == null) {
            return;
        }
        try {
            removeFilteredListItemMethod.invoke(null, contextInterface);
        } catch (Throwable ignored) {
        }
    }

    static boolean isSearchBarActive() {
        ensureInit();
        if (isSearchBarActiveMethod == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(isSearchBarActiveMethod.invoke(null));
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean isPlayerMaximizedOrFullscreen() {
        ensureInit();
        if (playerTypeCurrentMethod == null || playerTypeMaximizedMethod == null) {
            return false;
        }
        try {
            Object current = playerTypeCurrentMethod.invoke(null);
            return current != null && Boolean.TRUE.equals(playerTypeMaximizedMethod.invoke(current));
        } catch (Throwable t) {
            return false;
        }
    }

    public static String getCurrentChannelBrowseId() {
        ensureInit();
        try {
            if (browseIdField != null && !isPlayerMaximizedOrFullscreen()) {
                Object val = browseIdField.get(null);
                if (val instanceof String browseId
                        && browseId.length() == 24
                        && browseId.startsWith("UC")) {
                    return browseId;
                }
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    static boolean isPostsOrChannelPage() {
        ensureInit();
        try {
            if (isCommunityPostPageMethod != null
                    && Boolean.TRUE.equals(isCommunityPostPageMethod.invoke(null))) {
                return true;
            }
            if (browseIdField != null) {
                Object val = browseIdField.get(null);
                if (val instanceof String browseId) {
                    return browseId.length() == 24
                            && browseId.startsWith("UC")
                            && !isPlayerMaximizedOrFullscreen();
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    static byte[] messageToByteArray(Object messageLite) {
        ensureInit();
        if (messageLite == null || toByteArrayMethod == null) {
            return null;
        }
        try {
            Object res = toByteArrayMethod.invoke(messageLite);
            return res instanceof byte[] ? (byte[]) res : null;
        } catch (Throwable t) {
            return null;
        }
    }
}
