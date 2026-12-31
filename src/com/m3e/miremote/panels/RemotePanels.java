package com.m3e.miremote.panels;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.graphics.drawable.ColorDrawable;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.m3e.miremote.data.RemoteCatalog;
import com.m3e.miremote.data.RemoteStore;
import com.m3e.miremote.ir.IrEngine;
import com.m3e.miremote.ui.RButton;
import com.m3e.miremote.ui.RTheme;

import java.util.List;

/**
 * Tailored Material 3 Expressive remote control UIs for all 21 appliance categories.
 */
public class RemotePanels {

    public interface Sender {
        void sendKey(String key);
        void sendAc();
        void sendAcSpecial(String feature);
        void sendCustom(RemoteStore.CustomButton btn);
        void onStateChanged();
    }

    public static View build(Context ctx, RTheme t, RemoteStore store, RemoteStore.SavedRemote remote,
                             RemoteCatalog.CategoryDef cat, Sender sender) {
        switch (cat.panelType) {
            case "ac": return buildAc(ctx, t, store, remote, sender);
            case "fan": return buildFan(ctx, t, store, remote, cat, sender);
            case "media": return buildMedia(ctx, t, store, remote, sender);
            case "camera": return buildCamera(ctx, t, store, remote, sender);
            case "light": return buildLight(ctx, t, store, remote, sender);
            case "heater": return buildHeater(ctx, t, store, remote, sender);
            case "vacuum": return buildVacuum(ctx, t, store, remote, sender);
            case "plug": return buildPlug(ctx, t, store, remote, sender);
            case "custom": return buildCustom(ctx, t, store, remote, sender);
            case "tv":
            default:
                return buildTv(ctx, t, store, remote, cat, sender);
        }
    }

    // =========================================================
    // TV / STB / SMART BOX / PROJECTOR / IPTV / MONITOR
    // =========================================================
    private static View buildTv(Context ctx, RTheme t, RemoteStore store, RemoteStore.SavedRemote r,
                                RemoteCatalog.CategoryDef cat, Sender s) {
        ScrollView sv = new ScrollView(ctx);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout body = col(ctx, 18, 8, 18, 28);
        sv.addView(body);
        int gap = RTheme.dp(ctx, 10);
        int ov = RTheme.alpha(t.onSurface, t.isDark ? 40 : 26);

        // Top row: Power | Source | Mute
        LinearLayout top = row(ctx, RTheme.dp(ctx, 60), 0);
        addIconBtn(top, false, gap, ctx, "power", t.powerRed, Color.WHITE, ov, 24, 1f, "Power", () -> fire(top, store, s, "POWER"));
        addIconLblBtn(top, true, gap, ctx, "source", "Source", t.secondaryContainer, t.onSecondaryContainer, ov, 14f, 1f, () -> fire(top, store, s, "SOURCE"));
        addIconBtn(top, true, gap, ctx, "mute", t.tertiaryContainer, t.onTertiaryContainer, ov, 22, 1f, "Mute", () -> fire(top, store, s, "MUTE"));
        body.addView(top);

        // Middle cluster: VOL rocker | D-PAD | CH rocker
        LinearLayout mid = new LinearLayout(ctx);
        mid.setOrientation(LinearLayout.HORIZONTAL);
        mid.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.topMargin = RTheme.dp(ctx, 18);

        // Volume vertical pill rocker
        LinearLayout volCol = rocker(ctx, t, store, s, "+", "VOL", "−", "VOL_UP", "VOL_DOWN", ov);
        mid.addView(volCol, new LinearLayout.LayoutParams(RTheme.dp(ctx, 66), RTheme.dp(ctx, 196)));

        // Center D-Pad
        View dpad = buildDpad(ctx, t, store, s, ov);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(0, RTheme.dp(ctx, 210), 1f);
        dlp.setMargins(RTheme.dp(ctx, 12), 0, RTheme.dp(ctx, 12), 0);
        mid.addView(dpad, dlp);

        // Channel vertical pill rocker
        LinearLayout chCol = rocker(ctx, t, store, s, "▲", "CH", "▼", "CH_UP", "CH_DOWN", ov);
        mid.addView(chCol, new LinearLayout.LayoutParams(RTheme.dp(ctx, 66), RTheme.dp(ctx, 196)));
        body.addView(mid, mlp);

        // Navigation pills: Back | Home | Menu
        LinearLayout nav = row(ctx, RTheme.dp(ctx, 54), RTheme.dp(ctx, 16));
        addIconLblBtn(nav, false, gap, ctx, "back", "Back", t.surfaceHigh, t.onSurface, ov, 13.5f, 1f, () -> fire(nav, store, s, "BACK"));
        addIconLblBtn(nav, true, gap, ctx, "home", "Home", t.primaryContainer, t.onPrimaryContainer, ov, 13.5f, 1f, () -> fire(nav, store, s, "HOME"));
        addIconLblBtn(nav, true, gap, ctx, "menu", "Menu", t.surfaceHigh, t.onSurface, ov, 13.5f, 1f, () -> fire(nav, store, s, "MENU"));
        body.addView(nav);

        // Playback row (crisp vector icons)
        LinearLayout play = row(ctx, RTheme.dp(ctx, 48), RTheme.dp(ctx, 12));
        addIconBtn(play, false, gap, ctx, "rew", t.surface, t.onSurfaceVariant, ov, 20f, 1f, "Rewind", () -> fire(play, store, s, "REW"));
        addIconBtn(play, true, gap, ctx, "play", t.surface, t.onSurface, ov, 20f, 1.3f, "Play/Pause", () -> fire(play, store, s, "PLAY"));
        addIconBtn(play, true, gap, ctx, "ff", t.surface, t.onSurfaceVariant, ov, 20f, 1f, "Fast forward", () -> fire(play, store, s, "FF"));
        body.addView(play);

        // Extra TV/STB/Projector keys with crisp leading icons
        LinearLayout ex1 = row(ctx, RTheme.dp(ctx, 44), RTheme.dp(ctx, 12));
        if ("projector".equals(cat.id)) {
            addIconLblBtn(ex1, false, gap, ctx, "snow", "Freeze", t.surfaceHigh, t.onSurface, ov, 12.5f, 1f, () -> fire(ex1, store, s, "FREEZE"));
            addIconLblBtn(ex1, true, gap, ctx, "aspect", "Key −", t.surfaceHigh, t.onSurface, ov, 12.5f, 1f, () -> fire(ex1, store, s, "KEYSTONE_DOWN"));
            addIconLblBtn(ex1, true, gap, ctx, "aspect", "Key +", t.surfaceHigh, t.onSurface, ov, 12.5f, 1f, () -> fire(ex1, store, s, "KEYSTONE_UP"));
            addIconLblBtn(ex1, true, gap, ctx, "moon", "Blank", t.surfaceHigh, t.onSurface, ov, 12.5f, 1f, () -> fire(ex1, store, s, "BLANK"));
        } else {
            addIconLblBtn(ex1, false, gap, ctx, "guide", "Guide", t.surfaceHigh, t.onSurface, ov, 12.5f, 1f, () -> fire(ex1, store, s, "GUIDE"));
            addIconLblBtn(ex1, true, gap, ctx, "info", "Info", t.surfaceHigh, t.onSurface, ov, 12.5f, 1f, () -> fire(ex1, store, s, "INFO"));
            addIconLblBtn(ex1, true, gap, ctx, "recall", "Prev", t.surfaceHigh, t.onSurface, ov, 12.5f, 1f, () -> fire(ex1, store, s, "RECALL"));
            addIconLblBtn(ex1, true, gap, ctx, "exit", "Exit", t.surfaceHigh, t.onSurface, ov, 12.5f, 1f, () -> fire(ex1, store, s, "EXIT"));
        }
        body.addView(ex1);

        LinearLayout ex2 = row(ctx, RTheme.dp(ctx, 42), RTheme.dp(ctx, 8));
        addIconLblBtn(ex2, false, gap, ctx, "sub", "Sub", t.surface, t.onSurfaceVariant, ov, 12f, 1f, () -> fire(ex2, store, s, "SUB"));
        addIconLblBtn(ex2, true, gap, ctx, "audio", "Audio", t.surface, t.onSurfaceVariant, ov, 12f, 1f, () -> fire(ex2, store, s, "AUDIO"));
        addIconLblBtn(ex2, true, gap, ctx, "aspect", "Aspect", t.surface, t.onSurfaceVariant, ov, 12f, 1f, () -> fire(ex2, store, s, "ASPECT"));
        addIconLblBtn(ex2, true, gap, ctx, "moon", "Sleep", t.surface, t.onSurfaceVariant, ov, 12f, 1f, () -> fire(ex2, store, s, "SLEEP"));
        body.addView(ex2);

        // Color keys (R/G/Y/B)
        LinearLayout colors = row(ctx, RTheme.dp(ctx, 34), RTheme.dp(ctx, 12));
        int[] cols = {0xFFE53935, 0xFF43A047, 0xFFFDD835, 0xFF1E88E5};
        String[] ckeys = {"RED", "GREEN", "YELLOW", "BLUE"};
        for (int i = 0; i < 4; i++) {
            final String ck = ckeys[i];
            addBtn(colors, i > 0, gap, ctx, "", cols[i], Color.WHITE, 0x33FFFFFF, 12f, 1f, () -> fire(colors, store, s, ck));
        }
        body.addView(colors);

        // Collapsible 123 Number Pad
        LinearLayout numPad = new LinearLayout(ctx);
        numPad.setOrientation(LinearLayout.VERTICAL);
        numPad.setVisibility(View.GONE);
        String[][] nRows = {{"1", "2", "3"}, {"4", "5", "6"}, {"7", "8", "9"}, {"*", "0", "#"}};
        for (int i = 0; i < 4; i++) {
            LinearLayout nr = row(ctx, RTheme.dp(ctx, 48), RTheme.dp(ctx, 8));
            for (int j = 0; j < 3; j++) {
                final String d = nRows[i][j];
                addBtn(nr, j > 0, gap, ctx, d, t.surfaceLowest, t.onSurface, ov, 18f, 1f, () -> fire(nr, store, s, d));
            }
            numPad.addView(nr);
        }

        RButton toggleNum = new RButton(ctx).label("123  Number Pad")
                .colors(t.surfaceHigh, t.onSurfaceVariant, ov).sizeDp(14f).shape(0.85f, 0.3f);
        toggleNum.action(() -> {
            RTheme.haptic(toggleNum, store.isHaptics());
            boolean show = numPad.getVisibility() != View.VISIBLE;
            numPad.setVisibility(show ? View.VISIBLE : View.GONE);
            toggleNum.label(show ? "Hide Number Pad" : "123  Number Pad");
        });
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, RTheme.dp(ctx, 44));
        tlp.topMargin = RTheme.dp(ctx, 14);
        body.addView(toggleNum, tlp);
        body.addView(numPad);

        return sv;
    }

    // =========================================================
    // AIR CONDITIONER (Complete Midea / Gree / Mi Remote Panel!)
    // =========================================================
    private static View buildAc(Context ctx, RTheme t, RemoteStore store, RemoteStore.SavedRemote r, Sender s) {
        ScrollView sv = new ScrollView(ctx);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout body = col(ctx, 18, 8, 18, 28);
        sv.addView(body);
        int gap = RTheme.dp(ctx, 9);
        int ov = RTheme.alpha(t.onSurface, t.isDark ? 40 : 26);

        String[] modes = {"Auto", "Cool", "Dry", "Fan", "Heat"};
        String[] fans = {"Auto", "Low", "Med", "High"};
        String[] dirs = {"Auto", "Up", "Mid", "Down", "Fixed"};

        // Hero Thermostat Display Card
        FrameLayout heroWrap = new FrameLayout(ctx);
        LinearLayout hero = new LinearLayout(ctx);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        hero.setPadding(RTheme.dp(ctx, 20), RTheme.dp(ctx, 22), RTheme.dp(ctx, 20), RTheme.dp(ctx, 20));
        heroWrap.addView(hero, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView unitChip = new TextView(ctx);
        unitChip.setTextSize(12f);
        unitChip.setTypeface(RTheme.fontBold());
        unitChip.setPadding(RTheme.dp(ctx, 11), RTheme.dp(ctx, 5), RTheme.dp(ctx, 11), RTheme.dp(ctx, 5));
        FrameLayout.LayoutParams uclp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END);
        uclp.setMargins(0, RTheme.dp(ctx, 14), RTheme.dp(ctx, 14), 0);
        heroWrap.addView(unitChip, uclp);

        TextView stateBadge = new TextView(ctx);
        stateBadge.setTextSize(13f);
        stateBadge.setTypeface(RTheme.fontBold());
        hero.addView(stateBadge);

        TextView tempTv = new TextView(ctx);
        tempTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 68f);
        tempTv.setTypeface(RTheme.fontBold());
        tempTv.setIncludeFontPadding(false);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = RTheme.dp(ctx, 4);
        hero.addView(tempTv, tlp);

        TextView subTv = new TextView(ctx);
        subTv.setTextSize(12.5f);
        subTv.setTypeface(RTheme.fontMed());
        subTv.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = RTheme.dp(ctx, 4);
        hero.addView(subTv, slp);
        body.addView(heroWrap);

        TextView[] modeChips = new TextView[modes.length];
        TextView[] fanChips = new TextView[fans.length];
        RButton vSwingBtn = new RButton(ctx);
        RButton hSwingBtn = new RButton(ctx);
        RButton dirBtn = new RButton(ctx);
        RButton turboBtn = new RButton(ctx);
        RButton ecoBtn = new RButton(ctx);
        RButton sleepBtn = new RButton(ctx);
        RButton freshBtn = new RButton(ctx);
        RButton cleanBtn = new RButton(ctx);
        RButton ledBtn = new RButton(ctx);
        RButton breezeBtn = new RButton(ctx);
        RButton quietBtn = new RButton(ctx);
        RButton followBtn = new RButton(ctx);
        RButton pwrBtn = new RButton(ctx);
        TextView timerValTv = new TextView(ctx);

        Runnable refresh = () -> {
            hero.setBackground(RTheme.round(r.acPower ? t.primaryContainer : t.surfaceHigh, RTheme.dpf(ctx, 30)));
            int fg = r.acPower ? t.onPrimaryContainer : t.onSurfaceVariant;
            unitChip.setText(r.acFahrenheit ? "°F" : "°C");
            unitChip.setTextColor(r.acPower ? t.onPrimaryContainer : t.onSurface);
            unitChip.setBackground(RTheme.ripple(r.acPower ? RTheme.alpha(t.primary, 40) : t.surfaceHighest, RTheme.alpha(t.primary, 36), RTheme.dpf(ctx, 12)));

            stateBadge.setText(r.acPower ? "ON  ·  " + modes[r.acMode] : "POWER OFF");
            stateBadge.setTextColor(fg);
            int dispTemp = r.acFahrenheit ? (int) Math.round(r.acTemp * 9.0 / 5.0 + 32) : r.acTemp;
            tempTv.setText(dispTemp + "°");
            tempTv.setTextColor(r.acPower ? t.onPrimaryContainer : t.onSurface);

            StringBuilder sb = new StringBuilder("Fan: ").append(fans[r.acFan]);
            if (r.acSwing) sb.append(" · V-Swing");
            if (r.acHSwing) sb.append(" · H-Swing");
            if (r.acTurbo) sb.append(" · Turbo");
            if (r.acEco) sb.append(" · Eco");
            if (r.acSleep) sb.append(" · Sleep");
            if (r.acQuiet) sb.append(" · Quiet");
            if (r.acLedOff) sb.append(" · LED Off");
            if (r.acTimerHrs > 0) sb.append(" · ").append(r.acTimerHrs).append("h");
            subTv.setText(sb.toString());
            subTv.setTextColor(RTheme.alpha(fg, 210));

            pwrBtn.iconLabel("power", r.acPower ? "OFF" : "ON")
                    .colors(r.acPower ? t.powerRed : t.primary, r.acPower ? Color.WHITE : t.onPrimary, ov);

            styleToggleIcon(vSwingBtn, "vswing", "V-Swing", r.acSwing, t, ov);
            styleToggleIcon(hSwingBtn, "hswing", "H-Swing", r.acHSwing, t, ov);
            dirBtn.iconLabel("dir", "Dir: " + dirs[Math.min(r.acDir, dirs.length - 1)])
                    .colors(t.surfaceHigh, t.onSurface, ov).sizeDp(12f).shape(0.85f, 0.28f);

            styleToggleIcon(turboBtn, "bolt", "Turbo", r.acTurbo, t, ov);
            styleToggleIcon(ecoBtn, "leaf", "Eco", r.acEco, t, ov);
            styleToggleIcon(sleepBtn, "moon", "Sleep", r.acSleep, t, ov);
            styleToggleIcon(freshBtn, "sparkle", "Fresh", r.acFresh, t, ov);
            cleanBtn.iconLabel("clean", "Clean").colors(t.surfaceHigh, t.onSurface, ov).sizeDp(12f).shape(0.85f, 0.28f);
            styleToggleIcon(ledBtn, "light", r.acLedOff ? "LED Off" : "LED On", r.acLedOff, t, ov);
            styleToggleIcon(breezeBtn, "wind", "Breeze", r.acBreeze, t, ov);
            styleToggleIcon(quietBtn, "quiet", "Quiet", r.acQuiet, t, ov);
            styleToggleIcon(followBtn, "pin", "Follow", r.acFollow, t, ov);

            timerValTv.setText(r.acTimerHrs == 0 ? "Off" : r.acTimerHrs + " hr");

            for (int i = 0; i < modeChips.length; i++) {
                boolean sel = (i == r.acMode);
                modeChips[i].setBackground(RTheme.ripple(sel ? t.primary : t.surfaceHigh, RTheme.alpha(t.primary, 32), RTheme.dpf(ctx, 16)));
                modeChips[i].setTextColor(sel ? t.onPrimary : t.onSurface);
            }
            for (int i = 0; i < fanChips.length; i++) {
                boolean sel = (i == r.acFan);
                fanChips[i].setBackground(RTheme.ripple(sel ? t.secondaryContainer : t.surfaceHigh, RTheme.alpha(t.primary, 32), RTheme.dpf(ctx, 16)));
                fanChips[i].setTextColor(sel ? t.onSecondaryContainer : t.onSurface);
            }
        };

        unitChip.setOnClickListener(v -> {
            RTheme.haptic(v, store.isHaptics());
            r.acFahrenheit = !r.acFahrenheit;
            s.onStateChanged(); refresh.run();
        });

        // Temp - | Power | Temp +
        LinearLayout tempRow = row(ctx, RTheme.dp(ctx, 64), RTheme.dp(ctx, 12));
        addBtn(tempRow, false, gap, ctx, "−", t.surfaceLowest, t.onSurface, ov, 32f, 1f, () -> {
            RTheme.haptic(tempRow, store.isHaptics());
            if (r.acTemp > 16) r.acTemp--;
            r.acPower = true; s.sendAc(); s.onStateChanged(); refresh.run();
        });
        pwrBtn.sizeDp(15.5f).shape(0.75f, 0.25f).action(() -> {
            RTheme.hapticStrong(pwrBtn, store.isHaptics());
            r.acPower = !r.acPower; s.sendAc(); s.onStateChanged(); refresh.run();
        });
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.3f);
        plp.leftMargin = gap;
        tempRow.addView(pwrBtn, plp);
        addBtn(tempRow, true, gap, ctx, "+", t.surfaceLowest, t.onSurface, ov, 32f, 1f, () -> {
            RTheme.haptic(tempRow, store.isHaptics());
            if (r.acTemp < 30) r.acTemp++;
            r.acPower = true; s.sendAc(); s.onStateChanged(); refresh.run();
        });
        body.addView(tempRow);

        // Modes
        body.addView(sectionLbl(ctx, t, "Mode"));
        LinearLayout mRow = row(ctx, RTheme.dp(ctx, 44), 0);
        for (int i = 0; i < modes.length; i++) {
            final int idx = i;
            TextView tv = chip(ctx, modes[i]);
            tv.setOnClickListener(v -> {
                RTheme.haptic(v, store.isHaptics());
                r.acMode = idx; r.acPower = true; s.sendAc(); s.onStateChanged(); refresh.run();
            });
            modeChips[i] = tv;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            if (i > 0) lp.leftMargin = RTheme.dp(ctx, 6);
            mRow.addView(tv, lp);
        }
        body.addView(mRow);

        // Fan speed
        body.addView(sectionLbl(ctx, t, "Fan Speed"));
        LinearLayout fRow = row(ctx, RTheme.dp(ctx, 44), 0);
        for (int i = 0; i < fans.length; i++) {
            final int idx = i;
            TextView tv = chip(ctx, fans[i]);
            tv.setOnClickListener(v -> {
                RTheme.haptic(v, store.isHaptics());
                r.acFan = idx; r.acPower = true; s.sendAc(); s.onStateChanged(); refresh.run();
            });
            fanChips[i] = tv;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            if (i > 0) lp.leftMargin = RTheme.dp(ctx, 7);
            fRow.addView(tv, lp);
        }
        body.addView(fRow);

        // Airflow & Swing
        body.addView(sectionLbl(ctx, t, "Airflow & Swing"));
        LinearLayout airRow = row(ctx, RTheme.dp(ctx, 46), 0);
        vSwingBtn.action(() -> { RTheme.haptic(vSwingBtn, store.isHaptics()); r.acSwing = !r.acSwing; s.sendAcSpecial("SWING"); s.onStateChanged(); refresh.run(); });
        hSwingBtn.action(() -> { RTheme.haptic(hSwingBtn, store.isHaptics()); r.acHSwing = !r.acHSwing; s.sendAcSpecial("HSWING"); s.onStateChanged(); refresh.run(); });
        dirBtn.action(() -> { RTheme.haptic(dirBtn, store.isHaptics()); r.acDir = (r.acDir + 1) % dirs.length; s.sendAcSpecial("DIR"); s.onStateChanged(); refresh.run(); });
        addWeight(airRow, vSwingBtn, 1f, 0);
        addWeight(airRow, hSwingBtn, 1f, gap);
        addWeight(airRow, dirBtn, 1.15f, gap);
        body.addView(airRow);

        // Midea / Mi Remote Special Features (3x3 crisp grid)
        body.addView(sectionLbl(ctx, t, "Features (Midea / Smart AC)"));
        LinearLayout f1 = row(ctx, RTheme.dp(ctx, 46), 0);
        turboBtn.action(() -> { RTheme.haptic(turboBtn, store.isHaptics()); r.acTurbo = !r.acTurbo; s.sendAcSpecial("TURBO"); s.onStateChanged(); refresh.run(); });
        ecoBtn.action(() -> { RTheme.haptic(ecoBtn, store.isHaptics()); r.acEco = !r.acEco; s.sendAcSpecial("ECO"); s.onStateChanged(); refresh.run(); });
        sleepBtn.action(() -> { RTheme.haptic(sleepBtn, store.isHaptics()); r.acSleep = !r.acSleep; s.sendAcSpecial("SLEEP"); s.onStateChanged(); refresh.run(); });
        addWeight(f1, turboBtn, 1f, 0); addWeight(f1, ecoBtn, 1f, gap); addWeight(f1, sleepBtn, 1f, gap);
        body.addView(f1);

        LinearLayout f2 = row(ctx, RTheme.dp(ctx, 46), gap);
        freshBtn.action(() -> { RTheme.haptic(freshBtn, store.isHaptics()); r.acFresh = !r.acFresh; s.sendAcSpecial("FRESH"); s.onStateChanged(); refresh.run(); });
        cleanBtn.action(() -> { RTheme.haptic(cleanBtn, store.isHaptics()); s.sendAcSpecial("CLEAN"); });
        ledBtn.action(() -> { RTheme.haptic(ledBtn, store.isHaptics()); r.acLedOff = !r.acLedOff; s.sendAcSpecial("LED"); s.onStateChanged(); refresh.run(); });
        addWeight(f2, freshBtn, 1f, 0); addWeight(f2, cleanBtn, 1f, gap); addWeight(f2, ledBtn, 1f, gap);
        body.addView(f2);

        LinearLayout f3 = row(ctx, RTheme.dp(ctx, 46), gap);
        breezeBtn.action(() -> { RTheme.haptic(breezeBtn, store.isHaptics()); r.acBreeze = !r.acBreeze; s.sendAcSpecial("BREEZE"); s.onStateChanged(); refresh.run(); });
        quietBtn.action(() -> { RTheme.haptic(quietBtn, store.isHaptics()); r.acQuiet = !r.acQuiet; s.sendAcSpecial("QUIET"); s.onStateChanged(); refresh.run(); });
        followBtn.action(() -> { RTheme.haptic(followBtn, store.isHaptics()); r.acFollow = !r.acFollow; s.sendAcSpecial("FOLLOW"); s.onStateChanged(); refresh.run(); });
        addWeight(f3, breezeBtn, 1f, 0); addWeight(f3, quietBtn, 1f, gap); addWeight(f3, followBtn, 1f, gap);
        body.addView(f3);

        // Timer stepper card
        LinearLayout tCard = new LinearLayout(ctx);
        tCard.setOrientation(LinearLayout.HORIZONTAL);
        tCard.setGravity(Gravity.CENTER_VERTICAL);
        tCard.setBackground(RTheme.round(t.surfaceHigh, RTheme.dpf(ctx, 20)));
        tCard.setPadding(RTheme.dp(ctx, 16), RTheme.dp(ctx, 10), RTheme.dp(ctx, 12), RTheme.dp(ctx, 10));
        LinearLayout.LayoutParams tclp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tclp.topMargin = RTheme.dp(ctx, 12);
        TextView tLbl = new TextView(ctx);
        tLbl.setText("Timer"); tLbl.setTextSize(14.5f); tLbl.setTypeface(RTheme.fontMed()); tLbl.setTextColor(t.onSurface);
        tCard.addView(tLbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        RButton tMinus = new RButton(ctx).label("−").colors(t.surfaceHighest, t.onSurface, ov).sizeDp(20f).shape(1f, 0.3f)
                .action(() -> { RTheme.haptic(tCard, store.isHaptics()); if (r.acTimerHrs > 0) r.acTimerHrs--; s.sendKey("TIMER"); s.onStateChanged(); refresh.run(); });
        timerValTv.setTextSize(14.5f); timerValTv.setTypeface(RTheme.fontBold()); timerValTv.setTextColor(t.primary);
        timerValTv.setGravity(Gravity.CENTER);
        timerValTv.setLayoutParams(new LinearLayout.LayoutParams(RTheme.dp(ctx, 64), ViewGroup.LayoutParams.WRAP_CONTENT));
        RButton tPlus = new RButton(ctx).label("+").colors(t.surfaceHighest, t.onSurface, ov).sizeDp(20f).shape(1f, 0.3f)
                .action(() -> { RTheme.haptic(tCard, store.isHaptics()); if (r.acTimerHrs < 24) r.acTimerHrs++; s.sendKey("TIMER"); s.onStateChanged(); refresh.run(); });
        tCard.addView(tMinus, new LinearLayout.LayoutParams(RTheme.dp(ctx, 40), RTheme.dp(ctx, 36)));
        tCard.addView(timerValTv);
        tCard.addView(tPlus, new LinearLayout.LayoutParams(RTheme.dp(ctx, 40), RTheme.dp(ctx, 36)));
        body.addView(tCard, tclp);

        refresh.run();
        return sv;
    }

    private static void styleToggleIcon(RButton b, String icon, String label, boolean on, RTheme t, int ov) {
        b.iconLabel(icon, label)
                .colors(on ? t.primaryContainer : t.surfaceHigh,
                        on ? t.onPrimaryContainer : t.onSurface, ov)
                .sizeDp(12f).shape(0.85f, 0.28f);
    }

    private static void addIconLblBtn(LinearLayout parent, boolean ml, int gap, Context ctx,
                                      String icon, String label, int bg, int fg, int ov, float sp, float weight, Runnable act) {
        RButton b = new RButton(ctx).iconLabel(icon, label).colors(bg, fg, ov).sizeDp(sp).shape(0.85f, 0.28f).action(act);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight);
        if (ml) lp.leftMargin = gap;
        parent.addView(b, lp);
    }

    private static void addWeight(LinearLayout row, View v, float w, int leftMargin) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, w);
        lp.leftMargin = leftMargin;
        row.addView(v, lp);
    }

    // =========================================================
    // FAN / AIR COOLER / AIR PURIFIER
    // =========================================================
    private static View buildFan(Context ctx, RTheme t, RemoteStore store, RemoteStore.SavedRemote r,
                                 RemoteCatalog.CategoryDef cat, Sender s) {
        ScrollView sv = new ScrollView(ctx);
        LinearLayout body = col(ctx, 20, 10, 20, 28);
        sv.addView(body);
        int gap = RTheme.dp(ctx, 10);
        int ov = RTheme.alpha(t.onSurface, t.isDark ? 40 : 26);

        // Hero power circle (vector icon)
        RButton pwr = new RButton(ctx).icon("power", Color.WHITE, 46f, "Power").colors(t.powerRed, Color.WHITE, 0x33FFFFFF).shape(1f, 0.3f)
                .action(() -> fire(body, store, s, "POWER"));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(RTheme.dp(ctx, 112), RTheme.dp(ctx, 112));
        plp.gravity = Gravity.CENTER_HORIZONTAL;
        plp.bottomMargin = RTheme.dp(ctx, 18);
        body.addView(pwr, plp);

        // Speed - / +
        LinearLayout sp = row(ctx, RTheme.dp(ctx, 60), 0);
        addBtn(sp, false, gap, ctx, "Speed −", t.surfaceLowest, t.onSurface, ov, 16.5f, 1f, () -> fire(sp, store, s, "SPEED_DOWN"));
        addBtn(sp, true, gap, ctx, "Speed +", t.primaryContainer, t.onPrimaryContainer, ov, 16.5f, 1f, () -> fire(sp, store, s, "SPEED_UP"));
        body.addView(sp);

        // Direct Speed 1..6 pills
        LinearLayout nums = row(ctx, RTheme.dp(ctx, 48), RTheme.dp(ctx, 12));
        for (int i = 1; i <= 6; i++) {
            final String k = String.valueOf(i);
            addBtn(nums, i > 1, RTheme.dp(ctx, 7), ctx, k, t.surfaceHigh, t.onSurface, ov, 17f, 1f, () -> fire(nums, store, s, k));
        }
        body.addView(nums);

        LinearLayout m = row(ctx, RTheme.dp(ctx, 52), RTheme.dp(ctx, 12));
        addIconLblBtn(m, false, gap, ctx, "dir", "Mode", t.secondaryContainer, t.onSecondaryContainer, ov, 13f, 1f, () -> fire(m, store, s, "MODE"));
        addIconLblBtn(m, true, gap, ctx, "vswing", "V-Swing", t.secondaryContainer, t.onSecondaryContainer, ov, 13f, 1f, () -> fire(m, store, s, "SWING"));
        addIconLblBtn(m, true, gap, ctx, "hswing", "H-Swing", t.secondaryContainer, t.onSecondaryContainer, ov, 13f, 1f, () -> fire(m, store, s, "HSWING"));
        body.addView(m);

        LinearLayout ex = row(ctx, RTheme.dp(ctx, 50), RTheme.dp(ctx, 10));
        addIconLblBtn(ex, false, gap, ctx, "bolt", "Boost", t.tertiaryContainer, t.onTertiaryContainer, ov, 12.5f, 1f, () -> fire(ex, store, s, "BOOST"));
        addIconLblBtn(ex, true, gap, ctx, "moon", "Sleep", t.tertiaryContainer, t.onTertiaryContainer, ov, 12.5f, 1f, () -> fire(ex, store, s, "SLEEP"));
        addIconLblBtn(ex, true, gap, ctx, "timer", "Timer", t.tertiaryContainer, t.onTertiaryContainer, ov, 12.5f, 1f, () -> fire(ex, store, s, "TIMER"));
        body.addView(ex);

        LinearLayout ex2 = row(ctx, RTheme.dp(ctx, 48), RTheme.dp(ctx, 10));
        addIconLblBtn(ex2, false, gap, ctx, "cooler".equals(cat.id) ? "drop" : "wind",
                "cooler".equals(cat.id) ? "Cool" : "Breeze", t.surfaceHigh, t.onSurface, ov, 12.5f, 1f, () -> fire(ex2, store, s, "COOL"));
        addIconLblBtn(ex2, true, gap, ctx, "purifier".equals(cat.id) ? "lock" : "light",
                "purifier".equals(cat.id) ? "Lock" : "Light", t.surfaceHigh, t.onSurface, ov, 12.5f, 1f, () -> fire(ex2, store, s, "purifier".equals(cat.id) ? "LOCK" : "LIGHT"));
        addIconLblBtn(ex2, true, gap, ctx, "purifier".equals(cat.id) ? "clean" : "sparkle",
                "purifier".equals(cat.id) ? "Reset" : "Ion", t.surfaceHigh, t.onSurface, ov, 12.5f, 1f, () -> fire(ex2, store, s, "purifier".equals(cat.id) ? "RESET" : "ION"));
        body.addView(ex2);

        return sv;
    }

    // =========================================================
    // MEDIA: DVD / SPEAKERS / A/V RECEIVER / GAMING
    // =========================================================
    private static View buildMedia(Context ctx, RTheme t, RemoteStore store, RemoteStore.SavedRemote r, Sender s) {
        ScrollView sv = new ScrollView(ctx);
        LinearLayout body = col(ctx, 18, 10, 18, 28);
        sv.addView(body);
        int gap = RTheme.dp(ctx, 10);
        int ov = RTheme.alpha(t.onSurface, t.isDark ? 40 : 26);

        LinearLayout top = row(ctx, RTheme.dp(ctx, 58), 0);
        addIconBtn(top, false, gap, ctx, "power", t.powerRed, Color.WHITE, ov, 24f, 1f, "Power", () -> fire(top, store, s, "POWER"));
        addBtn(top, true, gap, ctx, "Input", t.secondaryContainer, t.onSecondaryContainer, ov, 15f, 1f, () -> fire(top, store, s, "SOURCE"));
        addIconBtn(top, true, gap, ctx, "mute", t.tertiaryContainer, t.onTertiaryContainer, ov, 22f, 1f, "Mute", () -> fire(top, store, s, "MUTE"));
        body.addView(top);

        // Big Volume row
        LinearLayout vol = row(ctx, RTheme.dp(ctx, 64), RTheme.dp(ctx, 16));
        addBtn(vol, false, gap, ctx, "VOL −", t.surfaceLowest, t.onSurface, ov, 18f, 1f, () -> fire(vol, store, s, "VOL_DOWN"));
        addBtn(vol, true, gap, ctx, "VOL +", t.primaryContainer, t.onPrimaryContainer, ov, 18f, 1f, () -> fire(vol, store, s, "VOL_UP"));
        body.addView(vol);

        // Playback Deck (vector icons)
        LinearLayout deck = row(ctx, RTheme.dp(ctx, 62), RTheme.dp(ctx, 16));
        addIconBtn(deck, false, gap, ctx, "rew", t.surfaceHigh, t.onSurface, ov, 22f, 1f, "Rewind", () -> fire(deck, store, s, "REW"));
        addIconBtn(deck, true, gap, ctx, "play", t.primary, t.onPrimary, 0x33FFFFFF, 24f, 1.3f, "Play", () -> fire(deck, store, s, "PLAY"));
        addIconBtn(deck, true, gap, ctx, "pause", t.secondaryContainer, t.onSecondaryContainer, ov, 22f, 1f, "Pause", () -> fire(deck, store, s, "PAUSE"));
        addIconBtn(deck, true, gap, ctx, "ff", t.surfaceHigh, t.onSurface, ov, 22f, 1f, "Fast forward", () -> fire(deck, store, s, "FF"));
        body.addView(deck);

        LinearLayout deck2 = row(ctx, RTheme.dp(ctx, 50), RTheme.dp(ctx, 10));
        addIconBtn(deck2, false, gap, ctx, "stop", t.surfaceHigh, t.onSurface, ov, 20f, 1f, "Stop", () -> fire(deck2, store, s, "STOP"));
        addIconBtn(deck2, true, gap, ctx, "eject", t.surfaceHigh, t.onSurface, ov, 20f, 1f, "Eject", () -> fire(deck2, store, s, "EJECT"));
        addBtn(deck2, true, gap, ctx, "EQ", t.tertiaryContainer, t.onTertiaryContainer, ov, 14.5f, 1f, () -> fire(deck2, store, s, "EQ"));
        body.addView(deck2);

        // D-Pad for menus/Blu-ray/Xbox
        LinearLayout dWrap = new LinearLayout(ctx);
        dWrap.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, RTheme.dp(ctx, 198));
        dlp.topMargin = RTheme.dp(ctx, 16);
        dWrap.addView(buildDpad(ctx, t, store, s, ov), new LinearLayout.LayoutParams(RTheme.dp(ctx, 198), RTheme.dp(ctx, 198)));
        body.addView(dWrap, dlp);

        LinearLayout bRow = row(ctx, RTheme.dp(ctx, 48), RTheme.dp(ctx, 14));
        addBtn(bRow, false, gap, ctx, "Bass −", t.surface, t.onSurfaceVariant, ov, 14f, 1f, () -> fire(bRow, store, s, "BASS_DOWN"));
        addBtn(bRow, true, gap, ctx, "Bass +", t.surface, t.onSurfaceVariant, ov, 14f, 1f, () -> fire(bRow, store, s, "BASS_UP"));
        addBtn(bRow, true, gap, ctx, "Back", t.surfaceHigh, t.onSurface, ov, 14f, 1f, () -> fire(bRow, store, s, "BACK"));
        body.addView(bRow);
        return sv;
    }

    // =========================================================
    // CAMERA / DSLR
    // =========================================================
    private static View buildCamera(Context ctx, RTheme t, RemoteStore store, RemoteStore.SavedRemote r, Sender s) {
        LinearLayout body = col(ctx, 22, 16, 22, 28);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        int gap = RTheme.dp(ctx, 12);
        int ov = RTheme.alpha(t.onSurface, t.isDark ? 40 : 26);

        RButton shutter = new RButton(ctx).label("SHUTTER").colors(t.primary, t.onPrimary, 0x33FFFFFF)
                .sizeDp(20f).shape(1f, 0.34f).action(() -> fire(body, store, s, "SHUTTER"));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(RTheme.dp(ctx, 176), RTheme.dp(ctx, 176));
        slp.bottomMargin = RTheme.dp(ctx, 28);
        body.addView(shutter, slp);

        LinearLayout r1 = row(ctx, RTheme.dp(ctx, 60), 0);
        addIconLblBtn(r1, false, gap, ctx, "timer", "2s Timer", t.secondaryContainer, t.onSecondaryContainer, ov, 14.5f, 1f, () -> fire(r1, store, s, "DELAY2S"));
        addIconLblBtn(r1, true, gap, ctx, "rec", "REC", t.powerRed, Color.WHITE, ov, 14.5f, 1f, () -> fire(r1, store, s, "RECORD"));
        body.addView(r1);

        LinearLayout r2 = row(ctx, RTheme.dp(ctx, 58), RTheme.dp(ctx, 14));
        addBtn(r2, false, gap, ctx, "Zoom −", t.surfaceLowest, t.onSurface, ov, 15f, 1f, () -> fire(r2, store, s, "ZOOM_OUT"));
        addBtn(r2, true, gap, ctx, "Zoom +", t.surfaceLowest, t.onSurface, ov, 15f, 1f, () -> fire(r2, store, s, "ZOOM_IN"));
        body.addView(r2);

        LinearLayout r3 = row(ctx, RTheme.dp(ctx, 54), RTheme.dp(ctx, 14));
        addIconLblBtn(r3, false, gap, ctx, "spot", "Focus", t.tertiaryContainer, t.onTertiaryContainer, ov, 14f, 1f, () -> fire(r3, store, s, "FOCUS"));
        addIconLblBtn(r3, true, gap, ctx, "menu", "Menu", t.surfaceHigh, t.onSurface, ov, 14f, 1f, () -> fire(r3, store, s, "MENU"));
        body.addView(r3);
        return body;
    }

    // =========================================================
    // RGB LED STRIP / LIGHT (Real 24-Key NEC 0x00 Color Palette!)
    // =========================================================
    private static View buildLight(Context ctx, RTheme t, RemoteStore store, RemoteStore.SavedRemote r, Sender s) {
        ScrollView sv = new ScrollView(ctx);
        LinearLayout body = col(ctx, 18, 10, 18, 28);
        sv.addView(body);
        int gap = RTheme.dp(ctx, 10);
        int ov = RTheme.alpha(t.onSurface, t.isDark ? 40 : 26);

        LinearLayout top = row(ctx, RTheme.dp(ctx, 58), 0);
        addBtn(top, false, gap, ctx, "Dim −", t.surfaceHigh, t.onSurface, ov, 14.5f, 1f, () -> fire(top, store, s, "BRIGHT_DOWN"));
        addBtn(top, true, gap, ctx, "Dim +", t.surfaceHigh, t.onSurface, ov, 14.5f, 1f, () -> fire(top, store, s, "BRIGHT_UP"));
        addBtn(top, true, gap, ctx, "OFF", t.surfaceHighest, t.onSurface, ov, 15f, 1f, () -> fire(top, store, s, "OFF"));
        addBtn(top, true, gap, ctx, "ON", t.powerRed, Color.WHITE, ov, 15f, 1f, () -> fire(top, store, s, "ON"));
        body.addView(top);

        // 4 rows of vibrant RGB swatches matching physical 24-key IR LED remote!
        int[][] swatches = {
                {0xFFE53935, 0xFF43A047, 0xFF1E88E5, 0xFFFFFFFF},
                {0xFFFF7043, 0xFF66BB6A, 0xFF3949AB, 0xFFFFB74D},
                {0xFFFFA726, 0xFF26A69A, 0xFF7E57C2, 0xFFFFCA28},
                {0xFFFDD835, 0xFF29B6F6, 0xFFEC407A, 0xFFAB47BC}
        };
        String[][] labels = {
                {"R", "G", "B", "W"},
                {"", "", "", ""},
                {"", "", "", ""},
                {"", "", "", ""}
        };
        String[][] keys = {
                {"R", "G", "B", "W"},
                {"C1", "C2", "C3", "C4"},
                {"C5", "C6", "C7", "C8"},
                {"C9", "C10", "C11", "C12"}
        };
        for (int i = 0; i < 4; i++) {
            LinearLayout cr = row(ctx, RTheme.dp(ctx, 58), RTheme.dp(ctx, 10));
            for (int j = 0; j < 4; j++) {
                final String k = keys[i][j];
                int bg = swatches[i][j];
                int fg = (bg == 0xFFFFFFFF || bg == 0xFFFDD835) ? 0xFF1F1F1F : Color.WHITE;
                addBtn(cr, j > 0, gap, ctx, labels[i][j], bg, fg, 0x33000000, 17f, 1f, () -> fire(cr, store, s, k));
            }
            body.addView(cr);
        }

        LinearLayout fx = row(ctx, RTheme.dp(ctx, 50), RTheme.dp(ctx, 16));
        addIconLblBtn(fx, false, gap, ctx, "bolt", "Flash", t.secondaryContainer, t.onSecondaryContainer, ov, 12.5f, 1f, () -> fire(fx, store, s, "FLASH"));
        addIconLblBtn(fx, true, gap, ctx, "sparkle", "Strobe", t.secondaryContainer, t.onSecondaryContainer, ov, 12.5f, 1f, () -> fire(fx, store, s, "STROBE"));
        addIconLblBtn(fx, true, gap, ctx, "sun", "Fade", t.tertiaryContainer, t.onTertiaryContainer, ov, 12.5f, 1f, () -> fire(fx, store, s, "FADE"));
        addIconLblBtn(fx, true, gap, ctx, "wind", "Smooth", t.tertiaryContainer, t.onTertiaryContainer, ov, 12.5f, 1f, () -> fire(fx, store, s, "SMOOTH"));
        body.addView(fx);
        return sv;
    }

    // =========================================================
    // WATER HEATER / ROOM HEATER
    // =========================================================
    private static View buildHeater(Context ctx, RTheme t, RemoteStore store, RemoteStore.SavedRemote r, Sender s) {
        LinearLayout body = col(ctx, 20, 16, 20, 28);
        int gap = RTheme.dp(ctx, 12);
        int ov = RTheme.alpha(t.onSurface, t.isDark ? 40 : 26);

        RButton pwr = new RButton(ctx).icon("power", Color.WHITE, 46f, "Power").colors(t.powerRed, Color.WHITE, 0x33FFFFFF).shape(1f, 0.3f)
                .action(() -> fire(body, store, s, "POWER"));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(RTheme.dp(ctx, 118), RTheme.dp(ctx, 118));
        plp.gravity = Gravity.CENTER_HORIZONTAL;
        plp.bottomMargin = RTheme.dp(ctx, 24);
        body.addView(pwr, plp);

        LinearLayout temp = row(ctx, RTheme.dp(ctx, 68), 0);
        addBtn(temp, false, gap, ctx, "Temp −", t.surfaceLowest, t.onSurface, ov, 18f, 1f, () -> fire(temp, store, s, "TEMP_DOWN"));
        addBtn(temp, true, gap, ctx, "Temp +", t.primaryContainer, t.onPrimaryContainer, ov, 18f, 1f, () -> fire(temp, store, s, "TEMP_UP"));
        body.addView(temp);

        LinearLayout modes = row(ctx, RTheme.dp(ctx, 56), RTheme.dp(ctx, 14));
        addIconLblBtn(modes, false, gap, ctx, "leaf", "Eco", t.secondaryContainer, t.onSecondaryContainer, ov, 14f, 1f, () -> fire(modes, store, s, "ECO"));
        addIconLblBtn(modes, true, gap, ctx, "bolt", "Boost", t.tertiaryContainer, t.onTertiaryContainer, ov, 14f, 1f, () -> fire(modes, store, s, "BOOST"));
        addIconLblBtn(modes, true, gap, ctx, "timer", "Timer", t.surfaceHigh, t.onSurface, ov, 14f, 1f, () -> fire(modes, store, s, "TIMER"));
        body.addView(modes);
        return body;
    }

    // =========================================================
    // ROBOT VACUUM (New Missing Category!)
    // =========================================================
    private static View buildVacuum(Context ctx, RTheme t, RemoteStore store, RemoteStore.SavedRemote r, Sender s) {
        LinearLayout body = col(ctx, 20, 12, 20, 28);
        int gap = RTheme.dp(ctx, 10);
        int ov = RTheme.alpha(t.onSurface, t.isDark ? 40 : 26);

        LinearLayout hero = row(ctx, RTheme.dp(ctx, 64), 0);
        addIconLblBtn(hero, false, gap, ctx, "play", "Clean", t.primary, t.onPrimary, 0x33FFFFFF, 15.5f, 1.4f, () -> fire(hero, store, s, "CLEAN"));
        addIconLblBtn(hero, true, gap, ctx, "dock", "Dock", t.secondaryContainer, t.onSecondaryContainer, ov, 15.5f, 1f, () -> fire(hero, store, s, "DOCK"));
        body.addView(hero);

        LinearLayout dWrap = new LinearLayout(ctx);
        dWrap.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, RTheme.dp(ctx, 210));
        dlp.topMargin = RTheme.dp(ctx, 20);
        dWrap.addView(buildDpad(ctx, t, store, s, ov), new LinearLayout.LayoutParams(RTheme.dp(ctx, 210), RTheme.dp(ctx, 210)));
        body.addView(dWrap, dlp);

        LinearLayout modes = row(ctx, RTheme.dp(ctx, 56), RTheme.dp(ctx, 18));
        addIconLblBtn(modes, false, gap, ctx, "spot", "Spot", t.tertiaryContainer, t.onTertiaryContainer, ov, 14f, 1f, () -> fire(modes, store, s, "SPOT"));
        addIconLblBtn(modes, true, gap, ctx, "aspect", "Edge", t.tertiaryContainer, t.onTertiaryContainer, ov, 14f, 1f, () -> fire(modes, store, s, "EDGE"));
        addIconLblBtn(modes, true, gap, ctx, "wind", "Suction", t.surfaceHigh, t.onSurface, ov, 14f, 1f, () -> fire(modes, store, s, "SUCTION"));
        body.addView(modes);
        return body;
    }

    // =========================================================
    // SMART PLUG / 4-CH IR RELAY (New Missing Category!)
    // =========================================================
    private static View buildPlug(Context ctx, RTheme t, RemoteStore store, RemoteStore.SavedRemote r, Sender s) {
        LinearLayout body = col(ctx, 20, 14, 20, 28);
        int gap = RTheme.dp(ctx, 12);
        int ov = RTheme.alpha(t.onSurface, t.isDark ? 40 : 26);

        LinearLayout allRow = row(ctx, RTheme.dp(ctx, 60), 0);
        addBtn(allRow, false, gap, ctx, "ALL ON", t.primary, t.onPrimary, 0x33FFFFFF, 16f, 1f, () -> fire(allRow, store, s, "ALL_ON"));
        addBtn(allRow, true, gap, ctx, "ALL OFF", t.powerRed, Color.WHITE, 0x33FFFFFF, 16f, 1f, () -> fire(allRow, store, s, "ALL_OFF"));
        body.addView(allRow);

        LinearLayout r1 = row(ctx, RTheme.dp(ctx, 84), RTheme.dp(ctx, 16));
        addBtn(r1, false, gap, ctx, "CH 1", t.secondaryContainer, t.onSecondaryContainer, ov, 18f, 1f, () -> fire(r1, store, s, "CH1"));
        addBtn(r1, true, gap, ctx, "CH 2", t.secondaryContainer, t.onSecondaryContainer, ov, 18f, 1f, () -> fire(r1, store, s, "CH2"));
        body.addView(r1);

        LinearLayout r2 = row(ctx, RTheme.dp(ctx, 84), RTheme.dp(ctx, 12));
        addBtn(r2, false, gap, ctx, "CH 3", t.tertiaryContainer, t.onTertiaryContainer, ov, 18f, 1f, () -> fire(r2, store, s, "CH3"));
        addBtn(r2, true, gap, ctx, "CH 4", t.tertiaryContainer, t.onTertiaryContainer, ov, 18f, 1f, () -> fire(r2, store, s, "CH4"));
        body.addView(r2);

        LinearLayout tm = row(ctx, RTheme.dp(ctx, 54), RTheme.dp(ctx, 14));
        addBtn(tm, false, gap, ctx, "Timer", t.surfaceHigh, t.onSurface, ov, 15f, 1f, () -> fire(tm, store, s, "TIMER"));
        body.addView(tm);
        return body;
    }

    // =========================================================
    // CUSTOM / DIY PRONTO HEX REMOTE BUILDER (New Missing Category!)
    // =========================================================
    private static View buildCustom(Context ctx, RTheme t, RemoteStore store, RemoteStore.SavedRemote r, Sender s) {
        ScrollView sv = new ScrollView(ctx);
        LinearLayout body = col(ctx, 18, 10, 18, 28);
        sv.addView(body);
        int gap = RTheme.dp(ctx, 10);
        int ov = RTheme.alpha(t.onSurface, t.isDark ? 40 : 26);

        LinearLayout grid = new LinearLayout(ctx);
        grid.setOrientation(LinearLayout.VERTICAL);
        body.addView(grid);

        Runnable[] rebuild = new Runnable[1];
        rebuild[0] = () -> {
            grid.removeAllViews();
            List<RemoteStore.CustomButton> cbs = r.customButtons;
            if (cbs.isEmpty()) {
                TextView emp = new TextView(ctx);
                emp.setText("No custom buttons yet.\nTap '+ Add Button' to enter a NEC code (addr:cmd) or raw Pronto Hex (0000 006D …).");
                emp.setGravity(Gravity.CENTER);
                emp.setTextSize(14.5f);
                emp.setTextColor(t.onSurfaceVariant);
                emp.setPadding(RTheme.dp(ctx, 16), RTheme.dp(ctx, 36), RTheme.dp(ctx, 16), RTheme.dp(ctx, 28));
                grid.addView(emp);
            }
            for (int i = 0; i < cbs.size(); i += 2) {
                LinearLayout rw = row(ctx, RTheme.dp(ctx, 64), i > 0 ? gap : 0);
                for (int j = 0; j < 2; j++) {
                    int idx = i + j;
                    if (idx >= cbs.size()) {
                        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, 1, 1f);
                        slp.leftMargin = gap;
                        rw.addView(new View(ctx), slp);
                        continue;
                    }
                    final RemoteStore.CustomButton cb = cbs.get(idx);
                    int bg = cb.tone == 0 ? t.primaryContainer : cb.tone == 1 ? t.secondaryContainer : t.tertiaryContainer;
                    int fg = cb.tone == 0 ? t.onPrimaryContainer : cb.tone == 1 ? t.onSecondaryContainer : t.onTertiaryContainer;
                    RButton b = new RButton(ctx).label(cb.label).colors(bg, fg, ov).sizeDp(15f).shape(0.75f, 0.28f)
                            .action(() -> {
                                RTheme.haptic(body, store.isHaptics());
                                s.sendCustom(cb);
                            })
                            .longAction(() -> {
                                r.customButtons.remove(idx);
                                s.onStateChanged();
                                rebuild[0].run();
                                Toast.makeText(ctx, "Deleted " + cb.label, Toast.LENGTH_SHORT).show();
                            });
                    LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                    if (j > 0) blp.leftMargin = gap;
                    rw.addView(b, blp);
                }
                grid.addView(rw);
            }
        };

        RButton addBtn = new RButton(ctx).label("+  Add Button (NEC / Pronto Hex)")
                .colors(t.primary, t.onPrimary, 0x33FFFFFF).sizeDp(14.5f).shape(0.85f, 0.28f)
                .action(() -> showAddCustomDialog(ctx, t, r, () -> { s.onStateChanged(); rebuild[0].run(); }));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, RTheme.dp(ctx, 54));
        alp.topMargin = RTheme.dp(ctx, 18);
        body.addView(addBtn, alp);

        rebuild[0].run();
        return sv;
    }

    private static void showAddCustomDialog(Context ctx, RTheme t, RemoteStore.SavedRemote r, Runnable onDone) {
        Dialog dlg = new Dialog(ctx);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = col(ctx, 20, 20, 20, 18);
        box.setBackground(RTheme.round(t.surfaceHigh, RTheme.dpf(ctx, 28)));

        TextView title = new TextView(ctx);
        title.setText("New Custom IR Button");
        title.setTextSize(18f);
        title.setTypeface(RTheme.fontBold());
        title.setTextColor(t.onSurface);
        box.addView(title);

        EditText lblEt = dialogEt(ctx, t, "Button label (e.g. Power, Light)");
        EditText addrEt = dialogEt(ctx, t, "NEC Address hex (e.g. 00 or 04)");
        EditText cmdEt = dialogEt(ctx, t, "NEC Command hex (e.g. 12 or 08)");
        EditText prontoEt = dialogEt(ctx, t, "OR Pronto Hex (0000 006D …)");
        box.addView(lblEt);
        box.addView(addrEt);
        box.addView(cmdEt);
        box.addView(prontoEt);

        RButton save = new RButton(ctx).label("Save Button").colors(t.primary, t.onPrimary, 0x33FFFFFF)
                .sizeDp(15f).shape(0.85f, 0.3f);
        save.action(() -> {
            String lbl = lblEt.getText().toString().trim();
            if (lbl.isEmpty()) lbl = "Button";
            String pronto = prontoEt.getText().toString().trim();
            if (!pronto.isEmpty()) {
                if (IrEngine.decodePronto(pronto) == null) {
                    Toast.makeText(ctx, "Invalid Pronto Hex format", Toast.LENGTH_SHORT).show();
                    return;
                }
                r.customButtons.add(new RemoteStore.CustomButton(lbl, "PRONTO", 0, 0, pronto, r.customButtons.size() % 3));
            } else {
                try {
                    int a = Integer.parseInt(addrEt.getText().toString().trim().replace("0x", ""), 16);
                    int c = Integer.parseInt(cmdEt.getText().toString().trim().replace("0x", ""), 16);
                    r.customButtons.add(new RemoteStore.CustomButton(lbl, "NEC", a, c, "", r.customButtons.size() % 3));
                } catch (Exception e) {
                    Toast.makeText(ctx, "Enter valid hex address & command", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            dlg.dismiss();
            onDone.run();
        });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, RTheme.dp(ctx, 48));
        slp.topMargin = RTheme.dp(ctx, 14);
        box.addView(save, slp);

        dlg.setContentView(box);
        Window w = dlg.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int sw = ctx.getResources().getDisplayMetrics().widthPixels;
            w.setLayout(sw - RTheme.dp(ctx, 32), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dlg.show();
    }

    // ---- Shared tactile widgets ----
    private static View buildDpad(Context ctx, RTheme t, RemoteStore store, Sender s, int ov) {
        FrameLayout pad = new FrameLayout(ctx);
        pad.setBackground(RTheme.round(t.surfaceHigh, RTheme.dpf(ctx, 120)));

        int arrowSz = RTheme.dp(ctx, 56);
        RButton up = new RButton(ctx).label("▲").colors(Color.TRANSPARENT, t.onSurface, ov).sizeDp(20f).action(() -> fire(pad, store, s, "UP"));
        FrameLayout.LayoutParams ulp = new FrameLayout.LayoutParams(arrowSz, arrowSz, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        ulp.topMargin = RTheme.dp(ctx, 4);
        pad.addView(up, ulp);

        RButton dn = new RButton(ctx).label("▼").colors(Color.TRANSPARENT, t.onSurface, ov).sizeDp(20f).action(() -> fire(pad, store, s, "DOWN"));
        FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(arrowSz, arrowSz, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        dlp.bottomMargin = RTheme.dp(ctx, 4);
        pad.addView(dn, dlp);

        RButton lf = new RButton(ctx).label("◄").colors(Color.TRANSPARENT, t.onSurface, ov).sizeDp(20f).action(() -> fire(pad, store, s, "LEFT"));
        FrameLayout.LayoutParams llp = new FrameLayout.LayoutParams(arrowSz, arrowSz, Gravity.LEFT | Gravity.CENTER_VERTICAL);
        llp.leftMargin = RTheme.dp(ctx, 4);
        pad.addView(lf, llp);

        RButton rt = new RButton(ctx).label("►").colors(Color.TRANSPARENT, t.onSurface, ov).sizeDp(20f).action(() -> fire(pad, store, s, "RIGHT"));
        FrameLayout.LayoutParams rlp = new FrameLayout.LayoutParams(arrowSz, arrowSz, Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        rlp.rightMargin = RTheme.dp(ctx, 4);
        pad.addView(rt, rlp);

        int okSz = RTheme.dp(ctx, 76);
        RButton ok = new RButton(ctx).label("OK").colors(t.primary, t.onPrimary, 0x33FFFFFF).sizeDp(18f).shape(1f, 0.34f)
                .action(() -> { RTheme.hapticStrong(pad, store.isHaptics()); s.sendKey("OK"); });
        pad.addView(ok, new FrameLayout.LayoutParams(okSz, okSz, Gravity.CENTER));
        return pad;
    }

    private static LinearLayout rocker(Context ctx, RTheme t, RemoteStore store, Sender s,
                                       String topLbl, String midLbl, String botLbl,
                                       String topKey, String botKey, int ov) {
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setBackground(RTheme.round(t.surfaceHigh, RTheme.dpf(ctx, 34)));
        col.setPadding(RTheme.dp(ctx, 4), RTheme.dp(ctx, 6), RTheme.dp(ctx, 4), RTheme.dp(ctx, 6));
        RButton top = new RButton(ctx).label(topLbl).colors(Color.TRANSPARENT, t.onSurface, ov).sizeDp(22f)
                .action(() -> fire(col, store, s, topKey));
        col.addView(top, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        TextView mid = new TextView(ctx);
        mid.setText(midLbl);
        mid.setGravity(Gravity.CENTER);
        mid.setTextSize(12f);
        mid.setTypeface(RTheme.fontBold());
        mid.setTextColor(t.onSurfaceVariant);
        col.addView(mid, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, RTheme.dp(ctx, 28)));
        RButton bot = new RButton(ctx).label(botLbl).colors(Color.TRANSPARENT, t.onSurface, ov).sizeDp(22f)
                .action(() -> fire(col, store, s, botKey));
        col.addView(bot, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return col;
    }

    private static void fire(View v, RemoteStore store, Sender s, String key) {
        RTheme.haptic(v, store.isHaptics());
        s.sendKey(key);
    }

    private static LinearLayout col(Context ctx, int l, int t, int r, int b) {
        LinearLayout ll = new LinearLayout(ctx);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(RTheme.dp(ctx, l), RTheme.dp(ctx, t), RTheme.dp(ctx, r), RTheme.dp(ctx, b));
        return ll;
    }

    private static LinearLayout row(Context ctx, int h, int topMargin) {
        LinearLayout ll = new LinearLayout(ctx);
        ll.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, h);
        lp.topMargin = topMargin;
        ll.setLayoutParams(lp);
        return ll;
    }

    private static void addBtn(LinearLayout parent, boolean ml, int gap, Context ctx,
                               String label, int bg, int fg, int ov, float sp, float weight, Runnable act) {
        RButton b = new RButton(ctx).label(label).colors(bg, fg, ov).sizeDp(sp).shape(0.88f, 0.28f).action(act);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight);
        if (ml) lp.leftMargin = gap;
        parent.addView(b, lp);
    }

    private static void addIconBtn(LinearLayout parent, boolean ml, int gap, Context ctx,
                                   String iconName, int bg, int fg, int ov, float iconDp, float weight, String desc, Runnable act) {
        RButton b = new RButton(ctx).icon(iconName, fg, iconDp, desc).colors(bg, fg, ov).shape(0.88f, 0.28f).action(act);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight);
        if (ml) lp.leftMargin = gap;
        parent.addView(b, lp);
    }

    private static TextView sectionLbl(Context ctx, RTheme t, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(13f);
        tv.setTypeface(RTheme.fontBold());
        tv.setTextColor(t.primary);
        tv.setPadding(RTheme.dp(ctx, 4), RTheme.dp(ctx, 16), 0, RTheme.dp(ctx, 8));
        return tv;
    }

    private static TextView chip(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(13.5f);
        tv.setTypeface(RTheme.fontBold());
        return tv;
    }

    private static EditText dialogEt(Context ctx, RTheme t, String hint) {
        EditText et = new EditText(ctx);
        et.setHint(hint);
        et.setHintTextColor(t.onSurfaceVariant);
        et.setTextColor(t.onSurface);
        et.setTextSize(14.5f);
        et.setSingleLine(true);
        et.setBackground(RTheme.round(t.surfaceHighest, RTheme.dpf(ctx, 16)));
        et.setPadding(RTheme.dp(ctx, 14), RTheme.dp(ctx, 10), RTheme.dp(ctx, 14), RTheme.dp(ctx, 10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = RTheme.dp(ctx, 10);
        et.setLayoutParams(lp);
        return et;
    }
}
