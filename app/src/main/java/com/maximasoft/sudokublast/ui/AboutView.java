package com.maximasoft.sudokublast.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;

import com.maximasoft.sudokublast.Haptics;
import com.maximasoft.sudokublast.Prefs;
import com.maximasoft.sudokublast.R;
import com.maximasoft.sudokublast.audio.Audio;
import com.maximasoft.sudokublast.audio.Synth;
import com.maximasoft.sudokublast.render.Fx;
import com.maximasoft.sudokublast.render.Mascot;
import com.maximasoft.sudokublast.render.Theme;

/**
 * About screen stage: the nine Sudoku characters live in a 3x3 box, hop out one by one,
 * dance a conga line and go back home. Tap one and it jumps and says hello.
 */
public class AboutView extends View {
    private final Paint bg = new Paint();
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final Fx fx;
    private final Theme th;
    private float W, H, time;
    private long last;
    private final float[] jump = new float[10];
    private final float[] say = new float[10];
    private final float[] cx = new float[10], cy = new float[10];
    private final String version, developed, hi;

    public AboutView(Context c, String version) {
        super(c);
        th = Theme.get(Prefs.theme());
        Typeface tf = Typeface.create("sans-serif-black", Typeface.BOLD);
        fx = new Fx(tf);
        text.setTypeface(tf);
        text.setTextAlign(Paint.Align.CENTER);
        textStroke.setTypeface(tf);
        textStroke.setTextAlign(Paint.Align.CENTER);
        textStroke.setStyle(Paint.Style.STROKE);
        textStroke.setStrokeJoin(Paint.Join.ROUND);
        this.version = version;
        developed = c.getString(R.string.developed_by);
        hi = c.getString(R.string.about_hi);
        for (int i = 0; i < 10; i++) say[i] = -1;
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        W = w;
        H = h;
        bg.setShader(new LinearGradient(0, 0, 0, h, th.bgTop, th.bgBottom, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas c) {
        long now = System.nanoTime();
        float dt = last == 0 ? 0.016f : Math.min(0.05f, (now - last) / 1e9f);
        last = now;
        time += dt;
        fx.update(dt, H * 0.6f);
        c.drawRect(0, 0, W, H, bg);

        // title
        outlined(c, "SUDOKU BLAST", W / 2, H * 0.08f, fit("SUDOKU BLAST", W * 0.11f, W * 0.9f), 0xFFFFD23F);
        text.setTextSize(W * 0.04f);
        text.setColor(0xFFD9D2FF);
        c.drawText(version, W / 2, H * 0.08f + W * 0.07f, text);

        // the 3x3 home
        float box = Math.min(W * 0.7f, H * 0.45f);
        float bx = W / 2 - box / 2, by = H * 0.15f;
        float cell = box / 3;
        p.setColor(th.board);
        r.set(bx - cell * 0.1f, by - cell * 0.1f, bx + box + cell * 0.1f, by + box + cell * 0.1f);
        c.drawRoundRect(r, cell * 0.25f, cell * 0.25f, p);
        for (int i = 0; i < 9; i++) {
            p.setColor(i % 2 == 0 ? th.cell : th.cellAlt);
            float x = bx + (i % 3) * cell, y = by + (i / 3) * cell;
            r.set(x + cell * 0.05f, y + cell * 0.05f, x + cell * 0.95f, y + cell * 0.95f);
            c.drawRoundRect(r, cell * 0.18f, cell * 0.18f, p);
        }

        // choreography: 12 s loop - home (wave), conga line out, back home
        float loop = time % 12f;
        float congaY = by + box + cell * 0.9f;
        for (int d = 1; d <= 9; d++) {
            int i = d - 1;
            float hx = bx + (i % 3 + 0.5f) * cell, hy = by + (i / 3 + 0.55f) * cell;
            float start = 3f + i * 0.18f, end = 8.5f + i * 0.18f;
            float out = loop < start ? 0 : loop < start + 0.6f ? (loop - start) / 0.6f : loop < end ? 1 : loop < end + 0.6f ? 1 - (loop - end) / 0.6f : 0;
            out = out * out * (3 - 2 * out);
            float lineX = W * (0.09f + 0.82f * i / 8f) + (float) Math.sin(time * 2 + i) * W * 0.015f;
            float lineY = congaY + (float) Math.abs(Math.sin(time * 5 + i)) * -cell * 0.15f;
            float x = hx + (lineX - hx) * out;
            float y = hy + (lineY - hy) * out;
            // arc while travelling
            y -= (float) Math.sin(out * Math.PI) * cell * 0.9f;
            if (jump[d] > 0) {
                jump[d] = Math.max(0, jump[d] - dt * 2.2f);
                y -= (float) Math.sin(jump[d] * Math.PI) * cell * 0.8f;
            }
            cx[d] = x;
            cy[d] = y;
            boolean wave = loop < 3 && ((int) (loop * 3) % 9 == i);
            int mood = say[d] >= 0 ? Mascot.WOW : wave ? Mascot.WINK : Mascot.HAPPY;
            Mascot.draw(c, d, x, y, cell * (0.85f - 0.25f * out), time, mood, out > 0.5f ? 1f : (wave ? 0.9f : 0.35f), 1f);
        }
        // speech bubbles on top
        for (int d = 1; d <= 9; d++) {
            if (say[d] < 0) continue;
            say[d] += dt;
            if (say[d] > 1.6f) { say[d] = -1; continue; }
            String s = String.format(hi, d);
            float ts = fit(s, cell * 0.26f, W * 0.6f);
            text.setTextSize(ts);
            float tw = text.measureText(s);
            r.set(cx[d] - tw / 2 - ts * 0.5f, cy[d] - cell * 0.85f - ts * 1.2f, cx[d] + tw / 2 + ts * 0.5f, cy[d] - cell * 0.85f + ts * 0.4f);
            if (r.left < 4) r.offset(4 - r.left, 0);
            if (r.right > W - 4) r.offset(W - 4 - r.right, 0);
            p.setColor(0xFFFFFFFF);
            c.drawRoundRect(r, ts * 0.6f, ts * 0.6f, p);
            text.setColor(0xFF1A0F3A);
            c.drawText(s, r.centerX(), r.bottom - ts * 0.45f, text);
        }

        // developed by
        float dy = Math.max(congaY + cell * 0.9f, H * 0.95f);
        float pulse = 1 + 0.03f * (float) Math.sin(time * 3);
        outlined(c, developed, W / 2, dy, fit(developed, W * 0.075f, W * 0.92f) * pulse, 0xFFFFFFFF);
        fx.draw(c);
        postInvalidateOnAnimation();
    }

    private void outlined(Canvas c, String s, float x, float y, float size, int col) {
        textStroke.setTextSize(size);
        textStroke.setStrokeWidth(size * 0.16f);
        textStroke.setColor(0xFF1A0F3A);
        text.setTextSize(size);
        text.setColor(col);
        c.drawText(s, x, y, textStroke);
        c.drawText(s, x, y, text);
    }

    private float fit(String s, float size, float maxW) {
        text.setTextSize(size);
        float w = text.measureText(s);
        return w > maxW ? size * maxW / w : size;
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() != MotionEvent.ACTION_DOWN) return true;
        float best = W * 0.1f;
        int hit = -1;
        for (int d = 1; d <= 9; d++) {
            float dd = (float) Math.hypot(e.getX() - cx[d], e.getY() - cy[d]);
            if (dd < best) { best = dd; hit = d; }
        }
        if (hit > 0) {
            jump[hit] = 1;
            say[hit] = 0;
            fx.stars(cx[hit], cy[hit], W * 0.15f, 10, Mascot.COLORS[hit]);
            Audio.get().play(Synth.S_PICK, 1f, 0.8f + hit * 0.08f);
            Haptics.buzz(10, 80);
        }
        return true;
    }
}
