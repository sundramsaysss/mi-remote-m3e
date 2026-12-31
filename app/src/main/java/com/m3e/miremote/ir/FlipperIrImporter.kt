package com.m3e.miremote.ir

import com.m3e.miremote.data.RemoteStore
import java.util.UUID

/**
 * Parses Flipper Zero `.ir` files (both `type: parsed` and `type: raw`)
 * into a ready-to-use Custom Remote inside RemoteStore.
 */
object FlipperIrImporter {
    fun parse(remoteName: String?, room: String?, content: String?): RemoteStore.SavedRemote? {
        if (content.isNullOrBlank()) return null
        val remote = RemoteStore.SavedRemote(
            id = UUID.randomUUID().toString(),
            name = if (remoteName.isNullOrBlank()) "Imported .ir Remote" else remoteName.trim(),
            categoryId = "custom",
            brand = "Flipper .ir",
            room = room ?: "Living Room",
            codeSetIndex = 0
        )

        val lines = content.replace("\r\n", "\n").split("\n")
        var curName: String? = null
        var curType: String? = null
        var curProto: String? = null
        var curData: String? = null
        var curFreq = 38000
        var curAddr = 0
        var curCmd = 0

        for (i in 0..lines.size) {
            val line = if (i < lines.size) lines[i].trim() else "#"
            if (line.startsWith("#") || i == lines.size) {
                if (curName != null && curType != null) {
                    val tone = remote.customButtons.size % 3
                    if (curType.equals("raw", ignoreCase = true) && !curData.isNullOrEmpty()) {
                        remote.customButtons.add(
                            RemoteStore.CustomButton(curName, "PRONTO", 0, 0, "RAW:$curFreq:$curData", tone)
                        )
                    } else if (curType.equals("parsed", ignoreCase = true)) {
                        remote.customButtons.add(
                            RemoteStore.CustomButton(curName, mapProto(curProto), curAddr, curCmd, "", tone)
                        )
                    }
                }
                curName = null; curType = null; curProto = null; curData = null
                curFreq = 38000; curAddr = 0; curCmd = 0
                continue
            }
            val colon = line.indexOf(':')
            if (colon <= 0) continue
            val k = line.substring(0, colon).trim().lowercase()
            val v = line.substring(colon + 1).trim()
            when (k) {
                "name" -> curName = v
                "type" -> curType = v
                "protocol" -> curProto = v
                "frequency" -> curFreq = v.toIntOrNull() ?: 38000
                "data" -> curData = v
                "address" -> curAddr = parseFlipperHex(v)
                "command" -> curCmd = parseFlipperHex(v)
            }
        }
        return if (remote.customButtons.isEmpty()) null else remote
    }

    private fun parseFlipperHex(v: String): Int {
        val parts = v.trim().split(Regex("\\s+"))
        var out = 0
        for (i in 0 until minOf(2, parts.size)) {
            val byteVal = parts[i].toIntOrNull(16) ?: continue
            out = out or ((byteVal and 0xFF) shl (i * 8))
        }
        return out
    }

    private fun mapProto(p: String?): String {
        val u = p?.uppercase() ?: return IrEngine.PROTO_NEC
        return when {
            u.contains("NECEXT") -> IrEngine.PROTO_NEC_EXT
            u.contains("SAMSUNG") -> IrEngine.PROTO_SAMSUNG32
            u.contains("SIRC20") -> IrEngine.PROTO_SONY20
            u.contains("SIRC15") -> IrEngine.PROTO_SONY15
            u.contains("SIRC") -> IrEngine.PROTO_SONY12
            u.contains("RC5") -> IrEngine.PROTO_RC5
            u.contains("RC6") -> IrEngine.PROTO_RC6
            u.contains("PANASONIC") || u.contains("KASEIKYO") -> IrEngine.PROTO_PANASONIC
            u.contains("JVC") -> IrEngine.PROTO_JVC
            else -> IrEngine.PROTO_NEC
        }
    }
}
