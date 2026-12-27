package app.paisen.ytfilter.extension.flyout;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.reflect.Method;

/**
 * Resolves drawables and updates flyout row icons via Morphe ResourceUtils or Android resources.
 */
final class FlyoutIconHelper {

    private FlyoutIconHelper() {
    }

    static Drawable getBlockChannelIconDrawable(
            Method getDrawableMethod,
            Context fallbackContext,
            boolean blocked
    ) {
        if (blocked) {
            return resolveDrawable(
                    getDrawableMethod,
                    fallbackContext,
                    "yt_outline_experimental_eye_vd_theme_24",
                    "yt_outline_eye_black_24",
                    "paisen_unblock_channel_icon",
                    "paisen_filter_icon"
            );
        }
        return resolveDrawable(
                getDrawableMethod,
                fallbackContext,
                "yt_outline_experimental_eye_slash_vd_theme_24",
                "yt_outline_eye_slash_black_24",
                "paisen_block_channel_icon",
                "paisen_filter_icon"
        );
    }

    static void updateFlyoutRowIcon(
            Method getDrawableMethod,
            TextView textView,
            Context fallbackContext,
            boolean blocked
    ) {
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
            Drawable icon = getBlockChannelIconDrawable(getDrawableMethod, ctx, blocked);
            if (icon != null) {
                iconView.setImageDrawable(icon);
                iconView.setImageTintList(ColorStateList.valueOf(textView.getCurrentTextColor()));
            }
        } catch (Throwable ignored) {
        }
    }

    private static Drawable resolveDrawable(
            Method getDrawableMethod,
            Context fallbackContext,
            String... names
    ) {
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
}
