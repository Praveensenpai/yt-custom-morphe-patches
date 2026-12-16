package app.paisen.ytfilter.extension.settings;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;

import app.paisen.ytfilter.extension.filter.ElementExtractor;
import app.paisen.ytfilter.extension.filter.ElementExtractor.CachedChannel;
import app.paisen.ytfilter.extension.search.ChannelAvatarLoader;
import app.paisen.ytfilter.extension.search.YouTubeChannelSearchClient;
import app.paisen.ytfilter.extension.search.YouTubeChannelSearchClient.ChannelResult;
import app.paisen.ytfilter.extension.storage.FilterRuleStore;
import app.paisen.ytfilter.extension.storage.FilterRules.BlockedChannel;
import app.paisen.ytfilter.extension.storage.FilterRules.FilterSnapshot;

/**
 * Rounded YouTube-themed dialogs for live YouTube channel search and recently seen channels.
 */
final class ChannelPickerDialogs {

    private ChannelPickerDialogs() {
    }

    static void showLiveSearchDialog(
            Context context,
            FilterTheme theme,
            ExecutorService executor,
            Handler mainHandler,
            FilterDialogs.OnRulesChanged onChanged
    ) {
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);

        LinearLayout searchBar = new LinearLayout(context);
        searchBar.setOrientation(LinearLayout.HORIZONTAL);
        searchBar.setGravity(Gravity.CENTER_VERTICAL);

        EditText queryInput = theme.createStyledInput(context, "Channel name or @handle");
        queryInput.setSingleLine(true);
        queryInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        );
        inputLp.rightMargin = theme.dp(context, 8);
        searchBar.addView(queryInput, inputLp);

        TextView searchBtn = theme.createPillButton(
                context, "Search", theme.primaryBtnBg, theme.primaryBtnText
        );
        searchBar.addView(searchBtn);
        root.addView(searchBar);

        TextView statusView = theme.createMutedText(
                context, "Search any YouTube channel (works logged in or logged out)."
        );
        statusView.setPadding(0, theme.dp(context, 8), 0, theme.dp(context, 8));
        root.addView(statusView);

        ScrollView scroll = new ScrollView(context);
        scroll.setVisibility(View.GONE);
        LinearLayout resultsContainer = new LinearLayout(context);
        resultsContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(resultsContainer, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, theme.dp(context, 340)
        ));

        Runnable runSearch = () -> {
            String query = queryInput.getText().toString().trim();
            if (query.isEmpty()) {
                queryInput.setError("Enter a channel name");
                return;
            }
            statusView.setText("Searching YouTube...");
            scroll.setVisibility(View.GONE);
            resultsContainer.removeAllViews();
            executor.execute(() -> {
                try {
                    List<ChannelResult> results = YouTubeChannelSearchClient.searchChannels(query);
                    mainHandler.post(() -> {
                        if (results.isEmpty()) {
                            statusView.setText("No channels found for \"" + query + "\".");
                            scroll.setVisibility(View.GONE);
                            return;
                        }
                        statusView.setText("Found " + results.size() + " channels. Tap to block:");
                        scroll.setVisibility(View.VISIBLE);
                        renderSearchResults(context, theme, resultsContainer, results, onChanged);
                    });
                } catch (Exception e) {
                    mainHandler.post(() -> statusView.setText("Search failed: " + e.getMessage()));
                }
            });
        };

        searchBtn.setOnClickListener(v -> runSearch.run());
        queryInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                runSearch.run();
                return true;
            }
            return false;
        });

        TextView doneBtn = theme.createPillButton(
                context, "Done", theme.secondaryBtnBg, theme.secondaryBtnText
        );
        LinearLayout footer = theme.createDialogFooter(context, doneBtn);
        Dialog dialog = theme.createRoundedDialog(context, "Search YouTube Channels", root, footer);
        doneBtn.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private static void renderSearchResults(
            Context context,
            FilterTheme theme,
            LinearLayout container,
            List<ChannelResult> results,
            FilterDialogs.OnRulesChanged onChanged
    ) {
        container.removeAllViews();
        for (int i = 0; i < results.size(); i++) {
            if (i > 0) {
                container.addView(theme.createDivider(context));
            }
            ChannelResult item = results.get(i);
            BlockedChannel candidate = new BlockedChannel(
                    item.channelId,
                    item.handle,
                    item.displayName,
                    System.currentTimeMillis()
            );
            container.addView(buildPickerRow(
                    context,
                    theme,
                    item.avatarUrl,
                    candidate,
                    buildSearchSubtitle(item),
                    onChanged
            ));
        }
    }

    static void showRecentlySeenDialog(
            Context context,
            FilterTheme theme,
            FilterDialogs.OnRulesChanged onChanged
    ) {
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);

        List<CachedChannel> seen = ElementExtractor.getRecentlySeenChannels(100);

        EditText filterInput = theme.createStyledInput(context, "Filter seen channels...");
        filterInput.setSingleLine(true);
        root.addView(filterInput);

        TextView statusView = theme.createMutedText(
                context,
                seen.isEmpty()
                        ? "No channels cached yet. Scroll Home, Search, or Shorts first."
                        : "Showing " + seen.size() + " channels seen in your feeds:"
        );
        statusView.setPadding(0, theme.dp(context, 8), 0, theme.dp(context, 8));
        root.addView(statusView);

        ScrollView scroll = new ScrollView(context);
        LinearLayout listContainer = new LinearLayout(context);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(listContainer, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                seen.isEmpty() ? ViewGroup.LayoutParams.WRAP_CONTENT : theme.dp(context, 340)
        ));

        Runnable refreshSeen = () -> {
            String filter = filterInput.getText().toString().trim().toLowerCase(Locale.ROOT);
            listContainer.removeAllViews();
            int shown = 0;
            for (CachedChannel ch : seen) {
                String name = ch.displayName != null ? ch.displayName : "";
                String handle = ch.handle != null ? ch.handle : "";
                if (!filter.isEmpty()
                        && !name.toLowerCase(Locale.ROOT).contains(filter)
                        && !handle.toLowerCase(Locale.ROOT).contains(filter)
                        && !ch.channelId.toLowerCase(Locale.ROOT).contains(filter)) {
                    continue;
                }
                if (shown > 0) {
                    listContainer.addView(theme.createDivider(context));
                }
                BlockedChannel candidate = new BlockedChannel(
                        ch.channelId, handle, name, System.currentTimeMillis()
                );
                String subtitle = !handle.isEmpty() ? handle : ch.channelId;
                listContainer.addView(buildPickerRow(
                        context, theme, null, candidate, subtitle, onChanged
                ));
                shown++;
            }
            if (shown == 0 && !seen.isEmpty()) {
                listContainer.addView(theme.createMutedText(context, "No matching channels."));
            }
        };

        filterInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refreshSeen.run();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        refreshSeen.run();

        TextView doneBtn = theme.createPillButton(
                context, "Done", theme.secondaryBtnBg, theme.secondaryBtnText
        );
        LinearLayout footer = theme.createDialogFooter(context, doneBtn);
        Dialog dialog = theme.createRoundedDialog(context, "Recently Seen Channels", root, footer);
        doneBtn.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private static View buildPickerRow(
            Context context,
            FilterTheme theme,
            String avatarUrl,
            BlockedChannel candidate,
            String subtitle,
            FilterDialogs.OnRulesChanged onChanged
    ) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, theme.dp(context, 4), 0, theme.dp(context, 4));

        if (avatarUrl != null) {
            ImageView avatar = new ImageView(context);
            int size = theme.dp(context, 40);
            LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(size, size);
            avLp.rightMargin = theme.dp(context, 10);
            GradientDrawable placeholder = new GradientDrawable();
            placeholder.setShape(GradientDrawable.OVAL);
            placeholder.setColor(theme.secondaryBtnBg);
            avatar.setBackground(placeholder);
            ChannelAvatarLoader.loadInto(avatar, avatarUrl);
            row.addView(avatar, avLp);
        }

        LinearLayout info = new LinearLayout(context);
        info.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        );
        infoLp.rightMargin = theme.dp(context, 8);

        TextView title = new TextView(context);
        title.setText(candidate.primaryLabel());
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(theme.textPrimary);
        info.addView(title);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = theme.createMutedText(context, subtitle);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            info.addView(sub);
        }

        TextView actionBtn = new TextView(context);
        actionBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        actionBtn.setTypeface(Typeface.DEFAULT_BOLD);
        actionBtn.setGravity(Gravity.CENTER);
        actionBtn.setPadding(
                theme.dp(context, 14), theme.dp(context, 7),
                theme.dp(context, 14), theme.dp(context, 7)
        );

        Runnable syncButton = () -> {
            boolean blocked = isAlreadyBlocked(context, candidate);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(theme.dp(context, 18));
            if (blocked) {
                bg.setColor(theme.secondaryBtnBg);
                actionBtn.setText("Blocked \u2713");
                actionBtn.setTextColor(theme.textSecondary);
            } else {
                bg.setColor(theme.primaryBtnBg);
                actionBtn.setText("Block");
                actionBtn.setTextColor(theme.primaryBtnText);
            }
            actionBtn.setBackground(bg);
        };
        syncButton.run();

        actionBtn.setOnClickListener(v -> {
            if (isAlreadyBlocked(context, candidate)) {
                unblockMatching(context, candidate);
                Toast.makeText(context, "Unblocked " + candidate.primaryLabel(), Toast.LENGTH_SHORT).show();
            } else {
                FilterRuleStore.addChannel(context, candidate);
                Toast.makeText(context, "Blocked " + candidate.primaryLabel(), Toast.LENGTH_SHORT).show();
            }
            syncButton.run();
            onChanged.onChanged();
        });

        row.addView(info, infoLp);
        row.addView(actionBtn);
        return row;
    }

    private static boolean isAlreadyBlocked(Context context, BlockedChannel candidate) {
        FilterSnapshot snap = FilterRuleStore.getSnapshot(context);
        if (!candidate.channelId.isEmpty() && snap.blockedIds.contains(candidate.channelId)) {
            return true;
        }
        if (!candidate.handle.isEmpty() && snap.blockedHandles.contains(candidate.handle)) {
            return true;
        }
        String nameLower = candidate.displayName.toLowerCase(Locale.ROOT);
        return !nameLower.isEmpty() && snap.blockedNamesLower.contains(nameLower);
    }

    private static void unblockMatching(Context context, BlockedChannel candidate) {
        FilterSnapshot snap = FilterRuleStore.getSnapshot(context);
        for (BlockedChannel existing : snap.channels) {
            boolean sameId = !candidate.channelId.isEmpty() && candidate.channelId.equals(existing.channelId);
            boolean sameHandle = !candidate.handle.isEmpty() && candidate.handle.equals(existing.handle);
            boolean sameName = !candidate.displayName.isEmpty()
                    && candidate.displayName.equalsIgnoreCase(existing.displayName);
            if (sameId || sameHandle || sameName) {
                FilterRuleStore.removeChannel(context, existing);
            }
        }
    }

    private static String buildSearchSubtitle(ChannelResult item) {
        StringBuilder sb = new StringBuilder();
        if (!item.handle.isEmpty()) {
            sb.append(item.handle);
        }
        if (!item.subscriberText.isEmpty()) {
            if (sb.length() > 0) {
                sb.append("  •  ");
            }
            sb.append(item.subscriberText);
        }
        return sb.toString();
    }
}
