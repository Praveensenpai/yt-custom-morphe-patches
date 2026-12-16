package app.paisen.ytfilter.extension.storage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Immutable data types and compiled snapshot for feed and channel filtering rules.
 */
public final class FilterRules {

    private FilterRules() {
    }

    public static final class SurfaceConfig {
        public final boolean enabled;
        public final boolean homeAndUpNext;
        public final boolean search;
        public final boolean shorts;
        public final boolean posts;

        public SurfaceConfig(
                boolean enabled,
                boolean homeAndUpNext,
                boolean search,
                boolean shorts,
                boolean posts
        ) {
            this.enabled = enabled;
            this.homeAndUpNext = homeAndUpNext;
            this.search = search;
            this.shorts = shorts;
            this.posts = posts;
        }

        public static SurfaceConfig defaults() {
            return new SurfaceConfig(true, true, true, true, true);
        }
    }

    public static final class BlockedChannel {
        public final String channelId;
        public final String handle;
        public final String displayName;
        public final long addedAt;

        public BlockedChannel(String channelId, String handle, String displayName, long addedAt) {
            this.channelId = clean(channelId);
            this.handle = normalizeHandle(handle);
            this.displayName = clean(displayName);
            this.addedAt = addedAt;
        }

        public String dedupeKey() {
            if (!channelId.isEmpty()) {
                return "id:" + channelId;
            }
            if (!handle.isEmpty()) {
                return "h:" + handle;
            }
            return "n:" + displayName.toLowerCase(Locale.ROOT);
        }

        public String primaryLabel() {
            if (!displayName.isEmpty()) {
                return displayName;
            }
            if (!handle.isEmpty()) {
                return handle;
            }
            return channelId;
        }

        public String secondaryLabel() {
            StringBuilder sb = new StringBuilder();
            if (!handle.isEmpty() && !handle.equalsIgnoreCase(displayName)) {
                sb.append(handle);
            }
            if (!channelId.isEmpty() && !channelId.equals(primaryLabel())) {
                if (sb.length() > 0) {
                    sb.append("  •  ");
                }
                sb.append(channelId);
            }
            return sb.toString();
        }
    }

    public static final class BlockedKeyword {
        public final String pattern;
        public final boolean isRegex;
        public final boolean matchTitle;
        public final boolean matchChannel;
        public final long addedAt;

        public BlockedKeyword(
                String pattern,
                boolean isRegex,
                boolean matchTitle,
                boolean matchChannel,
                long addedAt
        ) {
            this.pattern = clean(pattern);
            this.isRegex = isRegex;
            this.matchTitle = matchTitle;
            this.matchChannel = matchChannel;
            this.addedAt = addedAt;
        }

        public String dedupeKey() {
            return (isRegex ? "rx:" : "txt:") + pattern.toLowerCase(Locale.ROOT);
        }
    }

    public static final class CompiledKeyword {
        public final BlockedKeyword rule;
        public final String lowerLiteral;
        public final Pattern compiledRegex;

        CompiledKeyword(BlockedKeyword rule) {
            this.rule = rule;
            if (rule.isRegex) {
                this.lowerLiteral = "";
                Pattern p;
                try {
                    p = Pattern.compile(rule.pattern, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
                } catch (PatternSyntaxException e) {
                    p = null;
                }
                this.compiledRegex = p;
            } else {
                this.lowerLiteral = rule.pattern.toLowerCase(Locale.ROOT);
                this.compiledRegex = null;
            }
        }

        public boolean matchesText(String text) {
            if (text == null || text.isEmpty()) {
                return false;
            }
            if (rule.isRegex) {
                return compiledRegex != null && compiledRegex.matcher(text).find();
            }
            return !lowerLiteral.isEmpty() && text.toLowerCase(Locale.ROOT).contains(lowerLiteral);
        }
    }

    public static final class FilterSnapshot {
        public final SurfaceConfig surfaces;
        public final List<BlockedChannel> channels;
        public final List<BlockedKeyword> keywords;
        public final List<String> remoteUrls;
        public final Set<String> blockedIds;
        public final Set<String> blockedHandles;
        public final Set<String> blockedNamesLower;
        public final List<CompiledKeyword> compiledKeywords;

        public FilterSnapshot(
                SurfaceConfig surfaces,
                List<BlockedChannel> channels,
                List<BlockedKeyword> keywords,
                List<String> remoteUrls
        ) {
            this.surfaces = surfaces;
            this.channels = Collections.unmodifiableList(new ArrayList<>(channels));
            this.keywords = Collections.unmodifiableList(new ArrayList<>(keywords));
            this.remoteUrls = Collections.unmodifiableList(new ArrayList<>(remoteUrls));

            Set<String> ids = new HashSet<>();
            Set<String> handles = new HashSet<>();
            Set<String> names = new HashSet<>();
            for (BlockedChannel ch : channels) {
                if (!ch.channelId.isEmpty()) {
                    ids.add(ch.channelId);
                }
                if (!ch.handle.isEmpty()) {
                    handles.add(ch.handle);
                }
                if (!ch.displayName.isEmpty()) {
                    names.add(ch.displayName.toLowerCase(Locale.ROOT));
                }
            }
            this.blockedIds = Collections.unmodifiableSet(ids);
            this.blockedHandles = Collections.unmodifiableSet(handles);
            this.blockedNamesLower = Collections.unmodifiableSet(names);

            List<CompiledKeyword> compiled = new ArrayList<>(keywords.size());
            for (BlockedKeyword kw : keywords) {
                if (!kw.pattern.isEmpty()) {
                    compiled.add(new CompiledKeyword(kw));
                }
            }
            this.compiledKeywords = Collections.unmodifiableList(compiled);
        }
    }

    public static final class ImportResult {
        public final boolean success;
        public final int channelsAdded;
        public final int keywordsAdded;
        public final String errorMessage;

        public ImportResult(boolean success, int channelsAdded, int keywordsAdded, String errorMessage) {
            this.success = success;
            this.channelsAdded = channelsAdded;
            this.keywordsAdded = keywordsAdded;
            this.errorMessage = errorMessage;
        }
    }

    public static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    public static String normalizeHandle(String handle) {
        String h = clean(handle);
        if (h.isEmpty()) {
            return "";
        }
        if (!h.startsWith("@")) {
            h = "@" + h;
        }
        return h.toLowerCase(Locale.ROOT);
    }

    /**
     * Parses free-form channel input (handle, channel ID, YouTube URL, or channel name).
     */
    public static BlockedChannel parseChannelInput(String rawInput, String optionalLabel) {
        String input = clean(rawInput);
        String label = clean(optionalLabel);
        long now = System.currentTimeMillis();

        if (input.contains("youtube.com/") || input.contains("youtu.be/")) {
            int atIdx = input.indexOf("/@");
            if (atIdx >= 0) {
                String rest = input.substring(atIdx + 1);
                int end = indexOfUrlEnd(rest);
                String handle = rest.substring(0, end);
                return new BlockedChannel("", handle, label.isEmpty() ? handle.substring(1) : label, now);
            }
            int chIdx = input.indexOf("/channel/");
            if (chIdx >= 0) {
                String rest = input.substring(chIdx + "/channel/".length());
                int end = indexOfUrlEnd(rest);
                String id = rest.substring(0, end);
                return new BlockedChannel(id, "", label, now);
            }
        }

        if (input.startsWith("@")) {
            return new BlockedChannel("", input, label.isEmpty() ? input.substring(1) : label, now);
        }
        if (isLikelyChannelId(input)) {
            return new BlockedChannel(input, "", label, now);
        }
        return new BlockedChannel("", "", input, now);
    }

    public static boolean isLikelyChannelId(String value) {
        if (value == null || value.length() != 24 || !value.startsWith("UC")) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            boolean valid = (c >= 'a' && c <= 'z')
                    || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9')
                    || c == '_' || c == '-';
            if (!valid) {
                return false;
            }
        }
        return true;
    }

    private static int indexOfUrlEnd(String value) {
        int end = value.length();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '/' || c == '?' || c == '#' || Character.isWhitespace(c)) {
                end = i;
                break;
            }
        }
        return end;
    }
}
