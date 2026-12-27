package app.paisen.ytfilter.extension.filter;

import android.util.Base64;

import java.util.List;

import app.paisen.ytfilter.extension.filter.ElementExtractor.ExtractedItem;

/**
 * Extracts YouTube Community Posts and Innertube command endpoints from Litho protobuf payloads.
 */
final class ElementCommandExtractor {

    private ElementCommandExtractor() {
    }

    static void extractPost(byte[] bytes, int start, int end, ExtractedItem out) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            if (field == 3) {
                ProtoReader.visit(bytes, s, e, (hf, hw, hs, he) -> {
                    if (hf == 2 && hw == ProtoReader.WIRE_LENGTH_DELIMITED) {
                        extractPostAuthor(bytes, hs, he, out);
                    }
                    return true;
                });
            } else if (field == 4) {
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

    static void extractVideoPostData(byte[] bytes, int start, int end, ExtractedItem out) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            if (field == 1) {
                extractPost(bytes, s, e, out);
            } else if (field == 6) {
                ProtoReader.visit(bytes, s, e, (af, aw, as, ae) -> {
                    if (af == 1 && aw == ProtoReader.WIRE_LENGTH_DELIMITED) {
                        ElementExtractor.extractVideoData(bytes, as, ae, out);
                    }
                    return true;
                });
            }
            return true;
        });
    }

    static void extractPollPostData(byte[] bytes, int start, int end, ExtractedItem out) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            if (field == 1) {
                extractPost(bytes, s, e, out);
            } else if (field == 6) {
                ProtoReader.visitPath(bytes, s, e, new int[]{1768, 1, 1767, 1}, 0, (of, ow, os, oe) -> {
                    if (ow == ProtoReader.WIRE_LENGTH_DELIMITED) {
                        ElementExtractor.addUnique(out.titles, ProtoReader.readString(bytes, os, oe));
                    }
                    return true;
                });
            }
            return true;
        });
    }

    static void extractShelfPost(byte[] bytes, int start, int end, ExtractedItem out) {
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

    static void extractSharedPost(byte[] bytes, int start, int end, ExtractedItem out, int depth) {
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
                        ElementExtractor.extractElement(bytes, es, ee, out, depth + 1);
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
                ElementExtractor.addUnique(out.channelTexts, ProtoReader.readString(bytes, s, e));
            } else if (field == 3) {
                extractInnertubeCommandHolder(bytes, s, e, out);
            }
            return true;
        });
    }

    static void extractInnertubeCommandHolder(byte[] bytes, int start, int end, ExtractedItem out) {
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
                case 48687626:
                    extractBrowseEndpoint(bytes, s, e, out);
                    break;
                case 139608561:
                    extractReelWatchEndpoint(bytes, s, e, out);
                    break;
                case 200453700:
                    ProtoReader.visit(bytes, s, e, (wf, ww, ws, we) -> {
                        if (wf == 1 && ww == ProtoReader.WIRE_LENGTH_DELIMITED) {
                            extractInnertubeCommand(bytes, ws, we, out, depth + 1);
                        }
                        return true;
                    });
                    break;
                case 443434441:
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
                ElementExtractor.addUnique(out.channelIds, id[0]);
            } else if (field == 4) {
                String canonical = ProtoReader.readString(bytes, s, e);
                if (canonical.startsWith("/@")) {
                    handle[0] = ElementExtractor.normalizeHandle(canonical.substring(1));
                    ElementExtractor.addUnique(out.channelHandles, handle[0]);
                }
            }
            return true;
        });
        if (!id[0].isEmpty()) {
            String guessName = out.channelTexts.isEmpty()
                    ? ""
                    : ElementExtractor.extractLeadingChannelName(out.channelTexts.get(0));
            ElementExtractor.recordChannel(id[0], handle[0], guessName);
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
                                ElementExtractor.addUnique(out.channelIds, ProtoReader.readString(decoded, rs, re));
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

    static void extractAttributedText(byte[] bytes, int start, int end, List<String> target) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (field == 1 && wire == ProtoReader.WIRE_LENGTH_DELIMITED) {
                ElementExtractor.addUnique(target, ProtoReader.readString(bytes, s, e));
            }
            return true;
        });
    }
}
