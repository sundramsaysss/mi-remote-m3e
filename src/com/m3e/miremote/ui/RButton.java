package com.m3e.miremote.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

/**
 * Material 3 Expressive morphing remote button supporting:
 * - plain text (.label)
 * - centered icon (.icon)
 * - small leading icon + label (.iconLabel) for scannable feature buttons!
 */
public class RButton extends View {
    private String label = "";
    private String iconName = null;
    private Drawable iconDrawable = null;
    private boolean iconOnly = false;
    private int iconTint = Color.BLACK;
    private int bgColor = Color.LTGRAY;
    private int fgColor = Color.BLACK;
    private int overlay = 0x26000000;
    private float textSizeDp = 15f;
    private boolean bold = true;
    private float restRatio = 1.0f;
    private float pressRatio = 0.28f;
    private float progress = 0f;
    private ValueAnimator anim;
    private Runnable onClick;
    private Runnable onLongClick;
    private boolean longFired = false;

    private final Paint bgP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint txP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rf = new RectF();
    private final Runnable lpRun = () -> {
        if (isPressed() && onLongClick != null) { longFired = true; onLongClick.run(); }
    };

    public RButton(Context ctx) {
        super(ctx);
        setClickable(true);
        txP.setTextAlign(Paint.Align.CENTER);
    }

    public RButton label(String s) {
        this.label = s == null ? "" : s;
        this.iconName = null;
        this.iconDrawable = null;
        this.iconOnly = false;
        setContentDescription(this.label);
        invalidate();
        return this;
    }

    public RButton icon(String iconName, int tint, float sizeDp, String desc) {
        this.iconName = iconName;
        this.iconTint = tint;
        this.iconDrawable = RIcons.ui(getContext(), iconName, tint, sizeDp);
        this.iconOnly = true;
        this.label = "";
        setContentDescription(desc);
        invalidate();
        return this;
    }

    public RButton iconLabel(String iconName, String text) {
        this.iconName = iconName;
        this.label = text == null ? "" : text;
        this.iconOnly = false;
        this.iconDrawable = (iconName != null && !iconName.isEmpty())
                ? RIcons.ui(getContext(), iconName, fgColor, 13f) : null;
        setContentDescription(this.label);
        invalidate();
        return this;
    }

    public RButton colors(int bg, int fg, int ov) {
        this.bgColor = bg;
        this.fgColor = fg;
        this.overlay = ov;
        if (!iconOnly && iconName != null && !iconName.isEmpty()) {
            this.iconDrawable = RIcons.ui(getContext(), iconName, fg, 13f);
        }
        invalidate();
        return this;
    }

    public RButton sizeDp(float dp) { this.textSizeDp = dp; invalidate(); return this; }
    public RButton bold(boolean b) { this.bold = b; invalidate(); return this; }
    public RButton shape(float rest, float press) { this.restRatio = rest; this.pressRatio = press; invalidate(); return this; }
    public RButton action(Runnable r) { this.onClick = r; return this; }
    public RButton longAction(Runnable r) { this.onLongClick = r; return this; }

    private void animateTo(boolean pressed) {
        if (anim != null) anim.cancel();
        anim = ValueAnimator.ofFloat(progress, pressed ? 1f : 0f);
        anim.setDuration(pressed ? 55 : 165);
        anim.setInterpolator(pressed ? new DecelerateInterpolator() : new OvershootInterpolator(1.75f));
        anim.addUpdateListener(a -> { progress = (float) a.getAnimatedValue(); invalidate(); });
        anim.start();
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int a = e.getActionMasked();
        if (a == MotionEvent.ACTION_DOWN) {
            longFired = false;
            setPressed(true);
            animateTo(true);
            if (onLongClick != null) postDelayed(lpRun, 450);
            return true;
        } else if (a == MotionEvent.ACTION_UP) {
            removeCallbacks(lpRun);
            boolean inside = e.getX() >= 0 && e.getX() <= getWidth() && e.getY() >= 0 && e.getY() <= getHeight();
            setPressed(false);
            animateTo(false);
            if (inside && !longFired && onClick != null) onClick.run();
            return true;
        } else if (a == MotionEvent.ACTION_CANCEL) {
            removeCallbacks(lpRun);
            setPressed(false);
            animateTo(false);
            return true;
        }
        return super.onTouchEvent(e);
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        float p = Math.max(-0.2f, Math.min(1.1f, progress));
        float ix = w * 0.025f * Math.max(0f, p);
        float iy = h * 0.035f * Math.max(0f, p);
        rf.set(ix, iy, w - ix, h - iy);
        float maxR = Math.min(rf.width(), rf.height()) / 2f;
        float rr = Math.max(0.18f, Math.min(1f, restRatio + (pressRatio - restRatio) * p));
        bgP.setColor(bgColor);
        c.drawRoundRect(rf, maxR * rr, maxR * rr, bgP);
        if (p > 0.01f) {
            bgP.setColor(RTheme.alpha(overlay, Math.round(Color.alpha(overlay) * Math.min(1f, p))));
            c.drawRoundRect(rf, maxR * rr, maxR * rr, bgP);
        }

        // Icon-only mode
        if (iconOnly && iconDrawable != null) {
            int dw = iconDrawable.getIntrinsicWidth();
            int dh = iconDrawable.getIntrinsicHeight();
            int maxSide = Math.round(Math.min(w, h) * 0.72f);
            if (dw > maxSide || dh > maxSide) { dw = maxSide; dh = maxSide; }
            int left = Math.round((w - dw) / 2f);
            int top = Math.round((h - dh) / 2f);
            iconDrawable.setBounds(left, top, left + dw, top + dh);
            iconDrawable.draw(c);
            return;
        }

        if (label.isEmpty()) return;
        float d = getResources().getDisplayMetrics().density;
        float ts = Math.min(textSizeDp * d, h * 0.42f);
        txP.setColor(fgColor);
        txP.setTextSize(ts);
        txP.setTypeface(bold ? RTheme.fontBold() : RTheme.fontMed());

        // Leading small icon + text mode!
        if (iconDrawable != null) {
            float icSz = Math.min(17.5f * d, h * 0.46f);
            float gap = 3.5f * d;
            float tw = txP.measureText(label);
            float maxTotal = w * 0.86f;
            if (icSz + gap + tw > maxTotal) {
                float availTxt = Math.max(10f, maxTotal - icSz - gap);
                txP.setTextSize(ts * (availTxt / Math.max(1f, tw)));
                tw = txP.measureText(label);
            }
            float totalW = icSz + gap + tw;
            float startX = (w - totalW) / 2f;
            int il = Math.round(startX);
            int it = Math.round((h - icSz) / 2f);
            iconDrawable.setBounds(il, it, Math.round(startX + icSz), Math.round(it + icSz));
            iconDrawable.draw(c);

            txP.setTextAlign(Paint.Align.LEFT);
            Paint.FontMetrics fm = txP.getFontMetrics();
            c.drawText(label, startX + icSz + gap, h / 2f - (fm.ascent + fm.descent) / 2f, txP);
            txP.setTextAlign(Paint.Align.CENTER);
            return;
        }

        // Plain centered text mode
        float tw = txP.measureText(label);
        float maxW = w * 0.84f;
        if (tw > maxW && tw > 0) txP.setTextSize(ts * (maxW / tw));
        Paint.FontMetrics fm = txP.getFontMetrics();
        c.drawText(label, w / 2f, h / 2f - (fm.ascent + fm.descent) / 2f, txP);
    }
}
