package com.m3e.miremote.data;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RemoteStore {
    public static class CustomButton {
        public String label;
        public String mode; // "NEC" or "PRONTO"
        public int addr;
        public int cmd;
        public String prontoHex;
        public int tone;

        public CustomButton(String label, String mode, int addr, int cmd, String prontoHex, int tone) {
            this.label = label;
            this.mode = mode;
            this.addr = addr;
            this.cmd = cmd;
            this.prontoHex = prontoHex == null ? "" : prontoHex;
            this.tone = tone;
        }
    }

    public static class SavedRemote {
        public String id;
        public String name;
        public String categoryId;
        public String brand;
        public String room;
        public int codeSetIndex;

        // Complete AC state (matching Mi Remote & Midea/Gree AC features!)
        public boolean acPower = false;
        public int acTemp = 24; // stored in Celsius (16..30)
        public int acMode = 1;  // 0=Auto, 1=Cool, 2=Dry, 3=Fan, 4=Heat
        public int acFan = 0;   // 0=Auto, 1=Low, 2=Med, 3=High
        public boolean acSwing = false;   // Vertical swing
        public boolean acHSwing = false;  // Horizontal swing
        public int acDir = 0;             // 0=Auto, 1=Up, 2=Mid, 3=Down, 4=Fixed
        public boolean acTurbo = false;
        public boolean acEco = false;
        public boolean acSleep = false;
        public boolean acFresh = false;   // Ion / Fresh / Health
        public boolean acLedOff = false;  // Hide indoor unit LED display
        public boolean acBreeze = false;  // Breeze / Natural wind
        public boolean acQuiet = false;   // Silent / Quiet mode
        public boolean acFollow = false;  // Follow Me / I Feel sensor
        public int acTimerHrs = 0;        // 0 = off, 1..24 hours
        public boolean acFahrenheit = false;

        public List<CustomButton> customButtons = new ArrayList<>();

        public SavedRemote(String id, String name, String categoryId, String brand, String room, int codeSetIndex) {
            this.id = id;
            this.name = name;
            this.categoryId = categoryId;
            this.brand = brand;
            this.room = room;
            this.codeSetIndex = codeSetIndex;
        }
    }

    public static final String[] ROOMS = {"Living Room", "Bedroom", "Office", "Kitchen", "Other"};
    private static final String PREF = "miremote_m3e_store";
    private final SharedPreferences sp;
    private static List<SavedRemote> memCache = null;
    private static final Object LOCK = new Object();
    private static final java.util.concurrent.ExecutorService SAVE_EXEC =
            java.util.concurrent.Executors.newSingleThreadExecutor();

    public RemoteStore(Context ctx) {
        sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public int getThemeMode() { return sp.getInt("theme_mode", 0); }
    public void setThemeMode(int v) { sp.edit().putInt("theme_mode", v).apply(); }

    public int getPalette() { return sp.getInt("palette", 0); }
    public void setPalette(int v) { sp.edit().putInt("palette", v).apply(); }

    public boolean isHaptics() { return sp.getBoolean("haptics", true); }
    public void setHaptics(boolean v) { sp.edit().putBoolean("haptics", v).apply(); }

    public boolean isKeepScreenOn() { return sp.getBoolean("keep_on", false); }
    public void setKeepScreenOn(boolean v) { sp.edit().putBoolean("keep_on", v).apply(); }

    public List<SavedRemote> loadRemotes() {
        synchronized (LOCK) {
            if (memCache != null) return new ArrayList<>(memCache);
        }
        String raw = sp.getString("remotes_json", null);
        if (raw == null) {
            List<SavedRemote> seed = new ArrayList<>();
            seed.add(new SavedRemote(UUID.randomUUID().toString(), "Living Room TV", "tv", "Samsung", "Living Room", 0));
            seed.add(new SavedRemote(UUID.randomUUID().toString(), "Bedroom AC", "ac", "Midea", "Bedroom", 0));
            seed.add(new SavedRemote(UUID.randomUUID().toString(), "Ceiling Fan", "fan", "Atomberg", "Bedroom", 0));
            seed.add(new SavedRemote(UUID.randomUUID().toString(), "RGB LED Strip", "light", "Generic 24-key RGB", "Living Room", 0));
            saveRemotes(seed);
            return new ArrayList<>(seed);
        }
        List<SavedRemote> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                SavedRemote r = new SavedRemote(
                        o.optString("id", UUID.randomUUID().toString()),
                        o.optString("name", "Remote"),
                        o.optString("cat", "tv"),
                        o.optString("brand", "Samsung"),
                        o.optString("room", "Living Room"),
                        o.optInt("set", 0)
                );
                r.acPower = o.optBoolean("acP", false);
                r.acTemp = o.optInt("acT", 24);
                r.acMode = o.optInt("acM", 1);
                r.acFan = o.optInt("acF", 0);
                r.acSwing = o.optBoolean("acS", false);
                r.acHSwing = o.optBoolean("acHS", false);
                r.acDir = o.optInt("acDir", 0);
                r.acTurbo = o.optBoolean("acTb", false);
                r.acEco = o.optBoolean("acEc", false);
                r.acSleep = o.optBoolean("acSl", false);
                r.acFresh = o.optBoolean("acFr", false);
                r.acLedOff = o.optBoolean("acLd", false);
                r.acBreeze = o.optBoolean("acBz", false);
                r.acQuiet = o.optBoolean("acQt", false);
                r.acFollow = o.optBoolean("acFl", false);
                r.acTimerHrs = o.optInt("acTm", 0);
                r.acFahrenheit = o.optBoolean("acFa", false);
                JSONArray cbs = o.optJSONArray("cbs");
                if (cbs != null) {
                    for (int j = 0; j < cbs.length(); j++) {
                        JSONObject c = cbs.getJSONObject(j);
                        r.customButtons.add(new CustomButton(
                                c.optString("l", "Btn"), c.optString("m", "NEC"),
                                c.optInt("a", 0), c.optInt("c", 0),
                                c.optString("p", ""), c.optInt("t", 0)));
                    }
                }
                out.add(r);
            }
        } catch (Exception ignored) {}
        synchronized (LOCK) { memCache = new ArrayList<>(out); }
        return out;
    }

    public void saveRemotes(List<SavedRemote> list) {
        final List<SavedRemote> copy = new ArrayList<>(list);
        synchronized (LOCK) { memCache = copy; }
        SAVE_EXEC.execute(() -> sp.edit().putString("remotes_json", exportJson(copy)).apply());
    }

    public void updateRemote(SavedRemote target) {
        synchronized (LOCK) {
            if (memCache == null) memCache = loadRemotes();
            boolean found = false;
            for (int i = 0; i < memCache.size(); i++) {
                if (memCache.get(i).id.equals(target.id)) { memCache.set(i, target); found = true; break; }
            }
            if (!found) memCache.add(target);
            final List<SavedRemote> copy = new ArrayList<>(memCache);
            SAVE_EXEC.execute(() -> sp.edit().putString("remotes_json", exportJson(copy)).apply());
        }
    }

    public void deleteRemote(String id) {
        synchronized (LOCK) {
            if (memCache == null) memCache = loadRemotes();
            for (int i = memCache.size() - 1; i >= 0; i--) {
                if (memCache.get(i).id.equals(id)) memCache.remove(i);
            }
            final List<SavedRemote> copy = new ArrayList<>(memCache);
            SAVE_EXEC.execute(() -> sp.edit().putString("remotes_json", exportJson(copy)).apply());
        }
    }

    public String exportJson(List<SavedRemote> list) {
        try {
            JSONArray arr = new JSONArray();
            for (SavedRemote r : list) {
                JSONObject o = new JSONObject();
                o.put("id", r.id); o.put("name", r.name); o.put("cat", r.categoryId);
                o.put("brand", r.brand); o.put("room", r.room); o.put("set", r.codeSetIndex);
                o.put("acP", r.acPower); o.put("acT", r.acTemp); o.put("acM", r.acMode);
                o.put("acF", r.acFan); o.put("acS", r.acSwing); o.put("acHS", r.acHSwing);
                o.put("acDir", r.acDir); o.put("acTb", r.acTurbo); o.put("acEc", r.acEco);
                o.put("acSl", r.acSleep); o.put("acFr", r.acFresh); o.put("acLd", r.acLedOff);
                o.put("acBz", r.acBreeze); o.put("acQt", r.acQuiet); o.put("acFl", r.acFollow);
                o.put("acTm", r.acTimerHrs); o.put("acFa", r.acFahrenheit);
                JSONArray cbs = new JSONArray();
                for (CustomButton cb : r.customButtons) {
                    JSONObject c = new JSONObject();
                    c.put("l", cb.label); c.put("m", cb.mode); c.put("a", cb.addr);
                    c.put("c", cb.cmd); c.put("p", cb.prontoHex); c.put("t", cb.tone);
                    cbs.put(c);
                }
                o.put("cbs", cbs);
                arr.put(o);
            }
            return arr.toString();
        } catch (Exception e) { return "[]"; }
    }
}
