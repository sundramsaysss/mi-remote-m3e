package com.m3e.miremote.ir;

import com.m3e.miremote.data.RemoteStore;

import java.util.UUID;

/**
 * Parses Flipper Zero `.ir` files (both `type: parsed` and `type: raw`)
 * into a ready-to-use Custom Remote inside RemoteStore!
 */
public class FlipperIrImporter {

    public static RemoteStore.SavedRemote parse(String remoteName, String room, String content) {
        if (content == null || content.trim().isEmpty()) return null;
        RemoteStore.SavedRemote remote = new RemoteStore.SavedRemote(
                UUID.randomUUID().toString(),
                remoteName == null || remoteName.trim().isEmpty() ? "Imported .ir Remote" : remoteName.trim(),
                "custom", "Flipper .ir", room == null ? "Living Room" : room, 0);

        String[] lines = content.replace("\r\n", "\n").split("\n");
        String curName = null, curType = null, curProto = null, curData = null;
        int curFreq = 38000;
        int curAddr = 0, curCmd = 0;

        for (int i = 0; i <= lines.length; i++) {
            String line = (i < lines.length) ? lines[i].trim() : "#";
            if (line.startsWith("#") || i == lines.length) {
                if (curName != null && curType != null) {
                    int tone = remote.customButtons.size() % 3;
                    if ("raw".equalsIgnoreCase(curType) && curData != null && !curData.isEmpty()) {
                        remote.customButtons.add(new RemoteStore.CustomButton(
                                curName, "PRONTO", 0, 0, "RAW:" + curFreq + ":" + curData, tone));
                    } else if ("parsed".equalsIgnoreCase(curType)) {
                        String p = mapProto(curProto);
                        remote.customButtons.add(new RemoteStore.CustomButton(
                                curName, p, curAddr, curCmd, "", tone));
                    }
                }
                curName = null; curType = null; curProto = null; curData = null;
                curFreq = 38000; curAddr = 0; curCmd = 0;
                continue;
            }
            int colon = line.indexOf(':');
            if (colon <= 0) continue;
            String k = line.substring(0, colon).trim().toLowerCase();
            String v = line.substring(colon + 1).trim();
            switch (k) {
                case "name": curName = v; break;
                case "type": curType = v; break;
                case "protocol": curProto = v; break;
                case "frequency":
                    try { curFreq = Integer.parseInt(v); } catch (Exception ignored) {}
                    break;
                case "data": curData = v; break;
                case "address": curAddr = parseFlipperHex(v); break;
                case "command": curCmd = parseFlipperHex(v); break;
            }
        }
        return remote.customButtons.isEmpty() ? null : remote;
    }

    private static int parseFlipperHex(String v) {
        // Flipper stores little-endian space-separated bytes, e.g. "04 00 00 00"
        String[] parts = v.trim().split("\\s+");
        int out = 0;
        for (int i = 0; i < Math.min(2, parts.length); i++) {
            try {
                out |= (Integer.parseInt(parts[i], 16) & 0xFF) << (i * 8);
            } catch (Exception ignored) {}
        }
        return out;
    }

    private static String mapProto(String p) {
        if (p == null) return IrEngine.PROTO_NEC;
        String u = p.toUpperCase();
        if (u.contains("NECEXT")) return IrEngine.PROTO_NEC_EXT;
        if (u.contains("SAMSUNG")) return IrEngine.PROTO_SAMSUNG32;
        if (u.contains("SIRC20")) return IrEngine.PROTO_SONY20;
        if (u.contains("SIRC15")) return IrEngine.PROTO_SONY15;
        if (u.contains("SIRC")) return IrEngine.PROTO_SONY12;
        if (u.contains("RC5")) return IrEngine.PROTO_RC5;
        if (u.contains("RC6")) return IrEngine.PROTO_RC6;
        if (u.contains("PANASONIC") || u.contains("KASEIKYO")) return IrEngine.PROTO_PANASONIC;
        if (u.contains("JVC")) return IrEngine.PROTO_JVC;
        return IrEngine.PROTO_NEC;
    }
}
