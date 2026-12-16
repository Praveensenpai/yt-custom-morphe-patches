package app.paisen.ytfilter.extension.filter;

import android.util.Base64;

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

    /**
     * Checks if a HorizontalShelfModel (312131490) has items and extracts each item separately.
     * Returns null if not a horizontal shelf.
     */
    static List<ExtractedItem> extractHorizontalShelfItems(byte[] bytes) {
        List<ExtractedItem> items = new ArrayList<>();
        boolean[] foundShelf = {false};
        // Element -> 1 (ElementType) -> 168777401 (ComponentType) -> 5 (ElementModel) -> 312131490 -> 20 -> 17
        int[] shelfPath = {1, 168777401, 5, 312131490, 20, 17};
        ProtoReader.visitPath(bytes, 0, bytes.length, shelfPath, 0, (f, w, start, end) -> {
            foundShelf[0] = true;
            ExtractedItem itemOut = new ExtractedItem();
            ProtoReader.visit(bytes, start, end, (itemField, iw, is, ie) -> {
                if (iw != ProtoReader.WIRE_LENGTH_DELIMITED) {
                    return true;
                }
                if (itemField == 1) {
                    // HorizontalShelfVideo -> 1 (VideoData)
                    ProtoReader.visit(bytes, is, ie, (vf, vw, vs, ve) -> {
                        if (vf == 1 && vw == ProtoReader.WIRE_LENGTH_DELIMITED) {
                            extractVideoData(bytes, vs, ve, itemOut);
                        }
                        return true;
                    });
                } else if (itemField == 2) {
                    // ElementContainer -> 36905 -> 1 (Element)
                    int[] elemPath = {36905, 1};
                    ProtoReader.visitPath(bytes, is, ie, elemPath, 0, (ef, ew, es, ee) -> {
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
        int[] path = {1, 168777401, 5, 315733268};
        ProtoReader.visitPath(bytes, 0, bytes.length, path, 0, (f, w, s, e) -> {
            result[0] = true;
            return false;
        });
        return result[0];
    }

    private static void extractElement(byte[] bytes, int start, int end, ExtractedItem out, int depth) {
        if (depth > 8) {
            return;
        }
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            if (field == 1) {
                // ElementType -> 168777401 (ComponentType) -> 5 (ElementModel)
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
                case 232954548: // VideoWithContextModel -> 18 -> 1 (VideoData)
                    ProtoReader.visitPath(bytes, s, e, new int[]{18, 1}, 0, (f, w, vs, ve) -> {
                        extractVideoData(bytes, vs, ve, out);
                        return true;
                    });
                    break;
                case 413471385: // YoutubeModel -> 1 (ViewModelHolder)
                    ProtoReader.visit(bytes, s, e, (f, w, vs, ve) -> {
                        if (f == 1 && w == ProtoReader.WIRE_LENGTH_DELIMITED) {
                            extractViewModelHolder(bytes, vs, ve, out, depth);
                        }
                        return true;
                    });
                    break;
                case 196274543: // CompactVideoMetadataModel -> 1 -> 1 (title)
                    ProtoReader.visitPath(bytes, s, e, new int[]{1, 1}, 0, (f, w, ts, te) -> {
                        addUnique(out.titles, ProtoReader.readString(bytes, ts, te));
                        return true;
                    });
                    break;
                case 315733268: // ShortsShelfModel -> 1 -> 4 (InnertubeCommandHolder)
                    out.isShortsContent = true;
                    ProtoReader.visitPath(bytes, s, e, new int[]{1, 4}, 0, (f, w, cs, ce) -> {
                        extractInnertubeCommandHolder(bytes, cs, ce, out);
                        return true;
                    });
                    break;
                case 463210517: // CompactChannelModel -> 1 (CompactChannelData)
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
                        extractPost(bytes, ps, pe, out);
                        return true;
                    });
                    break;
                case 33556567:
                case 33562168:
                    out.isPostContent = true;
                    ProtoReader.visit(bytes, s, e, (f, w, ds, de) -> {
                        if (f == 1 && w == ProtoReader.WIRE_LENGTH_DELIMITED) {
                            extractVideoPostData(bytes, ds, de, out);
                        }
                        return true;
                    });
                    break;
                case 33557530:
                case 33557531:
                    out.isPostContent = true;
                    ProtoReader.visit(bytes, s, e, (f, w, ds, de) -> {
                        if (f == 1 && w == ProtoReader.WIRE_LENGTH_DELIMITED) {
                            extractPollPostData(bytes, ds, de, out);
                        }
                        return true;
                    });
                    break;
                case 263835042: // ShelfPostModel -> 4 -> 1
                    out.isPostContent = true;
                    ProtoReader.visitPath(bytes, s, e, new int[]{4, 1}, 0, (f, w, ps, pe) -> {
                        extractShelfPost(bytes, ps, pe, out);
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
                case 8179: // LockupViewModel -> 3 (LockupMetadata) -> 8178 (LockupMetadataViewModel)
                    ProtoReader.visitPath(bytes, s, e, new int[]{3, 8178}, 0, (f, w, ms, me) -> {
                        extractLockupMetadata(bytes, ms, me, out);
                        return true;
                    });
                    break;
                case 518308277: // ShortsLockupViewModel
                    out.isShortsContent = true;
                    extractShortsLockup(bytes, s, e, out);
                    break;
                case 1965: // SharedPostViewModel
                    out.isPostContent = true;
                    extractSharedPost(bytes, s, e, out, depth);
                    break;
                default:
                    break;
            }
            return true;
        });
    }

    private static void extractVideoData(byte[] bytes, int start, int end, ExtractedItem out) {
        String[] liveChannelId = {""};
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            switch (field) {
                case 2: // VideoMetadata
                    ProtoReader.visit(bytes, s, e, (mf, mw, ms, me) -> {
                        if (mw != ProtoReader.WIRE_LENGTH_DELIMITED) {
                            return true;
                        }
                        if (mf == 1) {
                            addUnique(out.titles, ProtoReader.readString(bytes, ms, me));
                        } else if (mf == 3) {
                            addUnique(out.channelTexts, ProtoReader.readString(bytes, ms, me));
                        }
                        return true;
                    });
                    break;
                case 3: // ChannelAvatar -> 5 (endpoint)
                    ProtoReader.visit(bytes, s, e, (af, aw, as, ae) -> {
                        if (af == 5 && aw == ProtoReader.WIRE_LENGTH_DELIMITED) {
                            extractInnertubeCommandHolder(bytes, as, ae, out);
                        }
                        return true;
                    });
                    break;
                case 9: // channelId
                    liveChannelId[0] = ProtoReader.readString(bytes, s, e);
                    addUnique(out.channelIds, liveChannelId[0]);
                    break;
                case 21: // LockupMetadata -> 8178
                    ProtoReader.visit(bytes, s, e, (lf, lw, ls, le) -> {
                        if (lf == 8178 && lw == ProtoReader.WIRE_LENGTH_DELIMITED) {
                            extractLockupMetadata(bytes, ls, le, out);
                        }
                        return true;
                    });
                    break;
                case 23:
                case 24: // LockupImage
                    extractLockupImage(bytes, s, e, out);
                    break;
                default:
                    break;
            }
            return true;
        });
        if (!liveChannelId[0].isEmpty() && !out.channelTexts.isEmpty()) {
            recordChannel(liveChannelId[0], "", extractLeadingChannelName(out.channelTexts.get(0)));
        }
        recordFromExtracted(out);
    }

    private static void extractLockupMetadata(byte[] bytes, int start, int end, ExtractedItem out) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            switch (field) {
                case 1: // AttributedText title -> 1
                    extractAttributedText(bytes, s, e, out.titles);
                    break;
                case 2: // LockupImage
                    extractLockupImage(bytes, s, e, out);
                    break;
                case 3: // ContentMetadata -> 514549827 -> 1 (rows) -> 1 (parts) -> 2 -> 1
                    ProtoReader.visitPath(bytes, s, e, new int[]{514549827, 1, 1, 2, 1}, 0, (pf, pw, ps, pe) -> {
                        if (pw == ProtoReader.WIRE_LENGTH_DELIMITED) {
                            addUnique(out.channelTexts, ProtoReader.readString(bytes, ps, pe));
                        }
                        return true;
                    });
                    break;
                default:
                    break;
            }
            return true;
        });
        recordFromExtracted(out);
    }

    private static void extractLockupImage(byte[] bytes, int start, int end, ExtractedItem out) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            if (field == 1105 || field == 513888437) {
                ProtoReader.visitPath(bytes, s, e, new int[]{997, 3, 3}, 0, (cf, cw, cs, ce) -> {
                    extractInnertubeCommandHolder(bytes, cs, ce, out);
                    return true;
                });
            }
            return true;
        });
    }

    private static void extractShortsLockup(byte[] bytes, int start, int end, ExtractedItem out) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            switch (field) {
                case 6: // onTap -> InnertubeCommandHolder
                    extractInnertubeCommandHolder(bytes, s, e, out);
                    break;
                case 22: // ShortsLockupTitle -> 1 -> 1
                    ProtoReader.visit(bytes, s, e, (tf, tw, ts, te) -> {
                        if (tf == 1 && tw == ProtoReader.WIRE_LENGTH_DELIMITED) {
                            extractAttributedText(bytes, ts, te, out.titles);
                        }
                        return true;
                    });
                    break;
                case 23: // ShortsLockupMetadata -> 1 (channelName), 3 (avatar -> 437811886 -> 5)
                    ProtoReader.visit(bytes, s, e, (mf, mw, ms, me) -> {
                        if (mw != ProtoReader.WIRE_LENGTH_DELIMITED) {
                            return true;
                        }
                        if (mf == 1) {
                            extractAttributedText(bytes, ms, me, out.channelTexts);
                        } else if (mf == 3) {
                            ProtoReader.visitPath(bytes, ms, me, new int[]{437811886, 5}, 0, (af, aw, as, ae) -> {
                                extractInnertubeCommandHolder(bytes, as, ae, out);
                                return true;
                            });
                        }
                        return true;
                    });
                    break;
                default:
                    break;
            }
            return true;
        });
    }

    private static void extractCompactChannelData(byte[] bytes, int start, int end, ExtractedItem out) {
        String[] name = {""};
        String[] handle = {""};
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            if (field == 2) {
                name[0] = ProtoReader.readString(bytes, s, e);
                addUnique(out.channelTexts, name[0]);
            } else if (field == 5) {
                extractInnertubeCommandHolder(bytes, s, e, out);
            } else if (field == 10) {
                handle[0] = normalizeHandle(ProtoReader.readString(bytes, s, e));
                addUnique(out.channelHandles, handle[0]);
            }
            return true;
        });
        for (String id : out.channelIds) {
            recordChannel(id, handle[0], name[0]);
        }
    }

    private static void extractPost(byte[] bytes, int start, int end, ExtractedItem out) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            if (field == 3) { // PostHeader -> 2 (PostAuthor)
                ProtoReader.visit(bytes, s, e, (hf, hw, hs, he) -> {
                    if (hf == 2 && hw == ProtoReader.WIRE_LENGTH_DELIMITED) {
                        extractPostAuthor(bytes, hs, he, out);
                    }
                    return true;
                });
            } else if (field == 4) { // PostText -> 1 -> 1
                ProtoReader.visit(bytes, s, e, (tf, tw, ts, te) -> {
                    if (tf == 1 && tw == ProtoReader.WIRE_LENGTH_DELIMITED) {
                        extractAttributedText(bytes, ts, te, out.titles);
                    }
                    return true;
                });
            }
            return true;
        });
    }

    private static void extractVideoPostData(byte[] bytes, int start, int end, ExtractedItem out) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            if (field == 1) {
                extractPost(bytes, s, e, out);
            } else if (field == 6) {
                ProtoReader.visit(bytes, s, e, (af, aw, as, ae) -> {
                    if (af == 1 && aw == ProtoReader.WIRE_LENGTH_DELIMITED) {
                        extractVideoData(bytes, as, ae, out);
                    }
                    return true;
                });
            }
            return true;
        });
    }

    private static void extractPollPostData(byte[] bytes, int start, int end, ExtractedItem out) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            if (field == 1) {
                extractPost(bytes, s, e, out);
            } else if (field == 6) {
                ProtoReader.visitPath(bytes, s, e, new int[]{1768, 1, 1767, 1}, 0, (of, ow, os, oe) -> {
                    if (ow == ProtoReader.WIRE_LENGTH_DELIMITED) {
                        addUnique(out.titles, ProtoReader.readString(bytes, os, oe));
                    }
                    return true;
                });
            }
            return true;
        });
    }

    private static void extractShelfPost(byte[] bytes, int start, int end, ExtractedItem out) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            if (field == 1) {
                ProtoReader.visitPath(bytes, s, e, new int[]{2, 1}, 0, (af, aw, as, ae) -> {
                    extractPostAuthor(bytes, as, ae, out);
                    return true;
                });
            } else if (field == 2) {
                ProtoReader.visitPath(bytes, s, e, new int[]{3, 7}, 0, (tf, tw, ts, te) -> {
                    extractAttributedText(bytes, ts, te, out.titles);
                    return true;
                });
            }
            return true;
        });
    }

    private static void extractSharedPost(byte[] bytes, int start, int end, ExtractedItem out, int depth) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            switch (field) {
                case 1:
                    ProtoReader.visit(bytes, s, e, (hf, hw, hs, he) -> {
                        if (hf == 2 && hw == ProtoReader.WIRE_LENGTH_DELIMITED) {
                            extractAttributedText(bytes, hs, he, out.titles);
                        }
                        return true;
                    });
                    break;
                case 2:
                    ProtoReader.visitPath(bytes, s, e, new int[]{36905, 1}, 0, (ef, ew, es, ee) -> {
                        extractElement(bytes, es, ee, out, depth + 1);
                        return true;
                    });
                    break;
                case 4:
                    ProtoReader.visitPath(bytes, s, e, new int[]{437811886, 5}, 0, (af, aw, as, ae) -> {
                        extractInnertubeCommandHolder(bytes, as, ae, out);
                        return true;
                    });
                    break;
                default:
                    break;
            }
            return true;
        });
    }

    private static void extractPostAuthor(byte[] bytes, int start, int end, ExtractedItem out) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            if (field == 1) {
                addUnique(out.channelTexts, ProtoReader.readString(bytes, s, e));
            } else if (field == 3) {
                extractInnertubeCommandHolder(bytes, s, e, out);
            }
            return true;
        });
    }

    private static void extractInnertubeCommandHolder(byte[] bytes, int start, int end, ExtractedItem out) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (field == 169495254 && wire == ProtoReader.WIRE_LENGTH_DELIMITED) {
                extractInnertubeCommand(bytes, s, e, out, 0);
            }
            return true;
        });
    }

    private static void extractInnertubeCommand(byte[] bytes, int start, int end, ExtractedItem out, int depth) {
        if (depth > 3) {
            return;
        }
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            switch (field) {
                case 48687626: // BrowseEndpoint
                    extractBrowseEndpoint(bytes, s, e, out);
                    break;
                case 139608561: // ReelWatchEndpoint
                    extractReelWatchEndpoint(bytes, s, e, out);
                    break;
                case 200453700: // CommandWrapper -> 1
                    ProtoReader.visit(bytes, s, e, (wf, ww, ws, we) -> {
                        if (wf == 1 && ww == ProtoReader.WIRE_LENGTH_DELIMITED) {
                            extractInnertubeCommand(bytes, ws, we, out, depth + 1);
                        }
                        return true;
                    });
                    break;
                case 443434441: // ShowSheetCommand (collaborations)
                    ProtoReader.visitPath(bytes, s, e, new int[]{1, 1, 441573002, 4, 153515154, 172660663, 1, 168777401, 5, 413471385, 1, 489973921}, 0, (lf, lw, ls, le) -> {
                        ProtoReader.visit(bytes, ls, le, (f, w, cs, ce) -> {
                            if (w == ProtoReader.WIRE_LENGTH_DELIMITED && (f == 1 || f == 2)) {
                                extractAttributedText(bytes, cs, ce, out.channelTexts);
                            }
                            return true;
                        });
                        return true;
                    });
                    break;
                default:
                    break;
            }
            return true;
        });
    }

    private static void extractBrowseEndpoint(byte[] bytes, int start, int end, ExtractedItem out) {
        String[] id = {""};
        String[] handle = {""};
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            if (field == 2) {
                id[0] = ProtoReader.readString(bytes, s, e);
                addUnique(out.channelIds, id[0]);
            } else if (field == 4) {
                String canonical = ProtoReader.readString(bytes, s, e);
                if (canonical.startsWith("/@")) {
                    handle[0] = normalizeHandle(canonical.substring(1));
                    addUnique(out.channelHandles, handle[0]);
                }
            }
            return true;
        });
        if (!id[0].isEmpty()) {
            String guessName = out.channelTexts.isEmpty() ? "" : extractLeadingChannelName(out.channelTexts.get(0));
            recordChannel(id[0], handle[0], guessName);
        }
    }

    static void extractReelWatchEndpoint(byte[] bytes, int start, int end, ExtractedItem out) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (field == 11 && wire == ProtoReader.WIRE_LENGTH_DELIMITED) {
                String seqParams = ProtoReader.readString(bytes, s, e).replace("%3D", "=");
                if (!seqParams.isEmpty()) {
                    try {
                        byte[] decoded = Base64.decode(seqParams, Base64.URL_SAFE);
                        ProtoReader.visit(decoded, 0, decoded.length, (rf, rw, rs, re) -> {
                            if (rf == 23 && rw == ProtoReader.WIRE_LENGTH_DELIMITED) {
                                addUnique(out.channelIds, ProtoReader.readString(decoded, rs, re));
                            }
                            return true;
                        });
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }
            return true;
        });
    }

    private static void extractAttributedText(byte[] bytes, int start, int end, List<String> target) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (field == 1 && wire == ProtoReader.WIRE_LENGTH_DELIMITED) {
                addUnique(target, ProtoReader.readString(bytes, s, e));
            }
            return true;
        });
    }

    private static String normalizeHandle(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        if (!trimmed.startsWith("@")) {
            trimmed = "@" + trimmed;
        }
        return trimmed.toLowerCase(Locale.ROOT);
    }

    private static String extractLeadingChannelName(String byline) {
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

    private static void addUnique(List<String> list, String value) {
        if (value != null && !value.isEmpty() && !list.contains(value)) {
            list.add(value);
        }
    }
}
