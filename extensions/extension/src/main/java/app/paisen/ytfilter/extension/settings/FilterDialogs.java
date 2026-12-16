package app.paisen.ytfilter.extension.settings;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.paisen.ytfilter.extension.storage.FilterRuleStore;
import app.paisen.ytfilter.extension.storage.FilterRules;
import app.paisen.ytfilter.extension.storage.FilterRules.BlockedChannel;
import app.paisen.ytfilter.extension.storage.FilterRules.BlockedKeyword;

/**
 * Rounded YouTube-themed dialogs for adding channels, keywords, and importing blocklists.
 */
final class FilterDialogs {

    private FilterDialogs() {
    }

    interface OnRulesChanged {
        void onChanged();
    }

    interface OnImportAction {
        void onImport(String payload, boolean merge);
    }

    static void showAddChannelDialog(Context context, FilterTheme theme, OnRulesChanged callback) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);

        EditText input = theme.createStyledInput(context, "@handle, channel name, UC... ID, or URL");
        input.setSingleLine(true);

        EditText labelInput = theme.createStyledInput(context, "Display label (optional)");
        labelInput.setSingleLine(true);

        box.addView(input);
        box.addView(theme.createSpacer(context, 10));
        box.addView(labelInput);

        TextView cancelBtn = theme.createPillButton(
                context, "Cancel", theme.secondaryBtnBg, theme.secondaryBtnText
        );
        TextView blockBtn = theme.createPillButton(
                context, "Block", theme.primaryBtnBg, theme.primaryBtnText
        );
        LinearLayout footer = theme.createDialogFooter(context, cancelBtn, blockBtn);

        Dialog dialog = theme.createRoundedDialog(context, "Block Channel", box, footer);
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        blockBtn.setOnClickListener(v -> {
            String raw = input.getText().toString().trim();
            if (raw.isEmpty()) {
                input.setError("Enter a channel name, @handle, or ID");
                return;
            }
            BlockedChannel channel = FilterRules.parseChannelInput(raw, labelInput.getText().toString());
            FilterRuleStore.addChannel(context, channel);
            Toast.makeText(context, "Blocked " + channel.primaryLabel(), Toast.LENGTH_SHORT).show();
            callback.onChanged();
            dialog.dismiss();
        });
        dialog.show();
    }

    static void showAddKeywordDialog(Context context, FilterTheme theme, OnRulesChanged callback) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);

        EditText input = theme.createStyledInput(context, "Keyword, phrase, or regex pattern");
        input.setSingleLine(true);

        CheckBox regexBox = createStyledCheckBox(context, theme, "Use regular expression (regex)", false);
        CheckBox titleBox = createStyledCheckBox(context, theme, "Match video / post title", true);
        CheckBox channelBox = createStyledCheckBox(context, theme, "Match channel name", true);

        box.addView(input);
        box.addView(theme.createSpacer(context, 8));
        box.addView(regexBox);
        box.addView(titleBox);
        box.addView(channelBox);

        TextView cancelBtn = theme.createPillButton(
                context, "Cancel", theme.secondaryBtnBg, theme.secondaryBtnText
        );
        TextView addBtn = theme.createPillButton(
                context, "Add", theme.primaryBtnBg, theme.primaryBtnText
        );
        LinearLayout footer = theme.createDialogFooter(context, cancelBtn, addBtn);

        Dialog dialog = theme.createRoundedDialog(context, "Block Keyword", box, footer);
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        addBtn.setOnClickListener(v -> {
            String pattern = input.getText().toString();
            boolean isRegex = regexBox.isChecked();
            String err = FilterRuleStore.validateKeywordError(pattern, isRegex);
            if (err != null) {
                input.setError(err);
                return;
            }
            boolean matchTitle = titleBox.isChecked();
            boolean matchChannel = channelBox.isChecked();
            if (!matchTitle && !matchChannel) {
                Toast.makeText(context, "Select at least title or channel matching.", Toast.LENGTH_SHORT).show();
                return;
            }
            BlockedKeyword kw = new BlockedKeyword(
                    pattern,
                    isRegex,
                    matchTitle,
                    matchChannel,
                    System.currentTimeMillis()
            );
            FilterRuleStore.addKeyword(context, kw);
            Toast.makeText(context, "Added keyword filter", Toast.LENGTH_SHORT).show();
            callback.onChanged();
            dialog.dismiss();
        });
        dialog.show();
    }

    static void showImportUrlDialog(Context context, FilterTheme theme, OnImportAction onImport) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);

        EditText urlInput = theme.createStyledInput(context, "https://example.com/blocklist.json");
        urlInput.setSingleLine(true);
        box.addView(urlInput);

        TextView cancelBtn = theme.createPillButton(
                context, "Cancel", theme.secondaryBtnBg, theme.secondaryBtnText
        );
        TextView replaceBtn = theme.createPillButton(
                context, "Replace", theme.secondaryBtnBg, theme.secondaryBtnText
        );
        TextView mergeBtn = theme.createPillButton(
                context, "Merge", theme.primaryBtnBg, theme.primaryBtnText
        );
        LinearLayout footer = theme.createDialogFooter(context, cancelBtn, replaceBtn, mergeBtn);

        Dialog dialog = theme.createRoundedDialog(context, "Import Blocklist URL", box, footer);
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        replaceBtn.setOnClickListener(v -> {
            String url = urlInput.getText().toString().trim();
            if (!url.isEmpty()) {
                dialog.dismiss();
                onImport.onImport(url, false);
            }
        });
        mergeBtn.setOnClickListener(v -> {
            String url = urlInput.getText().toString().trim();
            if (!url.isEmpty()) {
                dialog.dismiss();
                onImport.onImport(url, true);
            }
        });
        dialog.show();
    }

    static void showPasteJsonDialog(Context context, FilterTheme theme, OnImportAction onImport) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);

        EditText jsonInput = theme.createStyledInput(context, "Paste exported JSON blocklist...");
        jsonInput.setMinLines(5);
        jsonInput.setMaxLines(10);
        jsonInput.setGravity(Gravity.TOP | Gravity.START);
        box.addView(jsonInput);

        TextView cancelBtn = theme.createPillButton(
                context, "Cancel", theme.secondaryBtnBg, theme.secondaryBtnText
        );
        TextView replaceBtn = theme.createPillButton(
                context, "Replace", theme.secondaryBtnBg, theme.secondaryBtnText
        );
        TextView mergeBtn = theme.createPillButton(
                context, "Merge", theme.primaryBtnBg, theme.primaryBtnText
        );
        LinearLayout footer = theme.createDialogFooter(context, cancelBtn, replaceBtn, mergeBtn);

        Dialog dialog = theme.createRoundedDialog(context, "Paste JSON Blocklist", box, footer);
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        replaceBtn.setOnClickListener(v -> {
            dialog.dismiss();
            onImport.onImport(jsonInput.getText().toString(), false);
        });
        mergeBtn.setOnClickListener(v -> {
            dialog.dismiss();
            onImport.onImport(jsonInput.getText().toString(), true);
        });
        dialog.show();
    }

    static void showMergeOrReplaceDialog(
            Context context,
            FilterTheme theme,
            String title,
            String message,
            Runnable onMerge,
            Runnable onReplace
    ) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.addView(theme.createMutedText(context, message));

        TextView cancelBtn = theme.createPillButton(
                context, "Cancel", theme.secondaryBtnBg, theme.secondaryBtnText
        );
        TextView replaceBtn = theme.createPillButton(
                context, "Replace", theme.secondaryBtnBg, theme.secondaryBtnText
        );
        TextView mergeBtn = theme.createPillButton(
                context, "Merge", theme.primaryBtnBg, theme.primaryBtnText
        );
        LinearLayout footer = theme.createDialogFooter(context, cancelBtn, replaceBtn, mergeBtn);

        Dialog dialog = theme.createRoundedDialog(context, title, box, footer);
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        replaceBtn.setOnClickListener(v -> {
            dialog.dismiss();
            onReplace.run();
        });
        mergeBtn.setOnClickListener(v -> {
            dialog.dismiss();
            onMerge.run();
        });
        dialog.show();
    }

    private static CheckBox createStyledCheckBox(
            Context context,
            FilterTheme theme,
            String label,
            boolean checked
    ) {
        CheckBox cb = new CheckBox(context);
        cb.setText(label);
        cb.setChecked(checked);
        cb.setTextColor(theme.textPrimary);
        cb.setButtonTintList(ColorStateList.valueOf(theme.switchThumbOn));
        return cb;
    }
}
