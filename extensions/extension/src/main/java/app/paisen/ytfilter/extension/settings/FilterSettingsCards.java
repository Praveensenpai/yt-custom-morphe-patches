package app.paisen.ytfilter.extension.settings;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Handler;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;

import app.paisen.ytfilter.extension.storage.FilterRuleStore;
import app.paisen.ytfilter.extension.storage.FilterRules.BlockedChannel;
import app.paisen.ytfilter.extension.storage.FilterRules.BlockedKeyword;
import app.paisen.ytfilter.extension.storage.FilterRules.FilterSnapshot;
import app.paisen.ytfilter.extension.storage.FilterRules.SurfaceConfig;

/**
 * Builds the settings cards rendered inside FilterSettingsActivity.
 */
final class FilterSettingsCards {

    interface Callbacks {
        void onRender();
        void onStartExport();
        void onStartImport();
        void onFetchUrl(String url, boolean merge);
        void onApplyJson(String json, boolean merge);
    }

    private FilterSettingsCards() {
    }

    static View buildSurfacesCard(Activity activity, FilterTheme theme, SurfaceConfig s) {
        LinearLayout card = theme.createCard(activity);
        card.addView(theme.createSectionTitle(activity, "Filter Engine & Targets"));
        card.addView(theme.createMutedText(activity, "Works whether logged in or logged out."));
        card.addView(theme.createSpacer(activity, 6));

        card.addView(theme.createSwitchRow(
                activity,
                "Enable Feed Filter",
                "Master switch for all channel & keyword rules",
                s.enabled,
                checked -> FilterRuleStore.updateSurfaces(activity, new SurfaceConfig(
                        checked, s.homeAndUpNext, s.search, s.shorts, s.posts
                ))
        ));
        card.addView(theme.createDivider(activity));
        card.addView(theme.createSwitchRow(
                activity,
                "Home Feed & Up Next",
                "Hide matching recommended & related videos",
                s.homeAndUpNext,
                checked -> FilterRuleStore.updateSurfaces(activity, new SurfaceConfig(
                        s.enabled, checked, s.search, s.shorts, s.posts
                ))
        ));
        card.addView(theme.createSwitchRow(
                activity,
                "Search Results",
                "Hide matching videos & channels from search",
                s.search,
                checked -> FilterRuleStore.updateSurfaces(activity, new SurfaceConfig(
                        s.enabled, s.homeAndUpNext, checked, s.shorts, s.posts
                ))
        ));
        card.addView(theme.createSwitchRow(
                activity,
                "Shorts Feed & Shelves",
                "Skip matching Shorts and hide Shorts shelves",
                s.shorts,
                checked -> FilterRuleStore.updateSurfaces(activity, new SurfaceConfig(
                        s.enabled, s.homeAndUpNext, s.search, checked, s.posts
                ))
        ));
        card.addView(theme.createSwitchRow(
                activity,
                "Community Posts",
                "Hide matching posts in feeds",
                s.posts,
                checked -> FilterRuleStore.updateSurfaces(activity, new SurfaceConfig(
                        s.enabled, s.homeAndUpNext, s.search, s.shorts, checked
                ))
        ));
        return card;
    }

    static View buildChannelsCard(
            Activity activity,
            FilterTheme theme,
            FilterSnapshot snap,
            ExecutorService executor,
            Handler mainHandler,
            Callbacks cb
    ) {
        LinearLayout card = theme.createCard(activity);
        card.addView(theme.createSectionTitle(activity, "Blocked Channels (" + snap.channels.size() + ")"));
        card.addView(theme.createMutedText(
                activity,
                "Search YouTube directly, pick from channels seen in your feeds, or add manually."
        ));
        card.addView(theme.createSpacer(activity, 10));

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);

        TextView searchBtn = theme.createPillButton(activity, "Search YT", theme.primaryBtnBg, theme.primaryBtnText);
        searchBtn.setOnClickListener(v -> ChannelPickerDialogs.showLiveSearchDialog(
                activity, theme, executor, mainHandler, cb::onRender
        ));
        TextView recentBtn = theme.createPillButton(activity, "Seen", theme.secondaryBtnBg, theme.secondaryBtnText);
        recentBtn.setOnClickListener(v -> ChannelPickerDialogs.showRecentlySeenDialog(
                activity, theme, cb::onRender
        ));
        TextView addBtn = theme.createPillButton(activity, "+ Manual", theme.secondaryBtnBg, theme.secondaryBtnText);
        addBtn.setOnClickListener(v -> FilterDialogs.showAddChannelDialog(activity, theme, cb::onRender));

        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f);
        lp1.rightMargin = theme.dp(activity, 6);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f);
        lp2.rightMargin = theme.dp(activity, 6);
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);

        actions.addView(searchBtn, lp1);
        actions.addView(recentBtn, lp2);
        actions.addView(addBtn, lp3);
        card.addView(actions);

        if (snap.channels.isEmpty()) {
            card.addView(theme.createSpacer(activity, 10));
            card.addView(theme.createMutedText(activity, "No channels blocked yet."));
            return card;
        }
        for (BlockedChannel ch : snap.channels) {
            card.addView(theme.createDivider(activity));
            card.addView(buildChannelRow(activity, theme, ch, cb::onRender));
        }
        return card;
    }

    private static View buildChannelRow(
            Activity activity, FilterTheme theme, BlockedChannel ch, Runnable onRender
    ) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout info = new LinearLayout(activity);
        info.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        infoLp.rightMargin = theme.dp(activity, 10);

        TextView primary = new TextView(activity);
        primary.setText(ch.primaryLabel());
        primary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        primary.setTypeface(Typeface.DEFAULT_BOLD);
        primary.setTextColor(theme.textPrimary);
        info.addView(primary);

        String secondaryText = ch.secondaryLabel();
        if (!secondaryText.isEmpty()) {
            TextView secondary = theme.createMutedText(activity, secondaryText);
            secondary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            info.addView(secondary);
        }

        TextView removeBtn = theme.createPillButton(activity, "Unblock", theme.destructiveBg, theme.destructiveText);
        removeBtn.setOnClickListener(v -> {
            FilterRuleStore.removeChannel(activity, ch);
            onRender.run();
        });

        row.addView(info, infoLp);
        row.addView(removeBtn);
        return row;
    }

    static View buildKeywordsCard(Activity activity, FilterTheme theme, FilterSnapshot snap, Runnable onRender) {
        LinearLayout card = theme.createCard(activity);
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = theme.createSectionTitle(activity, "Blocked Keywords (" + snap.keywords.size() + ")");
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView addBtn = theme.createPillButton(activity, "+ Add", theme.primaryBtnBg, theme.primaryBtnText);
        addBtn.setOnClickListener(v -> FilterDialogs.showAddKeywordDialog(activity, theme, onRender::run));
        header.addView(addBtn);
        card.addView(header);

        card.addView(theme.createMutedText(
                activity,
                "Matches video/post titles and/or channel names (plain text or regex)."
        ));

        if (snap.keywords.isEmpty()) {
            card.addView(theme.createSpacer(activity, 10));
            card.addView(theme.createMutedText(activity, "No keywords blocked yet."));
            return card;
        }
        for (BlockedKeyword kw : snap.keywords) {
            card.addView(theme.createDivider(activity));
            card.addView(buildKeywordRow(activity, theme, kw, onRender));
        }
        return card;
    }

    private static View buildKeywordRow(
            Activity activity, FilterTheme theme, BlockedKeyword kw, Runnable onRender
    ) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout info = new LinearLayout(activity);
        info.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        infoLp.rightMargin = theme.dp(activity, 10);

        TextView pattern = new TextView(activity);
        pattern.setText(kw.pattern);
        pattern.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        pattern.setTypeface(Typeface.DEFAULT_BOLD);
        pattern.setTextColor(theme.textPrimary);
        info.addView(pattern);

        String meta = (kw.isRegex ? "Regex" : "Text")
                + "  •  "
                + (kw.matchTitle && kw.matchChannel ? "Title & Channel"
                : kw.matchTitle ? "Title only" : "Channel only");
        TextView metaView = theme.createMutedText(activity, meta);
        metaView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        info.addView(metaView);

        TextView removeBtn = theme.createPillButton(activity, "Remove", theme.destructiveBg, theme.destructiveText);
        removeBtn.setOnClickListener(v -> {
            FilterRuleStore.removeKeyword(activity, kw);
            onRender.run();
        });

        row.addView(info, infoLp);
        row.addView(removeBtn);
        return row;
    }

    static View buildTransferCard(Activity activity, FilterTheme theme, FilterSnapshot snap, Callbacks cb) {
        LinearLayout card = theme.createCard(activity);
        card.addView(theme.createSectionTitle(activity, "Import / Export Blocklists"));
        card.addView(theme.createMutedText(
                activity,
                "Share portable JSON blocklists or merge community lists from a URL."
        ));
        card.addView(theme.createSpacer(activity, 12));

        LinearLayout row1 = new LinearLayout(activity);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        TextView exportFileBtn = theme.createPillButton(activity, "Export JSON File", theme.secondaryBtnBg, theme.secondaryBtnText);
        exportFileBtn.setOnClickListener(v -> cb.onStartExport());
        TextView importFileBtn = theme.createPillButton(activity, "Import JSON File", theme.secondaryBtnBg, theme.secondaryBtnText);
        importFileBtn.setOnClickListener(v -> cb.onStartImport());

        LinearLayout.LayoutParams btnLp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        btnLp1.rightMargin = theme.dp(activity, 8);
        LinearLayout.LayoutParams btnLp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        row1.addView(exportFileBtn, btnLp1);
        row1.addView(importFileBtn, btnLp2);
        card.addView(row1);

        card.addView(theme.createSpacer(activity, 8));

        LinearLayout row2 = new LinearLayout(activity);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        TextView importUrlBtn = theme.createPillButton(activity, "Import from URL", theme.secondaryBtnBg, theme.secondaryBtnText);
        importUrlBtn.setOnClickListener(v -> FilterDialogs.showImportUrlDialog(activity, theme, cb::onFetchUrl));
        TextView pasteBtn = theme.createPillButton(activity, "Paste JSON", theme.secondaryBtnBg, theme.secondaryBtnText);
        pasteBtn.setOnClickListener(v -> FilterDialogs.showPasteJsonDialog(activity, theme, cb::onApplyJson));
        row2.addView(importUrlBtn, btnLp1);
        row2.addView(pasteBtn, btnLp2);
        card.addView(row2);

        card.addView(theme.createSpacer(activity, 8));

        TextView copyJsonBtn = theme.createPillButton(activity, "Copy Current JSON to Clipboard", theme.secondaryBtnBg, theme.secondaryBtnText);
        copyJsonBtn.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("ytfilter-blocklist", FilterRuleStore.exportToJson(activity)));
                Toast.makeText(activity, "Copied JSON blocklist to clipboard", Toast.LENGTH_SHORT).show();
            }
        });
        card.addView(copyJsonBtn);

        if (!snap.remoteUrls.isEmpty()) {
            card.addView(theme.createDivider(activity));
            card.addView(theme.createMutedText(activity, "Imported URLs: " + snap.remoteUrls.size()));
        }
        return card;
    }
}
