package com.m3e.miremote.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.Executors

/**
 * In-memory cached remote store with async JSON persistence so tapping remote keys
 * never performs blocking disk I/O on the UI thread.
 */
class RemoteStore(ctx: Context) {
    data class CustomButton(
        val label: String,
        val mode: String, // "NEC" or "PRONTO" (or parsed proto / RAW:)
        val addr: Int,
        val cmd: Int,
        val prontoHex: String = "",
        val tone: Int = 0
    )

    data class SavedRemote(
        val id: String,
        var name: String,
        val categoryId: String,
        val brand: String,
        var room: String,
        var codeSetIndex: Int,

        // Complete AC state
        var acPower: Boolean = false,
        var acTemp: Int = 24,
        var acMode: Int = 1,   // 0=Auto, 1=Cool, 2=Dry, 3=Fan, 4=Heat
        var acFan: Int = 0,    // 0=Auto, 1=Low, 2=Med, 3=High
        var acSwing: Boolean = false,
        var acHSwing: Boolean = false,
        var acDir: Int = 0,    // 0=Auto, 1=Up, 2=Mid, 3=Down, 4=Fixed
        var acTurbo: Boolean = false,
        var acEco: Boolean = false,
        var acSleep: Boolean = false,
        var acFresh: Boolean = false,
        var acLedOff: Boolean = false,
        var acBreeze: Boolean = false,
        var acQuiet: Boolean = false,
        var acFollow: Boolean = false,
        var acTimerHrs: Int = 0,
        var acFahrenheit: Boolean = false,

        val customButtons: MutableList<CustomButton> = mutableListOf()
    ) {
        fun snapshot(): SavedRemote = copy(customButtons = customButtons.toMutableList())
    }

    private val sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)

    fun getThemeMode(): Int = sp.getInt("theme_mode", 0)
    fun setThemeMode(v: Int) { sp.edit().putInt("theme_mode", v).apply() }

    fun getPalette(): Int = sp.getInt("palette", 0)
    fun setPalette(v: Int) { sp.edit().putInt("palette", v).apply() }

    fun isHaptics(): Boolean = sp.getBoolean("haptics", true)
    fun setHaptics(v: Boolean) { sp.edit().putBoolean("haptics", v).apply() }

    fun isKeepScreenOn(): Boolean = sp.getBoolean("keep_on", false)
    fun setKeepScreenOn(v: Boolean) { sp.edit().putBoolean("keep_on", v).apply() }

    fun loadRemotes(): MutableList<SavedRemote> {
        synchronized(LOCK) {
            memCache?.let { return it.map { r -> r.snapshot() }.toMutableList() }
        }
        val raw = sp.getString("remotes_json", null)
        if (raw == null) {
            val seed = mutableListOf(
                SavedRemote(UUID.randomUUID().toString(), "Living Room TV", "tv", "Samsung", "Living Room", 0),
                SavedRemote(UUID.randomUUID().toString(), "Bedroom AC", "ac", "Midea", "Bedroom", 0),
                SavedRemote(UUID.randomUUID().toString(), "Ceiling Fan", "fan", "Atomberg", "Bedroom", 0),
                SavedRemote(UUID.randomUUID().toString(), "RGB LED Strip", "light", "Generic 24-key RGB", "Living Room", 0)
            )
            saveRemotes(seed)
            return seed
        }
        val out = mutableListOf<SavedRemote>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val r = SavedRemote(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    name = o.optString("name", "Remote"),
                    categoryId = o.optString("cat", "tv"),
                    brand = o.optString("brand", "Universal"),
                    room = o.optString("room", "Living Room"),
                    codeSetIndex = o.optInt("cs", 0),
                    acPower = o.optBoolean("acP", false),
                    acTemp = o.optInt("acT", 24),
                    acMode = o.optInt("acM", 1),
                    acFan = o.optInt("acF", 0),
                    acSwing = o.optBoolean("acS", false),
                    acHSwing = o.optBoolean("acHS", false),
                    acDir = o.optInt("acDir", 0),
                    acTurbo = o.optBoolean("acTr", false),
                    acEco = o.optBoolean("acEco", false),
                    acSleep = o.optBoolean("acSlp", false),
                    acFresh = o.optBoolean("acFr", false),
                    acLedOff = o.optBoolean("acLed", false),
                    acBreeze = o.optBoolean("acBr", false),
                    acQuiet = o.optBoolean("acQt", false),
                    acFollow = o.optBoolean("acFl", false),
                    acTimerHrs = o.optInt("acTm", 0),
                    acFahrenheit = o.optBoolean("acFahr", false)
                )
                o.optJSONArray("btns")?.let { btns ->
                    for (j in 0 until btns.length()) {
                        val b = btns.getJSONObject(j)
                        r.customButtons.add(
                            CustomButton(
                                label = b.optString("l", "Key"),
                                mode = b.optString("m", "NEC"),
                                addr = b.optInt("a", 0),
                                cmd = b.optInt("c", 0),
                                prontoHex = b.optString("p", ""),
                                tone = b.optInt("t", 0)
                            )
                        )
                    }
                }
                out.add(r)
            }
        } catch (_: Exception) {
        }
        synchronized(LOCK) { memCache = out.map { it.snapshot() } }
        return out
    }

    fun saveRemotes(list: List<SavedRemote>) {
        val snap = list.map { it.snapshot() }
        synchronized(LOCK) { memCache = snap }
        SAVE_EXEC.execute {
            try {
                val arr = JSONArray()
                for (r in snap) {
                    val o = JSONObject()
                        .put("id", r.id)
                        .put("name", r.name)
                        .put("cat", r.categoryId)
                        .put("brand", r.brand)
                        .put("room", r.room)
                        .put("cs", r.codeSetIndex)
                        .put("acP", r.acPower)
                        .put("acT", r.acTemp)
                        .put("acM", r.acMode)
                        .put("acF", r.acFan)
                        .put("acS", r.acSwing)
                        .put("acHS", r.acHSwing)
                        .put("acDir", r.acDir)
                        .put("acTr", r.acTurbo)
                        .put("acEco", r.acEco)
                        .put("acSlp", r.acSleep)
                        .put("acFr", r.acFresh)
                        .put("acLed", r.acLedOff)
                        .put("acBr", r.acBreeze)
                        .put("acQt", r.acQuiet)
                        .put("acFl", r.acFollow)
                        .put("acTm", r.acTimerHrs)
                        .put("acFahr", r.acFahrenheit)
                    val btns = JSONArray()
                    for (b in r.customButtons) {
                        btns.put(
                            JSONObject()
                                .put("l", b.label)
                                .put("m", b.mode)
                                .put("a", b.addr)
                                .put("c", b.cmd)
                                .put("p", b.prontoHex)
                                .put("t", b.tone)
                        )
                    }
                    o.put("btns", btns)
                    arr.put(o)
                }
                sp.edit().putString("remotes_json", arr.toString()).apply()
            } catch (_: Exception) {
            }
        }
    }

    fun updateRemote(updated: SavedRemote) {
        val list = loadRemotes()
        val idx = list.indexOfFirst { it.id == updated.id }
        if (idx >= 0) list[idx] = updated.snapshot() else list.add(updated.snapshot())
        saveRemotes(list)
    }

    fun addRemote(r: SavedRemote) {
        val list = loadRemotes()
        list.add(0, r.snapshot())
        saveRemotes(list)
    }

    fun deleteRemote(id: String) {
        val list = loadRemotes().filterNot { it.id == id }
        saveRemotes(list)
    }

    companion object {
        val ROOMS = listOf("Living Room", "Bedroom", "Office", "Kitchen", "Other")
        private const val PREF = "miremote_m3e_store"
        private var memCache: List<SavedRemote>? = null
        private val LOCK = Any()
        private val SAVE_EXEC = Executors.newSingleThreadExecutor()
    }
}
