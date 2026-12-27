package app.paisen.ytfilter.extension.settings;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;

/**
 * Resolves dark mode, Morphe app colors, and color utility helpers.
 */
final class FilterThemeColors {

    private FilterThemeColors() {
    }

    static boolean resolveDarkMode(Context context) {
        try {
            Class<?> utils = Class.forName("app.morphe.extension.shared.Utils");
            Object res = utils.getMethod("isDarkModeEnabled").invoke(null);
            if (res instanceof Boolean b) {
                return b;
            }
        } catch (Throwable ignored) {
        }
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    static int resolveMorpheAppBg(boolean dark) {
        try {
            Class<?> tu = Class.forName("app.morphe.extension.shared.theme.ThemeUtils");
            Object res = tu.getMethod("getAppBackgroundColor").invoke(null);
            if (res instanceof Integer color) {
                return color;
            }
        } catch (Throwable ignored) {
        }
        return dark ? Color.BLACK : Color.WHITE;
    }

    static int resolveMorpheAppFg(boolean dark) {
        try {
            Class<?> tu = Class.forName("app.morphe.extension.shared.theme.ThemeUtils");
            Object res = tu.getMethod("getAppForegroundColor").invoke(null);
            if (res instanceof Integer color) {
                return color;
            }
        } catch (Throwable ignored) {
        }
        return dark ? Color.parseColor("#F1F1F1") : Color.parseColor("#0F0F0F");
    }

    static int resolveResourceId(Context context, String type, String name) {
        try {
            return context.getResources().getIdentifier(
                    name,
                    type,
                    context.getApplicationInfo().packageName
            );
        } catch (Throwable t) {
            return 0;
        }
    }

    static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }

    static int adjustBrightness(int color, float factor) {
        int r = Math.min(255, Math.max(0, Math.round(Color.red(color) * factor)));
        int g = Math.min(255, Math.max(0, Math.round(Color.green(color) * factor)));
        int b = Math.min(255, Math.max(0, Math.round(Color.blue(color) * factor)));
        return Color.rgb(r, g, b);
    }
}
