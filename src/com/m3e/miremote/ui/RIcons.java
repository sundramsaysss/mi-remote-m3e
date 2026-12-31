package com.m3e.miremote.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/**
 * Distinct, padded, zero-clip vector Canvas icons for all 21 IR remote categories & transport keys.
 */
public class RIcons {
    public static Drawable ui(Context ctx, String name, int color, float sizeDp) {
        return new IconDr(name, color, RTheme.dp(ctx, sizeDp + 6f));
    }

    private static class IconDr extends Drawable {
        private final String name;
        private final int px;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint f = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rf = new RectF();
        private final Path path = new Path();

        IconDr(String name, int color, int px) {
            this.name = name == null ? "tv" : name;
            this.px = px;
            p.setColor(color);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            f.setColor(color);
            f.setStyle(Paint.Style.FILL);
            f.setTextAlign(Paint.Align.CENTER);
            f.setTypeface(RTheme.fontBold());
        }

        @Override public int getIntrinsicWidth() { return px; }
        @Override public int getIntrinsicHeight() { return px; }
        @Override public void setAlpha(int a) { p.setAlpha(a); f.setAlpha(a); }
        @Override public void setColorFilter(ColorFilter cf) { p.setColorFilter(cf); f.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }

        @Override
        public void draw(Canvas c) {
            float w = getBounds().width(), h = getBounds().height();
            float s = Math.min(w, h);
            float cx = getBounds().centerX(), cy = getBounds().centerY();
            float u = (s * 0.78f) / 24f;
            p.setStrokeWidth(Math.max(2f, 1.95f * u));
            path.reset();

            switch (name) {
                case "back":
                    c.drawLine(cx + 6*u, cy, cx - 6*u, cy, p);
                    c.drawLine(cx - 1*u, cy - 5.5f*u, cx - 6.2f*u, cy, p);
                    c.drawLine(cx - 1*u, cy + 5.5f*u, cx - 6.2f*u, cy, p);
                    break;
                case "plus":
                    c.drawLine(cx, cy - 6.5f*u, cx, cy + 6.5f*u, p);
                    c.drawLine(cx - 6.5f*u, cy, cx + 6.5f*u, cy, p);
                    break;
                case "settings":
                    c.drawCircle(cx, cy, 3.0f*u, p);
                    c.drawCircle(cx, cy, 6.0f*u, p);
                    for (int i = 0; i < 8; i++) {
                        double a = i * Math.PI / 4.0;
                        c.drawLine(cx + (float)Math.cos(a)*6.0f*u, cy + (float)Math.sin(a)*6.0f*u,
                                cx + (float)Math.cos(a)*8.2f*u, cy + (float)Math.sin(a)*8.2f*u, p);
                    }
                    break;
                case "power":
                    rf.set(cx - 6.8f*u, cy - 5.6f*u, cx + 6.8f*u, cy + 8.0f*u);
                    c.drawArc(rf, -52, 284, false, p);
                    c.drawLine(cx, cy - 8.2f*u, cx, cy - 0.8f*u, p);
                    break;
                case "ir":
                    c.drawCircle(cx, cy + 3.2f*u, 2.0f*u, f);
                    rf.set(cx - 5f*u, cy - 1.8f*u, cx + 5f*u, cy + 8.2f*u);
                    c.drawArc(rf, 215, 110, false, p);
                    rf.set(cx - 8.4f*u, cy - 5.2f*u, cx + 8.4f*u, cy + 11.6f*u);
                    c.drawArc(rf, 215, 110, false, p);
                    break;
                case "play":
                    path.moveTo(cx - 4.5f*u, cy - 6.5f*u);
                    path.lineTo(cx + 6.5f*u, cy);
                    path.lineTo(cx - 4.5f*u, cy + 6.5f*u);
                    path.close();
                    c.drawPath(path, f);
                    break;
                case "pause":
                    c.drawRoundRect(new RectF(cx - 5.6f*u, cy - 6.2f*u, cx - 1.8f*u, cy + 6.2f*u), 1.2f*u, 1.2f*u, f);
                    c.drawRoundRect(new RectF(cx + 1.8f*u, cy - 6.2f*u, cx + 5.6f*u, cy + 6.2f*u), 1.2f*u, 1.2f*u, f);
                    break;
                case "stop":
                    c.drawRoundRect(new RectF(cx - 5.6f*u, cy - 5.6f*u, cx + 5.6f*u, cy + 5.6f*u), 1.6f*u, 1.6f*u, f);
                    break;
                case "rew":
                    path.moveTo(cx, cy - 5.4f*u); path.lineTo(cx - 7.5f*u, cy); path.lineTo(cx, cy + 5.4f*u); path.close();
                    path.moveTo(cx + 7.5f*u, cy - 5.4f*u); path.lineTo(cx, cy); path.lineTo(cx + 7.5f*u, cy + 5.4f*u); path.close();
                    c.drawPath(path, f);
                    break;
                case "ff":
                    path.moveTo(cx - 7.5f*u, cy - 5.4f*u); path.lineTo(cx, cy); path.lineTo(cx - 7.5f*u, cy + 5.4f*u); path.close();
                    path.moveTo(cx, cy - 5.4f*u); path.lineTo(cx + 7.5f*u, cy); path.lineTo(cx, cy + 5.4f*u); path.close();
                    c.drawPath(path, f);
                    break;
                case "eject":
                    path.moveTo(cx, cy - 6.2f*u); path.lineTo(cx + 6.5f*u, cy + 1.4f*u); path.lineTo(cx - 6.5f*u, cy + 1.4f*u); path.close();
                    c.drawPath(path, f);
                    c.drawRoundRect(new RectF(cx - 6.5f*u, cy + 4.0f*u, cx + 6.5f*u, cy + 6.5f*u), 1f*u, 1f*u, f);
                    break;
                case "mute":
                    path.moveTo(cx - 7.5f*u, cy - 2.6f*u); path.lineTo(cx - 3.6f*u, cy - 2.6f*u);
                    path.lineTo(cx + 1.0f*u, cy - 6.5f*u); path.lineTo(cx + 1.0f*u, cy + 6.5f*u);
                    path.lineTo(cx - 3.6f*u, cy + 2.6f*u); path.lineTo(cx - 7.5f*u, cy + 2.6f*u); path.close();
                    c.drawPath(path, p);
                    c.drawLine(cx + 4.0f*u, cy - 3.0f*u, cx + 8.5f*u, cy + 3.0f*u, p);
                    c.drawLine(cx + 8.5f*u, cy - 3.0f*u, cx + 4.0f*u, cy + 3.0f*u, p);
                    break;
                case "sun":
                    c.drawCircle(cx, cy, 3.6f*u, p);
                    for (int i = 0; i < 8; i++) {
                        double a = i * Math.PI / 4.0;
                        c.drawLine(cx + (float)Math.cos(a)*5.8f*u, cy + (float)Math.sin(a)*5.8f*u,
                                cx + (float)Math.cos(a)*8.2f*u, cy + (float)Math.sin(a)*8.2f*u, p);
                    }
                    break;
                case "tv":
                    rf.set(cx - 8.4f*u, cy - 6.0f*u, cx + 8.4f*u, cy + 4.8f*u);
                    c.drawRoundRect(rf, 2*u, 2*u, p);
                    c.drawLine(cx - 4.2f*u, cy + 7.8f*u, cx + 4.2f*u, cy + 7.8f*u, p);
                    c.drawLine(cx, cy + 4.8f*u, cx, cy + 7.8f*u, p);
                    break;
                case "monitor":
                    rf.set(cx - 8.2f*u, cy - 6.2f*u, cx + 8.2f*u, cy + 4.6f*u);
                    c.drawRoundRect(rf, 1.5f*u, 1.5f*u, p);
                    c.drawLine(cx - 8.2f*u, cy + 1.6f*u, cx + 8.2f*u, cy + 1.6f*u, p);
                    c.drawLine(cx, cy + 4.6f*u, cx, cy + 7.8f*u, p);
                    c.drawLine(cx - 4.6f*u, cy + 7.8f*u, cx + 4.6f*u, cy + 7.8f*u, p);
                    break;
                case "ac":
                    rf.set(cx - 8.4f*u, cy - 6.0f*u, cx + 8.4f*u, cy + 1.8f*u);
                    c.drawRoundRect(rf, 2*u, 2*u, p);
                    c.drawLine(cx - 5f*u, cy - 2f*u, cx + 5f*u, cy - 2f*u, p);
                    c.drawLine(cx - 4.5f*u, cy + 4.8f*u, cx - 5.8f*u, cy + 7.6f*u, p);
                    c.drawLine(cx, cy + 4.8f*u, cx, cy + 7.8f*u, p);
                    c.drawLine(cx + 4.5f*u, cy + 4.8f*u, cx + 5.8f*u, cy + 7.6f*u, p);
                    break;
                case "stb":
                    rf.set(cx - 8.2f*u, cy - 3.6f*u, cx + 8.2f*u, cy + 4.4f*u);
                    c.drawRoundRect(rf, 2*u, 2*u, p);
                    c.drawCircle(cx - 4.5f*u, cy + 0.4f*u, 1.2f*u, f);
                    c.drawLine(cx + 0.2f*u, cy + 0.4f*u, cx + 5.2f*u, cy + 0.4f*u, p);
                    break;
                case "box":
                    rf.set(cx - 6.8f*u, cy - 6.8f*u, cx + 6.8f*u, cy + 6.8f*u);
                    c.drawRoundRect(rf, 3.2f*u, 3.2f*u, p);
                    path.moveTo(cx - 2.0f*u, cy - 3.2f*u); path.lineTo(cx + 3.4f*u, cy); path.lineTo(cx - 2.0f*u, cy + 3.2f*u); path.close();
                    c.drawPath(path, f);
                    break;
                case "iptv":
                    c.drawCircle(cx, cy - 1.5f*u, 2.2f*u, f);
                    rf.set(cx - 6f*u, cy - 7.5f*u, cx + 6f*u, cy + 4.5f*u);
                    c.drawArc(rf, 140, -100, false, p);
                    c.drawLine(cx, cy - 1.5f*u, cx, cy + 7.8f*u, p);
                    c.drawLine(cx - 4.5f*u, cy + 7.8f*u, cx + 4.5f*u, cy + 7.8f*u, p);
                    break;
                case "fan":
                    c.drawCircle(cx, cy, 1.9f*u, f);
                    for (int i = 0; i < 3; i++) {
                        double a = i * 2.0 * Math.PI / 3.0 - Math.PI / 2.0;
                        c.drawCircle(cx + (float)Math.cos(a)*4.6f*u, cy + (float)Math.sin(a)*4.6f*u, 2.9f*u, p);
                    }
                    break;
                case "purifier":
                    rf.set(cx - 5.4f*u, cy - 8.2f*u, cx + 5.4f*u, cy + 8.2f*u);
                    c.drawRoundRect(rf, 2.6f*u, 2.6f*u, p);
                    c.drawCircle(cx, cy - 2.2f*u, 2.6f*u, p);
                    c.drawLine(cx - 2.8f*u, cy + 3.4f*u, cx + 2.8f*u, cy + 3.4f*u, p);
                    c.drawLine(cx - 2.8f*u, cy + 5.8f*u, cx + 2.8f*u, cy + 5.8f*u, p);
                    break;
                case "cooler":
                    rf.set(cx - 6.8f*u, cy - 8.0f*u, cx + 6.8f*u, cy + 8.0f*u);
                    c.drawRoundRect(rf, 2.2f*u, 2.2f*u, p);
                    c.drawLine(cx - 4.2f*u, cy - 3.6f*u, cx + 4.2f*u, cy - 3.6f*u, p);
                    c.drawLine(cx - 4.2f*u, cy - 0.6f*u, cx + 4.2f*u, cy - 0.6f*u, p);
                    c.drawLine(cx - 4.2f*u, cy + 2.4f*u, cx + 4.2f*u, cy + 2.4f*u, p);
                    c.drawCircle(cx, cy + 5.5f*u, 1.1f*u, f);
                    break;
                case "projector":
                    rf.set(cx - 8.2f*u, cy - 3.5f*u, cx + 8.2f*u, cy + 4.2f*u);
                    c.drawRoundRect(rf, 2*u, 2*u, p);
                    c.drawCircle(cx + 2.8f*u, cy + 0.4f*u, 2.6f*u, p);
                    c.drawLine(cx - 5.5f*u, cy + 0.4f*u, cx - 2.2f*u, cy + 0.4f*u, p);
                    break;
                case "dvd":
                    c.drawCircle(cx, cy, 7.8f*u, p);
                    c.drawCircle(cx, cy, 2.3f*u, p);
                    break;
                case "speaker":
                    rf.set(cx - 5.8f*u, cy - 8.2f*u, cx + 5.8f*u, cy + 8.2f*u);
                    c.drawRoundRect(rf, 2*u, 2*u, p);
                    c.drawCircle(cx, cy - 3.4f*u, 1.7f*u, p);
                    c.drawCircle(cx, cy + 3.0f*u, 3.0f*u, p);
                    break;
                case "avr":
                    rf.set(cx - 8.4f*u, cy - 4.6f*u, cx + 8.4f*u, cy + 4.8f*u);
                    c.drawRoundRect(rf, 2*u, 2*u, p);
                    c.drawCircle(cx - 4.0f*u, cy + 0.1f*u, 2.2f*u, p);
                    c.drawLine(cx + 0.6f*u, cy - 1.4f*u, cx + 5.6f*u, cy - 1.4f*u, p);
                    c.drawLine(cx + 0.6f*u, cy + 1.8f*u, cx + 5.6f*u, cy + 1.8f*u, p);
                    break;
                case "camera":
                    rf.set(cx - 8.2f*u, cy - 4.4f*u, cx + 8.2f*u, cy + 6.5f*u);
                    c.drawRoundRect(rf, 2.2f*u, 2.2f*u, p);
                    c.drawLine(cx - 3.2f*u, cy - 4.4f*u, cx - 1.8f*u, cy - 7.2f*u, p);
                    c.drawLine(cx - 1.8f*u, cy - 7.2f*u, cx + 2.2f*u, cy - 7.2f*u, p);
                    c.drawLine(cx + 2.2f*u, cy - 7.2f*u, cx + 3.5f*u, cy - 4.4f*u, p);
                    c.drawCircle(cx, cy + 1.1f*u, 3.0f*u, p);
                    break;
                case "light":
                    c.drawCircle(cx, cy - 2f*u, 5.2f*u, p);
                    c.drawLine(cx - 2.6f*u, cy + 3.8f*u, cx + 2.6f*u, cy + 3.8f*u, p);
                    c.drawLine(cx - 2.0f*u, cy + 7.0f*u, cx + 2.0f*u, cy + 7.0f*u, p);
                    break;
                case "water_heater":
                    rf.set(cx - 6.0f*u, cy - 7.8f*u, cx + 6.0f*u, cy + 6.0f*u);
                    c.drawRoundRect(rf, 4.5f*u, 4.5f*u, p);
                    path.moveTo(cx, cy - 4.0f*u);
                    path.quadTo(cx + 2.8f*u, cy + 0.2f*u, cx, cy + 2.8f*u);
                    path.quadTo(cx - 2.8f*u, cy + 0.2f*u, cx, cy - 4.0f*u);
                    c.drawPath(path, p);
                    c.drawLine(cx - 2.5f*u, cy + 6.0f*u, cx - 2.5f*u, cy + 8.4f*u, p);
                    c.drawLine(cx + 2.5f*u, cy + 6.0f*u, cx + 2.5f*u, cy + 8.4f*u, p);
                    break;
                case "room_heater":
                    rf.set(cx - 7.2f*u, cy - 7.2f*u, cx + 7.2f*u, cy + 6.5f*u);
                    c.drawRoundRect(rf, 2.5f*u, 2.5f*u, p);
                    c.drawLine(cx - 3.6f*u, cy - 3.8f*u, cx - 3.6f*u, cy + 3.2f*u, p);
                    c.drawLine(cx, cy - 3.8f*u, cx, cy + 3.2f*u, p);
                    c.drawLine(cx + 3.6f*u, cy - 3.8f*u, cx + 3.6f*u, cy + 3.2f*u, p);
                    break;
                case "vacuum":
                    c.drawCircle(cx, cy, 7.8f*u, p);
                    c.drawCircle(cx, cy - 2.6f*u, 1.8f*u, f);
                    c.drawLine(cx - 3.4f*u, cy + 3.6f*u, cx + 3.4f*u, cy + 3.6f*u, p);
                    break;
                case "plug":
                    rf.set(cx - 6.4f*u, cy - 6.4f*u, cx + 6.4f*u, cy + 6.4f*u);
                    c.drawRoundRect(rf, 2.6f*u, 2.6f*u, p);
                    c.drawCircle(cx - 2.5f*u, cy - 1.2f*u, 1.2f*u, f);
                    c.drawCircle(cx + 2.5f*u, cy - 1.2f*u, 1.2f*u, f);
                    c.drawCircle(cx, cy + 2.8f*u, 1.2f*u, f);
                    break;
                case "gaming":
                    rf.set(cx - 8.2f*u, cy - 4.8f*u, cx + 8.2f*u, cy + 5.2f*u);
                    c.drawRoundRect(rf, 4.5f*u, 4.5f*u, p);
                    c.drawLine(cx - 4.2f*u, cy + 0.2f*u, cx - 1.2f*u, cy + 0.2f*u, p);
                    c.drawLine(cx - 2.7f*u, cy - 1.3f*u, cx - 2.7f*u, cy + 1.7f*u, p);
                    c.drawCircle(cx + 3.5f*u, cy - 0.8f*u, 1.0f*u, f);
                    c.drawCircle(cx + 2.0f*u, cy + 1.2f*u, 1.0f*u, f);
                    break;
                // ---- Small feature icons for buttons ----
                case "bolt":
                    path.moveTo(cx + 1.5f*u, cy - 8f*u); path.lineTo(cx - 5f*u, cy + 1f*u);
                    path.lineTo(cx + 0.5f*u, cy + 1f*u); path.lineTo(cx - 1.5f*u, cy + 8f*u);
                    path.lineTo(cx + 5f*u, cy - 1f*u); path.lineTo(cx - 0.5f*u, cy - 1f*u); path.close();
                    c.drawPath(path, p);
                    break;
                case "leaf":
                    path.moveTo(cx - 6f*u, cy + 6f*u);
                    path.quadTo(cx - 6f*u, cy - 6f*u, cx + 6.5f*u, cy - 6.5f*u);
                    path.quadTo(cx + 6f*u, cy + 6f*u, cx - 6f*u, cy + 6f*u);
                    c.drawPath(path, p);
                    c.drawLine(cx - 6f*u, cy + 6f*u, cx + 1.5f*u, cy - 1.5f*u, p);
                    break;
                case "moon":
                    path.moveTo(cx + 1.5f*u, cy - 7.5f*u);
                    path.quadTo(cx - 7.5f*u, cy - 6f*u, cx - 6.5f*u, cy + 2f*u);
                    path.quadTo(cx - 5f*u, cy + 8.5f*u, cx + 3.5f*u, cy + 7.2f*u);
                    path.quadTo(cx + 6.5f*u, cy + 6.5f*u, cx + 7.5f*u, cy + 4.5f*u);
                    path.quadTo(cx + 1f*u, cy + 5.5f*u, cx - 1f*u, cy + 0.5f*u);
                    path.quadTo(cx - 2.5f*u, cy - 4.5f*u, cx + 1.5f*u, cy - 7.5f*u);
                    c.drawPath(path, p);
                    break;
                case "sparkle":
                    path.moveTo(cx, cy - 7.5f*u); path.quadTo(cx + 0.8f*u, cy - 0.8f*u, cx + 7.5f*u, cy);
                    path.quadTo(cx + 0.8f*u, cy + 0.8f*u, cx, cy + 7.5f*u);
                    path.quadTo(cx - 0.8f*u, cy + 0.8f*u, cx - 7.5f*u, cy);
                    path.quadTo(cx - 0.8f*u, cy - 0.8f*u, cx, cy - 7.5f*u);
                    c.drawPath(path, p);
                    break;
                case "drop":
                    path.moveTo(cx, cy - 7.5f*u);
                    path.quadTo(cx + 7.2f*u, cy + 1f*u, cx, cy + 7.5f*u);
                    path.quadTo(cx - 7.2f*u, cy + 1f*u, cx, cy - 7.5f*u);
                    c.drawPath(path, p);
                    break;
                case "wind":
                    c.drawLine(cx - 7.5f*u, cy - 3.5f*u, cx + 4.5f*u, cy - 3.5f*u, p);
                    c.drawArc(new RectF(cx + 2.5f*u, cy - 7.5f*u, cx + 7.0f*u, cy - 3.5f*u), 180, -240, false, p);
                    c.drawLine(cx - 7.5f*u, cy + 1f*u, cx + 6.5f*u, cy + 1f*u, p);
                    c.drawLine(cx - 7.5f*u, cy + 5f*u, cx + 3f*u, cy + 5f*u, p);
                    break;
                case "vswing":
                    c.drawLine(cx, cy - 7f*u, cx, cy + 7f*u, p);
                    c.drawLine(cx - 4f*u, cy - 3.2f*u, cx, cy - 7.2f*u, p);
                    c.drawLine(cx + 4f*u, cy - 3.2f*u, cx, cy - 7.2f*u, p);
                    c.drawLine(cx - 4f*u, cy + 3.2f*u, cx, cy + 7.2f*u, p);
                    c.drawLine(cx + 4f*u, cy + 3.2f*u, cx, cy + 7.2f*u, p);
                    break;
                case "hswing":
                    c.drawLine(cx - 7f*u, cy, cx + 7f*u, cy, p);
                    c.drawLine(cx - 3.2f*u, cy - 4f*u, cx - 7.2f*u, cy, p);
                    c.drawLine(cx - 3.2f*u, cy + 4f*u, cx - 7.2f*u, cy, p);
                    c.drawLine(cx + 3.2f*u, cy - 4f*u, cx + 7.2f*u, cy, p);
                    c.drawLine(cx + 3.2f*u, cy + 4f*u, cx + 7.2f*u, cy, p);
                    break;
                case "timer":
                    c.drawCircle(cx, cy + 0.8f*u, 6.8f*u, p);
                    c.drawLine(cx - 2.5f*u, cy - 7.8f*u, cx + 2.5f*u, cy - 7.8f*u, p);
                    c.drawLine(cx, cy - 2.8f*u, cx, cy + 0.8f*u, p);
                    c.drawLine(cx, cy + 0.8f*u, cx + 3f*u, cy + 2.8f*u, p);
                    break;
                case "clean":
                    rf.set(cx - 6.8f*u, cy - 6.8f*u, cx + 6.8f*u, cy + 6.8f*u);
                    c.drawArc(rf, -50, 290, false, p);
                    c.drawLine(cx + 4.3f*u, cy - 5.2f*u, cx + 7.8f*u, cy - 5.0f*u, p);
                    c.drawLine(cx + 4.3f*u, cy - 5.2f*u, cx + 4.6f*u, cy - 8.2f*u, p);
                    break;
                case "lock":
                    rf.set(cx - 5.8f*u, cy - 1.5f*u, cx + 5.8f*u, cy + 7.5f*u);
                    c.drawRoundRect(rf, 2f*u, 2f*u, p);
                    rf.set(cx - 3.6f*u, cy - 7.2f*u, cx + 3.6f*u, cy + 0.5f*u);
                    c.drawArc(rf, 180, 180, false, p);
                    break;
                case "pin":
                    c.drawCircle(cx, cy - 2f*u, 4.5f*u, p);
                    c.drawCircle(cx, cy - 2f*u, 1.5f*u, f);
                    path.moveTo(cx - 3.5f*u, cy + 1f*u); path.lineTo(cx, cy + 7.8f*u); path.lineTo(cx + 3.5f*u, cy + 1f*u);
                    c.drawPath(path, p);
                    break;
                case "quiet":
                    rf.set(cx - 2.6f*u, cy - 7.2f*u, cx + 2.6f*u, cy + 1.2f*u);
                    c.drawRoundRect(rf, 2.6f*u, 2.6f*u, p);
                    c.drawLine(cx - 6f*u, cy - 6f*u, cx + 6f*u, cy + 6f*u, p);
                    c.drawLine(cx, cy + 4.2f*u, cx, cy + 7.6f*u, p);
                    break;
                case "dir":
                    c.drawCircle(cx, cy, 6.8f*u, p);
                    c.drawLine(cx - 2.8f*u, cy + 2.8f*u, cx + 3.2f*u, cy - 3.2f*u, p);
                    c.drawLine(cx + 0.4f*u, cy - 3.2f*u, cx + 3.2f*u, cy - 3.2f*u, p);
                    c.drawLine(cx + 3.2f*u, cy - 0.4f*u, cx + 3.2f*u, cy - 3.2f*u, p);
                    break;
                case "home":
                    path.moveTo(cx - 7.5f*u, cy - 0.5f*u); path.lineTo(cx, cy - 7.2f*u); path.lineTo(cx + 7.5f*u, cy - 0.5f*u);
                    c.drawPath(path, p);
                    rf.set(cx - 5.2f*u, cy - 1.2f*u, cx + 5.2f*u, cy + 7.2f*u);
                    c.drawRoundRect(rf, 1.5f*u, 1.5f*u, p);
                    break;
                case "menu":
                    c.drawLine(cx - 7f*u, cy - 4.8f*u, cx + 7f*u, cy - 4.8f*u, p);
                    c.drawLine(cx - 7f*u, cy, cx + 7f*u, cy, p);
                    c.drawLine(cx - 7f*u, cy + 4.8f*u, cx + 7f*u, cy + 4.8f*u, p);
                    break;
                case "source":
                    rf.set(cx - 7.2f*u, cy - 5.8f*u, cx + 7.2f*u, cy + 5.8f*u);
                    c.drawRoundRect(rf, 2f*u, 2f*u, p);
                    c.drawLine(cx - 7.2f*u, cy, cx + 1.5f*u, cy, p);
                    c.drawLine(cx - 1.2f*u, cy - 2.8f*u, cx + 1.8f*u, cy, p);
                    c.drawLine(cx - 1.2f*u, cy + 2.8f*u, cx + 1.8f*u, cy, p);
                    break;
                case "guide":
                    for (int i = -1; i <= 1; i++) {
                        float yy = cy + i * 4.6f * u;
                        c.drawCircle(cx - 5.8f*u, yy, 1.1f*u, f);
                        c.drawLine(cx - 2.6f*u, yy, cx + 6.8f*u, yy, p);
                    }
                    break;
                case "info":
                    c.drawCircle(cx, cy, 7.2f*u, p);
                    c.drawCircle(cx, cy - 3.2f*u, 1.0f*u, f);
                    c.drawLine(cx, cy - 0.5f*u, cx, cy + 4.2f*u, p);
                    break;
                case "exit":
                    c.drawLine(cx - 5.2f*u, cy - 5.2f*u, cx + 5.2f*u, cy + 5.2f*u, p);
                    c.drawLine(cx + 5.2f*u, cy - 5.2f*u, cx - 5.2f*u, cy + 5.2f*u, p);
                    break;
                case "recall":
                    rf.set(cx - 6.8f*u, cy - 6.8f*u, cx + 6.8f*u, cy + 6.8f*u);
                    c.drawArc(rf, 196, 300, false, p);
                    c.drawLine(cx - 6.5f*u, cy - 1.8f*u, cx - 6.5f*u, cy - 5.2f*u, p);
                    c.drawLine(cx - 6.5f*u, cy - 1.8f*u, cx - 3.2f*u, cy - 1.8f*u, p);
                    break;
                case "sub":
                    rf.set(cx - 7.8f*u, cy - 5.6f*u, cx + 7.8f*u, cy + 5.6f*u);
                    c.drawRoundRect(rf, 2f*u, 2f*u, p);
                    c.drawLine(cx - 4.8f*u, cy + 0.5f*u, cx + 4.8f*u, cy + 0.5f*u, p);
                    c.drawLine(cx - 3.2f*u, cy + 3.0f*u, cx + 3.2f*u, cy + 3.0f*u, p);
                    break;
                case "audio":
                    path.moveTo(cx - 6.5f*u, cy - 2.4f*u); path.lineTo(cx - 3.2f*u, cy - 2.4f*u);
                    path.lineTo(cx + 1.2f*u, cy - 6.0f*u); path.lineTo(cx + 1.2f*u, cy + 6.0f*u);
                    path.lineTo(cx - 3.2f*u, cy + 2.4f*u); path.lineTo(cx - 6.5f*u, cy + 2.4f*u); path.close();
                    c.drawPath(path, p);
                    c.drawArc(new RectF(cx + 2.2f*u, cy - 4f*u, cx + 6.8f*u, cy + 4f*u), -55, 110, false, p);
                    break;
                case "aspect":
                    rf.set(cx - 8f*u, cy - 5.2f*u, cx + 8f*u, cy + 5.2f*u);
                    c.drawRoundRect(rf, 1.8f*u, 1.8f*u, p);
                    c.drawLine(cx - 4.5f*u, cy - 2.2f*u, cx - 2.0f*u, cy - 2.2f*u, p);
                    c.drawLine(cx - 4.5f*u, cy - 2.2f*u, cx - 4.5f*u, cy + 0.3f*u, p);
                    c.drawLine(cx + 4.5f*u, cy + 2.2f*u, cx + 2.0f*u, cy + 2.2f*u, p);
                    c.drawLine(cx + 4.5f*u, cy + 2.2f*u, cx + 4.5f*u, cy - 0.3f*u, p);
                    break;
                case "snow":
                    c.drawLine(cx, cy - 7f*u, cx, cy + 7f*u, p);
                    c.drawLine(cx - 6.2f*u, cy - 3.5f*u, cx + 6.2f*u, cy + 3.5f*u, p);
                    c.drawLine(cx + 6.2f*u, cy - 3.5f*u, cx - 6.2f*u, cy + 3.5f*u, p);
                    break;
                case "flame":
                    path.moveTo(cx, cy - 7.5f*u);
                    path.quadTo(cx + 7.2f*u, cy + 0.2f*u, cx + 4.2f*u, cy + 6.2f*u);
                    path.quadTo(cx, cy + 8.5f*u, cx - 4.2f*u, cy + 6.2f*u);
                    path.quadTo(cx - 7.2f*u, cy + 0.2f*u, cx, cy - 7.5f*u);
                    c.drawPath(path, p);
                    break;
                case "dock":
                    c.drawLine(cx - 6.5f*u, cy + 5.5f*u, cx + 6.5f*u, cy + 5.5f*u, p);
                    c.drawLine(cx, cy - 6.5f*u, cx, cy + 2.5f*u, p);
                    c.drawLine(cx - 3.5f*u, cy - 1f*u, cx, cy + 2.5f*u, p);
                    c.drawLine(cx + 3.5f*u, cy - 1f*u, cx, cy + 2.5f*u, p);
                    break;
                case "spot":
                    c.drawCircle(cx, cy, 7.2f*u, p);
                    c.drawCircle(cx, cy, 2.8f*u, f);
                    break;
                case "eq":
                    c.drawLine(cx - 5f*u, cy - 5f*u, cx - 5f*u, cy + 6f*u, p);
                    c.drawLine(cx, cy - 7f*u, cx, cy + 6f*u, p);
                    c.drawLine(cx + 5f*u, cy - 2f*u, cx + 5f*u, cy + 6f*u, p);
                    break;
                case "rec":
                    c.drawCircle(cx, cy, 5.8f*u, f);
                    break;
                case "custom":
                default:
                    f.setTextSize(10f * u);
                    Paint.FontMetrics fm = f.getFontMetrics();
                    c.drawRoundRect(new RectF(cx - 7.5f*u, cy - 7.5f*u, cx + 7.5f*u, cy + 7.5f*u), 2.5f*u, 2.5f*u, p);
                    c.drawText("IR", cx, cy - (fm.ascent + fm.descent) / 2f, f);
                    break;
            }
        }
    }
}
