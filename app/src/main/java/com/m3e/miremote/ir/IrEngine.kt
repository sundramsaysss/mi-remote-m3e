package com.m3e.miremote.ir

import android.content.Context
import android.hardware.ConsumerIrManager
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Hardware IR blaster driver using Android's ConsumerIrManager.
 * All ConsumerIrManager.transmit() calls execute on a dedicated high-priority background
 * thread so key presses NEVER block the UI thread (0 ms perceived latency).
 */
class IrEngine(ctx: Context) {
    data class Signal(val freqHz: Int, val pattern: IntArray) {
        override fun equals(other: Any?): Boolean =
            other is Signal && freqHz == other.freqHz && pattern.contentEquals(other.pattern)
        override fun hashCode(): Int = 31 * freqHz + pattern.contentHashCode()
    }

    private val irManager: ConsumerIrManager? = try {
        ctx.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
    } catch (_: Throwable) {
        null
    }
    private var rc5Toggle = 0

    fun hasEmitter(): Boolean = try {
        irManager != null && irManager.hasIrEmitter()
    } catch (_: Throwable) {
        false
    }

    fun carrierSummary(): String {
        if (!hasEmitter()) return "No IR emitter detected (preview mode)"
        return try {
            val ranges = irManager?.carrierFrequencies
            if (ranges.isNullOrEmpty()) "IR emitter active"
            else {
                val joined = ranges.joinToString(", ") { r ->
                    val lo = (r.minFrequency / 1000f).roundToInt()
                    val hi = (r.maxFrequency / 1000f).roundToInt()
                    if (lo == hi) "$lo kHz" else "$lo–$hi kHz"
                }
                "Hardware IR ready · $joined"
            }
        } catch (_: Throwable) {
            "IR emitter active"
        }
    }

    fun transmit(sig: Signal?): Boolean {
        if (sig == null || sig.pattern.isEmpty() || !hasEmitter()) return false
        val mgr = irManager ?: return false
        IR_EXECUTOR.execute {
            try {
                mgr.transmit(sig.freqHz, sig.pattern)
            } catch (_: Throwable) {
            }
        }
        return true
    }

    fun sendCommand(proto: String?, addr: Int, cmd: Int): Boolean =
        transmit(encode(proto, addr, cmd))

    fun sendProntoOrRaw(data: String?): Boolean {
        if (data.isNullOrBlank()) return false
        return if (data.startsWith("RAW:")) transmit(decodeRawString(data))
        else transmit(decodePronto(data))
    }

    fun sendAcByProtocol(
        protoId: String?,
        brand: String?,
        powerOn: Boolean,
        tempC: Int,
        modeIdx: Int,
        fanIdx: Int,
        swing: Boolean,
        hSwing: Boolean,
        dirIdx: Int,
        turbo: Boolean,
        eco: Boolean,
        sleep: Boolean,
        fresh: Boolean,
        ledOff: Boolean
    ): Boolean = transmit(
        encodeAcByProtocol(
            protoId, brand, powerOn, tempC, modeIdx, fanIdx,
            swing, hSwing, dirIdx, turbo, eco, sleep, fresh, ledOff
        )
    )

    fun sendMideaSpecial(protoId: String?, feature: String): Boolean {
        var header = 0xB5
        var b1 = 0xF5
        val b2: Int
        when (feature) {
            "LED" -> b2 = 0xA5
            "TURBO" -> b2 = 0xA2
            "CLEAN" -> b2 = 0xAA
            "FRESH" -> b2 = 0xA4
            "BREEZE" -> b2 = 0xA6
            "HSWING" -> b2 = 0xB2
            "ECO" -> b2 = 0xB1
            "QUIET" -> b2 = 0xB7
            "FOLLOW" -> b2 = 0xB0
            "SLEEP" -> { header = 0xB2; b1 = 0xE0; b2 = 0x03 }
            "DIR" -> { header = 0xB2; b1 = 0x0F; b2 = 0xE0 }
            else -> { header = 0xB2; b1 = 0x6B; b2 = 0xE0 } // SWING
        }
        if (protoId == "MIDEA48_B9" && header == 0xB2) header = 0xB9
        else if (protoId == "MIDEA48_B7" && header == 0xB2) header = 0xB7
        else if (protoId == "MIDEA48_A1" && header == 0xB2) header = 0xA1
        return transmit(encodeMideaFrameCustom(header, b1, b2, 4500, 4500, true, 2))
    }

    fun encode(proto: String?, addr: Int, cmd: Int): Signal = when (proto) {
        PROTO_NEC_EXT -> encodeNecExt(addr, cmd)
        PROTO_SAMSUNG32 -> encodeSamsung32(addr, cmd)
        PROTO_SONY12 -> encodeSony(addr, cmd, 12)
        PROTO_SONY15 -> encodeSony(addr, cmd, 15)
        PROTO_SONY20 -> encodeSony(addr, cmd, 20)
        PROTO_RC5 -> encodeRc5(addr, cmd)
        PROTO_RC6 -> encodeRc6(addr, cmd)
        PROTO_PANASONIC -> encodePanasonic(addr, cmd)
        PROTO_JVC -> encodeJvc(addr, cmd)
        else -> encodeNec(addr, cmd)
    }

    fun encodeRc5(addr: Int, cmd: Int): Signal {
        rc5Toggle = rc5Toggle xor 1
        val data = (1 shl 13) or ((if (cmd >= 64) 0 else 1) shl 12) or (rc5Toggle shl 11) or
            ((addr and 0x1F) shl 6) or (cmd and 0x3F)
        val p = ArrayList<Int>(32)
        var curMark = false
        var curDur = 0
        for (i in 13 downTo 0) {
            val bit = ((data shr i) and 1) == 1
            val halves = if (bit) booleanArrayOf(false, true) else booleanArrayOf(true, false)
            for (h in halves) {
                if (p.isEmpty() && !h) continue
                if (curDur == 0) {
                    curMark = h
                    curDur = 889
                } else if (h == curMark) {
                    curDur += 889
                } else {
                    p.add(curDur)
                    curMark = h
                    curDur = 889
                }
            }
        }
        if (curDur > 0) p.add(curDur)
        if (p.size % 2 == 1) p.add(40000)
        return Signal(36000, p.toIntArray())
    }

    fun encodeRc6(addr: Int, cmd: Int): Signal {
        rc5Toggle = rc5Toggle xor 1
        val p = ArrayList<Int>(48)
        p.add(2666); p.add(889)
        val payload = ((addr and 0xFF) shl 8) or (cmd and 0xFF)
        val header = (1 shl 4) or (rc5Toggle and 1)
        for (i in 4 downTo 0) {
            val b = ((header shr i) and 1) == 1
            p.add(if (b) 889 else 444); p.add(if (b) 444 else 889)
        }
        for (i in 15 downTo 0) {
            val b = ((payload shr i) and 1) == 1
            p.add(if (b) 444 else 889); p.add(if (b) 889 else 444)
        }
        p.add(444); p.add(40000)
        return Signal(36000, p.toIntArray())
    }

    companion object {
        const val PROTO_NEC = "NEC"
        const val PROTO_NEC_EXT = "NECext"
        const val PROTO_SAMSUNG32 = "SAMSUNG32"
        const val PROTO_SONY12 = "SONY12"
        const val PROTO_SONY15 = "SONY15"
        const val PROTO_SONY20 = "SONY20"
        const val PROTO_RC5 = "RC5"
        const val PROTO_RC6 = "RC6"
        const val PROTO_PANASONIC = "PANASONIC"
        const val PROTO_JVC = "JVC"
        const val PROTO_PRONTO = "PRONTO"

        // Gray-like temp nibble mapping for Midea/Coolix (17..30°C)
        private val MIDEA_TEMP_MAP = intArrayOf(
            0x0, 0x1, 0x3, 0x2, 0x6, 0x7, 0x5, 0x4, 0xC, 0xD, 0x9, 0x8, 0xA, 0xB
        )

        private val IR_EXECUTOR = ThreadPoolExecutor(
            1, 1, 30L, TimeUnit.SECONDS,
            ArrayBlockingQueue(4),
            { r ->
                Thread(r, "IR-TX").apply {
                    priority = Thread.MAX_PRIORITY - 1
                    isDaemon = true
                }
            },
            ThreadPoolExecutor.DiscardOldestPolicy()
        )

        fun decodeRawString(s: String): Signal? = try {
            val parts = s.split(":", limit = 3)
            if (parts.size < 3) null
            else {
                val freq = parts[1].trim().toInt()
                val toks = parts[2].trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
                if (toks.size < 2) null
                else {
                    val pat = IntArray(if (toks.size % 2 == 0) toks.size else toks.size + 1)
                    for (i in toks.indices) pat[i] = maxOf(20, toks[i].toInt())
                    if (toks.size % 2 == 1) pat[toks.size] = 40000
                    Signal(freq, pat)
                }
            }
        } catch (_: Exception) {
            null
        }

        fun encodeAcByProtocol(
            protoId: String?,
            brand: String?,
            powerOn: Boolean,
            tempC: Int,
            modeIdx: Int,
            fanIdx: Int,
            swing: Boolean,
            @Suppress("UNUSED_PARAMETER") hSwing: Boolean,
            @Suppress("UNUSED_PARAMETER") dirIdx: Int,
            turbo: Boolean,
            @Suppress("UNUSED_PARAMETER") eco: Boolean,
            sleep: Boolean,
            @Suppress("UNUSED_PARAMETER") fresh: Boolean,
            ledOff: Boolean
        ): Signal = when (protoId ?: "MIDEA48") {
            "MIDEA48" -> encodeMideaVariant(0xB2, powerOn, tempC, modeIdx, fanIdx, 4500, 4500, true, 2, false)
            "MIDEA48_B9" -> encodeMideaVariant(0xB9, powerOn, tempC, modeIdx, fanIdx, 4500, 4500, true, 2, false)
            "MIDEA48_B7" -> encodeMideaVariant(0xB7, powerOn, tempC, modeIdx, fanIdx, 4500, 4500, true, 2, false)
            "MIDEA48_A1" -> encodeMideaVariant(0xA1, powerOn, tempC, modeIdx, fanIdx, 4500, 4500, true, 2, false)
            "MIDEA48_LSB" -> encodeMideaVariant(0xB2, powerOn, tempC, modeIdx, fanIdx, 4500, 4500, false, 2, false)
            "MIDEA24" -> encodeMidea24(powerOn, tempC, modeIdx, fanIdx)
            "MIDEA48_1X" -> encodeMideaVariant(0xB2, powerOn, tempC, modeIdx, fanIdx, 4500, 4500, true, 1, false)
            "MIDEA48_9000" -> encodeMideaVariant(0xB2, powerOn, tempC, modeIdx, fanIdx, 9000, 4500, true, 2, false)
            "MIDEA_RG10" -> encodeMideaVariant(0xB2, powerOn, tempC, modeIdx, fanIdx, 4500, 4500, true, 2, true)
            "COOLIX_M2" -> encodeMideaVariant(0xB2, powerOn, tempC, (modeIdx + 1) % 5, fanIdx, 4700, 4500, true, 2, false)
            "CARRIER64" -> encodeCarrier64(powerOn, tempC, modeIdx, fanIdx)
            "TOSHIBA_AC" -> encodeToshibaAc(powerOn, tempC, modeIdx, fanIdx)
            "GREE67_YAW" -> encodeGreeAc(powerOn, tempC, modeIdx, fanIdx, swing, turbo, sleep, ledOff, 0x50)
            "GREE67_YAN" -> encodeGreeAc(powerOn, tempC, modeIdx, fanIdx, swing, turbo, sleep, ledOff, 0x70)
            "LG28" -> encodeLg28Ac(powerOn, tempC, modeIdx, fanIdx, swing)
            "SAMSUNG_AC" -> encodeSamsungAc(powerOn, tempC, modeIdx, fanIdx, swing)
            "DAIKIN_AC" -> encodeDaikinAc(powerOn, tempC, modeIdx, fanIdx, swing)
            "MITSUBISHI_AC" -> encodeMitsubishiAc(powerOn, tempC, modeIdx, fanIdx, swing)
            "PANASONIC_AC" -> encodePanasonicAc(powerOn, tempC, modeIdx, fanIdx, swing)
            "HAIER_AC" -> encodeGenericByteAc(0xA6, 38000, 3000, 3000, 13, powerOn, tempC, modeIdx, fanIdx, swing)
            "HITACHI_AC" -> encodeGenericByteAc(0x01, 38000, 3300, 1700, 13, powerOn, tempC, modeIdx, fanIdx, swing)
            "WHIRLPOOL_AC" -> encodeGenericByteAc(0x83, 38000, 8950, 4480, 12, powerOn, tempC, modeIdx, fanIdx, swing)
            "KELON_AC" -> encodeGenericByteAc(0x83, 38000, 9000, 4500, 6, powerOn, tempC, modeIdx, fanIdx, swing)
            "AUX_AC" -> encodeGenericByteAc(0xC3, 38000, 9000, 4500, 13, powerOn, tempC, modeIdx, fanIdx, swing)
            else -> encodeGenericByteAc(
                if (brand == null) 0x01 else abs(brand.hashCode()) and 0x7F,
                38000, 4400, 4400, 6, powerOn, tempC, modeIdx, fanIdx, swing
            )
        }

        fun encodeMideaVariant(
            header: Int,
            powerOn: Boolean,
            tempC: Int,
            modeIdx: Int,
            fanIdx: Int,
            hdrMark: Int,
            hdrSpace: Int,
            msbFirst: Boolean,
            repeats: Int,
            altTemp: Boolean
        ): Signal {
            if (!powerOn) return encodeMideaFrameCustom(header, 0x7B, 0xE0, hdrMark, hdrSpace, msbFirst, repeats)
            val clamped = tempC.coerceIn(17, 30)
            val tCode = if (altTemp) (clamped - 16) and 0x0F else MIDEA_TEMP_MAP[clamped - 17]
            var fanCode = when (fanIdx) {
                1 -> 0x90
                2 -> 0x50
                3 -> 0x30
                else -> 0xB0
            }
            val modeBits = when (modeIdx) {
                0 -> 0x08
                2, 3 -> 0x04
                4 -> 0x0C
                else -> 0x00
            }
            if (modeIdx == 3) fanCode = 0x10
            val b1 = (fanCode and 0xF0) or 0x0F
            val b2 = ((tCode and 0x0F) shl 4) or (modeBits and 0x0F)
            return encodeMideaFrameCustom(header, b1, b2, hdrMark, hdrSpace, msbFirst, repeats)
        }

        fun encodeMideaFrameCustom(
            b0: Int,
            b1: Int,
            b2: Int,
            hdrMark: Int,
            hdrSpace: Int,
            msbFirst: Boolean,
            repeats: Int
        ): Signal {
            val bytes = intArrayOf(
                b0 and 0xFF, b0.inv() and 0xFF,
                b1 and 0xFF, b1.inv() and 0xFF,
                b2 and 0xFF, b2.inv() and 0xFF
            )
            val p = ArrayList<Int>(repeats * 102)
            for (rep in 0 until repeats) {
                p.add(hdrMark); p.add(hdrSpace)
                for (b in bytes) {
                    for (k in 0..7) {
                        val bit = if (msbFirst) (b shr (7 - k)) and 1 else (b shr k) and 1
                        p.add(560); p.add(if (bit == 1) 1680 else 560)
                    }
                }
                p.add(560); p.add(if (rep < repeats - 1) 5200 else 12000)
            }
            return Signal(38000, p.toIntArray())
        }

        fun encodeMidea24(powerOn: Boolean, tempC: Int, modeIdx: Int, fanIdx: Int): Signal {
            val b0 = 0xB2
            val b1 = if (powerOn) ((when (fanIdx) { 1 -> 0x90; 2 -> 0x50; 3 -> 0x30; else -> 0xB0 }) or 0x0F) else 0x7B
            val tCode = MIDEA_TEMP_MAP[tempC.coerceIn(17, 30) - 17]
            val b2 = if (powerOn) ((tCode shl 4) or (when (modeIdx) { 4 -> 0x0C; 0 -> 0x08; 2 -> 0x04; else -> 0x00 })) else 0xE0
            val p = ArrayList<Int>(60)
            p.add(4500); p.add(4500)
            for (b in intArrayOf(b0, b1, b2)) {
                for (i in 7 downTo 0) {
                    p.add(560); p.add(if (((b shr i) and 1) == 1) 1680 else 560)
                }
            }
            p.add(560); p.add(40000)
            return Signal(38000, p.toIntArray())
        }

        fun encodeCarrier64(powerOn: Boolean, tempC: Int, modeIdx: Int, fanIdx: Int): Signal {
            val t = tempC.coerceIn(17, 30) - 17
            val bytes = intArrayOf(
                0x4D, 0xB2,
                if (powerOn) 0xFD else 0x7B,
                if (powerOn) 0x02 else 0x84,
                (t shl 4) or (modeIdx and 0x0F),
                fanIdx and 0x0F, 0x00, 0x00
            )
            bytes[6] = (bytes[0] + bytes[2] + bytes[4] + bytes[5]) and 0xFF
            bytes[7] = bytes[6].inv() and 0xFF
            return pulseDistance(38000, 4800, 4800, 560, 1680, 560, bytes, true)
        }

        fun encodeToshibaAc(powerOn: Boolean, tempC: Int, modeIdx: Int, fanIdx: Int): Signal {
            val t = tempC.coerceIn(17, 30) - 17
            val bytes = intArrayOf(
                0xF2, 0x0D, 0x03, 0xFC, 0x01,
                (t shl 4) and 0xF0,
                (if (powerOn) (modeIdx and 0x03) else 0x07) or ((fanIdx and 0x07) shl 5),
                0x00, 0x00
            )
            var sum = 0
            for (i in 0..7) sum = sum xor bytes[i]
            bytes[8] = sum and 0xFF
            return pulseDistance(38000, 4400, 4300, 540, 1620, 540, bytes, true)
        }

        fun encodeGreeAc(
            powerOn: Boolean, tempC: Int, modeIdx: Int, fanIdx: Int,
            swing: Boolean, turbo: Boolean, sleep: Boolean, ledOff: Boolean, b3Marker: Int
        ): Signal {
            val t = tempC.coerceIn(16, 30) - 16
            val b0 = (modeIdx and 0x07) or (if (powerOn) 0x08 else 0x00) or
                ((minOf(3, fanIdx) and 0x03) shl 4) or (if (swing) 0x40 else 0x00) or (if (sleep) 0x80 else 0x00)
            val b1 = t and 0x0F
            val b2 = (if (turbo) 0x10 else 0x00) or (if (ledOff) 0x00 else 0x20)
            val b4 = if (swing) 0x01 else 0x00
            val b5 = 0x20
            val b6 = 0x00
            val chk = (((b0 and 0x0F) + (b1 and 0x0F) + (b2 and 0x0F) + (b3Marker and 0x0F) +
                ((b4 and 0xF0) shr 4) + ((b5 and 0xF0) shr 4) + ((b6 and 0xF0) shr 4) + 10) and 0x0F)
            val b7 = chk shl 4
            val p = ArrayList<Int>(140)
            p.add(9000); p.add(4500)
            for (b in intArrayOf(b0, b1, b2, b3Marker)) {
                for (i in 0..7) { p.add(620); p.add(if (((b shr i) and 1) == 1) 1640 else 540) }
            }
            p.add(620); p.add(540); p.add(620); p.add(1640); p.add(620); p.add(540); p.add(620); p.add(20000)
            for (b in intArrayOf(b4, b5, b6, b7)) {
                for (i in 0..7) { p.add(620); p.add(if (((b shr i) and 1) == 1) 1640 else 540) }
            }
            p.add(620); p.add(12000)
            return Signal(38000, p.toIntArray())
        }

        fun encodeLg28Ac(powerOn: Boolean, tempC: Int, modeIdx: Int, fanIdx: Int, @Suppress("UNUSED_PARAMETER") swing: Boolean): Signal {
            val value: Int = if (!powerOn) {
                0x88C0051
            } else {
                val t = tempC.coerceIn(18, 30) - 15
                val m = when (modeIdx) { 0 -> 3; 1 -> 0; 2 -> 1; 3 -> 2; else -> 4 }
                val f = when (fanIdx) { 1 -> 0; 2 -> 2; 3 -> 4; else -> 5 }
                val payload = (0x88 shl 20) or ((m and 0x0F) shl 12) or ((t and 0x0F) shl 8) or ((f and 0x0F) shl 4)
                var chk = 0
                for (i in 1..4) chk += (payload shr (i * 4)) and 0x0F
                payload or (chk and 0x0F)
            }
            val p = ArrayList<Int>(60)
            p.add(8400); p.add(4200)
            for (i in 27 downTo 0) {
                p.add(550); p.add(if (((value shr i) and 1) == 1) 1550 else 550)
            }
            p.add(550); p.add(40000)
            return Signal(38000, p.toIntArray())
        }

        fun encodeSamsungAc(powerOn: Boolean, tempC: Int, modeIdx: Int, fanIdx: Int, swing: Boolean): Signal {
            val t = tempC.coerceIn(16, 30) - 16
            val bytes = intArrayOf(
                0x02, 0x92, 0x0F, 0x00, 0x00, 0x00, if (powerOn) 0xF0 else 0xC0,
                0x01, 0x02, (t shl 4) or (modeIdx and 0x0F),
                (fanIdx and 0x07) or (if (swing) 0x20 else 0), 0x00, 0x00, 0x70
            )
            return pulseDistance(38000, 3000, 9000, 500, 1500, 500, bytes, false)
        }

        fun encodeDaikinAc(powerOn: Boolean, tempC: Int, modeIdx: Int, fanIdx: Int, swing: Boolean): Signal {
            val t = tempC.coerceIn(16, 30) * 2
            val bytes = intArrayOf(
                0x11, 0xDA, 0x27, 0x00, 0x00,
                (modeIdx shl 4) or (if (powerOn) 1 else 0), t, 0x00,
                (if (fanIdx == 0) 0xA0 else (fanIdx + 2) shl 4) or (if (swing) 0x0F else 0x00),
                0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00
            )
            bytes[15] = (0..14).sumOf { bytes[it] } and 0xFF
            return pulseDistance(38000, 3400, 1750, 460, 1300, 430, bytes, false)
        }

        fun encodeMitsubishiAc(powerOn: Boolean, tempC: Int, modeIdx: Int, fanIdx: Int, swing: Boolean): Signal {
            val t = tempC.coerceIn(16, 31) - 16
            val bytes = intArrayOf(
                0x23, 0xCB, 0x26, 0x01, 0x00,
                if (powerOn) 0x20 else 0x00,
                when (modeIdx) { 1 -> 0x18; 4 -> 0x08; else -> 0x10 },
                t and 0x0F, 0x30,
                (fanIdx and 0x07) or (if (swing) 0x38 else 0),
                0, 0, 0, 0, 0, 0, 0, 0
            )
            bytes[17] = (0..16).sumOf { bytes[it] } and 0xFF
            return pulseDistance(38000, 3400, 1750, 450, 1300, 420, bytes, false)
        }

        fun encodePanasonicAc(powerOn: Boolean, tempC: Int, modeIdx: Int, @Suppress("UNUSED_PARAMETER") fanIdx: Int, @Suppress("UNUSED_PARAMETER") swing: Boolean): Signal {
            val t = tempC.coerceIn(16, 30) * 2
            val bytes = intArrayOf(0x02, 0x20, 0xE0, 0x04, 0x00, (modeIdx shl 4) or (if (powerOn) 1 else 0), t, 0x00)
            return pulseDistance(36700, 3500, 1750, 435, 1300, 435, bytes, false)
        }

        private fun encodeGenericByteAc(
            header: Int, freq: Int, hdrM: Int, hdrS: Int, len: Int,
            powerOn: Boolean, tempC: Int, modeIdx: Int, fanIdx: Int, swing: Boolean
        ): Signal {
            val bytes = IntArray(len)
            bytes[0] = header and 0xFF
            if (len > 1) bytes[1] = bytes[0].inv() and 0xFF
            if (len > 2) bytes[2] = (if (powerOn) 0x80 else 0x00) or ((modeIdx and 0x07) shl 4) or (fanIdx and 0x07) or (if (swing) 0x08 else 0)
            if (len > 3) bytes[3] = (tempC.coerceIn(16, 30) - 16) and 0x0F
            bytes[len - 1] = (0 until len - 1).sumOf { bytes[it] } and 0xFF
            return pulseDistance(freq, hdrM, hdrS, 540, 1620, 540, bytes, false)
        }

        private fun pulseDistance(
            freq: Int, hdrM: Int, hdrS: Int, bitM: Int, oneS: Int, zeroS: Int,
            bytes: IntArray, msbFirst: Boolean
        ): Signal {
            val p = ArrayList<Int>(bytes.size * 16 + 4)
            p.add(hdrM); p.add(hdrS)
            for (b in bytes) {
                for (k in 0..7) {
                    val bit = if (msbFirst) (b shr (7 - k)) and 1 else (b shr k) and 1
                    p.add(bitM); p.add(if (bit == 1) oneS else zeroS)
                }
            }
            p.add(bitM); p.add(10000)
            return Signal(freq, p.toIntArray())
        }

        fun encodeNec(addr: Int, cmd: Int): Signal {
            val a = addr and 0xFF
            val c = cmd and 0xFF
            return pulseDistance(38000, 9000, 4500, 560, 1690, 560, intArrayOf(a, a.inv() and 0xFF, c, c.inv() and 0xFF), false)
        }

        fun encodeNecExt(addr16: Int, cmd: Int): Signal {
            val lo = addr16 and 0xFF
            val hi = (addr16 shr 8) and 0xFF
            val c = cmd and 0xFF
            return pulseDistance(38000, 9000, 4500, 560, 1690, 560, intArrayOf(lo, hi, c, c.inv() and 0xFF), false)
        }

        fun encodeSamsung32(addr: Int, cmd: Int): Signal {
            val a = addr and 0xFF
            val c = cmd and 0xFF
            return pulseDistance(38000, 4500, 4500, 560, 1690, 560, intArrayOf(a, a, c, c.inv() and 0xFF), false)
        }

        fun encodeSony(addr: Int, cmd: Int, bits: Int): Signal {
            val cmdBits = 7
            val addrBits = bits - cmdBits
            val p = ArrayList<Int>(bits * 6 + 6)
            for (rep in 0..2) {
                var fl = 3000
                p.add(2400); p.add(600)
                for (i in 0 until cmdBits) {
                    val m = if (((cmd shr i) and 1) == 1) 1200 else 600
                    p.add(m); p.add(600); fl += m + 600
                }
                for (i in 0 until addrBits) {
                    val m = if (((addr shr i) and 1) == 1) 1200 else 600
                    p.add(m); p.add(600); fl += m + 600
                }
                p[p.lastIndex] = maxOf(10000, 45000 - fl)
            }
            return Signal(40000, p.toIntArray())
        }

        fun encodePanasonic(addr16: Int, cmd: Int): Signal {
            val b2 = addr16 and 0xFF
            val b3 = (addr16 shr 8) and 0xFF
            val b4 = cmd and 0xFF
            return pulseDistance(36700, 3456, 1728, 432, 1296, 432, intArrayOf(0x02, 0x20, b2, b3, b4, b2 xor b3 xor b4), false)
        }

        fun encodeJvc(addr: Int, cmd: Int): Signal =
            pulseDistance(38000, 8400, 4200, 526, 1574, 526, intArrayOf(addr and 0xFF, cmd and 0xFF), false)

        fun decodePronto(raw: String?): Signal? {
            if (raw.isNullOrBlank()) return null
            val toks = raw.trim().replace(",", " ").replace("\n", " ").split(Regex("\\s+")).filter { it.isNotEmpty() }
            if (toks.size < 6) return null
            return try {
                if (toks[0].toInt(16) != 0) return null
                val fc = toks[1].toInt(16)
                if (fc <= 0) return null
                val freq = 1_000_000.0 / (fc * 0.241246)
                val cycleUs = 1_000_000.0 / freq
                val total = toks[2].toInt(16) + toks[3].toInt(16)
                val avail = minOf(total * 2, toks.size - 4)
                if (avail < 2) return null
                val pat = IntArray(avail) { i ->
                    maxOf(20, (toks[4 + i].toInt(16) * cycleUs).roundToInt())
                }
                Signal(freq.roundToInt(), pat)
            } catch (_: Exception) {
                null
            }
        }
    }
}
