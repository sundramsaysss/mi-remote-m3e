package com.m3e.miremote.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.View;

import com.m3e.miremote.data.RemoteStore;

public class RTheme {
    public static final int PAL_DYNAMIC = 0;
    public static final int PAL_MI_BLUE = 1;
    public static final int PAL_TEAL = 2;
    public static final int PAL_CORAL = 3;
    public static final int PAL_INDIGO = 4;

    public final boolean isDark;
    public final int background;
    public final int surfaceLowest;
    public final int surfaceLow;
    public final int surface;
    public final int surfaceHigh;
    public final int surfaceHighest;
    public final int onSurface;
    public final int onSurfaceVariant;
    public final int outlineVariant;

    public final int primary;
    public final int onPrimary;
    public final int primaryContainer;
    public final int onPrimaryContainer;

    public final int secondaryContainer;
    public final int onSecondaryContainer;

    public final int tertiaryContainer;
    public final int onTertiaryContainer;

    public final int powerRed;
    public final int errorContainer;
    public final int onErrorContainer;

    public static Typeface font() { return Typeface.create("sans-serif", Typeface.NORMAL); }
    public static Typeface fontMed() { return Typeface.create("sans-serif-medium", Typeface.NORMAL); }
    public static Typeface fontBold() { return Typeface.create("sans-serif", Typeface.BOLD); }

    public static RTheme load(Context ctx, RemoteStore store) {
        int mode = store.getThemeMode();
        boolean sysDark = (ctx.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        boolean dark = mode == 2 || (mode == 0 && sysDark);
        return new RTheme(ctx, dark, store.getPalette());
    }

    public RTheme(Context ctx, boolean d, int pal) {
        this.isDark = d;
        if (pal == PAL_DYNAMIC && Build.VERSION.SDK_INT >= 31) {
            int n0 = sc(ctx, android.R.color.system_neutral1_0, 0xFFFFFFFF);
            int n10 = sc(ctx, android.R.color.system_neutral1_10, 0xFFFCFBF8);
            int n50 = sc(ctx, android.R.color.system_neutral1_50, 0xFFF2F0EE);
            int n100 = sc(ctx, android.R.color.system_neutral1_100, 0xFFE6E3E0);
            int n200 = sc(ctx, android.R.color.system_neutral1_200, 0xFFD4D0CC);
            int n700 = sc(ctx, android.R.color.system_neutral1_700, 0xFF474442);
            int n800 = sc(ctx, android.R.color.system_neutral1_800, 0xFF2B2928);
            int n900 = sc(ctx, android.R.color.system_neutral1_900, 0xFF191817);
            int n1000 = sc(ctx, android.R.color.system_neutral1_1000, 0xFF000000);
            int n2_200 = sc(ctx, android.R.color.system_neutral2_200, 0xFFC7C5C8);
            int n2_700 = sc(ctx, android.R.color.system_neutral2_700, 0xFF49474A);

            int a1_100 = sc(ctx, android.R.color.system_accent1_100, 0xFFD5E3FF);
            int a1_200 = sc(ctx, android.R.color.system_accent1_200, 0xFFA6C8FF);
            int a1_600 = sc(ctx, android.R.color.system_accent1_600, 0xFF1B6EF3);
            int a1_700 = sc(ctx, android.R.color.system_accent1_700, 0xFF0E4EB5);
            int a1_800 = sc(ctx, android.R.color.system_accent1_800, 0xFF07347D);
            int a1_900 = sc(ctx, android.R.color.system_accent1_900, 0xFF001B47);

            int a2_100 = sc(ctx, android.R.color.system_accent2_100, 0xFFDAE2F3);
            int a2_700 = sc(ctx, android.R.color.system_accent2_700, 0xFF3E4759);
            int a2_900 = sc(ctx, android.R.color.system_accent2_900, 0xFF151C2B);

            int a3_100 = sc(ctx, android.R.color.system_accent3_100, 0xFFCCE8E2);
            int a3_700 = sc(ctx, android.R.color.system_accent3_700, 0xFF284D47);
            int a3_900 = sc(ctx, android.R.color.system_accent3_900, 0xFF06211C);

            if (d) {
                background = blend(n1000, n900, 0.72f);
                surfaceLowest = blend(n1000, n900, 0.42f);
                surfaceLow = blend(n900, n800, 0.20f);
                surface = blend(n900, n800, 0.45f);
                surfaceHigh = blend(n900, n800, 0.78f);
                surfaceHighest = blend(n800, n700, 0.35f);
                onSurface = n100;
                onSurfaceVariant = n2_200;
                outlineVariant = blend(n800, n2_700, 0.6f);
                primary = a1_200; onPrimary = a1_800;
                primaryContainer = a1_700; onPrimaryContainer = a1_100;
                secondaryContainer = a2_700; onSecondaryContainer = a2_100;
                tertiaryContainer = a3_700; onTertiaryContainer = a3_100;
            } else {
                background = blend(n10, n50, 0.25f);
                surfaceLowest = n0;
                surfaceLow = blend(n10, n50, 0.55f);
                surface = n50;
                surfaceHigh = blend(n50, n100, 0.65f);
                surfaceHighest = n100;
                onSurface = n900;
                onSurfaceVariant = n2_700;
                outlineVariant = n200;
                primary = a1_600; onPrimary = 0xFFFFFFFF;
                primaryContainer = a1_100; onPrimaryContainer = a1_900;
                secondaryContainer = a2_100; onSecondaryContainer = a2_900;
                tertiaryContainer = a3_100; onTertiaryContainer = a3_900;
            }
        } else {
            int[] p = pal(pal, d);
            background = p[0]; surfaceLowest = p[1]; surfaceLow = p[2]; surface = p[3];
            surfaceHigh = p[4]; surfaceHighest = p[5]; onSurface = p[6]; onSurfaceVariant = p[7];
            outlineVariant = p[8]; primary = p[9]; onPrimary = p[10]; primaryContainer = p[11];
            onPrimaryContainer = p[12]; secondaryContainer = p[13]; onSecondaryContainer = p[14];
            tertiaryContainer = p[15]; onTertiaryContainer = p[16];
        }
        powerRed = d ? 0xFFFF6B6B : 0xFFD93025;
        errorContainer = d ? 0xFF7A1C1C : 0xFFFFDAD6;
        onErrorContainer = d ? 0xFFFFDAD6 : 0xFF410002;
    }

    private static int[] pal(int p, boolean d) {
        switch (p) {
            case PAL_TEAL:
                return d ? new int[]{0xFF0E1514,0xFF090F0E,0xFF151E1D,0xFF192423,0xFF232E2D,0xFF2E3A39,
                        0xFFDDE4E3,0xFFBAC6C4,0xFF3E4948, 0xFF6DDAC9,0xFF003731,0xFF005047,0xFF8EF7E5,
                        0xFF2E4946,0xFFCBE8E3, 0xFF2C455A,0xFFC6E2FA}
                        : new int[]{0xFFF3FAF9,0xFFFFFFFF,0xFFECF4F3,0xFFE4EEED,0xFFDDE7E6,0xFFD5E0DF,
                        0xFF161D1C,0xFF3F4948,0xFFBEC9C7, 0xFF006A5E,0xFFFFFFFF,0xFF8EF7E5,0xFF00201C,
                        0xFFCDE8E3,0xFF07201C, 0xFFC7E3FB,0xFF001E30};
            case PAL_CORAL:
                return d ? new int[]{0xFF181210,0xFF120C0B,0xFF211A17,0xFF261E1B,0xFF312824,0xFF3C322D,
                        0xFFEDE0DB,0xFFD6C2BA,0xFF52433D, 0xFFFFB49D,0xFF5B1B04,0xFF7D2E10,0xFFFFDBD0,
                        0xFF573E34,0xFFFFDBD0, 0xFF4F461B,0xFFF0E4A9}
                        : new int[]{0xFFFFF8F5,0xFFFFFFFF,0xFFFDF1EC,0xFFF6E9E3,0xFFF0E2DB,0xFFE8D9D2,
                        0xFF221A16,0xFF52433D,0xFFD7C2B9, 0xFFC74A1C,0xFFFFFFFF,0xFFFFDBD0,0xFF380D00,
                        0xFFFFDBD0,0xFF2C160C, 0xFFF0E4A9,0xFF211B00};
            case PAL_INDIGO:
                return d ? new int[]{0xFF11131C,0xFF0C0E16,0xFF191B26,0xFF1E212E,0xFF282B3A,0xFF333647,
                        0xFFE3E2EE,0xFFC5C5D6,0xFF454658, 0xFFB8C4FF,0xFF1B2B78,0xFF324295,0xFFDDE1FF,
                        0xFF3E4259,0xFFDFE1F9, 0xFF5C3A53,0xFFFFD7F0}
                        : new int[]{0xFFF7F7FF,0xFFFFFFFF,0xFFF0F1FC,0xFFEAEBF8,0xFFE3E4F3,0xFFDBDCEE,
                        0xFF181B25,0xFF454658,0xFFC5C6D8, 0xFF3E52BA,0xFFFFFFFF,0xFFDDE1FF,0xFF00115A,
                        0xFFDFE1F9,0xFF161B2E, 0xFFFFD7F1,0xFF2D1027};
            case PAL_MI_BLUE:
            default:
                return d ? new int[]{0xFF101319,0xFF0B0E13,0xFF181C24,0xFF1D222C,0xFF262C38,0xFF313846,
                        0xFFE0E3EC,0xFFC2C7D6,0xFF424754, 0xFFA5C8FF,0xFF003063,0xFF00478D,0xFFD4E3FF,
                        0xFF3B475C,0xFFD8E2F6, 0xFF2D4B4B,0xFFC6ECEB}
                        : new int[]{0xFFF5F8FF,0xFFFFFFFF,0xFFEEF2FC,0xFFE6ECF7,0xFFDFE6F3,0xFFD7DFEE,
                        0xFF171B24,0xFF434856,0xFFC3C8D6, 0xFF1B6EF3,0xFFFFFFFF,0xFFD4E3FF,0xFF001C3B,
                        0xFFD8E2F6,0xFF121C2E, 0xFFC6ECEB,0xFF002020};
        }
    }

    private static int sc(Context ctx, int id, int fb) {
        try { return ctx.getColor(id); } catch (Throwable t) { return fb; }
    }

    public static int blend(int c1, int c2, float r) {
        float i = 1f - r;
        return Color.argb(
                Math.round(Color.alpha(c1) * i + Color.alpha(c2) * r),
                Math.round(Color.red(c1) * i + Color.red(c2) * r),
                Math.round(Color.green(c1) * i + Color.green(c2) * r),
                Math.round(Color.blue(c1) * i + Color.blue(c2) * r));
    }

    public static int alpha(int c, int a) {
        return Color.argb(a, Color.red(c), Color.green(c), Color.blue(c));
    }

    public static GradientDrawable round(int color, float r) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(r);
        return d;
    }

    public static GradientDrawable roundStroke(int color, float r, int stroke, int sw) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(r);
        d.setStroke(sw, stroke);
        return d;
    }

    public static RippleDrawable ripple(int bg, int rip, float r) {
        return new RippleDrawable(ColorStateList.valueOf(rip), round(bg, r), round(Color.WHITE, r));
    }

    public static int dp(Context ctx, float dp) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }

    public static float dpf(Context ctx, float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics());
    }

    public static void haptic(View v, boolean enabled) {
        if (!enabled || v == null) return;
        v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK, HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
    }

    public static void hapticStrong(View v, boolean enabled) {
        if (!enabled || v == null) return;
        v.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK, HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
    }
}
