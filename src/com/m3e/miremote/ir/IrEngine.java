package com.m3e.miremote.ir;

import android.content.Context;
import android.hardware.ConsumerIrManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Hardware IR blaster driver using Android's ConsumerIrManager.
 * Multi-protocol encoder: NEC, NECext, Samsung32, Sony SIRC (12/15/20), RC5, RC6, Panasonic, JVC,
 * Pronto Hex (0000...), Flipper RAW pulses (RAW:freq:p1 p2...),
 * and 12+ Midea/Coolix + 12+ major global AC protocols (Gree, LG28, Samsung, Daikin,
 * Mitsubishi, Panasonic, Haier, Hitachi, Whirlpool, Kelon/Hisense, AUX, Toshiba, Carrier64)!
 */
public class IrEngine {
    public static class Signal {
        public final int freqHz;
        public final int[] pattern;

        public Signal(int freqHz, int[] pattern) {
            this.freqHz = freqHz;
            this.pattern = pattern;
        }
    }

    public static final String PROTO_NEC = "NEC";
    public static final String PROTO_NEC_EXT = "NECext";
    public static final String PROTO_SAMSUNG32 = "SAMSUNG32";
    public static final String PROTO_SONY12 = "SONY12";
    public static final String PROTO_SONY15 = "SONY15";
    public static final String PROTO_SONY20 = "SONY20";
    public static final String PROTO_RC5 = "RC5";
    public static final String PROTO_RC6 = "RC6";
    public static final String PROTO_PANASONIC = "PANASONIC";
    public static final String PROTO_JVC = "JVC";
    public static final String PROTO_PRONTO = "PRONTO";

    private static final int[] MIDEA_TEMP_MAP = {
            0x0, 0x1, 0x3, 0x2, 0x6, 0x7, 0x5, 0x4, 0xC, 0xD, 0x9, 0x8, 0xA, 0xB // 17..30°C
    };

    private final ConsumerIrManager irManager;
    private int rc5Toggle = 0;

    // Dedicated background thread so ConsumerIrManager.transmit() NEVER blocks the UI thread!
    private static final ThreadPoolExecutor IR_EXECUTOR = new ThreadPoolExecutor(
            1, 1, 30L, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(4),
            r -> {
                Thread t = new Thread(r, "IR-TX");
                t.setPriority(Thread.MAX_PRIORITY - 1);
                t.setDaemon(true);
                return t;
            },
            new ThreadPoolExecutor.DiscardOldestPolicy()
    );

    public IrEngine(Context ctx) {
        ConsumerIrManager m = null;
        try { m = (ConsumerIrManager) ctx.getSystemService(Context.CONSUMER_IR_SERVICE); } catch (Throwable ignored) {}
        this.irManager = m;
    }

    public boolean hasEmitter() {
        try { return irManager != null && irManager.hasIrEmitter(); } catch (Throwable t) { return false; }
    }

    public String carrierSummary() {
        if (!hasEmitter()) return "No IR emitter detected (preview mode)";
        try {
            ConsumerIrManager.CarrierFrequencyRange[] ranges = irManager.getCarrierFrequencies();
            if (ranges == null || ranges.length == 0) return "IR emitter active";
            StringBuilder sb = new StringBuilder("Hardware IR ready · ");
            for (int i = 0; i < ranges.length; i++) {
                if (i > 0) sb.append(", ");
                int lo = Math.round(ranges[i].getMinFrequency() / 1000f);
                int hi = Math.round(ranges[i].getMaxFrequency() / 1000f);
                sb.append(lo == hi ? lo + " kHz" : lo + "–" + hi + " kHz");
            }
            return sb.toString();
        } catch (Throwable t) {
            return "IR emitter active";
        }
    }

    public boolean transmit(Signal sig) {
        if (sig == null || sig.pattern == null || sig.pattern.length == 0 || !hasEmitter()) return false;
        final ConsumerIrManager mgr = irManager;
        IR_EXECUTOR.execute(() -> {
            try {
                mgr.transmit(sig.freqHz, sig.pattern);
            } catch (Throwable ignored) {}
        });
        return true;
    }

    public boolean sendCommand(String proto, int addr, int cmd) { return transmit(encode(proto, addr, cmd)); }

    public boolean sendProntoOrRaw(String data) {
        if (data == null) return false;
        if (data.startsWith("RAW:")) {
            return transmit(decodeRawString(data));
        }
        return transmit(decodePronto(data));
    }

    public static Signal decodeRawString(String s) {
        // Format: RAW:38000:9000 4500 560 560 ...
        try {
            String[] parts = s.split(":", 3);
            if (parts.length < 3) return null;
            int freq = Integer.parseInt(parts[1].trim());
            String[] toks = parts[2].trim().split("\\s+");
            if (toks.length < 2) return null;
            int[] pat = new int[toks.length % 2 == 0 ? toks.length : toks.length + 1];
            for (int i = 0; i < toks.length; i++) pat[i] = Math.max(20, Integer.parseInt(toks[i]));
            if (toks.length % 2 == 1) pat[toks.length] = 40000;
            return new Signal(freq, pat);
        } catch (Exception e) { return null; }
    }

    public boolean sendAcByProtocol(String protoId, String brand, boolean powerOn, int tempC,
                                    int modeIdx, int fanIdx, boolean swing, boolean hSwing,
                                    int dirIdx, boolean turbo, boolean eco, boolean sleep,
                                    boolean fresh, boolean ledOff) {
        Signal sig = encodeAcByProtocol(protoId, brand, powerOn, tempC, modeIdx, fanIdx,
                swing, hSwing, dirIdx, turbo, eco, sleep, fresh, ledOff);
        return transmit(sig);
    }

    public boolean sendMideaSpecial(String protoId, String feature) {
        int header = 0xB5;
        int b1 = 0xF5;
        int b2;
        switch (feature) {
            case "LED":     b2 = 0xA5; break;
            case "TURBO":   b2 = 0xA2; break;
            case "CLEAN":   b2 = 0xAA; break;
            case "FRESH":   b2 = 0xA4; break;
            case "BREEZE":  b2 = 0xA6; break;
            case "HSWING":  b2 = 0xB2; break;
            case "ECO":     b2 = 0xB1; break;
            case "QUIET":   b2 = 0xB7; break;
            case "FOLLOW":  b2 = 0xB0; break;
            case "SLEEP":   header = 0xB2; b1 = 0xE0; b2 = 0x03; break;
            case "DIR":     header = 0xB2; b1 = 0x0F; b2 = 0xE0; break;
            case "SWING":
            default:        header = 0xB2; b1 = 0x6B; b2 = 0xE0; break;
        }
        if ("MIDEA48_B9".equals(protoId) && header == 0xB2) header = 0xB9;
        else if ("MIDEA48_B7".equals(protoId) && header == 0xB2) header = 0xB7;
        else if ("MIDEA48_A1".equals(protoId) && header == 0xB2) header = 0xA1;
        return transmit(encodeMideaFrameCustom(header, b1, b2, 4500, 4500, true, 2));
    }

    public static Signal encodeAcByProtocol(String protoId, String brand, boolean powerOn, int tempC,
                                            int modeIdx, int fanIdx, boolean swing, boolean hSwing,
                                            int dirIdx, boolean turbo, boolean eco, boolean sleep,
                                            boolean fresh, boolean ledOff) {
        if (protoId == null) protoId = "MIDEA48";
        switch (protoId) {
            case "MIDEA48":       return encodeMideaVariant(0xB2, powerOn, tempC, modeIdx, fanIdx, 4500, 4500, true, 2, false);
            case "MIDEA48_B9":    return encodeMideaVariant(0xB9, powerOn, tempC, modeIdx, fanIdx, 4500, 4500, true, 2, false);
            case "MIDEA48_B7":    return encodeMideaVariant(0xB7, powerOn, tempC, modeIdx, fanIdx, 4500, 4500, true, 2, false);
            case "MIDEA48_A1":    return encodeMideaVariant(0xA1, powerOn, tempC, modeIdx, fanIdx, 4500, 4500, true, 2, false);
            case "MIDEA48_LSB":   return encodeMideaVariant(0xB2, powerOn, tempC, modeIdx, fanIdx, 4500, 4500, false, 2, false);
            case "MIDEA24":       return encodeMidea24(powerOn, tempC, modeIdx, fanIdx);
            case "MIDEA48_1X":    return encodeMideaVariant(0xB2, powerOn, tempC, modeIdx, fanIdx, 4500, 4500, true, 1, false);
            case "MIDEA48_9000":  return encodeMideaVariant(0xB2, powerOn, tempC, modeIdx, fanIdx, 9000, 4500, true, 2, false);
            case "MIDEA_RG10":    return encodeMideaVariant(0xB2, powerOn, tempC, modeIdx, fanIdx, 4500, 4500, true, 2, true);
            case "COOLIX_M2":     return encodeMideaVariant(0xB2, powerOn, tempC, (modeIdx + 1) % 5, fanIdx, 4700, 4500, true, 2, false);
            case "CARRIER64":     return encodeCarrier64(powerOn, tempC, modeIdx, fanIdx);
            case "TOSHIBA_AC":    return encodeToshibaAc(powerOn, tempC, modeIdx, fanIdx);
            case "GREE67_YAW":    return encodeGreeAc(powerOn, tempC, modeIdx, fanIdx, swing, turbo, sleep, ledOff, 0x50);
            case "GREE67_YAN":    return encodeGreeAc(powerOn, tempC, modeIdx, fanIdx, swing, turbo, sleep, ledOff, 0x70);
            case "LG28":          return encodeLg28Ac(powerOn, tempC, modeIdx, fanIdx, swing);
            case "SAMSUNG_AC":    return encodeSamsungAc(powerOn, tempC, modeIdx, fanIdx, swing);
            case "DAIKIN_AC":     return encodeDaikinAc(powerOn, tempC, modeIdx, fanIdx, swing);
            case "MITSUBISHI_AC": return encodeMitsubishiAc(powerOn, tempC, modeIdx, fanIdx, swing);
            case "PANASONIC_AC":  return encodePanasonicAc(powerOn, tempC, modeIdx, fanIdx, swing);
            case "HAIER_AC":      return encodeGenericByteAc(0xA6, 38000, 3000, 3000, 13, powerOn, tempC, modeIdx, fanIdx, swing);
            case "HITACHI_AC":    return encodeGenericByteAc(0x01, 38000, 3300, 1700, 13, powerOn, tempC, modeIdx, fanIdx, swing);
            case "WHIRLPOOL_AC":  return encodeGenericByteAc(0x83, 38000, 8950, 4480, 12, powerOn, tempC, modeIdx, fanIdx, swing);
            case "KELON_AC":      return encodeGenericByteAc(0x83, 38000, 9000, 4500, 6, powerOn, tempC, modeIdx, fanIdx, swing);
            case "AUX_AC":        return encodeGenericByteAc(0xC3, 38000, 9000, 4500, 13, powerOn, tempC, modeIdx, fanIdx, swing);
            case "AC_STD":
            default:
                return encodeGenericByteAc(brand == null ? 0x01 : (Math.abs(brand.hashCode()) & 0x7F),
                        38000, 4400, 4400, 6, powerOn, tempC, modeIdx, fanIdx, swing);
        }
    }

    // ---- Midea / Coolix 48-bit family ----
    public static Signal encodeMideaVariant(int header, boolean powerOn, int tempC, int modeIdx, int fanIdx,
                                            int hdrMark, int hdrSpace, boolean msbFirst, int repeats, boolean altTemp) {
        if (!powerOn) return encodeMideaFrameCustom(header, 0x7B, 0xE0, hdrMark, hdrSpace, msbFirst, repeats);
        int clamped = Math.max(17, Math.min(30, tempC));
        int tCode = altTemp ? ((clamped - 16) & 0x0F) : MIDEA_TEMP_MAP[clamped - 17];
        int fanCode = fanIdx == 1 ? 0x90 : fanIdx == 2 ? 0x50 : fanIdx == 3 ? 0x30 : 0xB0;
        int modeBits = modeIdx == 0 ? 0x08 : modeIdx == 2 ? 0x04 : modeIdx == 3 ? 0x04 : modeIdx == 4 ? 0x0C : 0x00;
        if (modeIdx == 3) fanCode = 0x10;
        int b1 = (fanCode & 0xF0) | 0x0F;
        int b2 = ((tCode & 0x0F) << 4) | (modeBits & 0x0F);
        return encodeMideaFrameCustom(header, b1, b2, hdrMark, hdrSpace, msbFirst, repeats);
    }

    public static Signal encodeMideaFrameCustom(int b0, int b1, int b2, int hdrMark, int hdrSpace, boolean msbFirst, int repeats) {
        int[] bytes = {b0 & 0xFF, (~b0) & 0xFF, b1 & 0xFF, (~b1) & 0xFF, b2 & 0xFF, (~b2) & 0xFF};
        List<Integer> p = new ArrayList<>(repeats * 102);
        for (int rep = 0; rep < repeats; rep++) {
            p.add(hdrMark); p.add(hdrSpace);
            for (int b : bytes) {
                for (int k = 0; k < 8; k++) {
                    int bit = msbFirst ? ((b >> (7 - k)) & 1) : ((b >> k) & 1);
                    p.add(560); p.add(bit == 1 ? 1680 : 560);
                }
            }
            p.add(560); p.add(rep < repeats - 1 ? 5200 : 12000);
        }
        return new Signal(38000, toArr(p));
    }

    public static Signal encodeMidea24(boolean powerOn, int tempC, int modeIdx, int fanIdx) {
        int b0 = 0xB2;
        int b1 = powerOn ? ((fanIdx == 1 ? 0x90 : fanIdx == 2 ? 0x50 : fanIdx == 3 ? 0x30 : 0xB0) | 0x0F) : 0x7B;
        int tCode = MIDEA_TEMP_MAP[Math.max(17, Math.min(30, tempC)) - 17];
        int b2 = powerOn ? ((tCode << 4) | (modeIdx == 4 ? 0x0C : modeIdx == 0 ? 0x08 : modeIdx == 2 ? 0x04 : 0x00)) : 0xE0;
        List<Integer> p = new ArrayList<>(60);
        p.add(4500); p.add(4500);
        for (int b : new int[]{b0, b1, b2}) {
            for (int i = 7; i >= 0; i--) { p.add(560); p.add(((b >> i) & 1) == 1 ? 1680 : 560); }
        }
        p.add(560); p.add(40000);
        return new Signal(38000, toArr(p));
    }

    // Backward-compat helpers used by tests
    public static Signal encodeMideaAc(boolean powerOn, int tempC, int modeIdx, int fanIdx) {
        return encodeMideaVariant(0xB2, powerOn, tempC, modeIdx, fanIdx, 4500, 4500, true, 2, false);
    }

    // ---- Carrier 64-bit AC ----
    public static Signal encodeCarrier64(boolean powerOn, int tempC, int modeIdx, int fanIdx) {
        int t = Math.max(17, Math.min(30, tempC)) - 17;
        int[] bytes = {0x4D, 0xB2, powerOn ? 0xFD : 0x7B, powerOn ? 0x02 : 0x84, (t << 4) | (modeIdx & 0x0F), (fanIdx & 0x0F), 0x00, 0x00};
        bytes[6] = (bytes[0] + bytes[2] + bytes[4] + bytes[5]) & 0xFF;
        bytes[7] = (~bytes[6]) & 0xFF;
        return pulseDistance(38000, 4800, 4800, 560, 1680, 560, bytes, true);
    }

    // ---- Toshiba AC 72-bit ----
    public static Signal encodeToshibaAc(boolean powerOn, int tempC, int modeIdx, int fanIdx) {
        int t = Math.max(17, Math.min(30, tempC)) - 17;
        int[] bytes = {0xF2, 0x0D, 0x03, 0xFC, 0x01, (t << 4) & 0xF0, (powerOn ? (modeIdx & 0x03) : 0x07) | ((fanIdx & 0x07) << 5), 0x00, 0x00};
        int sum = 0; for (int i = 0; i < 8; i++) sum ^= bytes[i];
        bytes[8] = sum & 0xFF;
        return pulseDistance(38000, 4400, 4300, 540, 1620, 540, bytes, true);
    }

    // ---- Gree 67-bit (YAW1F / YAN1F) ----
    public static Signal encodeGreeAc(boolean powerOn, int tempC, int modeIdx, int fanIdx,
                                      boolean swing, boolean turbo, boolean sleep, boolean ledOff, int b3Marker) {
        int t = Math.max(16, Math.min(30, tempC)) - 16;
        int b0 = (modeIdx & 0x07) | (powerOn ? 0x08 : 0x00) | ((Math.min(3, fanIdx) & 0x03) << 4) | (swing ? 0x40 : 0x00) | (sleep ? 0x80 : 0x00);
        int b1 = t & 0x0F;
        int b2 = (turbo ? 0x10 : 0x00) | (ledOff ? 0x00 : 0x20);
        int b3 = b3Marker;
        int b4 = swing ? 0x01 : 0x00, b5 = 0x20, b6 = 0x00;
        int chk = (((b0 & 0x0F) + (b1 & 0x0F) + (b2 & 0x0F) + (b3 & 0x0F) + ((b4 & 0xF0) >> 4) + ((b5 & 0xF0) >> 4) + ((b6 & 0xF0) >> 4) + 10) & 0x0F);
        int b7 = chk << 4;
        List<Integer> p = new ArrayList<>(140);
        p.add(9000); p.add(4500);
        for (int b : new int[]{b0, b1, b2, b3})
            for (int i = 0; i < 8; i++) { p.add(620); p.add(((b >> i) & 1) == 1 ? 1640 : 540); }
        p.add(620); p.add(540); p.add(620); p.add(1640); p.add(620); p.add(540); p.add(620); p.add(20000);
        for (int b : new int[]{b4, b5, b6, b7})
            for (int i = 0; i < 8; i++) { p.add(620); p.add(((b >> i) & 1) == 1 ? 1640 : 540); }
        p.add(620); p.add(12000);
        return new Signal(38000, toArr(p));
    }

    // ---- LG 28-bit AC (0x88 prefix, 38 kHz) ----
    public static Signal encodeLg28Ac(boolean powerOn, int tempC, int modeIdx, int fanIdx, boolean swing) {
        int val;
        if (!powerOn) {
            val = 0x88C0051;
        } else {
            int t = Math.max(18, Math.min(30, tempC)) - 15;
            int m = modeIdx == 0 ? 3 : modeIdx == 1 ? 0 : modeIdx == 2 ? 1 : modeIdx == 3 ? 2 : 4;
            int f = fanIdx == 1 ? 0 : fanIdx == 2 ? 2 : fanIdx == 3 ? 4 : 5;
            int payload = (0x88 << 20) | ((m & 0x0F) << 12) | ((t & 0x0F) << 8) | ((f & 0x0F) << 4);
            int chk = 0;
            for (int i = 1; i <= 4; i++) chk += (payload >> (i * 4)) & 0x0F;
            val = payload | (chk & 0x0F);
        }
        List<Integer> p = new ArrayList<>(60);
        p.add(8400); p.add(4200);
        for (int i = 27; i >= 0; i--) { p.add(550); p.add(((val >> i) & 1) == 1 ? 1550 : 550); }
        p.add(550); p.add(40000);
        return new Signal(38000, toArr(p));
    }

    // ---- Samsung AC (112-bit frame, 38 kHz) ----
    public static Signal encodeSamsungAc(boolean powerOn, int tempC, int modeIdx, int fanIdx, boolean swing) {
        int t = Math.max(16, Math.min(30, tempC)) - 16;
        int[] bytes = {0x02, 0x92, 0x0F, 0x00, 0x00, 0x00, powerOn ? 0xF0 : 0xC0,
                0x01, 0x02, (t << 4) | (modeIdx & 0x0F), (fanIdx & 0x07) | (swing ? 0x20 : 0), 0x00, 0x00, 0x70};
        return pulseDistance(38000, 3000, 9000, 500, 1500, 500, bytes, false);
    }

    // ---- Daikin AC (shortened state frame, 38 kHz) ----
    public static Signal encodeDaikinAc(boolean powerOn, int tempC, int modeIdx, int fanIdx, boolean swing) {
        int t = Math.max(16, Math.min(30, tempC)) * 2;
        int[] bytes = {0x11, 0xDA, 0x27, 0x00, 0x00, (modeIdx << 4) | (powerOn ? 1 : 0), t, 0x00,
                (fanIdx == 0 ? 0xA0 : (fanIdx + 2) << 4) | (swing ? 0x0F : 0x00), 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        int sum = 0; for (int i = 0; i < 15; i++) sum += bytes[i];
        bytes[15] = sum & 0xFF;
        return pulseDistance(38000, 3400, 1750, 460, 1300, 430, bytes, false);
    }

    // ---- Mitsubishi AC (144-bit frame, 38 kHz) ----
    public static Signal encodeMitsubishiAc(boolean powerOn, int tempC, int modeIdx, int fanIdx, boolean swing) {
        int t = Math.max(16, Math.min(31, tempC)) - 16;
        int[] bytes = {0x23, 0xCB, 0x26, 0x01, 0x00, powerOn ? 0x20 : 0x00, modeIdx == 1 ? 0x18 : modeIdx == 4 ? 0x08 : 0x10,
                t & 0x0F, 0x30, (fanIdx & 0x07) | (swing ? 0x38 : 0), 0, 0, 0, 0, 0, 0, 0, 0};
        int sum = 0; for (int i = 0; i < 17; i++) sum += bytes[i];
        bytes[17] = sum & 0xFF;
        return pulseDistance(38000, 3400, 1750, 450, 1300, 420, bytes, false);
    }

    // ---- Panasonic AC (64-bit frame, 36.7 kHz) ----
    public static Signal encodePanasonicAc(boolean powerOn, int tempC, int modeIdx, int fanIdx, boolean swing) {
        int t = Math.max(16, Math.min(30, tempC)) * 2;
        int[] bytes = {0x02, 0x20, 0xE0, 0x04, 0x00, (modeIdx << 4) | (powerOn ? 1 : 0), t, 0x00};
        return pulseDistance(36700, 3500, 1750, 435, 1300, 435, bytes, false);
    }

    private static Signal encodeGenericByteAc(int header, int freq, int hdrM, int hdrS, int len,
                                              boolean powerOn, int tempC, int modeIdx, int fanIdx, boolean swing) {
        int[] bytes = new int[len];
        bytes[0] = header & 0xFF;
        if (len > 1) bytes[1] = (~bytes[0]) & 0xFF;
        if (len > 2) bytes[2] = (powerOn ? 0x80 : 0x00) | ((modeIdx & 0x07) << 4) | (fanIdx & 0x07) | (swing ? 0x08 : 0);
        if (len > 3) bytes[3] = (Math.max(16, Math.min(30, tempC)) - 16) & 0x0F;
        int sum = 0; for (int i = 0; i < len - 1; i++) sum += bytes[i];
        bytes[len - 1] = sum & 0xFF;
        return pulseDistance(freq, hdrM, hdrS, 540, 1620, 540, bytes, false);
    }

    private static Signal pulseDistance(int freq, int hdrM, int hdrS, int bitM, int oneS, int zeroS, int[] bytes, boolean msbFirst) {
        List<Integer> p = new ArrayList<>(bytes.length * 16 + 4);
        p.add(hdrM); p.add(hdrS);
        for (int b : bytes) {
            for (int k = 0; k < 8; k++) {
                int bit = msbFirst ? ((b >> (7 - k)) & 1) : ((b >> k) & 1);
                p.add(bitM); p.add(bit == 1 ? oneS : zeroS);
            }
        }
        p.add(bitM); p.add(10000);
        return new Signal(freq, toArr(p));
    }

    // ---- Standard AV / TV / STB Protocols ----
    public Signal encode(String proto, int addr, int cmd) {
        if (proto == null) proto = PROTO_NEC;
        switch (proto) {
            case PROTO_NEC_EXT: return encodeNecExt(addr, cmd);
            case PROTO_SAMSUNG32: return encodeSamsung32(addr, cmd);
            case PROTO_SONY12: return encodeSony(addr, cmd, 12);
            case PROTO_SONY15: return encodeSony(addr, cmd, 15);
            case PROTO_SONY20: return encodeSony(addr, cmd, 20);
            case PROTO_RC5: return encodeRc5(addr, cmd);
            case PROTO_RC6: return encodeRc6(addr, cmd);
            case PROTO_PANASONIC: return encodePanasonic(addr, cmd);
            case PROTO_JVC: return encodeJvc(addr, cmd);
            case PROTO_NEC:
            default: return encodeNec(addr, cmd);
        }
    }

    public static Signal encodeNec(int addr, int cmd) {
        int a = addr & 0xFF, c = cmd & 0xFF;
        return pulseDistance(38000, 9000, 4500, 560, 1690, 560, new int[]{a, (~a)&0xFF, c, (~c)&0xFF}, false);
    }

    public static Signal encodeNecExt(int addr16, int cmd) {
        int lo = addr16 & 0xFF, hi = (addr16 >> 8) & 0xFF, c = cmd & 0xFF;
        return pulseDistance(38000, 9000, 4500, 560, 1690, 560, new int[]{lo, hi, c, (~c)&0xFF}, false);
    }

    public static Signal encodeSamsung32(int addr, int cmd) {
        int a = addr & 0xFF, c = cmd & 0xFF;
        return pulseDistance(38000, 4500, 4500, 560, 1690, 560, new int[]{a, a, c, (~c)&0xFF}, false);
    }

    public static Signal encodeSony(int addr, int cmd, int bits) {
        int cmdBits = 7, addrBits = bits - cmdBits;
        List<Integer> p = new ArrayList<>(bits * 6 + 6);
        for (int rep = 0; rep < 3; rep++) {
            int fl = 3000;
            p.add(2400); p.add(600);
            for (int i = 0; i < cmdBits; i++) { int m = ((cmd >> i) & 1) == 1 ? 1200 : 600; p.add(m); p.add(600); fl += m + 600; }
            for (int i = 0; i < addrBits; i++) { int m = ((addr >> i) & 1) == 1 ? 1200 : 600; p.add(m); p.add(600); fl += m + 600; }
            p.set(p.size() - 1, Math.max(10000, 45000 - fl));
        }
        return new Signal(40000, toArr(p));
    }

    public Signal encodeRc5(int addr, int cmd) {
        rc5Toggle ^= 1;
        int data = (1 << 13) | ((cmd >= 64 ? 0 : 1) << 12) | (rc5Toggle << 11) | ((addr & 0x1F) << 6) | (cmd & 0x3F);
        List<Integer> p = new ArrayList<>(32);
        boolean curMark = false; int curDur = 0;
        for (int i = 13; i >= 0; i--) {
            boolean bit = ((data >> i) & 1) == 1;
            for (boolean h : (bit ? new boolean[]{false, true} : new boolean[]{true, false})) {
                if (p.isEmpty() && !h) continue;
                if (curDur == 0) { curMark = h; curDur = 889; }
                else if (h == curMark) curDur += 889;
                else { p.add(curDur); curMark = h; curDur = 889; }
            }
        }
        if (curDur > 0) p.add(curDur);
        if (p.size() % 2 == 1) p.add(40000);
        return new Signal(36000, toArr(p));
    }

    public Signal encodeRc6(int addr, int cmd) {
        rc5Toggle ^= 1;
        List<Integer> p = new ArrayList<>(48);
        p.add(2666); p.add(889);
        int payload = ((addr & 0xFF) << 8) | (cmd & 0xFF);
        int header = (1 << 4) | (rc5Toggle & 1);
        for (int i = 4; i >= 0; i--) { boolean b = ((header >> i) & 1) == 1; p.add(b ? 889 : 444); p.add(b ? 444 : 889); }
        for (int i = 15; i >= 0; i--) { boolean b = ((payload >> i) & 1) == 1; p.add(b ? 444 : 889); p.add(b ? 889 : 444); }
        p.add(444); p.add(40000);
        return new Signal(36000, toArr(p));
    }

    public static Signal encodePanasonic(int addr16, int cmd) {
        int b2 = addr16 & 0xFF, b3 = (addr16 >> 8) & 0xFF, b4 = cmd & 0xFF;
        return pulseDistance(36700, 3456, 1728, 432, 1296, 432, new int[]{0x02, 0x20, b2, b3, b4, b2 ^ b3 ^ b4}, false);
    }

    public static Signal encodeJvc(int addr, int cmd) {
        return pulseDistance(38000, 8400, 4200, 526, 1574, 526, new int[]{addr & 0xFF, cmd & 0xFF}, false);
    }

    public static Signal decodePronto(String raw) {
        if (raw == null) return null;
        String[] toks = raw.trim().replace(",", " ").replace("\n", " ").split("\\s+");
        if (toks.length < 6) return null;
        try {
            if (Integer.parseInt(toks[0], 16) != 0) return null;
            int fc = Integer.parseInt(toks[1], 16);
            if (fc <= 0) return null;
            double freq = 1000000.0 / (fc * 0.241246);
            double cycleUs = 1000000.0 / freq;
            int total = Integer.parseInt(toks[2], 16) + Integer.parseInt(toks[3], 16);
            int avail = Math.min(total * 2, toks.length - 4);
            if (avail < 2) return null;
            int[] pat = new int[avail];
            for (int i = 0; i < avail; i++) pat[i] = Math.max(20, (int) Math.round(Integer.parseInt(toks[4 + i], 16) * cycleUs));
            return new Signal((int) Math.round(freq), pat);
        } catch (Exception e) { return null; }
    }

    private static int[] toArr(List<Integer> list) {
        int[] out = new int[list.size()];
        for (int i = 0; i < list.size(); i++) out[i] = list.get(i);
        return out;
    }
}
