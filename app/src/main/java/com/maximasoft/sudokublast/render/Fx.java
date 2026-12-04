package com.maximasoft.sudokublast.render;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import java.util.Random;

/** Particle bursts, confetti, shock rings and floating texts. */
public final class Fx {
    private static final int MAX = 700;
    private final float[] x = new float[MAX], y = new float[MAX], vx = new float[MAX], vy = new float[MAX];
    private final float[] life = new float[MAX], max = new float[MAX], size = new float[MAX], rot = new float[MAX], vr = new float[MAX];
    private final int[] color = new int[MAX], kind = new int[MAX];
    private int count;

    public static final int SQUARE = 0, STAR = 1, SPARK = 2, CONFETTI = 3, LEAF = 4;

    private static final int RINGS = 24;
    private final float[] rx = new float[RINGS], ry = new float[RINGS], rLife = new float[RINGS], rMax = new float[RINGS], rSize = new float[RINGS];
    private final int[] rColor = new int[RINGS];

    private static final int TEXTS = 12;
    private final String[] tText = new String[TEXTS];
    private final float[] tx = new float[TEXTS], ty = new float[TEXTS], tLife = new float[TEXTS], tMax = new float[TEXTS], tSize = new float[TEXTS];
    private final int[] tColor = new int[TEXTS];

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final Path star = new Path();
    public final Random rnd = new Random();

    public Fx(android.graphics.Typeface tf) {
        stroke.setStyle(Paint.Style.STROKE);
        text.setTypeface(tf);
        text.setTextAlign(Paint.Align.CENTER);
        textStroke.setTypeface(tf);
        textStroke.setTextAlign(Paint.Align.CENTER);
        textStroke.setStyle(Paint.Style.STROKE);
        textStroke.setStrokeJoin(Paint.Join.ROUND);
        for (int i = 0; i < 10; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 5;
            float rad = i % 2 == 0 ? 1 : 0.45f;
            if (i == 0) star.moveTo((float) Math.cos(a) * rad, (float) Math.sin(a) * rad);
            else star.lineTo((float) Math.cos(a) * rad, (float) Math.sin(a) * rad);
        }
        star.close();
    }

    public void spawn(int k, float px, float py, float pvx, float pvy, float sz, int col, float lifeS) {
        int i = count < MAX ? count++ : rnd.nextInt(MAX);
        kind[i] = k; x[i] = px; y[i] = py; vx[i] = pvx; vy[i] = pvy; size[i] = sz; color[i] = col;
        life[i] = 0; max[i] = lifeS; rot[i] = rnd.nextFloat() * 360; vr[i] = (rnd.nextFloat() - 0.5f) * 720;
    }

    /** a cell explodes into little cubes and sparks */
    public void burst(float cx, float cy, float cell, int col, float power) {
        int n = (int) (6 + 4 * power);
        for (int k = 0; k < n; k++) {
            double a = rnd.nextDouble() * Math.PI * 2;
            float sp = cell * (2.5f + rnd.nextFloat() * 5f) * (0.8f + power * 0.3f);
            spawn(k % 3 == 0 ? SPARK : SQUARE, cx, cy, (float) Math.cos(a) * sp, (float) Math.sin(a) * sp - cell * 3,
                    cell * (0.12f + rnd.nextFloat() * 0.18f), col, 0.6f + rnd.nextFloat() * 0.5f);
        }
    }

    public void stars(float cx, float cy, float spread, int n, int col) {
        for (int k = 0; k < n; k++) {
            double a = rnd.nextDouble() * Math.PI * 2;
            float sp = spread * (0.5f + rnd.nextFloat());
            spawn(STAR, cx, cy, (float) Math.cos(a) * sp, (float) Math.sin(a) * sp, spread * (0.06f + rnd.nextFloat() * 0.06f),
                    col, 0.8f + rnd.nextFloat() * 0.6f);
        }
    }

    public void confetti(float w, float h, int n, int[] cols) {
        for (int k = 0; k < n; k++) {
            spawn(CONFETTI, rnd.nextFloat() * w, -rnd.nextFloat() * h * 0.3f, (rnd.nextFloat() - 0.5f) * w * 0.3f,
                    h * (0.2f + rnd.nextFloat() * 0.3f), w * (0.012f + rnd.nextFloat() * 0.012f),
                    cols[1 + rnd.nextInt(7)], 2.5f + rnd.nextFloat() * 1.5f);
        }
    }

    public void ring(float cx, float cy, float sz, int col, float lifeS) {
        int best = 0;
        for (int i = 0; i < RINGS; i++) if (rLife[i] >= rMax[i]) { best = i; break; }
        rx[best] = cx; ry[best] = cy; rSize[best] = sz; rColor[best] = col; rLife[best] = 0; rMax[best] = lifeS;
    }

    public void text(String s, float cx, float cy, float sz, int col, float lifeS) {
        int best = 0;
        float oldest = -1;
        for (int i = 0; i < TEXTS; i++) {
            if (tText[i] == null || tLife[i] >= tMax[i]) { best = i; break; }
            if (tLife[i] / tMax[i] > oldest) { oldest = tLife[i] / tMax[i]; best = i; }
        }
        tText[best] = s; tx[best] = cx; ty[best] = cy; tSize[best] = sz; tColor[best] = col; tLife[best] = 0; tMax[best] = lifeS;
    }

    public void clear() {
        count = 0;
        for (int i = 0; i < RINGS; i++) rLife[i] = rMax[i] = 1;
        for (int i = 0; i < TEXTS; i++) tText[i] = null;
    }

    public void update(float dt, float gravity) {
        for (int i = 0; i < count; i++) {
            life[i] += dt;
            if (life[i] >= max[i]) {
                count--;
                copy(count, i);
                i--;
                continue;
            }
            if (kind[i] == CONFETTI) {
                vx[i] += (float) Math.sin(life[i] * 6 + i) * gravity * 0.05f * dt * 10;
                vy[i] = Math.min(vy[i] + gravity * 0.3f * dt, gravity * 0.35f);
            } else if (kind[i] == STAR) {
                vx[i] *= 1 - 2.5f * dt;
                vy[i] *= 1 - 2.5f * dt;
            } else {
                vy[i] += gravity * dt;
            }
            x[i] += vx[i] * dt;
            y[i] += vy[i] * dt;
            rot[i] += vr[i] * dt;
        }
        for (int i = 0; i < RINGS; i++) if (rLife[i] < rMax[i]) rLife[i] += dt;
        for (int i = 0; i < TEXTS; i++) if (tText[i] != null) { tLife[i] += dt; ty[i] -= tSize[i] * 0.6f * dt; }
    }

    private void copy(int from, int to) {
        x[to] = x[from]; y[to] = y[from]; vx[to] = vx[from]; vy[to] = vy[from]; life[to] = life[from]; max[to] = max[from];
        size[to] = size[from]; rot[to] = rot[from]; vr[to] = vr[from]; color[to] = color[from]; kind[to] = kind[from];
    }

    public void draw(Canvas c) {
        for (int i = 0; i < RINGS; i++) {
            if (rLife[i] >= rMax[i]) continue;
            float k = rLife[i] / rMax[i];
            stroke.setColor(rColor[i]);
            stroke.setAlpha((int) (255 * (1 - k)));
            stroke.setStrokeWidth(rSize[i] * 0.12f * (1 - k) + 1);
            c.drawCircle(rx[i], ry[i], rSize[i] * (0.2f + k), stroke);
        }
        for (int i = 0; i < count; i++) {
            float k = life[i] / max[i];
            float a = k < 0.7f ? 1 : (1 - k) / 0.3f;
            p.setColor(color[i]);
            p.setAlpha((int) (255 * a));
            float s = size[i];
            switch (kind[i]) {
                case SPARK:
                    c.drawCircle(x[i], y[i], s * 0.6f * (1 - k * 0.5f), p);
                    p.setColor(0xFFFFFFFF);
                    p.setAlpha((int) (200 * a));
                    c.drawCircle(x[i], y[i], s * 0.3f, p);
                    break;
                case STAR:
                    c.save();
                    c.translate(x[i], y[i]);
                    c.rotate(rot[i]);
                    c.scale(s * (1 - k * 0.3f), s * (1 - k * 0.3f));
                    c.drawPath(star, p);
                    c.restore();
                    break;
                case CONFETTI:
                    c.save();
                    c.translate(x[i], y[i]);
                    c.rotate(rot[i]);
                    float sx = (float) Math.abs(Math.cos(life[i] * 8 + i));
                    r.set(-s * sx, -s * 0.5f, s * sx, s * 0.5f);
                    c.drawRect(r, p);
                    c.restore();
                    break;
                default:
                    c.save();
                    c.translate(x[i], y[i]);
                    c.rotate(rot[i]);
                    float ss = s * (1 - k * 0.6f);
                    r.set(-ss, -ss, ss, ss);
                    c.drawRoundRect(r, ss * 0.3f, ss * 0.3f, p);
                    c.restore();
            }
        }
        for (int i = 0; i < TEXTS; i++) {
            if (tText[i] == null || tLife[i] >= tMax[i]) continue;
            float k = tLife[i] / tMax[i];
            float pop = k < 0.12f ? 0.4f + 0.6f * (k / 0.12f) * 1.15f : (k < 0.2f ? 1.15f - (k - 0.12f) / 0.08f * 0.15f : 1);
            float a = k > 0.75f ? (1 - k) / 0.25f : 1;
            float sz = tSize[i] * pop;
            textStroke.setTextSize(sz);
            textStroke.setStrokeWidth(sz * 0.16f);
            textStroke.setColor(0xFF1A0F3A);
            textStroke.setAlpha((int) (255 * a));
            text.setTextSize(sz);
            text.setColor(tColor[i]);
            text.setAlpha((int) (255 * a));
            c.drawText(tText[i], tx[i], ty[i], textStroke);
            c.drawText(tText[i], tx[i], ty[i], text);
        }
    }

    public boolean busy() { return count > 0; }
}
