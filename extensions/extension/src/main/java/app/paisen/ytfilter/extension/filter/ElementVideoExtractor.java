package app.paisen.ytfilter.extension.filter;

import app.paisen.ytfilter.extension.filter.ElementExtractor.ExtractedItem;

/**
 * Extracts video, lockup, Shorts lockup, and compact channel metadata from Litho protobuf payloads.
 */
final class ElementVideoExtractor {

    private ElementVideoExtractor() {
    }

    static void extractVideoData(byte[] bytes, int start, int end, ExtractedItem out) {
        String[] liveChannelId = {""};
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            switch (field) {
                case 2:
                    ProtoReader.visit(bytes, s, e, (mf, mw, ms, me) -> {
                        if (mw != ProtoReader.WIRE_LENGTH_DELIMITED) {
                            return true;
                        }
                        if (mf == 1) {
                            ElementExtractor.addUnique(out.titles, ProtoReader.readString(bytes, ms, me));
                        } else if (mf == 3) {
                            ElementExtractor.addUnique(out.channelTexts, ProtoReader.readString(bytes, ms, me));
                        }
                        return true;
                    });
                    break;
                case 3:
                    ProtoReader.visit(bytes, s, e, (af, aw, as, ae) -> {
                        if (af == 5 && aw == ProtoReader.WIRE_LENGTH_DELIMITED) {
                            ElementCommandExtractor.extractInnertubeCommandHolder(bytes, as, ae, out);
                        }
                        return true;
                    });
                    break;
                case 9:
                    liveChannelId[0] = ProtoReader.readString(bytes, s, e);
                    ElementExtractor.addUnique(out.channelIds, liveChannelId[0]);
                    break;
                case 21:
                    ProtoReader.visit(bytes, s, e, (lf, lw, ls, le) -> {
                        if (lf == 8178 && lw == ProtoReader.WIRE_LENGTH_DELIMITED) {
                            extractLockupMetadata(bytes, ls, le, out);
                        }
                        return true;
                    });
                    break;
                case 23:
                case 24:
                    extractLockupImage(bytes, s, e, out);
                    break;
                default:
                    break;
            }
            return true;
        });
        if (!liveChannelId[0].isEmpty() && !out.channelTexts.isEmpty()) {
            ElementExtractor.recordChannel(
                    liveChannelId[0],
                    "",
                    ElementExtractor.extractLeadingChannelName(out.channelTexts.get(0))
            );
        }
        ElementExtractor.recordFromExtracted(out);
    }

    static void extractLockupMetadata(byte[] bytes, int start, int end, ExtractedItem out) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            if (field == 1) {
                ElementCommandExtractor.extractAttributedText(bytes, s, e, out.titles);
            } else if (field == 2) {
                extractLockupImage(bytes, s, e, out);
            } else if (field == 3) {
                ProtoReader.visitPath(bytes, s, e, new int[]{514549827, 1, 1, 2, 1}, 0, (pf, pw, ps, pe) -> {
                    if (pw == ProtoReader.WIRE_LENGTH_DELIMITED) {
                        ElementExtractor.addUnique(out.channelTexts, ProtoReader.readString(bytes, ps, pe));
                    }
                    return true;
                });
            }
            return true;
        });
        ElementExtractor.recordFromExtracted(out);
    }

    private static void extractLockupImage(byte[] bytes, int start, int end, ExtractedItem out) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire == ProtoReader.WIRE_LENGTH_DELIMITED && (field == 1105 || field == 513888437)) {
                ProtoReader.visitPath(bytes, s, e, new int[]{997, 3, 3}, 0, (cf, cw, cs, ce) -> {
                    ElementCommandExtractor.extractInnertubeCommandHolder(bytes, cs, ce, out);
                    return true;
                });
            }
            return true;
        });
    }

    static void extractShortsLockup(byte[] bytes, int start, int end, ExtractedItem out) {
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            if (field == 6) {
                ElementCommandExtractor.extractInnertubeCommandHolder(bytes, s, e, out);
            } else if (field == 22) {
                ProtoReader.visit(bytes, s, e, (tf, tw, ts, te) -> {
                    if (tf == 1 && tw == ProtoReader.WIRE_LENGTH_DELIMITED) {
                        ElementCommandExtractor.extractAttributedText(bytes, ts, te, out.titles);
                    }
                    return true;
                });
            } else if (field == 23) {
                ProtoReader.visit(bytes, s, e, (mf, mw, ms, me) -> {
                    if (mw != ProtoReader.WIRE_LENGTH_DELIMITED) {
                        return true;
                    }
                    if (mf == 1) {
                        ElementCommandExtractor.extractAttributedText(bytes, ms, me, out.channelTexts);
                    } else if (mf == 3) {
                        ProtoReader.visitPath(bytes, ms, me, new int[]{437811886, 5}, 0, (af, aw, as, ae) -> {
                            ElementCommandExtractor.extractInnertubeCommandHolder(bytes, as, ae, out);
                            return true;
                        });
                    }
                    return true;
                });
            }
            return true;
        });
    }

    static void extractCompactChannelData(byte[] bytes, int start, int end, ExtractedItem out) {
        String[] name = {""};
        String[] handle = {""};
        ProtoReader.visit(bytes, start, end, (field, wire, s, e) -> {
            if (wire != ProtoReader.WIRE_LENGTH_DELIMITED) {
                return true;
            }
            if (field == 2) {
                name[0] = ProtoReader.readString(bytes, s, e);
                ElementExtractor.addUnique(out.channelTexts, name[0]);
            } else if (field == 5) {
                ElementCommandExtractor.extractInnertubeCommandHolder(bytes, s, e, out);
            } else if (field == 10) {
                handle[0] = ElementExtractor.normalizeHandle(ProtoReader.readString(bytes, s, e));
                ElementExtractor.addUnique(out.channelHandles, handle[0]);
            }
            return true;
        });
        for (String id : out.channelIds) {
            ElementExtractor.recordChannel(id, handle[0], name[0]);
        }
    }
}
