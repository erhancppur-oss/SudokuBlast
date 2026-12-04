package com.maximasoft.sudokublast.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;

import com.maximasoft.sudokublast.Prefs;
import com.maximasoft.sudokublast.render.Blocks;
import com.maximasoft.sudokublast.render.Mascot;
import com.maximasoft.sudokublast.render.Theme;

import java.util.Random;

/** Animated menu backdrop: falling blocks, the bouncing logo and the dancing Sudoku characters. */
public class MenuView extends View {
    private final Paint bg = new Paint();
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final Path star = new Path();
    private final Random rnd = new Random();
    private Theme th;
    private float W, H, time;
    private long last;
    private final float[] bx = new float[18], by = new float[18], bs = new float[18], bv = new float[18], br = new float[18];
    private final int[] bc = new int[18];
    /** fraction of the height where the logo sits and where the characters dance */
    private float logoY = 0.17f, crowdY = 0.9f;
    private boolean showCrowd = true, showLogo = true;

    public MenuView(Context c) {
        super(c);
        th = Theme.get(Prefs.theme());
        Typeface tf = Typeface.create("sans-serif-black", Typeface.BOLD);
        text.setTypeface(tf);
        text.setTextAlign(Paint.Align.CENTER);
        textStroke.setTypeface(tf);
        textStroke.setTextAlign(Paint.Align.CENTER);
        textStroke.setStyle(Paint.Style.STROKE);
        textStroke.setStrokeJoin(Paint.Join.ROUND);
        for (int i = 0; i < bx.length; i++) respawn(i, true);
    }

    public void configure(float logoY, float crowdY, boolean logo, boolean crowd) {
        this.logoY = logoY;
        this.crowdY = crowdY;
        this.showLogo = logo;
        this.showCrowd = crowd;
    }

    public void refreshTheme() {
        th = Theme.get(Prefs.theme());
        if (H > 0) bg.setShader(new LinearGradient(0, 0, 0, H, th.bgTop, th.bgBottom, Shader.TileMode.CLAMP));
    }

    private void respawn(int i, boolean anywhere) {
        bx[i] = rnd.nextFloat();
        by[i] = anywhere ? rnd.nextFloat() : -0.1f;
        bs[i] = 0.05f + rnd.nextFloat() * 0.06f;
        bv[i] = 0.03f + rnd.nextFloat() * 0.05f;
        br[i] = rnd.nextFloat() * 360;
        bc[i] = 1 + rnd.nextInt(7);
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        W = w;
        H = h;
        bg.setShader(new LinearGradient(0, 0, 0, h, th.bgTop, th.bgBottom, Shader.TileMode.CLAMP));
        star.reset();
        for (int i = 0; i < 24; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 12;
            float rad = i % 2 == 0 ? 1 : 0.72f;
            if (i == 0) star.moveTo((float) Math.cos(a) * rad, (float) Math.sin(a) * rad);
            else star.lineTo((float) Math.cos(a) * rad, (float) Math.sin(a) * rad);
        }
        star.close();
    }

    @Override
    protected void onDraw(Canvas c) {
        long now = System.nanoTime();
        float dt = last == 0 ? 0.016f : Math.min(0.05f, (now - last) / 1e9f);
        last = now;
        time += dt;
        c.drawRect(0, 0, W, H, bg);

        // sun rays
        c.save();
        c.translate(W / 2, H * logoY);
        c.rotate(time * 8);
        p.setColor(0x14FFFFFF);
        for (int k = 0; k < 12; k++) {
            c.rotate(30);
            c.drawRect(-W * 0.05f, 0, W * 0.05f, H, p);
        }
        c.restore();

        // falling blocks
        for (int i = 0; i < bx.length; i++) {
            by[i] += bv[i] * dt;
            br[i] += dt * 25 * (i % 2 == 0 ? 1 : -1);
            if (by[i] > 1.1f) respawn(i, false);
            float s = bs[i] * W;
            c.save();
            c.translate(bx[i] * W, by[i] * H);
            c.rotate(br[i]);
            Blocks.draw(c, th, bc[i], -s / 2, -s / 2, s, showLogo ? 0.5f : 0.25f, 0.14f, 0, 0);
            c.restore();
        }

        if (showLogo) drawLogo(c);

        if (showCrowd) {
            float size = W / 7.5f;
            for (int d = 1; d <= 9; d++) {
                float x = W * (d - 0.5f) / 9f;
                float y = H * crowdY + (d % 2 == 0 ? -size * 0.25f : 0);
                Mascot.draw(c, d, x, y, size, time, d == 5 ? Mascot.WOW : (d == 8 ? Mascot.WINK : Mascot.HAPPY), 0.8f, 1f);
            }
        }
        postInvalidateOnAnimation();
    }

    private void drawLogo(Canvas c) {
        float cy = H * logoY;
        String top = "SUDOKU";
        float tile = Math.min(W * 0.13f, H * 0.075f);
        float gap = tile * 0.1f;
        float total = top.length() * tile + (top.length() - 1) * gap;
        float x0 = W / 2 - total / 2;
        text.setTextSize(tile * 0.72f);
        for (int i = 0; i < top.length(); i++) {
            float hop = (float) Math.max(0, Math.sin(time * 3 - i * 0.6f)) * tile * 0.25f;
            float x = x0 + i * (tile + gap), y = cy - tile * 1.2f - hop;
            Blocks.draw(c, th, 1 + i % 7, x, y, tile, 1f, 0.16f, 0, 0);
            float fx = x + tile / 2 + Blocks.faceDx(tile, 0.16f, 0), fy = y + tile / 2 + Blocks.faceDy(tile, 0.16f, 0);
            textStroke.setTextSize(tile * 0.72f);
            textStroke.setStrokeWidth(tile * 0.1f);
            textStroke.setColor(0x88000000);
            c.drawText(String.valueOf(top.charAt(i)), fx, fy + tile * 0.26f, textStroke);
            text.setColor(0xFFFFFFFF);
            c.drawText(String.valueOf(top.charAt(i)), fx, fy + tile * 0.26f, text);
        }
        // BLAST! with a spinning burst behind
        float bsz = tile * 1.7f;
        c.save();
        c.translate(W / 2, cy + tile * 0.55f);
        c.rotate(-time * 20);
        c.scale(bsz * 1.6f, bsz * 0.75f);
        p.setColor(0xFFFFD23F);
        p.setAlpha(60);
        c.drawPath(star, p);
        c.restore();
        float pulse = 1 + 0.05f * (float) Math.sin(time * 5);
        c.save();
        c.translate(W / 2, cy + tile * 1.1f);
        c.rotate(-4 + 3 * (float) Math.sin(time * 2));
        c.scale(pulse, pulse);
        textStroke.setTextSize(bsz);
        textStroke.setStrokeWidth(bsz * 0.22f);
        textStroke.setColor(0xFF1A0F3A);
        c.drawText("BLAST!", 0, 0, textStroke);
        text.setTextSize(bsz);
        text.setShader(new LinearGradient(0, -bsz, 0, 0, 0xFFFFF27A, 0xFFFF8A1F, Shader.TileMode.CLAMP));
        text.setColor(0xFFFFFFFF);
        c.drawText("BLAST!", 0, 0, text);
        text.setShader(null);
        c.restore();
    }
}
