package com.maximasoft.sudokublast.render;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;

/**
 * The Sudoku characters: the digits 1..9 as little cartoon people with googly eyes, arms and shoes.
 */
public final class Mascot {
    public static final int HAPPY = 0, WOW = 1, SAD = 2, WINK = 3;

    public static final int[] COLORS = {0xFFFF5E7E, 0xFFFF5E7E, 0xFFFFA63D, 0xFFFFDD4A, 0xFF4FDB86, 0xFF35C4F2,
            0xFF6C7BFF, 0xFFC46BFF, 0xFFFF7EB6, 0xFF2EE6C8};

    private static final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint glyph = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint outline = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Rect bounds = new Rect();
    private static final RectF r = new RectF();

    static {
        Typeface tf = Typeface.create("sans-serif-black", Typeface.BOLD);
        glyph.setTypeface(tf);
        glyph.setTextAlign(Paint.Align.CENTER);
        outline.setTypeface(tf);
        outline.setTextAlign(Paint.Align.CENTER);
        outline.setStyle(Paint.Style.STROKE);
        outline.setStrokeJoin(Paint.Join.ROUND);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
    }

    /**
     * @param cx,cy centre of the character's body
     * @param size  total height (roughly)
     * @param t     time in seconds (drives the dance)
     * @param dance 0 = idle sway, 1 = full party dance
     */
    public static void draw(Canvas c, int digit, float cx, float cy, float size, float t, int mood, float dance, float alpha) {
        int col = COLORS[digit % COLORS.length];
        int dark = Theme.shade(col, 0.45f);
        int a = (int) (255 * alpha);
        float phase = t * (4f + digit * 0.3f) + digit;
        float bounce = (float) Math.abs(Math.sin(phase)) * size * 0.08f * dance;
        float sway = (float) Math.sin(phase * 0.5f) * (4 + 10 * dance);
        float by = cy - bounce;

        float ts = size * 0.78f;
        glyph.setTextSize(ts);
        glyph.getTextBounds(String.valueOf(digit), 0, 1, bounds);
        float gh = bounds.height(), gw = Math.max(bounds.width(), ts * 0.42f);
        float baseY = by + gh / 2f;
        float bottom = baseY;

        // legs + shoes
        line.setStrokeWidth(size * 0.045f);
        line.setColor(dark);
        line.setAlpha(a);
        float step = (float) Math.sin(phase) * size * 0.06f * dance;
        for (int k = -1; k <= 1; k += 2) {
            float lx = cx + k * size * 0.1f;
            float footY = cy + gh / 2f + size * 0.14f - (k < 0 ? Math.max(0, step) : Math.max(0, -step));
            c.drawLine(lx, bottom - size * 0.02f, lx + k * size * 0.02f, footY, line);
            fill.setColor(0xFF2B2140);
            fill.setAlpha(a);
            r.set(lx + k * size * 0.02f - size * 0.07f + k * size * 0.03f, footY - size * 0.035f,
                    lx + k * size * 0.02f + size * 0.07f + k * size * 0.03f, footY + size * 0.045f);
            c.drawOval(r, fill);
        }

        c.save();
        c.rotate(sway * 0.4f, cx, bottom);

        // arms
        float shoulderY = by - gh * 0.02f;
        for (int k = -1; k <= 1; k += 2) {
            float sx = cx + k * gw * 0.42f;
            float wave = (float) Math.sin(phase * (k < 0 ? 1 : 1.3f) + k) * dance;
            float up = mood == WOW || mood == HAPPY && dance > 0.6f ? -0.9f : 0.1f;
            float ang = (float) Math.toRadians(k < 0 ? 200 - 40 * wave + 60 * up : -20 + 40 * wave - 60 * up);
            float len = size * 0.22f;
            float hx = sx + (float) Math.cos(ang) * len, hy = shoulderY + (float) Math.sin(ang) * len;
            if (mood == SAD) { hx = sx + k * size * 0.08f; hy = shoulderY + size * 0.2f; }
            line.setColor(dark);
            line.setAlpha(a);
            c.drawLine(sx, shoulderY, hx, hy, line);
            fill.setColor(0xFFFFFFFF);
            fill.setAlpha(a);
            c.drawCircle(hx, hy, size * 0.045f, fill);
            line.setStrokeWidth(size * 0.015f);
            line.setColor(dark);
            c.drawCircle(hx, hy, size * 0.045f, line);
            line.setStrokeWidth(size * 0.045f);
        }

        // body: the digit itself
        String s = String.valueOf(digit);
        outline.setTextSize(ts);
        outline.setStrokeWidth(size * 0.07f);
        outline.setColor(dark);
        outline.setAlpha(a);
        c.drawText(s, cx, baseY, outline);
        glyph.setColor(col);
        glyph.setAlpha(a);
        c.drawText(s, cx, baseY, glyph);
        glyph.setColor(0xFFFFFFFF);
        glyph.setAlpha((int) (70 * alpha));
        c.save();
        c.clipRect(cx - size, by - gh, cx + size, by - gh * 0.25f);
        c.drawText(s, cx, baseY, glyph);
        c.restore();

        // face
        float ey = by - gh * 0.18f, ex = Math.min(gw * 0.22f, size * 0.11f), er = size * 0.085f;
        boolean blink = ((int) (t * 10 + digit * 7)) % 37 == 0;
        for (int k = -1; k <= 1; k += 2) {
            float x = cx + k * ex;
            if (mood == WINK && k > 0) {
                line.setColor(0xFF1A1030);
                line.setAlpha(a);
                line.setStrokeWidth(size * 0.03f);
                r.set(x - er, ey - er * 0.6f, x + er, ey + er * 0.6f);
                c.drawArc(r, 200, 140, false, line);
                line.setStrokeWidth(size * 0.045f);
                continue;
            }
            fill.setColor(0xFFFFFFFF);
            fill.setAlpha(a);
            float h = blink ? er * 0.15f : er;
            r.set(x - er, ey - h, x + er, ey + h);
            c.drawOval(r, fill);
            line.setColor(0xFF1A1030);
            line.setAlpha(a);
            line.setStrokeWidth(size * 0.014f);
            c.drawOval(r, line);
            line.setStrokeWidth(size * 0.045f);
            if (!blink) {
                float look = (float) Math.sin(t * 1.3f + digit) * er * 0.3f;
                fill.setColor(0xFF1A1030);
                fill.setAlpha(a);
                c.drawCircle(x + look, ey + er * 0.15f, er * 0.5f, fill);
                fill.setColor(0xFFFFFFFF);
                fill.setAlpha(a);
                c.drawCircle(x + look - er * 0.18f, ey - er * 0.05f, er * 0.16f, fill);
            }
        }
        // cheeks
        fill.setColor(0xFFFF8FB1);
        fill.setAlpha((int) (150 * alpha));
        c.drawCircle(cx - ex * 1.7f, ey + er * 1.4f, er * 0.45f, fill);
        c.drawCircle(cx + ex * 1.7f, ey + er * 1.4f, er * 0.45f, fill);
        // mouth
        float my = ey + er * 1.5f;
        line.setColor(0xFF1A1030);
        line.setAlpha(a);
        line.setStrokeWidth(size * 0.03f);
        if (mood == WOW) {
            fill.setColor(0xFF5A1530);
            fill.setAlpha(a);
            r.set(cx - er * 0.45f, my - er * 0.3f, cx + er * 0.45f, my + er * 0.7f);
            c.drawOval(r, fill);
        } else if (mood == SAD) {
            r.set(cx - er * 0.7f, my + er * 0.1f, cx + er * 0.7f, my + er * 1.0f);
            c.drawArc(r, 200, 140, false, line);
        } else {
            fill.setColor(0xFF5A1530);
            fill.setAlpha(a);
            r.set(cx - er * 0.8f, my - er * 0.6f, cx + er * 0.8f, my + er * 0.7f);
            c.drawArc(r, 0, 180, true, fill);
        }
        line.setStrokeWidth(size * 0.045f);
        c.restore();
    }

    private Mascot() {}
}
