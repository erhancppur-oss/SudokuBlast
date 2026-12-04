package com.maximasoft.sudokublast.render;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/** Draws one block: glossy flat tile or extruded 3D cube, plus living faces, bombs and stones. */
public final class Blocks {
    private static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF r = new RectF();
    private static final Path path = new Path();

    static {
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
    }

    /**
     * @param x,y   top-left of the cell
     * @param s     cell size
     * @param depth 0 = flat; otherwise extrusion as a fraction of s
     * @param tx,ty light / tilt direction for the 3D look (-1..1)
     */
    public static void draw(Canvas c, Theme th, int colorIdx, float x, float y, float s, float alpha,
                            float depth, float tx, float ty) {
        int col = th.blocks[Math.max(1, Math.min(8, colorIdx))];
        float pad = s * 0.05f;
        float rad = s * 0.2f;
        float L = x + pad, T = y + pad, R = x + s - pad, B = y + s - pad;
        int a = (int) (255 * alpha);
        if (depth > 0) {
            float d = s * depth;
            float ox = -d * (0.35f + 0.5f * tx), oy = -d * (0.95f + 0.3f * ty);
            // shadow on the board
            p.setColor(0x55000000);
            p.setAlpha((int) (0x55 * alpha));
            r.set(L + d * 0.2f, T + d * 0.25f, R + d * 0.2f, B + d * 0.25f);
            c.drawRoundRect(r, rad, rad, p);
            // body (extrusion)
            int side = Theme.shade(col, 0.55f);
            int steps = 4;
            for (int k = 0; k < steps; k++) {
                float f = k / (float) steps;
                p.setColor(Theme.mix(Theme.shade(col, 0.42f), side, f));
                p.setAlpha(a);
                r.set(L + ox * f, T + oy * f, R + ox * f, B + oy * f);
                c.drawRoundRect(r, rad, rad, p);
            }
            L += ox; R += ox; T += oy; B += oy;
        } else {
            p.setColor(0x66000000);
            p.setAlpha((int) (0x66 * alpha));
            r.set(L, T + s * 0.06f, R, B + s * 0.06f);
            c.drawRoundRect(r, rad, rad, p);
        }
        if (th.neon) {
            p.setColor(Theme.shade(col, 0.22f));
            p.setAlpha(a);
            r.set(L, T, R, B);
            c.drawRoundRect(r, rad, rad, p);
            stroke.setColor(Theme.alpha(col, 0.35f * alpha));
            stroke.setStrokeWidth(s * 0.16f);
            r.inset(s * 0.06f, s * 0.06f);
            c.drawRoundRect(r, rad, rad, stroke);
            stroke.setColor(Theme.alpha(Theme.mix(col, 0xFFFFFFFF, 0.35f), alpha));
            stroke.setStrokeWidth(s * 0.07f);
            c.drawRoundRect(r, rad * 0.8f, rad * 0.8f, stroke);
            return;
        }
        // face
        p.setColor(col);
        p.setAlpha(a);
        r.set(L, T, R, B);
        c.drawRoundRect(r, rad, rad, p);
        // lower darker band
        p.setColor(Theme.shade(col, 0.8f));
        p.setAlpha(a);
        r.set(L, T + (B - T) * 0.55f, R, B);
        c.drawRoundRect(r, rad, rad, p);
        p.setColor(col);
        p.setAlpha(a);
        r.set(L + s * 0.08f, T + s * 0.08f, R - s * 0.08f, B - s * 0.14f);
        c.drawRoundRect(r, rad * 0.7f, rad * 0.7f, p);
        // gloss
        p.setColor(0xFFFFFFFF);
        p.setAlpha((int) (95 * alpha));
        r.set(L + s * 0.13f, T + s * 0.1f, R - s * 0.13f, T + s * 0.3f);
        c.drawRoundRect(r, s * 0.1f, s * 0.1f, p);
        p.setAlpha((int) (170 * alpha));
        c.drawCircle(L + s * 0.22f, T + s * 0.2f, s * 0.055f, p);
    }

    /** top-left of the visible face for a 3D block (for overlays such as eyes or bombs) */
    public static float faceDx(float s, float depth, float tx) { return depth <= 0 ? 0 : -s * depth * (0.35f + 0.5f * tx); }

    public static float faceDy(float s, float depth, float ty) { return depth <= 0 ? 0 : -s * depth * (0.95f + 0.3f * ty); }

    /** cute face for living blocks; eyes look towards lx,ly */
    public static void face(Canvas c, float cx, float cy, float s, float blink, float lx, float ly, float alpha, boolean happy) {
        float ex = s * 0.17f, ey = -s * 0.06f, er = s * 0.13f;
        float dx = lx - cx, dy = ly - cy;
        float len = (float) Math.sqrt(dx * dx + dy * dy) + 0.001f;
        float px = dx / len * er * 0.4f, py = dy / len * er * 0.4f;
        for (int k = -1; k <= 1; k += 2) {
            float x = cx + k * ex, y = cy + ey;
            p.setColor(0xFFFFFFFF);
            p.setAlpha((int) (255 * alpha));
            float h = er * Math.max(0.12f, 1 - blink);
            r.set(x - er, y - h, x + er, y + h);
            c.drawOval(r, p);
            if (blink < 0.7f) {
                p.setColor(0xFF1A1030);
                p.setAlpha((int) (255 * alpha));
                c.drawCircle(x + px, y + py, er * 0.55f, p);
                p.setColor(0xFFFFFFFF);
                c.drawCircle(x + px - er * 0.18f, y + py - er * 0.2f, er * 0.18f, p);
            }
        }
        stroke.setColor(0xFF1A1030);
        stroke.setAlpha((int) (255 * alpha));
        stroke.setStrokeWidth(s * 0.06f);
        r.set(cx - s * 0.12f, cy + s * 0.02f, cx + s * 0.12f, cy + s * 0.22f);
        if (happy) c.drawArc(r, 20, 140, false, stroke);
        else c.drawLine(cx - s * 0.07f, cy + s * 0.16f, cx + s * 0.07f, cy + s * 0.16f, stroke);
        // little sprout
        stroke.setColor(0xFF3DBE5B);
        stroke.setAlpha((int) (255 * alpha));
        stroke.setStrokeWidth(s * 0.05f);
        c.drawLine(cx, cy - s * 0.3f, cx, cy - s * 0.44f, stroke);
        p.setColor(0xFF5BE07A);
        p.setAlpha((int) (255 * alpha));
        r.set(cx, cy - s * 0.52f, cx + s * 0.18f, cy - s * 0.4f);
        c.drawOval(r, p);
    }

    public static void bomb(Canvas c, float cx, float cy, float s, int timer, float t, float alpha, Paint text) {
        boolean danger = timer <= 3;
        float pulse = danger ? 1 + 0.08f * (float) Math.sin(t * 14) : 1;
        float rad = s * 0.26f * pulse;
        p.setColor(danger ? 0xFF3A0010 : 0xFF1B1B2A);
        p.setAlpha((int) (255 * alpha));
        c.drawCircle(cx, cy + s * 0.04f, rad, p);
        p.setColor(0xFFFFFFFF);
        p.setAlpha((int) (90 * alpha));
        c.drawCircle(cx - rad * 0.35f, cy - rad * 0.3f, rad * 0.25f, p);
        stroke.setColor(0xFF9E7B4F);
        stroke.setAlpha((int) (255 * alpha));
        stroke.setStrokeWidth(s * 0.05f);
        c.drawLine(cx + rad * 0.5f, cy - rad * 0.6f, cx + rad * 0.9f, cy - rad * 1.1f, stroke);
        // spark
        float sp = s * (0.06f + 0.03f * (float) Math.abs(Math.sin(t * 20)));
        p.setColor(0xFFFFD23F);
        p.setAlpha((int) (255 * alpha));
        c.drawCircle(cx + rad * 0.95f, cy - rad * 1.15f, sp, p);
        text.setTextSize(s * 0.3f);
        text.setColor(danger ? 0xFFFF6B6B : 0xFFFFFFFF);
        text.setAlpha((int) (255 * alpha));
        c.drawText(String.valueOf(timer), cx, cy + s * 0.15f, text);
    }

    public static void stone(Canvas c, float cx, float cy, float s, float alpha) {
        stroke.setColor(0xFF4A4E5E);
        stroke.setAlpha((int) (200 * alpha));
        stroke.setStrokeWidth(s * 0.04f);
        path.reset();
        path.moveTo(cx - s * 0.25f, cy - s * 0.2f);
        path.lineTo(cx - s * 0.05f, cy - s * 0.02f);
        path.lineTo(cx - s * 0.12f, cy + s * 0.2f);
        path.moveTo(cx - s * 0.05f, cy - s * 0.02f);
        path.lineTo(cx + s * 0.2f, cy + s * 0.08f);
        c.drawPath(path, stroke);
    }

    private Blocks() {}
}
