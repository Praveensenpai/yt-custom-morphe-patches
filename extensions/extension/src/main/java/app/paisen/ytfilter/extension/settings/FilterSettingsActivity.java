package app.paisen.ytfilter.extension.settings;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.paisen.ytfilter.extension.storage.FilterRuleStore;
import app.paisen.ytfilter.extension.storage.FilterRules.BlockedChannel;
import app.paisen.ytfilter.extension.storage.FilterRules.BlockedKeyword;
import app.paisen.ytfilter.extension.storage.FilterRules.FilterSnapshot;
import app.paisen.ytfilter.extension.storage.FilterRules.ImportResult;
import app.paisen.ytfilter.extension.storage.FilterRules.SurfaceConfig;
import app.paisen.ytfilter.extension.storage.FilterTransferHelper;

/**
 * Standalone settings hub styled to match YouTube and Morphe Settings.
 */
@SuppressWarnings("unused")
public class FilterSettingsActivity extends Activity {

    private static final int REQ_EXPORT_JSON = 7101;
    private static final int REQ_IMPORT_JSON = 7102;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private FilterTheme theme;
    private LinearLayout contentContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        FilterTheme.applyYouTubeSettingsTheme(this);
        super.onCreate(savedInstanceState);

        this.theme = new FilterTheme(this);
        theme.styleActivityWindow(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(theme.bg);
        root.setFitsSystemWindows(true);

        root.addView(buildToolbar());

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(theme.bg);
        contentContainer = new LinearLayout(this);
        contentContainer.setOrientation(LinearLayout.VERTICAL);
        contentContainer.setPadding(
                theme.dp(this, 16),
                theme.dp(this, 6),
                theme.dp(this, 16),
                theme.dp(this, 28)
        );
        scroll.addView(contentContainer, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
        ));

        setContentView(root);
        renderContent();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        Uri uri = data.getData();
        if (requestCode == REQ_EXPORT_JSON) {
            handleExportUri(uri);
        } else if (requestCode == REQ_IMPORT_JSON) {
            handleImportUri(uri);
        }
    }

    private View buildToolbar() {
        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setBackgroundColor(theme.toolbarBg);
        toolbar.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                theme.dp(this, 56)
        ));

        Drawable backDrawable = theme.getBackArrowDrawable(this);
        if (backDrawable != null) {
            ImageButton backBtn = new ImageButton(this);
            backBtn.setImageDrawable(backDrawable);
            backBtn.setBackground(null);
            backBtn.setContentDescription("Navigate up");
            backBtn.setLayoutParams(new LinearLayout.LayoutParams(
                    theme.dp(this, 56),
                    theme.dp(this, 56)
            ));
            backBtn.setOnClickListener(v -> finish());
            toolbar.addView(backBtn);
        } else {
            TextView backBtn = new TextView(this);
            backBtn.setText("\u2190");
            backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
            backBtn.setTextColor(theme.textPrimary);
            backBtn.setGravity(Gravity.CENTER);
            backBtn.setLayoutParams(new LinearLayout.LayoutParams(
                    theme.dp(this, 56),
                    theme.dp(this, 56)
            ));
            backBtn.setOnClickListener(v -> finish());
            toolbar.addView(backBtn);
        }

        TextView title = new TextView(this);
        title.setText("Feed Filter Settings");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(theme.textPrimary);
        title.setPadding(theme.dp(this, 12), 0, theme.dp(this, 16), 0);

        toolbar.addView(title);
        return toolbar;
    }

    private void renderContent() {
        contentContainer.removeAllViews();
        FilterSnapshot snap = FilterRuleStore.getSnapshot(this);

        contentContainer.addView(buildSurfacesCard(snap.surfaces));
        contentContainer.addView(theme.createSpacer(this, 12));
        contentContainer.addView(buildChannelsCard(snap));
        contentContainer.addView(theme.createSpacer(this, 12));
        contentContainer.addView(buildKeywordsCard(snap));
        contentContainer.addView(theme.createSpacer(this, 12));
        contentContainer.addView(buildTransferCard(snap));
    }

    private View buildSurfacesCard(SurfaceConfig s) {
        LinearLayout card = theme.createCard(this);
        card.addView(theme.createSectionTitle(this, "Filter Engine & Targets"));
        card.addView(theme.createMutedText(this, "Works whether logged in or logged out."));
        card.addView(theme.createSpacer(this, 6));

        card.addView(theme.createSwitchRow(
                this,
                "Enable Feed Filter",
                "Master switch for all channel & keyword rules",
                s.enabled,
                checked -> FilterRuleStore.updateSurfaces(this, new SurfaceConfig(
                        checked, s.homeAndUpNext, s.search, s.shorts, s.posts
                ))
        ));
        card.addView(theme.createDivider(this));
        card.addView(theme.createSwitchRow(
                this,
                "Home Feed & Up Next",
                "Hide matching recommended & related videos",
                s.homeAndUpNext,
                checked -> FilterRuleStore.updateSurfaces(this, new SurfaceConfig(
                        s.enabled, checked, s.search, s.shorts, s.posts
                ))
        ));
        card.addView(theme.createSwitchRow(
                this,
                "Search Results",
                "Hide matching videos & channels from search",
                s.search,
                checked -> FilterRuleStore.updateSurfaces(this, new SurfaceConfig(
                        s.enabled, s.homeAndUpNext, checked, s.shorts, s.posts
                ))
        ));
        card.addView(theme.createSwitchRow(
                this,
                "Shorts Feed & Shelves",
                "Skip matching Shorts and hide Shorts shelves",
                s.shorts,
                checked -> FilterRuleStore.updateSurfaces(this, new SurfaceConfig(
                        s.enabled, s.homeAndUpNext, s.search, checked, s.posts
                ))
        ));
        card.addView(theme.createSwitchRow(
                this,
                "Community Posts",
                "Hide matching posts in feeds",
                s.posts,
                checked -> FilterRuleStore.updateSurfaces(this, new SurfaceConfig(
                        s.enabled, s.homeAndUpNext, s.search, s.shorts, checked
                ))
        ));
        return card;
    }

    private View buildChannelsCard(FilterSnapshot snap) {
        LinearLayout card = theme.createCard(this);

        TextView title = theme.createSectionTitle(
                this,
                "Blocked Channels (" + snap.channels.size() + ")"
        );
        card.addView(title);
        card.addView(theme.createMutedText(
                this,
                "Search YouTube directly, pick from channels seen in your feeds, or add manually."
        ));
        card.addView(theme.createSpacer(this, 10));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);

        TextView searchBtn = theme.createPillButton(
                this,
                "Search YT",
                theme.primaryBtnBg,
                theme.primaryBtnText
        );
        searchBtn.setOnClickListener(v -> ChannelPickerDialogs.showLiveSearchDialog(
                this, theme, executor, mainHandler, this::renderContent
        ));

        TextView recentBtn = theme.createPillButton(
                this,
                "Seen",
                theme.secondaryBtnBg,
                theme.secondaryBtnText
        );
        recentBtn.setOnClickListener(v -> ChannelPickerDialogs.showRecentlySeenDialog(
                this, theme, this::renderContent
        ));

        TextView addBtn = theme.createPillButton(
                this,
                "+ Manual",
                theme.secondaryBtnBg,
                theme.secondaryBtnText
        );
        addBtn.setOnClickListener(v -> FilterDialogs.showAddChannelDialog(this, theme, this::renderContent));

        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f);
        lp1.rightMargin = theme.dp(this, 6);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f);
        lp2.rightMargin = theme.dp(this, 6);
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);

        actions.addView(searchBtn, lp1);
        actions.addView(recentBtn, lp2);
        actions.addView(addBtn, lp3);
        card.addView(actions);

        if (snap.channels.isEmpty()) {
            card.addView(theme.createSpacer(this, 10));
            card.addView(theme.createMutedText(this, "No channels blocked yet."));
            return card;
        }

        for (BlockedChannel ch : snap.channels) {
            card.addView(theme.createDivider(this));
            card.addView(buildChannelRow(ch));
        }
        return card;
    }

    private View buildChannelRow(BlockedChannel ch) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        );
        infoLp.rightMargin = theme.dp(this, 10);

        TextView primary = new TextView(this);
        primary.setText(ch.primaryLabel());
        primary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        primary.setTypeface(Typeface.DEFAULT_BOLD);
        primary.setTextColor(theme.textPrimary);
        info.addView(primary);

        String secondaryText = ch.secondaryLabel();
        if (!secondaryText.isEmpty()) {
            TextView secondary = theme.createMutedText(this, secondaryText);
            secondary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            info.addView(secondary);
        }

        TextView removeBtn = theme.createPillButton(
                this,
                "Unblock",
                theme.destructiveBg,
                theme.destructiveText
        );
        removeBtn.setOnClickListener(v -> {
            FilterRuleStore.removeChannel(this, ch);
            renderContent();
        });

        row.addView(info, infoLp);
        row.addView(removeBtn);
        return row;
    }

    private View buildKeywordsCard(FilterSnapshot snap) {
        LinearLayout card = theme.createCard(this);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = theme.createSectionTitle(
                this,
                "Blocked Keywords (" + snap.keywords.size() + ")"
        );
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        );
        header.addView(title, titleLp);

        TextView addBtn = theme.createPillButton(
                this,
                "+ Add",
                theme.primaryBtnBg,
                theme.primaryBtnText
        );
        addBtn.setOnClickListener(v -> FilterDialogs.showAddKeywordDialog(this, theme, this::renderContent));
        header.addView(addBtn);
        card.addView(header);

        card.addView(theme.createMutedText(
                this,
                "Matches video/post titles and/or channel names (plain text or regex)."
        ));

        if (snap.keywords.isEmpty()) {
            card.addView(theme.createSpacer(this, 10));
            card.addView(theme.createMutedText(this, "No keywords blocked yet."));
            return card;
        }

        for (BlockedKeyword kw : snap.keywords) {
            card.addView(theme.createDivider(this));
            card.addView(buildKeywordRow(kw));
        }
        return card;
    }

    private View buildKeywordRow(BlockedKeyword kw) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        );
        infoLp.rightMargin = theme.dp(this, 10);

        TextView pattern = new TextView(this);
        pattern.setText(kw.pattern);
        pattern.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        pattern.setTypeface(Typeface.DEFAULT_BOLD);
        pattern.setTextColor(theme.textPrimary);
        info.addView(pattern);

        String meta = (kw.isRegex ? "Regex" : "Text")
                + "  •  "
                + (kw.matchTitle && kw.matchChannel ? "Title & Channel"
                : kw.matchTitle ? "Title only" : "Channel only");
        TextView metaView = theme.createMutedText(this, meta);
        metaView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        info.addView(metaView);

        TextView removeBtn = theme.createPillButton(
                this,
                "Remove",
                theme.destructiveBg,
                theme.destructiveText
        );
        removeBtn.setOnClickListener(v -> {
            FilterRuleStore.removeKeyword(this, kw);
            renderContent();
        });

        row.addView(info, infoLp);
        row.addView(removeBtn);
        return row;
    }

    private View buildTransferCard(FilterSnapshot snap) {
        LinearLayout card = theme.createCard(this);
        card.addView(theme.createSectionTitle(this, "Import / Export Blocklists"));
        card.addView(theme.createMutedText(
                this,
                "Share portable JSON blocklists or merge community lists from a URL."
        ));
        card.addView(theme.createSpacer(this, 12));

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);

        TextView exportFileBtn = theme.createPillButton(
                this, "Export JSON File", theme.secondaryBtnBg, theme.secondaryBtnText
        );
        exportFileBtn.setOnClickListener(v -> startExportPicker());

        TextView importFileBtn = theme.createPillButton(
                this, "Import JSON File", theme.secondaryBtnBg, theme.secondaryBtnText
        );
        importFileBtn.setOnClickListener(v -> startImportPicker());

        LinearLayout.LayoutParams btnLp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        btnLp1.rightMargin = theme.dp(this, 8);
        LinearLayout.LayoutParams btnLp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        row1.addView(exportFileBtn, btnLp1);
        row1.addView(importFileBtn, btnLp2);
        card.addView(row1);

        card.addView(theme.createSpacer(this, 8));

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);

        TextView importUrlBtn = theme.createPillButton(
                this, "Import from URL", theme.secondaryBtnBg, theme.secondaryBtnText
        );
        importUrlBtn.setOnClickListener(v ->
                FilterDialogs.showImportUrlDialog(this, theme, this::fetchAndImportUrl));

        TextView pasteBtn = theme.createPillButton(
                this, "Paste JSON", theme.secondaryBtnBg, theme.secondaryBtnText
        );
        pasteBtn.setOnClickListener(v ->
                FilterDialogs.showPasteJsonDialog(this, theme, this::applyJsonImport));

        row2.addView(importUrlBtn, btnLp1);
        row2.addView(pasteBtn, btnLp2);
        card.addView(row2);

        card.addView(theme.createSpacer(this, 8));

        TextView copyJsonBtn = theme.createPillButton(
                this, "Copy Current JSON to Clipboard", theme.secondaryBtnBg, theme.secondaryBtnText
        );
        copyJsonBtn.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("ytfilter-blocklist", FilterRuleStore.exportToJson(this)));
                toast("Copied JSON blocklist to clipboard");
            }
        });
        card.addView(copyJsonBtn);

        if (!snap.remoteUrls.isEmpty()) {
            card.addView(theme.createDivider(this));
            card.addView(theme.createMutedText(this, "Imported URLs: " + snap.remoteUrls.size()));
        }
        return card;
    }

    private void startExportPicker() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_TITLE, "yt-filter-blocklist.json");
        startActivityForResult(intent, REQ_EXPORT_JSON);
    }

    private void startImportPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(intent, REQ_IMPORT_JSON);
    }

    private void handleExportUri(Uri uri) {
        String json = FilterRuleStore.exportToJson(this);
        executor.execute(() -> {
            try {
                FilterTransferHelper.writeUriText(this, uri, json);
                mainHandler.post(() -> toast("Exported JSON blocklist"));
            } catch (Exception e) {
                mainHandler.post(() -> toast("Export failed: " + e.getMessage()));
            }
        });
    }

    private void handleImportUri(Uri uri) {
        executor.execute(() -> {
            try {
                String json = FilterTransferHelper.readUriText(this, uri);
                mainHandler.post(() -> FilterDialogs.showMergeOrReplaceDialog(
                        this,
                        theme,
                        "Import Blocklist",
                        "Merge new rules with existing ones, or replace everything?",
                        () -> applyJsonImport(json, true),
                        () -> applyJsonImport(json, false)
                ));
            } catch (Exception e) {
                mainHandler.post(() -> toast("Import failed: " + e.getMessage()));
            }
        });
    }

    private void fetchAndImportUrl(String url, boolean merge) {
        toast("Fetching blocklist...");
        executor.execute(() -> {
            try {
                String json = FilterTransferHelper.fetchUrlText(url);
                mainHandler.post(() -> {
                    ImportResult res = FilterRuleStore.importFromJson(this, json, merge);
                    if (res.success) {
                        FilterRuleStore.addRemoteUrl(this, url);
                        renderContent();
                        toast("Imported " + res.channelsAdded + " channels, " + res.keywordsAdded + " keywords");
                    } else {
                        toast(res.errorMessage);
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> toast("URL fetch failed: " + e.getMessage()));
            }
        });
    }

    private void applyJsonImport(String json, boolean merge) {
        ImportResult res = FilterRuleStore.importFromJson(this, json, merge);
        if (res.success) {
            renderContent();
            toast((merge ? "Merged " : "Loaded ")
                    + res.channelsAdded + " channels, "
                    + res.keywordsAdded + " keywords");
        } else {
            toast(res.errorMessage);
        }
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
