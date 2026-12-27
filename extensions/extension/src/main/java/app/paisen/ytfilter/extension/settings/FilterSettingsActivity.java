package app.paisen.ytfilter.extension.settings;

import android.app.Activity;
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
import app.paisen.ytfilter.extension.storage.FilterRules.FilterSnapshot;
import app.paisen.ytfilter.extension.storage.FilterRules.ImportResult;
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

    private final FilterSettingsCards.Callbacks cardCallbacks = new FilterSettingsCards.Callbacks() {
        @Override
        public void onRender() {
            renderContent();
        }

        @Override
        public void onStartExport() {
            startExportPicker();
        }

        @Override
        public void onStartImport() {
            startImportPicker();
        }

        @Override
        public void onFetchUrl(String url, boolean merge) {
            fetchAndImportUrl(url, merge);
        }

        @Override
        public void onApplyJson(String json, boolean merge) {
            applyJsonImport(json, merge);
        }
    };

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
            backBtn.setLayoutParams(new LinearLayout.LayoutParams(theme.dp(this, 56), theme.dp(this, 56)));
            backBtn.setOnClickListener(v -> finish());
            toolbar.addView(backBtn);
        } else {
            TextView backBtn = new TextView(this);
            backBtn.setText("\u2190");
            backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
            backBtn.setTextColor(theme.textPrimary);
            backBtn.setGravity(Gravity.CENTER);
            backBtn.setLayoutParams(new LinearLayout.LayoutParams(theme.dp(this, 56), theme.dp(this, 56)));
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

        contentContainer.addView(FilterSettingsCards.buildSurfacesCard(this, theme, snap.surfaces));
        contentContainer.addView(theme.createSpacer(this, 12));
        contentContainer.addView(FilterSettingsCards.buildChannelsCard(
                this, theme, snap, executor, mainHandler, cardCallbacks
        ));
        contentContainer.addView(theme.createSpacer(this, 12));
        contentContainer.addView(FilterSettingsCards.buildKeywordsCard(this, theme, snap, this::renderContent));
        contentContainer.addView(theme.createSpacer(this, 12));
        contentContainer.addView(FilterSettingsCards.buildTransferCard(this, theme, snap, cardCallbacks));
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
