package app.paisen.ytfilter.extension.filter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Extracts visible titles, channel names, channel handles, and channel IDs
 * from YouTube Litho Element protobuf payloads without requiring generated proto classes.
 */
public final class ElementExtractor {

    private static final int MAX_CACHED_CHANNELS = 500;

    public static final class CachedChannel {
        public final String channelId;
        public final String handle;
        public final String displayName;
        public final long lastSeenAt;

        CachedChannel(String channelId, String handle, String displayName, long lastSeenAt) {
            this.channelId = channelId;
            this.handle = handle;
            this.displayName = displayName;
            this.lastSeenAt = lastSeenAt;
        }
    }

    static final class ExtractedItem {
        final List<String> titles = new ArrayList<>(4);
        final List<String> channelTexts = new ArrayList<>(4);
        final List<String> channelIds = new ArrayList<>(2);
        final List<String> channelHandles = new ArrayList<>(2);
        boolean isShortsContent;
        boolean isPostContent;
    }

    private static final Map<String, CachedChannel> CHANNEL_CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, CachedChannel>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, CachedChannel> eldest) {
                    return size() > MAX_CACHED_CHANNELS;
                }
            }
    );

    private ElementExtractor() {
    }

    public static List<CachedChannel> getRecentlySeenChannels(int limit) {
        List<CachedChannel> all;
        synchronized (CHANNEL_CACHE) {
            all = new ArrayList<>(CHANNEL_CACHE.values());
        }
        List<CachedChannel> out = new ArrayList<>();
        for (int i = all.size() - 1; i >= 0 && out.size() < limit; i--) {
            CachedChannel ch = all.get(i);
            if (!ch.displayName.isEmpty() || !ch.handle.isEmpty()) {
                out.add(ch);
            }
        }
        return out;
    }

    public static CachedChannel getCachedChannel(String channelId) {
        return channelId == null || channelId.isEmpty() ? null : CHANNEL_CACHE.get(channelId);
    }

    static void recordChannel(String channelId, String handle, String displayName) {
        if (channelId == null || channelId.isEmpty()) {
            return;
        }
        String cleanHandle = normalizeHandle(handle);
        String cleanName = displayName == null ? "" : displayName.trim();
        if (cleanHandle.isEmpty() && cleanName.isEmpty()) {
            return;
        }
        synchronized (CHANNEL_CACHE) {
            CachedChannel prev = CHANNEL_CACHE.get(channelId);
            if (prev != null) {
                if (cleanHandle.isEmpty()) {
                    cleanHandle = prev.handle;
                }
                if (cleanName.isEmpty()) {
                    cleanName = prev.displayName;
                }
            }
            CHANNEL_CACHE.put(
                    channelId,
                    new CachedChannel(channelId, cleanHandle, cleanName, System.currentTimeMillis())
            );
        }
    }

    static void recordFromExtracted(ExtractedItem out) {
        if (out == null || out.channelIds.isEmpty()) {
            return;
        }
        String id = out.channelIds.get(0);
        String handle = out.channelHandles.isEmpty() ? "" : out.channelHandles.get(0);
        String name = out.channelTexts.isEmpty() ? "" : extractLeadingChannelName(out.channelTexts.get(0));
        recordChannel(id, handle, name);
    }

    static ExtractedItem extractFromElement(byte[] bytes) {
        ExtractedItem out = new ExtractedItem();
        if (bytes == null || bytes.length == 0) {
            return out;
        }
        extractElement(bytes, 0, bytes.length, out, 0);
        return out;
    }

    static List<ExtractedItem> extractHorizontalShelfItems(byte[] bytes) {
        List<ExtractedItem> items = new ArrayList<>();
        boolean[] foundShelf = {false};
        int[] shelfPath = {1, 168777401, 5, 312131490, 20, 17};
        ProtoReader.visitPath(bytes, 0, bytes.length, shelfPath, 0, (f, w, start, end) -> {
            foundShelf[0] = true;
            ExtractedItem itemOut = new ExtractedItem();
            ProtoReader.visit(bytes, start, end, (itemField, iw, is, ie) -> {
                if (iw != ProtoReader.WIRE_LENGTH_DELIMITED) {
                    return true;
                }
                if (itemField == 1) {
                    ProtoReader.visit(bytes, is, ie, (vf, vw, vs, ve) -> {
                        if (vf == 1 && vw == ProtoReader.WIRE_LENGTH_DELIMITED) {
                            extractVideoData(bytes, vs, ve, itemOut);
                        }
                        return true;
                    });
                } else if (itemField == 2) {
                    ProtoReader.visitPath(bytes, is, ie, new int[]{36905, 1}, 0, (ef, ew, es, ee) -> {
                        extractElement(bytes, es, ee, itemOut, 0);
                        return true;
                    });
                }
                return true;
            });
            items.add(itemOut);
            return true;
        });
        return foundShelf[0] ? items : null;
    }

    static boolean isShortsShelf(byte[] bytes) {
        boolean[] result = {false};
        ProtoReader.visitPath(bytes, 0, bytes.length, new int[]{1, 168777401, 5, 315733268}, 0, (f, w, s, e) -> {
            result[0] = true;
            return false;
        });
        return result[0];
    }

    static void extractElement(byte[] bytes, int start, int end, ExtractedItem out, int depth) {
        if (depth > 8) {
            return;
        }
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            if (field == 1) {
                ProtoReader.visitPath(bytes, s, e, new int[]{168777401, 5}, 0, (mf, mw, ms, me) -> {
                    extractElementModel(bytes, ms, me, out, depth);
                    return true;
                });
            } else if (field == 3) {
                extractElement(bytes, s, e, out, depth + 1);
            }
            return true;
        });
    }

    private static void extractElementModel(byte[] bytes, int start, int end, ExtractedItem out, int depth) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            switch (field) {
                case 232954548:
                    ProtoReader.visitPath(bytes, s, e, new int[]{18, 1}, 0, (f, w, vs, ve) -> {
                        extractVideoData(bytes, vs, ve, out);
                        return true;
                    });
                    break;
                case 413471385:
                    ProtoReader.visit(bytes, s, e, (f, w, vs, ve) -> {
                        if (f == 1 && w == ProtoReader.WIRE_LENGTH_DELIMITED) {
                            extractViewModelHolder(bytes, vs, ve, out, depth);
                        }
                        return true;
                    });
                    break;
                case 196274543:
                    ProtoReader.visitPath(bytes, s, e, new int[]{1, 1}, 0, (f, w, ts, te) -> {
                        addUnique(out.titles, ProtoReader.readString(bytes, ts, te));
                        return true;
                    });
                    break;
                case 315733268:
                    out.isShortsContent = true;
                    ProtoReader.visitPath(bytes, s, e, new int[]{1, 4}, 0, (f, w, cs, ce) -> {
                        ElementCommandExtractor.extractInnertubeCommandHolder(bytes, cs, ce, out);
                        return true;
                    });
                    break;
                case 463210517:
                    ProtoReader.visit(bytes, s, e, (f, w, cs, ce) -> {
                        if (f == 1 && w == ProtoReader.WIRE_LENGTH_DELIMITED) {
                            extractCompactChannelData(bytes, cs, ce, out);
                        }
                        return true;
                    });
                    break;
                case 33555388:
                case 33556213:
                case 33556214:
                    out.isPostContent = true;
                    ProtoReader.visitPath(bytes, s, e, new int[]{1, 1}, 0, (f, w, ps, pe) -> {
                        ElementCommandExtractor.extractPost(bytes, ps, pe, out);
                        return true;
                    });
                    break;
                case 33556567:
                case 33562168:
                    out.isPostContent = true;
                    ProtoReader.visit(bytes, s, e, (f, w, ds, de) -> {
                        if (f == 1 && w == ProtoReader.WIRE_LENGTH_DELIMITED) {
                            ElementCommandExtractor.extractVideoPostData(bytes, ds, de, out);
                        }
                        return true;
                    });
                    break;
                case 33557530:
                case 33557531:
                    out.isPostContent = true;
                    ProtoReader.visit(bytes, s, e, (f, w, ds, de) -> {
                        if (f == 1 && w == ProtoReader.WIRE_LENGTH_DELIMITED) {
                            ElementCommandExtractor.extractPollPostData(bytes, ds, de, out);
                        }
                        return true;
                    });
                    break;
                case 263835042:
                    out.isPostContent = true;
                    ProtoReader.visitPath(bytes, s, e, new int[]{4, 1}, 0, (f, w, ps, pe) -> {
                        ElementCommandExtractor.extractShelfPost(bytes, ps, pe, out);
                        return true;
                    });
                    break;
                default:
                    break;
            }
            return true;
        });
    }

    private static void extractViewModelHolder(byte[] bytes, int start, int end, ExtractedItem out, int depth) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            switch (field) {
                case 8179:
                    ProtoReader.visitPath(bytes, s, e, new int[]{3, 8178}, 0, (f, w, ms, me) -> {
                        extractLockupMetadata(bytes, ms, me, out);
                        return true;
                    });
                    break;
                case 518308277:
                    out.isShortsContent = true;
                    ElementVideoExtractor.extractShortsLockup(bytes, s, e, out);
                    break;
                case 1965:
                    out.isPostContent = true;
                    ElementCommandExtractor.extractSharedPost(bytes, s, e, out, depth);
                    break;
                default:
                    break;
            }
            return true;
        });
    }

    static void extractVideoData(byte[] bytes, int start, int end, ExtractedItem out) {
        ElementVideoExtractor.extractVideoData(bytes, start, end, out);
    }

    private static void extractLockupMetadata(byte[] bytes, int start, int end, ExtractedItem out) {
        ElementVideoExtractor.extractLockupMetadata(bytes, start, end, out);
    }

    private static void extractCompactChannelData(byte[] bytes, int start, int end, ExtractedItem out) {
        ElementVideoExtractor.extractCompactChannelData(bytes, start, end, out);
    }

    static void extractReelWatchEndpoint(byte[] bytes, int start, int end, ExtractedItem out) {
        ElementCommandExtractor.extractReelWatchEndpoint(bytes, start, end, out);
    }

    static String normalizeHandle(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        return (trimmed.startsWith("@") ? trimmed : "@" + trimmed).toLowerCase(Locale.ROOT);
    }

    static String extractLeadingChannelName(String byline) {
        if (byline == null) {
            return "";
        }
        String normalized = byline.replace('\u00A0', ' ');
        int sep = normalized.indexOf(" • ");
        if (sep < 0) {
            sep = normalized.indexOf(" · ");
        }
        if (sep < 0) {
            sep = normalized.indexOf("   ");
        }
        return (sep > 0 ? normalized.substring(0, sep) : normalized).trim();
    }

    static void addUnique(List<String> list, String value) {
        if (value != null && !value.isEmpty() && !list.contains(value)) {
            list.add(value);
        }
    }
}
