package com.m3e.miremote;

import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.m3e.miremote.data.RemoteCatalog;
import com.m3e.miremote.data.RemoteStore;
import com.m3e.miremote.ir.FlipperIrImporter;
import com.m3e.miremote.ir.IrEngine;
import com.m3e.miremote.panels.RemotePanels;
import android.content.Intent;
import android.net.Uri;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import com.m3e.miremote.ui.RButton;
import com.m3e.miremote.ui.RIcons;
import com.m3e.miremote.ui.RTheme;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class MainActivity extends Activity {
    private RemoteStore store;
    private RTheme theme;
    private IrEngine ir;

    private FrameLayout rootFrame;
    private LinearLayout homeContainer;
    private LinearLayout roomChips;
    private LinearLayout deviceGrid;
    private FrameLayout overlayHost;
    private LinearLayout fab;
    private ImageView topIrLed;
    private String selectedRoom = "All";
    private boolean overlayOpen = false;
    private static final int REQ_IMPORT_IR = 4201;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new RemoteStore(this);
        ir = new IrEngine(this);
        theme = RTheme.load(this, store);
        setupWindow();
        buildHome();
    }

    private void setupWindow() {
        Window w = getWindow();
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 30) w.setDecorFitsSystemWindows(false);
        updateSystemIcons();
        applyKeepOn();
    }

    private void updateSystemIcons() {
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                int m = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                c.setSystemBarsAppearance(theme.isDark ? 0 : m, m);
            }
        }
    }

    private void applyKeepOn() {
        if (store.isKeepScreenOn()) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    private void buildHome() {
        rootFrame = new FrameLayout(this);
        rootFrame.setBackgroundColor(theme.background);

        homeContainer = new LinearLayout(this);
        homeContainer.setOrientation(LinearLayout.VERTICAL);

        // Top App Bar
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(RTheme.dp(this, 20), RTheme.dp(this, 10), RTheme.dp(this, 12), RTheme.dp(this, 6));

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(this);
        title.setText("IR Remote");
        title.setTextSize(26f);
        title.setTypeface(RTheme.fontBold());
        title.setTextColor(theme.onSurface);
        titleCol.addView(title);

        TextView irStatus = new TextView(this);
        irStatus.setText(ir.hasEmitter() ? "● Hardware IR blaster ready" : "○ Preview mode (no IR blaster)");
        irStatus.setTextSize(12f);
        irStatus.setTypeface(RTheme.fontMed());
        irStatus.setTextColor(ir.hasEmitter() ? theme.primary : theme.onSurfaceVariant);
        titleCol.addView(irStatus);
        topBar.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        topIrLed = iconBtn("ir", "IR status", () -> Toast.makeText(this, ir.carrierSummary(), Toast.LENGTH_LONG).show());
        topBar.addView(topIrLed);
        topBar.addView(iconBtn("settings", "Settings", this::showSettingsSheet));
        homeContainer.addView(topBar);

        // Room Filter Chips
        HorizontalScrollView chipScroll = new HorizontalScrollView(this);
        chipScroll.setHorizontalScrollBarEnabled(false);
        roomChips = new LinearLayout(this);
        roomChips.setOrientation(LinearLayout.HORIZONTAL);
        roomChips.setPadding(RTheme.dp(this, 16), RTheme.dp(this, 8), RTheme.dp(this, 16), RTheme.dp(this, 8));
        chipScroll.addView(roomChips);
        homeContainer.addView(chipScroll);

        // 2-column saved remotes grid
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        deviceGrid = new LinearLayout(this);
        deviceGrid.setOrientation(LinearLayout.VERTICAL);
        deviceGrid.setPadding(RTheme.dp(this, 16), RTheme.dp(this, 4), RTheme.dp(this, 16), RTheme.dp(this, 96));
        sv.addView(deviceGrid);
        homeContainer.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        rootFrame.addView(homeContainer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Floating + Add Remote M3E Extended FAB
        fab = new LinearLayout(this);
        fab.setOrientation(LinearLayout.HORIZONTAL);
        fab.setGravity(Gravity.CENTER_VERTICAL);
        fab.setPadding(RTheme.dp(this, 18), RTheme.dp(this, 14), RTheme.dp(this, 22), RTheme.dp(this, 14));
        fab.setBackground(RTheme.ripple(theme.primary, RTheme.alpha(Color.WHITE, 46), RTheme.dpf(this, 22)));
        fab.setElevation(RTheme.dpf(this, 6));
        ImageView pIc = new ImageView(this);
        pIc.setImageDrawable(RIcons.ui(this, "plus", theme.onPrimary, 22));
        fab.addView(pIc, new LinearLayout.LayoutParams(RTheme.dp(this, 24), RTheme.dp(this, 24)));
        TextView fTxt = new TextView(this);
        fTxt.setText("Add remote");
        fTxt.setTextSize(15f);
        fTxt.setTypeface(RTheme.fontBold());
        fTxt.setTextColor(theme.onPrimary);
        LinearLayout.LayoutParams ftlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ftlp.leftMargin = RTheme.dp(this, 8);
        fab.addView(fTxt, ftlp);
        fab.setOnClickListener(v -> {
            RTheme.haptic(v, store.isHaptics());
            showCategoryPicker();
        });
        FrameLayout.LayoutParams fabLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.END);
        fabLp.setMargins(0, 0, RTheme.dp(this, 20), RTheme.dp(this, 24));
        rootFrame.addView(fab, fabLp);

        // Full-screen overlay for Remote Panel / Add Wizard (elevated above FAB)
        overlayHost = new FrameLayout(this);
        overlayHost.setElevation(RTheme.dpf(this, 24));
        overlayHost.setVisibility(View.GONE);
        rootFrame.addView(overlayHost, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        rootFrame.setOnApplyWindowInsetsListener((v, insets) -> {
            int t, b, l, r;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets sys = insets.getInsets(WindowInsets.Type.systemBars());
                t = sys.top; b = sys.bottom; l = sys.left; r = sys.right;
            } else {
                t = insets.getSystemWindowInsetTop();
                b = insets.getSystemWindowInsetBottom();
                l = insets.getSystemWindowInsetLeft();
                r = insets.getSystemWindowInsetRight();
            }
            homeContainer.setPadding(l, t, r, 0);
            overlayHost.setPadding(l, t, r, b);
            fabLp.bottomMargin = b + RTheme.dp(this, 22);
            fab.setLayoutParams(fabLp);
            return insets;
        });

        renderRoomChips();
        renderDeviceGrid();
        setContentView(rootFrame);
    }

    private void renderRoomChips() {
        roomChips.removeAllViews();
        String[] allRooms = {"All", "Living Room", "Bedroom", "Office", "Kitchen", "Other"};
        for (int i = 0; i < allRooms.length; i++) {
            final String rm = allRooms[i];
            boolean sel = rm.equals(selectedRoom);
            TextView tv = new TextView(this);
            tv.setText(rm);
            tv.setTextSize(13.5f);
            tv.setTypeface(sel ? RTheme.fontBold() : RTheme.fontMed());
            tv.setTextColor(sel ? theme.onPrimaryContainer : theme.onSurfaceVariant);
            tv.setBackground(RTheme.ripple(sel ? theme.primaryContainer : theme.surfaceHigh,
                    RTheme.alpha(theme.primary, 32), RTheme.dpf(this, 18)));
            tv.setPadding(RTheme.dp(this, 16), RTheme.dp(this, 9), RTheme.dp(this, 16), RTheme.dp(this, 9));
            tv.setOnClickListener(v -> {
                RTheme.haptic(v, store.isHaptics());
                selectedRoom = rm;
                renderRoomChips();
                renderDeviceGrid();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) lp.leftMargin = RTheme.dp(this, 8);
            roomChips.addView(tv, lp);
        }
    }

    private void renderDeviceGrid() {
        deviceGrid.removeAllViews();
        List<RemoteStore.SavedRemote> all = store.loadRemotes();
        int gap = RTheme.dp(this, 12);
        List<RemoteStore.SavedRemote> filtered = new java.util.ArrayList<>();
        for (RemoteStore.SavedRemote r : all) {
            if (selectedRoom.equals("All") || r.room.equals(selectedRoom)) filtered.add(r);
        }

        if (filtered.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No remotes in " + selectedRoom + " yet.\nTap + Add remote to pair one.");
            empty.setGravity(Gravity.CENTER);
            empty.setTextSize(15f);
            empty.setTextColor(theme.onSurfaceVariant);
            empty.setPadding(0, RTheme.dp(this, 80), 0, RTheme.dp(this, 80));
            deviceGrid.addView(empty);
            return;
        }

        for (int i = 0; i < filtered.size(); i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, RTheme.dp(this, 142));
            if (i > 0) rlp.topMargin = gap;
            for (int j = 0; j < 2; j++) {
                int idx = i + j;
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                if (j > 0) clp.leftMargin = gap;
                if (idx >= filtered.size()) { row.addView(new View(this), clp); continue; }
                row.addView(buildDeviceCard(filtered.get(idx)), clp);
            }
            deviceGrid.addView(row, rlp);
        }
    }

    private View buildDeviceCard(RemoteStore.SavedRemote r) {
        RemoteCatalog.CategoryDef cat = RemoteCatalog.getCategory(r.categoryId);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(RTheme.dp(this, 16), RTheme.dp(this, 15), RTheme.dp(this, 14), RTheme.dp(this, 14));
        int bg = theme.isDark ? theme.surfaceHigh : theme.surfaceLowest;
        card.setBackground(RTheme.ripple(bg, RTheme.alpha(theme.primary, 32), RTheme.dpf(this, 26)));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        int bBg = cat.tone == 0 ? theme.primaryContainer : cat.tone == 1 ? theme.secondaryContainer : theme.tertiaryContainer;
        int bFg = cat.tone == 0 ? theme.onPrimaryContainer : cat.tone == 1 ? theme.onSecondaryContainer : theme.onTertiaryContainer;
        ImageView ic = new ImageView(this);
        int bs = RTheme.dp(this, 44);
        ic.setScaleType(ImageView.ScaleType.CENTER);
        ic.setBackground(RTheme.round(bBg, RTheme.dpf(this, 16)));
        ic.setImageDrawable(RIcons.ui(this, cat.id, bFg, 22));
        top.addView(ic, new LinearLayout.LayoutParams(bs, bs));

        top.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));

        // Quick power pill right on the card!
        ImageView pwr = new ImageView(this);
        int ps = RTheme.dp(this, 36);
        pwr.setScaleType(ImageView.ScaleType.CENTER);
        pwr.setBackground(RTheme.ripple(theme.surfaceHighest, RTheme.alpha(theme.powerRed, 48), ps / 2f));
        pwr.setImageDrawable(RIcons.ui(this, "power", theme.powerRed, 18));
        pwr.setOnClickListener(v -> {
            RTheme.hapticStrong(v, store.isHaptics());
            quickPower(r, cat);
        });
        top.addView(pwr, new LinearLayout.LayoutParams(ps, ps));
        card.addView(top);

        card.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1f));

        TextView name = new TextView(this);
        name.setText(r.name);
        name.setTextSize(15.5f);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        name.setTypeface(RTheme.fontBold());
        name.setTextColor(theme.onSurface);
        card.addView(name);

        TextView meta = new TextView(this);
        meta.setText(r.brand + " · " + (cat.id.equals("ac") ? r.acTemp + "°C" : r.room));
        meta.setTextSize(12f);
        meta.setSingleLine(true);
        meta.setEllipsize(TextUtils.TruncateAt.END);
        meta.setTextColor(theme.onSurfaceVariant);
        card.addView(meta);

        card.setOnClickListener(v -> {
            RTheme.haptic(v, store.isHaptics());
            openRemote(r);
        });
        card.setOnLongClickListener(v -> {
            PopupMenu pm = new PopupMenu(this, v);
            pm.getMenu().add(0, 1, 0, "Rename");
            pm.getMenu().add(0, 2, 1, "Move to room");
            pm.getMenu().add(0, 3, 2, "Delete");
            pm.setOnMenuItemClickListener(mi -> {
                if (mi.getItemId() == 1) renameRemote(r);
                else if (mi.getItemId() == 2) changeRoom(r);
                else if (mi.getItemId() == 3) {
                    store.deleteRemote(r.id);
                    renderDeviceGrid();
                }
                return true;
            });
            pm.show();
            return true;
        });
        return card;
    }

    private void quickPower(RemoteStore.SavedRemote r, RemoteCatalog.CategoryDef cat) {
        flashLed(topIrLed);
        if (cat.panelType.equals("ac")) {
            r.acPower = !r.acPower;
            List<RemoteCatalog.CodeSet> sets = RemoteCatalog.getCodeSets(r.categoryId, r.brand);
            RemoteCatalog.CodeSet cs = sets.get(Math.min(r.codeSetIndex, sets.size() - 1));
            ir.sendAcByProtocol(cs.protocol, r.brand, r.acPower, r.acTemp, r.acMode, r.acFan,
                    r.acSwing, r.acHSwing, r.acDir, r.acTurbo, r.acEco, r.acSleep, r.acFresh, r.acLedOff);
            store.updateRemote(r);
            renderDeviceGrid();
        } else {
            List<RemoteCatalog.CodeSet> sets = RemoteCatalog.getCodeSets(r.categoryId, r.brand);
            RemoteCatalog.CodeSet cs = sets.get(Math.min(r.codeSetIndex, sets.size() - 1));
            ir.sendCommand(cs.protocol, cs.address, cs.cmd("POWER"));
        }
    }

    private void openRemote(RemoteStore.SavedRemote r) {
        RemoteCatalog.CategoryDef cat = RemoteCatalog.getCategory(r.categoryId);
        List<RemoteCatalog.CodeSet> sets = RemoteCatalog.getCodeSets(r.categoryId, r.brand);
        if (r.codeSetIndex >= sets.size()) r.codeSetIndex = 0;

        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setBackgroundColor(theme.background);

        // Header: Back | Title/Brand | CodeSet pill | IR LED
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(RTheme.dp(this, 12), RTheme.dp(this, 8), RTheme.dp(this, 12), RTheme.dp(this, 6));
        bar.addView(iconBtn("back", "Back", () -> { closeOverlay(); renderDeviceGrid(); }));

        LinearLayout tc = new LinearLayout(this);
        tc.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.setMargins(RTheme.dp(this, 10), 0, RTheme.dp(this, 8), 0);
        TextView nm = new TextView(this);
        nm.setText(r.name);
        nm.setTextSize(19f);
        nm.setSingleLine(true);
        nm.setTypeface(RTheme.fontBold());
        nm.setTextColor(theme.onSurface);
        tc.addView(nm);
        TextView sub = new TextView(this);
        sub.setTextSize(11.5f);
        sub.setTextColor(theme.onSurfaceVariant);
        tc.addView(sub);
        bar.addView(tc, tlp);

        TextView setPill = new TextView(this);
        setPill.setTextSize(11.5f);
        setPill.setTypeface(RTheme.fontBold());
        setPill.setTextColor(theme.onSecondaryContainer);
        setPill.setBackground(RTheme.ripple(theme.secondaryContainer, RTheme.alpha(theme.primary, 32), RTheme.dpf(this, 14)));
        setPill.setPadding(RTheme.dp(this, 11), RTheme.dp(this, 6), RTheme.dp(this, 11), RTheme.dp(this, 6));
        bar.addView(setPill);

        ImageView led = iconBtn("ir", "IR signal", () -> {});
        bar.addView(led);
        screen.addView(bar);

        Runnable updSetLabel = () -> {
            RemoteCatalog.CodeSet cs = sets.get(Math.min(r.codeSetIndex, sets.size() - 1));
            setPill.setText("Set " + (r.codeSetIndex + 1) + "/" + sets.size());
            sub.setText(r.brand + " · " + cs.protocol);
        };
        updSetLabel.run();
        setPill.setOnClickListener(v -> {
            RTheme.haptic(v, store.isHaptics());
            r.codeSetIndex = (r.codeSetIndex + 1) % sets.size();
            store.updateRemote(r);
            updSetLabel.run();
        });

        RemotePanels.Sender sender = new RemotePanels.Sender() {
            @Override public void sendKey(String key) {
                flashLed(led);
                RemoteCatalog.CodeSet cs = sets.get(Math.min(r.codeSetIndex, sets.size() - 1));
                ir.sendCommand(cs.protocol, cs.address, cs.cmd(key));
            }
            @Override public void sendAc() {
                flashLed(led);
                RemoteCatalog.CodeSet cs = sets.get(Math.min(r.codeSetIndex, sets.size() - 1));
                ir.sendAcByProtocol(cs.protocol, r.brand, r.acPower, r.acTemp, r.acMode, r.acFan,
                        r.acSwing, r.acHSwing, r.acDir, r.acTurbo, r.acEco, r.acSleep, r.acFresh, r.acLedOff);
            }
            @Override public void sendAcSpecial(String feature) {
                flashLed(led);
                RemoteCatalog.CodeSet cs = sets.get(Math.min(r.codeSetIndex, sets.size() - 1));
                ir.sendMideaSpecial(cs.protocol, feature);
            }
            @Override public void sendCustom(RemoteStore.CustomButton cb) {
                flashLed(led);
                if ("PRONTO".equals(cb.mode) || (cb.prontoHex != null && !cb.prontoHex.isEmpty())) {
                    ir.sendProntoOrRaw(cb.prontoHex);
                } else {
                    ir.sendCommand(cb.mode != null && !cb.mode.isEmpty() ? cb.mode : IrEngine.PROTO_NEC, cb.addr, cb.cmd);
                }
            }
            @Override public void onStateChanged() {
                store.updateRemote(r);
            }
        };

        View panel = RemotePanels.build(this, theme, store, r, cat, sender);
        screen.addView(panel, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        showOverlay(screen);
    }

    // =========================================================
    // ADD REMOTE WIZARD: 21 Categories -> Brand -> Pair/Test
    // =========================================================
    private void showCategoryPicker() {
        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setBackgroundColor(theme.background);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(RTheme.dp(this, 12), RTheme.dp(this, 8), RTheme.dp(this, 12), RTheme.dp(this, 6));
        bar.addView(iconBtn("back", "Back", this::closeOverlay));
        TextView tv = new TextView(this);
        tv.setText("Add remote (21 types)");
        tv.setTextSize(20f);
        tv.setTypeface(RTheme.fontBold());
        tv.setTextColor(theme.onSurface);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = RTheme.dp(this, 12);
        bar.addView(tv, tlp);

        TextView importPill = new TextView(this);
        importPill.setText("Import .ir");
        importPill.setTextSize(12.5f);
        importPill.setTypeface(RTheme.fontBold());
        importPill.setTextColor(theme.onPrimaryContainer);
        importPill.setBackground(RTheme.ripple(theme.primaryContainer, RTheme.alpha(theme.primary, 36), RTheme.dpf(this, 16)));
        importPill.setPadding(RTheme.dp(this, 13), RTheme.dp(this, 7), RTheme.dp(this, 13), RTheme.dp(this, 7));
        importPill.setOnClickListener(v -> { RTheme.haptic(v, store.isHaptics()); showFlipperImportDialog(); });
        bar.addView(importPill);
        screen.addView(bar);

        ScrollView sv = new ScrollView(this);
        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        grid.setPadding(RTheme.dp(this, 14), RTheme.dp(this, 6), RTheme.dp(this, 14), RTheme.dp(this, 28));
        sv.addView(grid);
        screen.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        int gap = RTheme.dp(this, 10);
        List<RemoteCatalog.CategoryDef> cats = RemoteCatalog.CATEGORIES;
        for (int i = 0; i < cats.size(); i += 3) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, RTheme.dp(this, 114));
            if (i > 0) rlp.topMargin = gap;
            for (int j = 0; j < 3; j++) {
                int idx = i + j;
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                if (j > 0) clp.leftMargin = gap;
                if (idx >= cats.size()) { row.addView(new View(this), clp); continue; }
                RemoteCatalog.CategoryDef c = cats.get(idx);
                FrameLayout wrap = new FrameLayout(this);
                int bg = theme.isDark ? theme.surfaceHigh : theme.surfaceLowest;
                wrap.setBackground(RTheme.ripple(bg, RTheme.alpha(theme.primary, 32), RTheme.dpf(this, 22)));
                LinearLayout tile = new LinearLayout(this);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setGravity(Gravity.CENTER);
                tile.setPadding(RTheme.dp(this, 6), RTheme.dp(this, 10), RTheme.dp(this, 6), RTheme.dp(this, 8));
                int bBg = c.tone == 0 ? theme.primaryContainer : c.tone == 1 ? theme.secondaryContainer : theme.tertiaryContainer;
                int bFg = c.tone == 0 ? theme.onPrimaryContainer : c.tone == 1 ? theme.onSecondaryContainer : theme.onTertiaryContainer;
                ImageView ic = new ImageView(this);
                int bs = RTheme.dp(this, 44);
                ic.setScaleType(ImageView.ScaleType.CENTER);
                ic.setBackground(RTheme.round(bBg, RTheme.dpf(this, 16)));
                ic.setImageDrawable(RIcons.ui(this, c.id, bFg, 22));
                tile.addView(ic, new LinearLayout.LayoutParams(bs, bs));
                TextView nm = new TextView(this);
                nm.setText(c.name);
                nm.setGravity(Gravity.CENTER);
                nm.setTextSize(11.6f);
                nm.setMaxLines(2);
                nm.setEllipsize(TextUtils.TruncateAt.END);
                nm.setTypeface(RTheme.fontMed());
                nm.setTextColor(theme.onSurface);
                LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                nlp.topMargin = RTheme.dp(this, 7);
                tile.addView(nm, nlp);
                wrap.addView(tile, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                if (c.missingInMi) {
                    TextView badge = new TextView(this);
                    badge.setText("NEW");
                    badge.setTextSize(8f);
                    badge.setTypeface(RTheme.fontBold());
                    badge.setTextColor(theme.onPrimary);
                    badge.setBackground(RTheme.round(theme.primary, RTheme.dpf(this, 8)));
                    badge.setPadding(RTheme.dp(this, 5), RTheme.dp(this, 2), RTheme.dp(this, 5), RTheme.dp(this, 2));
                    FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END);
                    blp.setMargins(0, RTheme.dp(this, 5), RTheme.dp(this, 5), 0);
                    wrap.addView(badge, blp);
                }
                wrap.setOnClickListener(v -> { RTheme.haptic(v, store.isHaptics()); showBrandPicker(c); });
                row.addView(wrap, clp);
            }
            grid.addView(row, rlp);
        }
        showOverlay(screen);
    }

    private void showBrandPicker(RemoteCatalog.CategoryDef cat) {
        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setBackgroundColor(theme.background);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(RTheme.dp(this, 12), RTheme.dp(this, 8), RTheme.dp(this, 12), RTheme.dp(this, 6));
        bar.addView(iconBtn("back", "Back", this::showCategoryPicker));
        TextView tv = new TextView(this);
        tv.setText("Select " + cat.name + " brand");
        tv.setTextSize(20f);
        tv.setTypeface(RTheme.fontBold());
        tv.setTextColor(theme.onSurface);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = RTheme.dp(this, 12);
        bar.addView(tv, tlp);

        TextView importPill = new TextView(this);
        importPill.setText("Import .ir");
        importPill.setTextSize(12.5f);
        importPill.setTypeface(RTheme.fontBold());
        importPill.setTextColor(theme.onPrimaryContainer);
        importPill.setBackground(RTheme.ripple(theme.primaryContainer, RTheme.alpha(theme.primary, 36), RTheme.dpf(this, 16)));
        importPill.setPadding(RTheme.dp(this, 13), RTheme.dp(this, 7), RTheme.dp(this, 13), RTheme.dp(this, 7));
        importPill.setOnClickListener(v -> { RTheme.haptic(v, store.isHaptics()); showFlipperImportDialog(); });
        bar.addView(importPill);
        screen.addView(bar);

        EditText search = new EditText(this);
        search.setHint("Search brands…");
        search.setHintTextColor(theme.onSurfaceVariant);
        search.setTextColor(theme.onSurface);
        search.setSingleLine(true);
        search.setBackground(RTheme.round(theme.surfaceHighest, RTheme.dpf(this, 20)));
        search.setPadding(RTheme.dp(this, 16), RTheme.dp(this, 11), RTheme.dp(this, 16), RTheme.dp(this, 11));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.setMargins(RTheme.dp(this, 16), RTheme.dp(this, 4), RTheme.dp(this, 16), RTheme.dp(this, 10));
        screen.addView(search, slp);

        ScrollView sv = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(RTheme.dp(this, 14), 0, RTheme.dp(this, 14), RTheme.dp(this, 24));
        sv.addView(list);
        screen.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        Runnable fill = () -> {
            list.removeAllViews();
            String rawQ = search.getText().toString().trim();
            String q = rawQ.toLowerCase(Locale.ROOT);
            boolean exactMatch = false;
            for (String b : cat.brands) {
                if (b.equalsIgnoreCase(rawQ)) exactMatch = true;
                if (!q.isEmpty() && !b.toLowerCase(Locale.ROOT).contains(q)) continue;
                TextView row = new TextView(this);
                row.setText(b);
                row.setTextSize(16f);
                row.setTypeface(RTheme.fontMed());
                row.setTextColor(theme.onSurface);
                row.setBackground(RTheme.ripple(theme.surfaceHigh, RTheme.alpha(theme.primary, 28), RTheme.dpf(this, 18)));
                row.setPadding(RTheme.dp(this, 18), RTheme.dp(this, 15), RTheme.dp(this, 18), RTheme.dp(this, 15));
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.bottomMargin = RTheme.dp(this, 8);
                row.setOnClickListener(v -> { RTheme.haptic(v, store.isHaptics()); showPairScreen(cat, b); });
                list.addView(row, rlp);
            }
            // Allow adding ANY unlisted brand right from search!
            if (!rawQ.isEmpty() && !exactMatch) {
                TextView addCustom = new TextView(this);
                addCustom.setText("+  Add \"" + rawQ + "\" (universal presets)");
                addCustom.setTextSize(15f);
                addCustom.setTypeface(RTheme.fontBold());
                addCustom.setTextColor(theme.onPrimaryContainer);
                addCustom.setBackground(RTheme.ripple(theme.primaryContainer, RTheme.alpha(theme.primary, 32), RTheme.dpf(this, 18)));
                addCustom.setPadding(RTheme.dp(this, 18), RTheme.dp(this, 15), RTheme.dp(this, 18), RTheme.dp(this, 15));
                addCustom.setOnClickListener(v -> { RTheme.haptic(v, store.isHaptics()); showPairScreen(cat, rawQ); });
                list.addView(addCustom);
            }
        };
        fill.run();
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { fill.run(); }
            @Override public void afterTextChanged(Editable s) {}
        });
        showOverlay(screen);
    }

    private void showPairScreen(RemoteCatalog.CategoryDef cat, String brand) {
        List<RemoteCatalog.CodeSet> sets = RemoteCatalog.getCodeSets(cat.id, brand);
        final int[] setIdx = {0};

        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setBackgroundColor(theme.background);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(RTheme.dp(this, 12), RTheme.dp(this, 8), RTheme.dp(this, 12), RTheme.dp(this, 6));
        bar.addView(iconBtn("back", "Back", () -> showBrandPicker(cat)));
        TextView tv = new TextView(this);
        tv.setText("Pair " + brand + " " + cat.name);
        tv.setTextSize(19f);
        tv.setTypeface(RTheme.fontBold());
        tv.setTextColor(theme.onSurface);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = RTheme.dp(this, 12);
        bar.addView(tv, tlp);
        ImageView pairLed = iconBtn("ir", "IR signal", () -> {});
        bar.addView(pairLed);
        screen.addView(bar);

        LinearLayout center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);
        center.setPadding(RTheme.dp(this, 24), RTheme.dp(this, 16), RTheme.dp(this, 24), RTheme.dp(this, 24));

        TextView info = new TextView(this);
        info.setGravity(Gravity.CENTER);
        info.setTextSize(15f);
        info.setTextColor(theme.onSurfaceVariant);
        center.addView(info);

        RButton testBtn = new RButton(this).icon("power", Color.WHITE, 56f, "Test Power").colors(theme.powerRed, Color.WHITE, 0x33FFFFFF)
                .shape(1f, 0.3f).action(() -> {
                    RTheme.hapticStrong(center, store.isHaptics());
                    flashLed(pairLed);
                    RemoteCatalog.CodeSet cs = sets.get(setIdx[0]);
                    if (cat.panelType.equals("ac")) ir.sendAcByProtocol(cs.protocol, brand, true, 24, 1, 0,
                            false, false, 0, false, false, false, false, false);
                    else ir.sendCommand(cs.protocol, cs.address, cs.cmd("POWER"));
                });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(RTheme.dp(this, 184), RTheme.dp(this, 184));
        blp.topMargin = RTheme.dp(this, 26);
        blp.bottomMargin = RTheme.dp(this, 12);
        center.addView(testBtn, blp);

        TextView tapLbl = new TextView(this);
        tapLbl.setText("Tap to test power");
        tapLbl.setTextSize(13.5f);
        tapLbl.setTypeface(RTheme.fontMed());
        tapLbl.setTextColor(theme.onSurfaceVariant);
        LinearLayout.LayoutParams tplp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tplp.bottomMargin = RTheme.dp(this, 26);
        center.addView(tapLbl, tplp);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        RButton noBtn = new RButton(this).label("Next Code Set").colors(theme.surfaceHigh, theme.onSurface, RTheme.alpha(theme.primary, 32))
                .sizeDp(15f).shape(0.85f, 0.28f).action(() -> {
                    RTheme.haptic(actions, store.isHaptics());
                    setIdx[0] = (setIdx[0] + 1) % sets.size();
                    RemoteCatalog.CodeSet cs = sets.get(setIdx[0]);
                    info.setText("Point at your " + cat.name + " and tap Test Power.\n\nCode Set " + (setIdx[0] + 1) + " of " + sets.size() + "\n" + cs.name);
                });
        RButton yesBtn = new RButton(this).label("It Works · Save").colors(theme.primary, theme.onPrimary, 0x33FFFFFF)
                .sizeDp(15f).shape(0.85f, 0.28f).action(() -> {
                    RTheme.hapticStrong(actions, store.isHaptics());
                    String rm = selectedRoom.equals("All") ? "Living Room" : selectedRoom;
                    RemoteStore.SavedRemote nr = new RemoteStore.SavedRemote(
                            UUID.randomUUID().toString(), brand + " " + cat.name, cat.id, brand, rm, setIdx[0]);
                    store.updateRemote(nr);
                    renderDeviceGrid();
                    openRemote(nr);
                });
        actions.addView(noBtn, new LinearLayout.LayoutParams(0, RTheme.dp(this, 56), 1f));
        LinearLayout.LayoutParams ylp = new LinearLayout.LayoutParams(0, RTheme.dp(this, 56), 1f);
        ylp.leftMargin = RTheme.dp(this, 12);
        actions.addView(yesBtn, ylp);
        center.addView(actions, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        info.setText("Point at your " + cat.name + " and tap Test Power.\n\nCode Set 1 of " + sets.size() + "\n" + sets.get(0).name);
        screen.addView(center, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        showOverlay(screen);
    }

    // ---- Settings Sheet ----
    private void showSettingsSheet() {
        Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(theme.surfaceLow);
        float r = RTheme.dpf(this, 28);
        bg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        wrap.setBackground(bg);

        View handle = new View(this);
        handle.setBackground(RTheme.round(theme.outlineVariant, RTheme.dpf(this, 2)));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(RTheme.dp(this, 36), RTheme.dp(this, 4));
        hlp.gravity = Gravity.CENTER_HORIZONTAL;
        hlp.topMargin = RTheme.dp(this, 10);
        wrap.addView(handle, hlp);

        ScrollView sv = new ScrollView(this);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(RTheme.dp(this, 20), RTheme.dp(this, 14), RTheme.dp(this, 20), RTheme.dp(this, 24));
        sv.addView(box);
        wrap.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.round(getResources().getDisplayMetrics().heightPixels * 0.65f)));

        TextView title = new TextView(this);
        title.setText("Settings");
        title.setTextSize(21f);
        title.setTypeface(RTheme.fontBold());
        title.setTextColor(theme.onSurface);
        box.addView(title);

        // IR Hardware Info Card
        TextView irCard = new TextView(this);
        irCard.setText(ir.carrierSummary());
        irCard.setTextSize(13f);
        irCard.setTypeface(RTheme.fontMed());
        irCard.setTextColor(ir.hasEmitter() ? theme.onPrimaryContainer : theme.onSurfaceVariant);
        irCard.setBackground(RTheme.round(ir.hasEmitter() ? theme.primaryContainer : theme.surfaceHigh, RTheme.dpf(this, 18)));
        irCard.setPadding(RTheme.dp(this, 16), RTheme.dp(this, 12), RTheme.dp(this, 16), RTheme.dp(this, 12));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ilp.topMargin = RTheme.dp(this, 12);
        box.addView(irCard, ilp);

        // Theme Mode
        addSec(box, "Appearance");
        LinearLayout mr = new LinearLayout(this);
        mr.setOrientation(LinearLayout.HORIZONTAL);
        String[] modes = {"System", "Light", "Dark"};
        for (int i = 0; i < 3; i++) {
            final int m = i;
            boolean sel = store.getThemeMode() == i;
            TextView ch = new TextView(this);
            ch.setText(modes[i]); ch.setGravity(Gravity.CENTER); ch.setTextSize(14f);
            ch.setTypeface(sel ? RTheme.fontBold() : RTheme.fontMed());
            ch.setTextColor(sel ? theme.onPrimary : theme.onSurface);
            ch.setBackground(RTheme.ripple(sel ? theme.primary : theme.surfaceHigh, RTheme.alpha(theme.primary, 32), RTheme.dpf(this, 16)));
            ch.setPadding(0, RTheme.dp(this, 11), 0, RTheme.dp(this, 11));
            ch.setOnClickListener(v -> { store.setThemeMode(m); dlg.dismiss(); theme = RTheme.load(this, store); updateSystemIcons(); buildHome(); });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.leftMargin = RTheme.dp(this, 8);
            mr.addView(ch, lp);
        }
        box.addView(mr);

        // Palette chips
        addSec(box, "Color palette");
        String[] pNames = {"Dynamic", "Mi Blue", "Teal", "Coral", "Indigo"};
        int[] sw = {theme.primary, 0xFF1B6EF3, 0xFF006A5E, 0xFFC74A1C, 0xFF3E52BA};
        LinearLayout pr = new LinearLayout(this);
        pr.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < 5; i++) {
            final int p = i;
            boolean sel = store.getPalette() == i;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL); item.setGravity(Gravity.CENTER);
            item.setPadding(RTheme.dp(this, 4), RTheme.dp(this, 8), RTheme.dp(this, 4), RTheme.dp(this, 8));
            item.setBackground(RTheme.ripple(sel ? theme.primaryContainer : Color.TRANSPARENT, RTheme.alpha(theme.primary, 28), RTheme.dpf(this, 16)));
            View dot = new View(this);
            int ds = RTheme.dp(this, 28);
            dot.setBackground(RTheme.round(sw[i], ds / 2f));
            item.addView(dot, new LinearLayout.LayoutParams(ds, ds));
            TextView pn = new TextView(this);
            pn.setText(pNames[i]); pn.setTextSize(10.5f); pn.setTextColor(sel ? theme.onPrimaryContainer : theme.onSurfaceVariant);
            item.addView(pn);
            item.setOnClickListener(v -> { store.setPalette(p); dlg.dismiss(); theme = RTheme.load(this, store); updateSystemIcons(); buildHome(); });
            pr.addView(item, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        box.addView(pr);

        addSec(box, "Controls");
        addToggle(box, "Haptic feedback", store.isHaptics(), v -> store.setHaptics(v));
        addToggle(box, "Keep screen awake", store.isKeepScreenOn(), v -> { store.setKeepScreenOn(v); applyKeepOn(); });

        RButton exp = new RButton(this).label("Copy Backup JSON").colors(theme.secondaryContainer, theme.onSecondaryContainer, RTheme.alpha(theme.primary, 32))
                .sizeDp(14f).shape(0.85f, 0.28f).action(() -> {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("IR Remote Backup", store.exportJson(store.loadRemotes())));
                        Toast.makeText(this, "Copied remotes backup JSON", Toast.LENGTH_SHORT).show();
                    }
                });
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, RTheme.dp(this, 48));
        elp.topMargin = RTheme.dp(this, 14);
        box.addView(exp, elp);

        TextView ft = new TextView(this);
        ft.setText("21 Categories · 150+ Brands · Multi-Protocol IR + Pronto Hex");
        ft.setGravity(Gravity.CENTER); ft.setTextSize(11.5f); ft.setTextColor(theme.onSurfaceVariant);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = RTheme.dp(this, 16);
        box.addView(ft, flp);

        dlg.setContentView(wrap);
        Window w = dlg.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.BOTTOM);
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dlg.show();
    }

    private void renameRemote(RemoteStore.SavedRemote r) {
        Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(RTheme.dp(this, 20), RTheme.dp(this, 20), RTheme.dp(this, 20), RTheme.dp(this, 18));
        box.setBackground(RTheme.round(theme.surfaceHigh, RTheme.dpf(this, 24)));
        EditText et = new EditText(this);
        et.setText(r.name);
        et.setTextColor(theme.onSurface);
        et.setBackground(RTheme.round(theme.surfaceHighest, RTheme.dpf(this, 14)));
        et.setPadding(RTheme.dp(this, 14), RTheme.dp(this, 10), RTheme.dp(this, 14), RTheme.dp(this, 10));
        box.addView(et);
        RButton ok = new RButton(this).label("Save").colors(theme.primary, theme.onPrimary, 0x33FFFFFF).sizeDp(14.5f).action(() -> {
            String n = et.getText().toString().trim();
            if (!n.isEmpty()) { r.name = n; store.updateRemote(r); renderDeviceGrid(); }
            dlg.dismiss();
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, RTheme.dp(this, 46));
        lp.topMargin = RTheme.dp(this, 12);
        box.addView(ok, lp);
        dlg.setContentView(box);
        if (dlg.getWindow() != null) dlg.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dlg.show();
    }

    private void changeRoom(RemoteStore.SavedRemote r) {
        Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(RTheme.dp(this, 16), RTheme.dp(this, 16), RTheme.dp(this, 16), RTheme.dp(this, 16));
        box.setBackground(RTheme.round(theme.surfaceHigh, RTheme.dpf(this, 24)));
        for (String rm : RemoteStore.ROOMS) {
            TextView tv = new TextView(this);
            tv.setText(rm); tv.setTextSize(16f); tv.setTextColor(theme.onSurface);
            tv.setBackground(RTheme.ripple(rm.equals(r.room) ? theme.primaryContainer : Color.TRANSPARENT, RTheme.alpha(theme.primary, 28), RTheme.dpf(this, 14)));
            tv.setPadding(RTheme.dp(this, 16), RTheme.dp(this, 12), RTheme.dp(this, 16), RTheme.dp(this, 12));
            tv.setOnClickListener(v -> { r.room = rm; store.updateRemote(r); renderDeviceGrid(); dlg.dismiss(); });
            box.addView(tv);
        }
        dlg.setContentView(box);
        if (dlg.getWindow() != null) dlg.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dlg.show();
    }

    private void showFlipperImportDialog() {
        Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(RTheme.dp(this, 20), RTheme.dp(this, 20), RTheme.dp(this, 20), RTheme.dp(this, 18));
        box.setBackground(RTheme.round(theme.surfaceHigh, RTheme.dpf(this, 28)));

        TextView title = new TextView(this);
        title.setText("Import Flipper .ir Remote");
        title.setTextSize(19f);
        title.setTypeface(RTheme.fontBold());
        title.setTextColor(theme.onSurface);
        box.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Pick a .ir file from storage (e.g. Flipper-IRDB) or paste .ir text below.");
        sub.setTextSize(12.5f);
        sub.setTextColor(theme.onSurfaceVariant);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = RTheme.dp(this, 4);
        box.addView(sub, slp);

        EditText nameEt = new EditText(this);
        nameEt.setHint("Remote name (e.g. Midea RG57)");
        nameEt.setHintTextColor(theme.onSurfaceVariant);
        nameEt.setTextColor(theme.onSurface);
        nameEt.setSingleLine(true);
        nameEt.setBackground(RTheme.round(theme.surfaceHighest, RTheme.dpf(this, 16)));
        nameEt.setPadding(RTheme.dp(this, 14), RTheme.dp(this, 10), RTheme.dp(this, 14), RTheme.dp(this, 10));
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = RTheme.dp(this, 12);
        box.addView(nameEt, nlp);

        EditText dataEt = new EditText(this);
        dataEt.setHint("Paste .ir content here…");
        dataEt.setHintTextColor(theme.onSurfaceVariant);
        dataEt.setTextColor(theme.onSurface);
        dataEt.setTextSize(12f);
        dataEt.setGravity(Gravity.TOP | Gravity.START);
        dataEt.setMinLines(4);
        dataEt.setMaxLines(7);
        dataEt.setBackground(RTheme.round(theme.surfaceHighest, RTheme.dpf(this, 16)));
        dataEt.setPadding(RTheme.dp(this, 14), RTheme.dp(this, 10), RTheme.dp(this, 14), RTheme.dp(this, 10));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = RTheme.dp(this, 10);
        box.addView(dataEt, dlp);

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, RTheme.dp(this, 48));
        blp.topMargin = RTheme.dp(this, 14);

        RButton fileBtn = new RButton(this).label("Pick .ir File").colors(theme.secondaryContainer, theme.onSecondaryContainer, RTheme.alpha(theme.primary, 32))
                .sizeDp(14f).shape(0.85f, 0.28f).action(() -> {
                    dlg.dismiss();
                    Intent it = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    it.addCategory(Intent.CATEGORY_OPENABLE);
                    it.setType("*/*");
                    startActivityForResult(it, REQ_IMPORT_IR);
                });
        RButton parseBtn = new RButton(this).label("Import Text").colors(theme.primary, theme.onPrimary, 0x33FFFFFF)
                .sizeDp(14f).shape(0.85f, 0.28f).action(() -> {
                    String rm = selectedRoom.equals("All") ? "Living Room" : selectedRoom;
                    RemoteStore.SavedRemote imported = FlipperIrImporter.parse(nameEt.getText().toString(), rm, dataEt.getText().toString());
                    if (imported == null) {
                        Toast.makeText(this, "No valid IR signals found in text", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    dlg.dismiss();
                    store.updateRemote(imported);
                    renderDeviceGrid();
                    openRemote(imported);
                    Toast.makeText(this, "Imported " + imported.customButtons.size() + " buttons", Toast.LENGTH_SHORT).show();
                });
        btns.addView(fileBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        plp.leftMargin = RTheme.dp(this, 10);
        btns.addView(parseBtn, plp);
        box.addView(btns, blp);

        dlg.setContentView(box);
        if (dlg.getWindow() != null) {
            dlg.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int sw = getResources().getDisplayMetrics().widthPixels;
            dlg.getWindow().setLayout(sw - RTheme.dp(this, 32), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dlg.show();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_IMPORT_IR && res == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try {
                InputStream is = getContentResolver().openInputStream(uri);
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while ((n = is.read(buf)) != -1) bos.write(buf, 0, n);
                is.close();
                String text = bos.toString(StandardCharsets.UTF_8.name());
                String fname = uri.getLastPathSegment();
                if (fname != null && fname.contains("/")) fname = fname.substring(fname.lastIndexOf('/') + 1);
                if (fname != null && fname.endsWith(".ir")) fname = fname.substring(0, fname.length() - 3);
                String rm = selectedRoom.equals("All") ? "Living Room" : selectedRoom;
                RemoteStore.SavedRemote imported = FlipperIrImporter.parse(fname, rm, text);
                if (imported == null) {
                    Toast.makeText(this, "No valid Flipper IR signals found in file", Toast.LENGTH_SHORT).show();
                    return;
                }
                store.updateRemote(imported);
                renderDeviceGrid();
                openRemote(imported);
                Toast.makeText(this, "Imported " + imported.customButtons.size() + " buttons", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Could not read file", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showOverlay(View v) {
        if (fab != null) fab.setVisibility(View.GONE);
        overlayHost.removeAllViews();
        overlayHost.addView(v, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        overlayHost.setVisibility(View.VISIBLE);
        overlayHost.setAlpha(0f);
        overlayHost.setTranslationY(RTheme.dpf(this, 28));
        overlayHost.animate().alpha(1f).translationY(0f).setDuration(240).setInterpolator(new DecelerateInterpolator(2f)).start();
        overlayOpen = true;
    }

    private void closeOverlay() {
        if (!overlayOpen) return;
        overlayOpen = false;
        overlayHost.animate().alpha(0f).translationY(RTheme.dpf(this, 28)).setDuration(180)
                .withEndAction(() -> {
                    overlayHost.setVisibility(View.GONE);
                    overlayHost.removeAllViews();
                    if (fab != null) fab.setVisibility(View.VISIBLE);
                }).start();
    }

    @Override
    public void onBackPressed() {
        if (overlayOpen) { closeOverlay(); renderDeviceGrid(); }
        else super.onBackPressed();
    }

    private ImageView iconBtn(String icon, String desc, Runnable act) {
        ImageView iv = new ImageView(this);
        int s = RTheme.dp(this, 42);
        iv.setLayoutParams(new LinearLayout.LayoutParams(s, s));
        iv.setScaleType(ImageView.ScaleType.CENTER);
        iv.setImageDrawable(RIcons.ui(this, icon, theme.onSurfaceVariant, 22));
        iv.setBackground(RTheme.ripple(Color.TRANSPARENT, RTheme.alpha(theme.onSurface, 26), s / 2f));
        iv.setContentDescription(desc);
        iv.setOnClickListener(v -> { RTheme.haptic(v, store.isHaptics()); act.run(); });
        return iv;
    }

    private void flashLed(View led) {
        if (led == null) return;
        ObjectAnimator.ofFloat(led, "alpha", 1f, 0.2f, 1f).setDuration(110).start();
    }

    private void addSec(LinearLayout p, String t) {
        TextView tv = new TextView(this);
        tv.setText(t); tv.setTextSize(13f); tv.setTypeface(RTheme.fontBold()); tv.setTextColor(theme.primary);
        tv.setPadding(RTheme.dp(this, 4), RTheme.dp(this, 16), 0, RTheme.dp(this, 8));
        p.addView(tv);
    }

    private interface BoolCb { void on(boolean v); }
    private void addToggle(LinearLayout p, String title, boolean val, BoolCb cb) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(RTheme.round(theme.surfaceHigh, RTheme.dpf(this, 18)));
        row.setPadding(RTheme.dp(this, 16), RTheme.dp(this, 10), RTheme.dp(this, 12), RTheme.dp(this, 10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = RTheme.dp(this, 8);
        TextView t = new TextView(this); t.setText(title); t.setTextSize(15f); t.setTextColor(theme.onSurface);
        row.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Switch sw = new Switch(this); sw.setChecked(val);
        sw.setOnCheckedChangeListener((b, c) -> { RTheme.haptic(b, store.isHaptics()); cb.on(c); });
        row.addView(sw);
        p.addView(row, lp);
    }
}
