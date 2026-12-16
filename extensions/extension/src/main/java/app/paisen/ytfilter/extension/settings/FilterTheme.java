package app.paisen.ytfilter.extension.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import java.lang.reflect.Method;

/**
 * Resolves YouTube / Morphe native theme colors and builds matching UI components.
 */
final class FilterTheme {

    final boolean dark;
    final int bg;
    final int toolbarBg;
    final int cardBg;
    final int cardBorder;
    final int dialogBg;
    final int inputBg;
    final int rowDivider;
    final int textPrimary;
    final int textSecondary;
    final int primaryBtnBg;
    final int primaryBtnText;
    final int secondaryBtnBg;
    final int secondaryBtnText;
    final int switchThumbOn;
    final int switchTrackOn;
    final int switchThumbOff;
    final int switchTrackOff;
    final int destructiveBg;
    final int destructiveText;

    FilterTheme(Context context) {
        this.dark = resolveDarkMode(context);
        int appBg = resolveMorpheAppBg(dark);
        int appFg = resolveMorpheAppFg(dark);

        this.bg = appBg;
        this.toolbarBg = appBg;
        this.textPrimary = appFg;
        this.textSecondary = withAlpha(appFg, 0xA6);

        if (dark) {
            this.cardBg = appBg == Color.BLACK
                    ? Color.parseColor("#121212")
                    : adjustBrightness(appBg, 1.15f);
            this.cardBorder = Color.parseColor("#242424");
            this.dialogBg = appBg == Color.BLACK
                    ? Color.parseColor("#181818")
                    : adjustBrightness(appBg, 1.18f);
            this.inputBg = Color.parseColor("#242424");
            this.rowDivider = withAlpha(appFg, 0x1A);
            this.primaryBtnBg = Color.parseColor("#F1F1F1");
            this.primaryBtnText = Color.parseColor("#0F0F0F");
            this.secondaryBtnBg = Color.parseColor("#272727");
            this.secondaryBtnText = Color.parseColor("#F1F1F1");
            this.switchThumbOn = Color.parseColor("#3EA6FF");
            this.switchTrackOn = Color.parseColor("#1E4C73");
            this.switchThumbOff = Color.parseColor("#909090");
            this.switchTrackOff = Color.parseColor("#3D3D3D");
            this.destructiveBg = Color.parseColor("#272727");
            this.destructiveText = Color.parseColor("#F1F1F1");
        } else {
            this.cardBg = Color.parseColor("#F4F4F4");
            this.cardBorder = Color.parseColor("#E2E2E2");
            this.dialogBg = Color.parseColor("#FFFFFF");
            this.inputBg = Color.parseColor("#EEEEEE");
            this.rowDivider = withAlpha(appFg, 0x16);
            this.primaryBtnBg = Color.parseColor("#0F0F0F");
            this.primaryBtnText = Color.parseColor("#FFFFFF");
            this.secondaryBtnBg = Color.parseColor("#E8E8E8");
            this.secondaryBtnText = Color.parseColor("#0F0F0F");
            this.switchThumbOn = Color.parseColor("#065FD4");
            this.switchTrackOn = Color.parseColor("#9AC3F5");
            this.switchThumbOff = Color.parseColor("#757575");
            this.switchTrackOff = Color.parseColor("#D0D0D0");
            this.destructiveBg = Color.parseColor("#E8E8E8");
            this.destructiveText = Color.parseColor("#0F0F0F");
        }
    }

    static void applyYouTubeSettingsTheme(Activity activity) {
        boolean dark = resolveDarkMode(activity);
        String styleName = dark ? "Theme.YouTube.Settings.Dark" : "Theme.YouTube.Settings";
        int styleId = resolveResourceId(activity, "style", styleName);
        if (styleId != 0) {
            activity.setTheme(styleId);
        }
    }

    void styleActivityWindow(Activity activity) {
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        window.setBackgroundDrawable(new ColorDrawable(bg));
        window.setStatusBarColor(bg);
        window.setNavigationBarColor(bg);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            View decor = window.getDecorView();
            int flags = decor.getSystemUiVisibility();
            if (!dark) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            } else {
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            }
            decor.setSystemUiVisibility(flags);
        }
    }

    Drawable getBackArrowDrawable(Context context) {
        try {
            Class<?> frag = Class.forName(
                    "app.morphe.extension.youtube.settings.preference.YouTubePreferenceFragment");
            Method m = frag.getMethod("getBackButtonDrawable");
            Object d = m.invoke(null);
            if (d instanceof Drawable drawable) {
                Drawable mutated = drawable.mutate();
                mutated.setTint(textPrimary);
                return mutated;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                context.getResources().getDisplayMetrics()
        ));
    }

    LinearLayout createCard(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(context, 16), dp(context, 14), dp(context, 16), dp(context, 14));
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(cardBg);
        drawable.setCornerRadius(dp(context, 16));
        drawable.setStroke(Math.max(1, dp(context, 1)), cardBorder);
        card.setBackground(drawable);
        return card;
    }

    TextView createSectionTitle(Context context, String text) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(textPrimary);
        return tv;
    }

    TextView createMutedText(Context context, String text) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTextColor(textSecondary);
        return tv;
    }

    TextView createPillButton(Context context, String label, int bgColor, int fgColor) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(fgColor);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(context, 14), dp(context, 9), dp(context, 14), dp(context, 9));
        GradientDrawable bgDrawable = new GradientDrawable();
        bgDrawable.setColor(bgColor);
        bgDrawable.setCornerRadius(dp(context, 20));
        btn.setBackground(bgDrawable);
        return btn;
    }

    EditText createStyledInput(Context context, String hint) {
        EditText input = new EditText(context);
        input.setHint(hint);
        input.setTextColor(textPrimary);
        input.setHintTextColor(textSecondary);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        input.setPadding(dp(context, 14), dp(context, 11), dp(context, 14), dp(context, 11));
        GradientDrawable bgDrawable = new GradientDrawable();
        bgDrawable.setColor(inputBg);
        bgDrawable.setCornerRadius(dp(context, 12));
        input.setBackground(bgDrawable);
        return input;
    }

    Dialog createRoundedDialog(Context context, String titleText, View body, LinearLayout footerRow) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(context, 20), dp(context, 18), dp(context, 20), dp(context, 16));

        GradientDrawable dialogDrawable = new GradientDrawable();
        dialogDrawable.setColor(dialogBg);
        dialogDrawable.setCornerRadius(dp(context, 24));
        dialogDrawable.setStroke(Math.max(1, dp(context, 1)), cardBorder);
        container.setBackground(dialogDrawable);

        TextView titleView = new TextView(context);
        titleView.setText(titleText);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(textPrimary);
        titleView.setPadding(0, 0, 0, dp(context, 12));
        container.addView(titleView);

        container.addView(body);

        if (footerRow != null) {
            footerRow.setPadding(0, dp(context, 14), 0, 0);
            container.addView(footerRow);
        }

        dialog.setContentView(container);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = Math.round(context.getResources().getDisplayMetrics().widthPixels * 0.92f);
            window.setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        return dialog;
    }

    LinearLayout createDialogFooter(Context context, TextView... buttons) {
        LinearLayout footer = new LinearLayout(context);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        for (int i = 0; i < buttons.length; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            if (i > 0) {
                lp.leftMargin = dp(context, 8);
            }
            footer.addView(buttons[i], lp);
        }
        return footer;
    }

    View createDivider(Context context) {
        View v = new View(context);
        v.setBackgroundColor(rowDivider);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, dp(context, 1))
        );
        lp.topMargin = dp(context, 8);
        lp.bottomMargin = dp(context, 8);
        v.setLayoutParams(lp);
        return v;
    }

    View createSpacer(Context context, int heightDp) {
        View v = new View(context);
        v.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(context, heightDp)
        ));
        return v;
    }

    LinearLayout createSwitchRow(
            Context context,
            String title,
            String subtitle,
            boolean checked,
            OnToggleListener listener
    ) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(context, 6), 0, dp(context, 6));

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textLp.rightMargin = dp(context, 12);

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(textPrimary);
        textCol.addView(titleView);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView subView = createMutedText(context, subtitle);
            subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            textCol.addView(subView);
        }

        Switch toggle = new Switch(context);
        toggle.setChecked(checked);
        applySwitchColors(toggle, checked);
        toggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            applySwitchColors(toggle, isChecked);
            listener.onToggle(isChecked);
        });

        row.setOnClickListener(v -> toggle.toggle());
        row.addView(textCol, textLp);
        row.addView(toggle);
        return row;
    }

    private void applySwitchColors(Switch toggle, boolean checked) {
        toggle.setThumbTintList(ColorStateList.valueOf(checked ? switchThumbOn : switchThumbOff));
        toggle.setTrackTintList(ColorStateList.valueOf(checked ? switchTrackOn : switchTrackOff));
    }

    private static boolean resolveDarkMode(Context context) {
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

    private static int resolveMorpheAppBg(boolean dark) {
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

    private static int resolveMorpheAppFg(boolean dark) {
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

    private static int resolveResourceId(Context context, String type, String name) {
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

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }

    private static int adjustBrightness(int color, float factor) {
        int r = Math.min(255, Math.max(0, Math.round(Color.red(color) * factor)));
        int g = Math.min(255, Math.max(0, Math.round(Color.green(color) * factor)));
        int b = Math.min(255, Math.max(0, Math.round(Color.blue(color) * factor)));
        return Color.rgb(r, g, b);
    }

    interface OnToggleListener {
        void onToggle(boolean isChecked);
    }
}
