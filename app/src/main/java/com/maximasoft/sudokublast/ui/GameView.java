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
import com.maximasoft.sudokublast.engine.Game;
import com.maximasoft.sudokublast.engine.Piece;
import com.maximasoft.sudokublast.engine.Rules;
import com.maximasoft.sudokublast.render.Blocks;
import com.maximasoft.sudokublast.render.Fx;
import com.maximasoft.sudokublast.render.Mascot;
import com.maximasoft.sudokublast.render.Theme;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** The whole game screen: HUD, board, tray, drag & drop, effects and the pause / game-over overlays. */
@SuppressLint("ViewConstructor")
public class GameView extends View {

    public interface Host {
        void onGameOver(Game g, boolean newBest);
        void onRevive();
        void onPlayAgain();
        void onMenu();
        void onRefresh();
        boolean rewardedReady();
    }

    private static final int OV_NONE = 0, OV_PAUSE = 1, OV_OVER = 2;

    private final Host host;
    private Game game;
    private Theme th;
    private final Fx fx;
    private final Typeface tf;
    private final Random rnd = new Random();

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bg = new Paint();
    private final RectF r = new RectF();

    // layout
    private float W, H, hudTop, hudH, boardX, boardY, B, cell, trayTop, trayBottom, slotW;
    private final RectF pauseBtn = new RectF(), refreshBtn = new RectF(), secretBtn = new RectF();

    // animation state
    private float time;
    private long lastNanos;
    private final float[] pop = new float[Game.CELLS];
    private final float[] fall = new float[Game.CELLS];
    private final float[] fallV = new float[Game.CELLS];
    private final int[] dieColor = new int[Game.CELLS];
    private final float[] dieT = new float[Game.CELLS];
    private final float[] groupFlash = new float[27];
    private final float[] blinkT = new float[Game.CELLS];
    private float shake, screenFlash;
    private int screenFlashColor = 0xFFFFFFFF;
    private final float[] trayAnim = {1, 1, 1};
    private final boolean[] fits = new boolean[3];

    // drag
    private int drag = -1;
    private float fingerX, fingerY, dragScale;
    private int gx, gy;
    private boolean valid;
    private boolean[] preview;
    private int back = -1;
    private float backX, backY, backT;

    // overlays & banners
    private int overlay;
    private float overlayT;
    private float overDelay = -1, greyT = -1;
    private boolean newBest, overReported;
    private final List<Btn> buttons = new ArrayList<>();
    private Btn pressed;
    private int cheerDigit;
    private float cheerT = -1;
    private String cheerText;
    private int cheerMood;
    private float bannerT = -1;
    private String bannerTitle, bannerText;
    private int bannerColor;
    private double shownScore;
    private float blitzLeft, blitzMax;
    private int lastTick;
    private float tiltX, tiltY;
    private boolean tutorial;

    // background floaters
    private final float[] flX = new float[16], flY = new float[16], flS = new float[16], flR = new float[16], flV = new float[16];
    private final int[] flD = new int[16];

    private static final class Btn {
        final RectF r = new RectF();
        final String label;
        final int color;
        final Runnable action;
        final boolean ad;
        Btn(String label, int color, boolean ad, Runnable action) { this.label = label; this.color = color; this.ad = ad; this.action = action; }
    }

    public GameView(Context c, Host host) {
        super(c);
        this.host = host;
        tf = Typeface.create("sans-serif-black", Typeface.BOLD);
        fx = new Fx(tf);
        text.setTypeface(tf);
        text.setTextAlign(Paint.Align.CENTER);
        textStroke.setTypeface(tf);
        textStroke.setTextAlign(Paint.Align.CENTER);
        textStroke.setStyle(Paint.Style.STROKE);
        textStroke.setStrokeJoin(Paint.Join.ROUND);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        th = Theme.get(Prefs.theme());
        for (int i = 0; i < flX.length; i++) {
            flX[i] = rnd.nextFloat(); flY[i] = rnd.nextFloat(); flS[i] = 0.04f + rnd.nextFloat() * 0.07f;
            flR[i] = rnd.nextFloat() * 360; flV[i] = 0.01f + rnd.nextFloat() * 0.025f; flD[i] = rnd.nextInt(10);
        }
    }

    // ------------------------------------------------------------------ public api

    public void setGame(Game g) {
        game = g;
        th = Theme.get(Prefs.theme());
        fx.clear();
        java.util.Arrays.fill(pop, 0);
        java.util.Arrays.fill(fall, 0);
        java.util.Arrays.fill(dieT, 0);
        java.util.Arrays.fill(dieColor, 0);
        overlay = OV_NONE;
        overDelay = -1;
        greyT = -1;
        overReported = false;
        newBest = false;
        drag = -1;
        back = -1;
        shownScore = g.score;
        for (int s = 0; s < 3; s++) trayAnim[s] = 0;
        resetBlitz();
        tutorial = !Prefs.tutorialDone() && g.moves == 0 && Prefs.hints();
        updateFits();
        if (g.over != 0) startGameOver();
        invalidate();
    }

    public Game game() { return game; }

    public void setTilt(float x, float y) {
        tiltX += (x - tiltX) * 0.15f;
        tiltY += (y - tiltY) * 0.15f;
    }

    public boolean paused() { return overlay == OV_PAUSE; }

    public boolean playing() { return overlay == OV_NONE && game != null && game.over == 0; }

    public void pause() {
        if (overlay != OV_NONE || game == null || game.over != 0) return;
        drag = -1;
        overlay = OV_PAUSE;
        overlayT = 0;
        buildButtons();
        Audio.get().duck(0.4f);
    }

    public void resume() {
        if (overlay != OV_PAUSE) return;
        overlay = OV_NONE;
        Audio.get().duck(1f);
    }

    /** rewarded ad watched after game over */
    public void revived() {
        Game.Move m = game.revive();
        overlay = OV_NONE;
        greyT = -1;
        overDelay = -1;
        overReported = false;
        Audio.get().duck(1f);
        for (int i = 0; i < Game.CELLS; i++) if (m.blasted[i] != 0) killCell(i, m.blasted[i], 0);
        for (int b = 0; b < 9; b++) if ((m.boxesMask & (1 << b)) != 0) groupFlash[18 + b] = 1;
        for (int s = 0; s < 3; s++) trayAnim[s] = -0.15f * s;
        fx.stars(W / 2, boardY + B / 2, B * 0.6f, 30, th.accent);
        Audio.get().play(Synth.S_SECRET);
        Haptics.combo(3);
        resetBlitz();
        updateFits();
    }

    /** rewarded ad watched for new pieces */
    public void refreshed() {
        game.refreshTray();
        for (int s = 0; s < 3; s++) trayAnim[s] = -0.12f * s;
        Audio.get().play(Synth.S_GROW);
        updateFits();
    }

    // ------------------------------------------------------------------ layout

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        W = w;
        H = h;
        hudTop = h * 0.015f;
        hudH = Math.min(h * 0.13f, w * 0.27f);
        boolean blitz = game != null && game.rules.has(Rules.BLITZ);
        float avail = h - hudH - hudTop;
        B = Math.min(w * 0.94f, avail / 1.5f);
        cell = B / 9f;
        boardX = (w - B) / 2f;
        boardY = hudTop + hudH + (blitz ? cell * 0.35f : cell * 0.15f);
        trayTop = boardY + B + cell * 0.45f;
        trayBottom = h - cell * 0.2f;
        slotW = w / 3f;
        float bs = hudH * 0.5f;
        pauseBtn.set(boardX, hudTop + hudH * 0.18f, boardX + bs, hudTop + hudH * 0.18f + bs);
        refreshBtn.set(boardX + B - bs, pauseBtn.top, boardX + B, pauseBtn.bottom);
        secretBtn.set(refreshBtn.left - bs * 1.15f, pauseBtn.top, refreshBtn.left - bs * 0.15f, pauseBtn.bottom);
        bg.setShader(new LinearGradient(0, 0, 0, h, th.bgTop, th.bgBottom, Shader.TileMode.CLAMP));
        if (overlay != OV_NONE) buildButtons();
    }

    private float cellX(int i) { return boardX + (i % 9) * cell; }

    private float cellY(int i) { return boardY + (i / 9) * cell; }

    private float traySize(Piece pc) {
        float maxDim = Math.max(pc.w, pc.h);
        return Math.min(cell * 0.62f, Math.min(slotW * 0.8f, (trayBottom - trayTop) * 0.8f) / Math.max(3f, maxDim));
    }

    private float slotCx(int s) { return slotW * (s + 0.5f); }

    private float slotCy() { return (trayTop + trayBottom) / 2f; }

    private float depth() { return game != null && game.rules.has(Rules.THREE_D) ? 0.16f : 0f; }

    // ------------------------------------------------------------------ loop

    @Override
    protected void onDraw(Canvas c) {
        long now = System.nanoTime();
        float dt = lastNanos == 0 ? 0.016f : Math.min(0.05f, (now - lastNanos) / 1e9f);
        lastNanos = now;
        if (game != null) {
            update(dt);
            render(c);
        }
        postInvalidateOnAnimation();
    }

    private void update(float dt) {
        time += dt;
        boolean frozen = overlay == OV_PAUSE;
        if (!frozen) fx.update(dt, cell * 30);
        for (int i = 0; i < Game.CELLS; i++) {
            pop[i] = Math.max(0, pop[i] - dt * 3.5f);
            if (fall[i] > 0) {
                fallV[i] += dt * 40;
                fall[i] = Math.max(0, fall[i] - fallV[i] * dt);
                if (fall[i] == 0) { pop[i] = 0.6f; fallV[i] = 0; }
            }
            if (dieColor[i] != 0) {
                dieT[i] += dt * 2.6f;
                if (dieT[i] >= 1) dieColor[i] = 0;
            }
            if (blinkT[i] > 0) blinkT[i] = Math.max(0, blinkT[i] - dt * 6);
            else if (game.living[i] && rnd.nextFloat() < dt * 0.4f) blinkT[i] = 1;
        }
        for (int g = 0; g < 27; g++) groupFlash[g] = Math.max(0, groupFlash[g] - dt * 2.2f);
        shake = Math.max(0, shake - dt * 2.5f);
        screenFlash = Math.max(0, screenFlash - dt * 2.5f);
        for (int s = 0; s < 3; s++) trayAnim[s] = Math.min(1, trayAnim[s] + dt * 3.2f);
        if (drag >= 0) dragScale = Math.min(1, dragScale + dt * 9);
        if (back >= 0) {
            backT += dt * 5;
            if (backT >= 1) back = -1;
        }
        if (cheerT >= 0) { cheerT += dt; if (cheerT > 2.0f) cheerT = -1; }
        if (bannerT >= 0) { bannerT += dt; if (bannerT > 3.0f) bannerT = -1; }
        shownScore += (game.score - shownScore) * Math.min(1, dt * 8);
        if (Math.abs(game.score - shownScore) < 1) shownScore = game.score;
        if (overlay != OV_NONE) overlayT = Math.min(1, overlayT + dt * 4);
        // the revive button appears as soon as a rewarded ad has loaded
        if (overlay == OV_OVER && game.revives == 0 && (buttons.isEmpty() || !buttons.get(0).ad) && host.rewardedReady()) buildButtons();

        for (int i = 0; i < flX.length; i++) {
            flY[i] -= flV[i] * dt;
            flR[i] += dt * 20 * (i % 2 == 0 ? 1 : -1);
            if (flY[i] < -0.1f) { flY[i] = 1.1f; flX[i] = rnd.nextFloat(); }
        }

        // blitz timer
        if (game.rules.has(Rules.BLITZ) && overlay == OV_NONE && game.over == 0 && !tutorial) {
            blitzLeft -= dt;
            int sec = (int) Math.ceil(blitzLeft);
            if (sec <= 3 && sec != lastTick && sec > 0) { lastTick = sec; Audio.get().play(Synth.S_TICK, 1f, 1f + (3 - sec) * 0.15f); }
            if (blitzLeft <= 0) {
                Game.Move m = game.dropStones(2);
                for (int i : m.stones) { fall[i] = (i / 9) + 2; fallV[i] = 0; }
                Audio.get().play(Synth.S_STONE);
                shake = Math.max(shake, 0.35f);
                Haptics.buzz(40, 160);
                float cx = boardX + B / 2;
                fx.text(getContext().getString(R.string.time_up), cx, boardY + B * 0.45f, fit(getContext().getString(R.string.time_up), cell * 0.9f, B), 0xFFFF6B6B, 1.2f);
                resetBlitz();
                updateFits();
                if (game.over != 0) startGameOver();
            }
        }

        // game over sequence: short pause, cells turn grey, then the panel
        if (overDelay >= 0) {
            overDelay -= dt;
            if (overDelay < 0) { greyT = 0; Audio.get().play(Synth.S_OVER); }
        }
        if (greyT >= 0 && overlay != OV_OVER) {
            greyT += dt * 1.6f;
            if (greyT >= 1.2f) showOver();
        }
    }

    private void resetBlitz() {
        if (game == null) return;
        blitzMax = Math.max(5f, 12f - game.score / 900f);
        blitzLeft = blitzMax;
        lastTick = 99;
    }

    // ------------------------------------------------------------------ rendering

    private void render(Canvas c) {
        c.drawRect(0, 0, W, H, bg);
        drawFloaters(c);
        c.save();
        if (shake > 0 && Prefs.shake()) {
            float a = shake * cell * 0.35f;
            c.translate((rnd.nextFloat() - 0.5f) * a, (rnd.nextFloat() - 0.5f) * a);
        }
        drawHud(c);
        drawBoard(c);
        drawTray(c);
        drawDragged(c);
        fx.draw(c);
        c.restore();
        drawCheer(c);
        drawBanner(c);
        if (tutorial && drag < 0) drawTutorial(c);
        if (screenFlash > 0) {
            p.setColor(screenFlashColor);
            p.setAlpha((int) (screenFlash * 110));
            c.drawRect(0, 0, W, H, p);
        }
        if (overlay != OV_NONE) drawOverlay(c);
    }

    private void drawFloaters(Canvas c) {
        for (int i = 0; i < flX.length; i++) {
            float s = flS[i] * W;
            float x = flX[i] * W, y = flY[i] * H;
            c.save();
            c.translate(x, y);
            c.rotate(flR[i]);
            if (flD[i] < 5) {
                p.setColor(th.blocks[1 + flD[i]]);
                p.setAlpha(34);
                r.set(-s / 2, -s / 2, s / 2, s / 2);
                c.drawRoundRect(r, s * 0.2f, s * 0.2f, p);
            } else {
                text.setTextSize(s * 1.3f);
                text.setColor(0xFFFFFFFF);
                text.setAlpha(26);
                c.drawText(String.valueOf(flD[i]), 0, s * 0.45f, text);
            }
            c.restore();
        }
    }

    private void drawHud(Canvas c) {
        // pause button
        roundButton(c, pauseBtn, 0xFFFFFFFF, 0.16f);
        p.setColor(0xFFFFFFFF);
        float bw = pauseBtn.width();
        r.set(pauseBtn.centerX() - bw * 0.17f, pauseBtn.centerY() - bw * 0.2f, pauseBtn.centerX() - bw * 0.06f, pauseBtn.centerY() + bw * 0.2f);
        c.drawRoundRect(r, bw * 0.04f, bw * 0.04f, p);
        r.offset(bw * 0.23f, 0);
        c.drawRoundRect(r, bw * 0.04f, bw * 0.04f, p);

        // refresh (rewarded) button
        boolean canRefresh = game.over == 0 && greyT < 0 && host.rewardedReady();
        roundButton(c, refreshBtn, canRefresh ? 0xFF4FDB86 : 0xFFFFFFFF, canRefresh ? 0.9f : 0.12f);
        stroke.setColor(0xFFFFFFFF);
        stroke.setAlpha(canRefresh ? 255 : 90);
        stroke.setStrokeWidth(bw * 0.08f);
        r.set(refreshBtn.centerX() - bw * 0.2f, refreshBtn.centerY() - bw * 0.2f, refreshBtn.centerX() + bw * 0.2f, refreshBtn.centerY() + bw * 0.2f);
        c.drawArc(r, 300, 290, false, stroke);
        p.setColor(0xFFFFFFFF);
        p.setAlpha(canRefresh ? 255 : 90);
        float ax = refreshBtn.centerX() + bw * 0.2f * (float) Math.cos(Math.toRadians(300)), ay = refreshBtn.centerY() + bw * 0.2f * (float) Math.sin(Math.toRadians(300));
        c.drawCircle(ax, ay, bw * 0.07f, p);
        if (canRefresh) adTag(c, refreshBtn.right - bw * 0.1f, refreshBtn.top + bw * 0.05f, bw * 0.32f);

        // secret badge
        if (game.rules.has(Rules.SECRET)) {
            float pulse = 0.5f + 0.5f * (float) Math.sin(time * 3);
            roundButton(c, secretBtn, Theme.mix(0xFF8E2DE2, 0xFFFF4FA3, pulse), 0.95f);
            text.setTextSize(bw * 0.55f);
            text.setColor(0xFFFFFFFF);
            c.drawText("?", secretBtn.centerX(), secretBtn.centerY() + bw * 0.2f, text);
            if (game.secretsFound > 0) {
                p.setColor(th.accent);
                c.drawCircle(secretBtn.right - bw * 0.08f, secretBtn.top + bw * 0.08f, bw * 0.17f, p);
                text.setTextSize(bw * 0.22f);
                text.setColor(0xFF1A0F3A);
                c.drawText(String.valueOf(game.secretsFound), secretBtn.right - bw * 0.08f, secretBtn.top + bw * 0.16f, text);
            }
        }

        // score
        float cx = W / 2f;
        String sc = String.valueOf((long) Math.round(shownScore));
        float ss = hudH * 0.42f;
        outlined(c, sc, cx, hudTop + hudH * 0.5f, ss, 0xFFFFFFFF);
        long best = Math.max(Prefs.best(), game.score);
        String bs = "♛ " + best;
        text.setTextSize(hudH * 0.15f);
        text.setColor(th.accent);
        c.drawText(bs, cx, hudTop + hudH * 0.72f, text);
        // streak flame
        if (game.streak >= 2) {
            float k = 1 + 0.08f * (float) Math.sin(time * 10);
            outlined(c, "🔥x" + game.streak, cx + hudH * 0.0f, hudTop + hudH * 0.95f, hudH * 0.16f * k, 0xFFFFB443);
        } else {
            // rule chips
            StringBuilder sb = new StringBuilder();
            if (game.rules.has(Rules.LIVING)) sb.append("🌱");
            if (game.rules.has(Rules.GRAVITY)) sb.append("⬇️");
            if (game.rules.has(Rules.BOMBS)) sb.append("💣");
            if (game.rules.has(Rules.BLITZ)) sb.append("⏱️");
            if (game.rules.has(Rules.THREE_D)) sb.append("🧊");
            if (sb.length() > 0) {
                text.setTextSize(hudH * 0.13f);
                text.setColor(0xFFFFFFFF);
                c.drawText(sb.toString(), cx, hudTop + hudH * 0.95f, text);
            }
        }

        // blitz bar
        if (game.rules.has(Rules.BLITZ)) {
            float k = Math.max(0, blitzLeft / blitzMax);
            float y = boardY - cell * 0.25f;
            r.set(boardX, y - cell * 0.08f, boardX + B, y + cell * 0.08f);
            p.setColor(0x44000000);
            c.drawRoundRect(r, cell * 0.08f, cell * 0.08f, p);
            r.right = boardX + B * k;
            p.setColor(Theme.mix(0xFFFF4D4D, 0xFF4FDB86, Math.min(1, k * 1.5f)));
            c.drawRoundRect(r, cell * 0.08f, cell * 0.08f, p);
        }
    }

    private void adTag(Canvas c, float cx, float cy, float w) {
        r.set(cx - w / 2, cy - w * 0.28f, cx + w / 2, cy + w * 0.28f);
        p.setColor(0xFFFFD23F);
        c.drawRoundRect(r, w * 0.2f, w * 0.2f, p);
        text.setTextSize(w * 0.38f);
        text.setColor(0xFF1A0F3A);
        c.drawText("AD", cx, cy + w * 0.14f, text);
    }

    private void roundButton(Canvas c, RectF b, int col, float alpha) {
        p.setColor(0x44000000);
        r.set(b.left, b.top + b.height() * 0.07f, b.right, b.bottom + b.height() * 0.07f);
        c.drawRoundRect(r, b.width() * 0.3f, b.width() * 0.3f, p);
        p.setColor(col);
        p.setAlpha((int) (255 * alpha));
        c.drawRoundRect(b, b.width() * 0.3f, b.width() * 0.3f, p);
    }

    private void outlined(Canvas c, String s, float x, float y, float size, int col) {
        textStroke.setTextSize(size);
        textStroke.setStrokeWidth(size * 0.15f);
        textStroke.setColor(0xFF1A0F3A);
        textStroke.setAlpha(255);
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

    private void drawBoard(Canvas c) {
        float d = depth();
        // plate
        float pad = cell * 0.18f;
        if (d > 0) {
            p.setColor(th.boardEdge);
            r.set(boardX - pad, boardY - pad + cell * 0.22f, boardX + B + pad, boardY + B + pad + cell * 0.22f);
            c.drawRoundRect(r, cell * 0.4f, cell * 0.4f, p);
        }
        p.setColor(0x55000000);
        r.set(boardX - pad, boardY - pad + cell * 0.1f, boardX + B + pad, boardY + B + pad + cell * 0.1f);
        c.drawRoundRect(r, cell * 0.4f, cell * 0.4f, p);
        p.setColor(th.board);
        r.set(boardX - pad, boardY - pad, boardX + B + pad, boardY + B + pad);
        c.drawRoundRect(r, cell * 0.4f, cell * 0.4f, p);

        boolean grey = greyT >= 0;
        // empty cells + preview glow
        int pcol = drag >= 0 && game.tray[drag] != null ? th.blocks[game.tray[drag].color] : 0;
        for (int i = 0; i < Game.CELLS; i++) {
            int bx = (i % 9) / 3, by = (i / 9) / 3;
            boolean alt = (bx + by) % 2 == 1;
            float x = cellX(i), y = cellY(i);
            p.setColor(alt ? th.cellAlt : th.cell);
            r.set(x + cell * 0.05f, y + cell * 0.05f, x + cell * 0.95f, y + cell * 0.95f);
            c.drawRoundRect(r, cell * 0.16f, cell * 0.16f, p);
        }
        // box separators
        stroke.setColor(Theme.alpha(0xFFFFFFFF, th.neon ? 0.35f : 0.18f));
        stroke.setStrokeWidth(cell * 0.05f);
        for (int k = 1; k < 3; k++) {
            float o = k * 3 * cell;
            c.drawLine(boardX + o, boardY + cell * 0.1f, boardX + o, boardY + B - cell * 0.1f, stroke);
            c.drawLine(boardX + cell * 0.1f, boardY + o, boardX + B - cell * 0.1f, boardY + o, stroke);
        }
        // flashes of blasted groups
        for (int g = 0; g < 27; g++) {
            if (groupFlash[g] <= 0) continue;
            p.setColor(0xFFFFFFFF);
            p.setAlpha((int) (groupFlash[g] * 120));
            groupRect(g);
            c.drawRoundRect(r, cell * 0.2f, cell * 0.2f, p);
        }
        // ghost piece
        if (drag >= 0 && valid) {
            Piece pc = game.tray[drag];
            for (int[] q : pc.cells) {
                float x = boardX + (gx + q[0]) * cell, y = boardY + (gy + q[1]) * cell;
                p.setColor(pcol);
                p.setAlpha(80 + (int) (30 * Math.sin(time * 8)));
                r.set(x + cell * 0.06f, y + cell * 0.06f, x + cell * 0.94f, y + cell * 0.94f);
                c.drawRoundRect(r, cell * 0.18f, cell * 0.18f, p);
            }
        }
        // blocks
        float lookX = drag >= 0 ? fingerX : W / 2 + (float) Math.sin(time * 0.7f) * W * 0.4f;
        float lookY = drag >= 0 ? fingerY : boardY + B * 1.2f;
        text.setTextSize(cell * 0.3f);
        for (int i = 0; i < Game.CELLS; i++) {
            int col = game.color[i];
            if (col == 0) continue;
            int row = i / 9;
            boolean greyed = grey && row < greyT * 9 * 1.0f / 1.0f;
            int drawCol = col;
            if (preview != null && preview[i] && drag >= 0) drawCol = game.tray[drag].color;
            float x = cellX(i), y = cellY(i) - fall[i] * cell;
            float sc = 1 + pop[i] * 0.18f;
            if (game.living[i] && !greyed) sc *= 1 + 0.03f * (float) Math.sin(time * 4 + i);
            c.save();
            c.scale(sc, sc, x + cell / 2, y + cell / 2);
            if (greyed) Blocks.draw(c, th, Game.STONE, x, y, cell, 0.85f, d, tiltX, tiltY);
            else Blocks.draw(c, th, drawCol, x, y, cell, 1f, d, tiltX, tiltY);
            float fcx = x + cell / 2 + Blocks.faceDx(cell, d, tiltX), fcy = y + cell / 2 + Blocks.faceDy(cell, d, tiltY);
            if (!greyed) {
                if (game.living[i]) Blocks.face(c, fcx, fcy + cell * 0.05f, cell, blinkT[i], lookX, lookY, 1f, game.streak > 0 || pop[i] > 0);
                if (game.bomb[i] > 0) Blocks.bomb(c, fcx, fcy, cell, game.bomb[i], time, 1f, text);
                if (col == Game.STONE) Blocks.stone(c, fcx, fcy, cell, 1f);
            }
            c.restore();
        }
        // preview: whole groups that would blast glow
        if (preview != null && drag >= 0) {
            float glow = 0.5f + 0.5f * (float) Math.sin(time * 10);
            for (int i = 0; i < Game.CELLS; i++) {
                if (!preview[i]) continue;
                float x = cellX(i), y = cellY(i);
                stroke.setColor(0xFFFFFFFF);
                stroke.setAlpha((int) (90 + 120 * glow));
                stroke.setStrokeWidth(cell * 0.06f);
                r.set(x + cell * 0.08f, y + cell * 0.08f, x + cell * 0.92f, y + cell * 0.92f);
                c.drawRoundRect(r, cell * 0.18f, cell * 0.18f, stroke);
            }
        }
        // dying (blasted) cells: flash white, spin and shrink
        for (int i = 0; i < Game.CELLS; i++) {
            if (dieColor[i] == 0 || dieT[i] < 0) continue;
            float k = dieT[i];
            float x = cellX(i), y = cellY(i);
            float sc = k < 0.25f ? 1 + k * 0.8f : Math.max(0, 1.2f - (k - 0.25f) * 1.6f);
            c.save();
            c.rotate(k * 120 * ((i % 2) * 2 - 1), x + cell / 2, y + cell / 2);
            c.scale(sc, sc, x + cell / 2, y + cell / 2);
            Blocks.draw(c, th, dieColor[i], x, y, cell, 1 - k * 0.5f, 0, 0, 0);
            p.setColor(0xFFFFFFFF);
            p.setAlpha((int) (255 * Math.max(0, 1 - k * 2.2f)));
            r.set(x + cell * 0.05f, y + cell * 0.05f, x + cell * 0.95f, y + cell * 0.95f);
            c.drawRoundRect(r, cell * 0.2f, cell * 0.2f, p);
            c.restore();
        }
    }

    private void groupRect(int g) {
        if (g < 9) r.set(boardX, boardY + g * cell, boardX + B, boardY + (g + 1) * cell);
        else if (g < 18) r.set(boardX + (g - 9) * cell, boardY, boardX + (g - 8) * cell, boardY + B);
        else {
            int b = g - 18;
            float x = boardX + (b % 3) * 3 * cell, y = boardY + (b / 3) * 3 * cell;
            r.set(x, y, x + 3 * cell, y + 3 * cell);
        }
    }

    private void drawPiece(Canvas c, Piece pc, float left, float top, float s, float alpha, float d) {
        for (int k = 0; k < pc.cells.length; k++) {
            float x = left + pc.cells[k][0] * s, y = top + pc.cells[k][1] * s;
            Blocks.draw(c, th, pc.color, x, y, s, alpha, d, tiltX, tiltY);
            float fcx = x + s / 2 + Blocks.faceDx(s, d, tiltX), fcy = y + s / 2 + Blocks.faceDy(s, d, tiltY);
            if (k == pc.livingAt) Blocks.face(c, fcx, fcy + s * 0.05f, s, 0, fingerX, fingerY - s * 3, alpha, true);
            if (k == pc.bombAt) {
                text.setTextSize(s * 0.3f);
                Blocks.bomb(c, fcx, fcy, s, Game.BOMB_TIMER, time, alpha, text);
            }
        }
    }

    private void drawTray(Canvas c) {
        // tray plate
        p.setColor(0x22FFFFFF);
        r.set(boardX - cell * 0.18f, trayTop, boardX + B + cell * 0.18f, trayBottom);
        c.drawRoundRect(r, cell * 0.5f, cell * 0.5f, p);
        for (int s = 0; s < 3; s++) {
            Piece pc = game.tray[s];
            if (pc == null || s == drag) continue;
            float ts = traySize(pc);
            float k = Math.max(0, trayAnim[s]);
            float sc = k < 1 ? overshoot(k) : 1;
            float cx = slotCx(s), cy = slotCy();
            if (back == s) {
                float e = 1 - (1 - backT) * (1 - backT);
                cx = backX + (cx - backX) * e;
                cy = backY + (cy - backY) * e;
            }
            float idle = (float) Math.sin(time * 2 + s) * cell * 0.04f;
            c.save();
            c.translate(cx, cy + idle);
            c.scale(sc, sc);
            float alpha = fits[s] || greyT >= 0 ? 1f : 0.35f;
            drawPiece(c, pc, -pc.w * ts / 2, -pc.h * ts / 2, ts, alpha, depth() * 0.8f);
            c.restore();
        }
    }

    private static float overshoot(float k) {
        float s = 1.7f;
        k -= 1;
        return k * k * ((s + 1) * k + s) + 1;
    }

    private void drawDragged(Canvas c) {
        if (drag < 0) return;
        Piece pc = game.tray[drag];
        if (pc == null) return;
        float ts = traySize(pc);
        float s = ts + (cell - ts) * dragScale;
        float cx = fingerX, cy = pieceCenterY(pc, s);
        float d = depth() > 0 ? 0.24f : 0;
        drawPiece(c, pc, cx - pc.w * s / 2, cy - pc.h * s / 2, s, 0.95f, d);
    }

    private float pieceCenterY(Piece pc, float s) {
        return fingerY - pc.h * s / 2 - cell * 1.1f;
    }

    private void drawCheer(Canvas c) {
        if (cheerT < 0) return;
        float k = cheerT;
        float in = k < 0.3f ? overshoot(k / 0.3f) : (k > 1.6f ? 1 - (k - 1.6f) / 0.4f : 1);
        float size = cell * 2.3f;
        float x = W * 0.16f, y = H + size * 0.2f - in * size * 1.3f;
        Mascot.draw(c, cheerDigit, x, y, size, time, cheerMood, 1f, 1f);
        // speech bubble
        if (k > 0.2f && cheerText != null) {
            float ts = fit(cheerText, cell * 0.55f, W * 0.5f);
            text.setTextSize(ts);
            float tw = text.measureText(cheerText);
            float bx = x + size * 0.35f, by = y - size * 0.75f;
            r.set(bx, by - ts * 1.1f, bx + tw + ts * 1.2f, by + ts * 0.55f);
            p.setColor(0xFFFFFFFF);
            c.drawRoundRect(r, ts * 0.6f, ts * 0.6f, p);
            text.setColor(0xFF1A0F3A);
            c.drawText(cheerText, r.centerX(), by + ts * 0.05f, text);
        }
    }

    private void drawBanner(Canvas c) {
        if (bannerT < 0) return;
        float k = bannerT;
        float in = k < 0.35f ? overshoot(k / 0.35f) : (k > 2.6f ? Math.max(0, 1 - (k - 2.6f) / 0.4f) : 1);
        float cx = W / 2, cy = boardY + B * 0.32f;
        float bw = B * 0.96f, bh = cell * 2.4f;
        c.save();
        c.scale(in, in, cx, cy);
        p.setColor(0x66000000);
        r.set(cx - bw / 2, cy - bh / 2 + cell * 0.12f, cx + bw / 2, cy + bh / 2 + cell * 0.12f);
        c.drawRoundRect(r, cell * 0.5f, cell * 0.5f, p);
        p.setColor(bannerColor);
        r.set(cx - bw / 2, cy - bh / 2, cx + bw / 2, cy + bh / 2);
        c.drawRoundRect(r, cell * 0.5f, cell * 0.5f, p);
        outlined(c, bannerTitle, cx, cy - bh * 0.08f, fit(bannerTitle, cell * 0.62f, bw * 0.9f), 0xFFFFFFFF);
        if (bannerText != null) {
            text.setTextSize(fit(bannerText, cell * 0.4f, bw * 0.9f));
            text.setColor(0xFFFFF4C2);
            c.drawText(bannerText, cx, cy + bh * 0.3f, text);
        }
        c.restore();
    }

    private void drawTutorial(Canvas c) {
        Piece pc = null;
        int s = 0;
        for (int k = 0; k < 3; k++) if (game.tray[k] != null) { pc = game.tray[k]; s = k; break; }
        if (pc == null) return;
        float k = (time % 2.4f) / 2.4f;
        float e = k < 0.15f ? 0 : Math.min(1, (k - 0.15f) / 0.6f);
        e = e * e * (3 - 2 * e);
        float sx = slotCx(s), sy = slotCy();
        float tx = boardX + B / 2, ty = boardY + B / 2;
        float x = sx + (tx - sx) * e, y = sy + (ty - sy) * e;
        float a = k > 0.85f ? (1 - k) / 0.15f : 1;
        float ps = traySize(pc) + (cell - traySize(pc)) * e;
        c.save();
        drawPiece(c, pc, x - pc.w * ps / 2, y - cell * 0.9f * e - pc.h * ps / 2, ps, 0.55f * a, 0);
        c.restore();
        // touch point
        float ring = (time * 2) % 1f;
        stroke.setColor(0xFFFFFFFF);
        stroke.setAlpha((int) (200 * a * (1 - ring)));
        stroke.setStrokeWidth(cell * 0.06f);
        c.drawCircle(x, y + cell * 0.5f, cell * (0.3f + 0.4f * ring), stroke);
        p.setColor(0xFFFFFFFF);
        p.setAlpha((int) (220 * a));
        c.drawCircle(x, y + cell * 0.5f, cell * 0.24f, p);
        String hint = getContext().getString(R.string.how_to);
        float ts = fit(hint, cell * 0.42f, B * 0.95f);
        p.setColor(0xCC1A0F3A);
        r.set(boardX, boardY + B * 0.06f, boardX + B, boardY + B * 0.06f + ts * 2f);
        c.drawRoundRect(r, ts * 0.6f, ts * 0.6f, p);
        text.setTextSize(ts);
        text.setColor(0xFFFFFFFF);
        c.drawText(hint, W / 2, r.centerY() + ts * 0.35f, text);
    }

    // ------------------------------------------------------------------ overlays

    private void buildButtons() {
        buttons.clear();
        Context ctx = getContext();
        if (overlay == OV_PAUSE) {
            buttons.add(new Btn(ctx.getString(R.string.resume), 0xFF4FDB86, false, this::resume));
            buttons.add(new Btn(ctx.getString(R.string.restart), 0xFFFFA63D, false, () -> {
                Audio.get().duck(1f);
                host.onPlayAgain();
            }));
            buttons.add(new Btn(ctx.getString(R.string.menu), 0xFF6C7BFF, false, host::onMenu));
        } else if (overlay == OV_OVER) {
            if (game.revives == 0 && host.rewardedReady())
                buttons.add(new Btn(ctx.getString(R.string.revive), 0xFFFF4FA3, true, host::onRevive));
            buttons.add(new Btn(ctx.getString(R.string.play_again), 0xFF4FDB86, false, host::onPlayAgain));
            buttons.add(new Btn(ctx.getString(R.string.menu), 0xFF6C7BFF, false, host::onMenu));
        }
        float bw = Math.min(W * 0.72f, B * 0.8f), bh = cell * 1.15f, gap = cell * 0.35f;
        float total = buttons.size() * bh + (buttons.size() - 1) * gap;
        float top = overlay == OV_OVER ? H * 0.58f : H * 0.5f - total / 2 + cell;
        for (Btn b : buttons) {
            b.r.set(W / 2 - bw / 2, top, W / 2 + bw / 2, top + bh);
            top += bh + gap;
        }
    }

    private void drawOverlay(Canvas c) {
        float k = overlayT;
        p.setColor(0xFF0B0620);
        p.setAlpha((int) (200 * k));
        c.drawRect(0, 0, W, H, p);
        float slide = (1 - overshoot(Math.min(1, k))) * H * 0.1f;
        c.save();
        c.translate(0, slide);
        Context ctx = getContext();
        if (overlay == OV_PAUSE) {
            outlined(c, ctx.getString(R.string.paused), W / 2, H * 0.3f, fit(ctx.getString(R.string.paused), cell * 1.1f, W * 0.9f), 0xFFFFFFFF);
            for (int d = 1; d <= 3; d++) Mascot.draw(c, d + 2, W / 2 + (d - 2) * cell * 1.8f, H * 0.3f - cell * 2.6f, cell * 1.6f, time, Mascot.WINK, 0.3f, k);
        } else {
            String title = ctx.getString(game.over == Game.OVER_BOMB ? R.string.boom : R.string.no_space);
            outlined(c, title, W / 2, H * 0.2f, fit(title, cell * 0.9f, W * 0.9f), game.over == Game.OVER_BOMB ? 0xFFFF6B6B : 0xFFFFFFFF);
            text.setTextSize(cell * 0.45f);
            text.setColor(0xFFD9D2FF);
            c.drawText(ctx.getString(R.string.score), W / 2, H * 0.28f, text);
            outlined(c, String.valueOf((long) Math.round(shownScore)), W / 2, H * 0.36f, cell * 1.4f, 0xFFFFFFFF);
            if (newBest) {
                float pulse = 1 + 0.06f * (float) Math.sin(time * 6);
                String nb = ctx.getString(R.string.new_best);
                outlined(c, nb, W / 2, H * 0.43f, fit(nb, cell * 0.7f, W * 0.85f) * pulse, th.accent);
            } else {
                text.setTextSize(cell * 0.45f);
                text.setColor(th.accent);
                c.drawText("♛ " + ctx.getString(R.string.best) + " " + Prefs.best(), W / 2, H * 0.43f, text);
            }
            String st = ctx.getString(R.string.stats_line, game.linesCleared, game.bestCombo);
            if (game.rules.has(Rules.SECRET)) st += "  •  " + ctx.getString(R.string.secrets_found, game.secretsFound);
            text.setTextSize(fit(st, cell * 0.36f, W * 0.9f));
            text.setColor(0xFFBFB6F0);
            c.drawText(st, W / 2, H * 0.49f, text);
            Mascot.draw(c, newBest ? 7 : 4, W * 0.84f, H * 0.12f, cell * 1.7f, time, newBest ? Mascot.HAPPY : Mascot.SAD, newBest ? 1 : 0.15f, k);
            if (newBest) Mascot.draw(c, 1, W * 0.16f, H * 0.12f, cell * 1.7f, time + 0.4f, Mascot.WOW, 1, k);
        }
        for (Btn b : buttons) {
            float press = b == pressed ? 0.95f : 1;
            c.save();
            c.scale(press, press, b.r.centerX(), b.r.centerY());
            p.setColor(Theme.shade(b.color, 0.55f));
            r.set(b.r.left, b.r.top + cell * 0.12f, b.r.right, b.r.bottom + cell * 0.12f);
            c.drawRoundRect(r, b.r.height() / 2, b.r.height() / 2, p);
            p.setColor(b.color);
            c.drawRoundRect(b.r, b.r.height() / 2, b.r.height() / 2, p);
            p.setColor(0x40FFFFFF);
            r.set(b.r.left + cell * 0.3f, b.r.top + b.r.height() * 0.1f, b.r.right - cell * 0.3f, b.r.top + b.r.height() * 0.42f);
            c.drawRoundRect(r, r.height() / 2, r.height() / 2, p);
            String label = b.ad ? "▶ " + b.label : b.label;
            outlined(c, label, b.r.centerX(), b.r.centerY() + cell * 0.17f, fit(label, cell * 0.48f, b.r.width() * 0.8f), 0xFFFFFFFF);
            if (b.ad) adTag(c, b.r.right - cell * 0.2f, b.r.top + cell * 0.05f, cell * 0.7f);
            c.restore();
        }
        c.restore();
    }

    private void startGameOver() {
        drag = -1;
        overDelay = game.over == Game.OVER_BOMB ? 1.0f : 0.5f;
        Haptics.buzz(120, 200);
    }

    private void showOver() {
        overlay = OV_OVER;
        overlayT = 0;
        if (!overReported) {
            overReported = true;
            newBest = Prefs.submit(game.score);
            host.onGameOver(game, newBest);
            if (newBest && game.score > 0) {
                fx.confetti(W, H, 120, th.blocks);
                Audio.get().play(Synth.S_BEST);
            }
        }
        Audio.get().duck(0.5f);
        buildButtons();
    }

    // ------------------------------------------------------------------ input

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (game == null) return true;
        float x = e.getX(), y = e.getY();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (overlay != OV_NONE) {
                    pressed = hitButton(x, y);
                    return true;
                }
                if (greyT >= 0 || overDelay >= 0) return true;
                if (grow(pauseBtn).contains(x, y)) { Audio.get().play(Synth.S_CLICK); pause(); return true; }
                if (grow(refreshBtn).contains(x, y)) {
                    if (game.over == 0 && host.rewardedReady()) { Audio.get().play(Synth.S_CLICK); host.onRefresh(); }
                    return true;
                }
                if (game.rules.has(Rules.SECRET) && grow(secretBtn).contains(x, y)) {
                    Audio.get().play(Synth.S_CLICK);
                    showBanner(getContext().getString(R.string.secret_title_hidden), getContext().getString(R.string.secret_hint), 0xFF8E2DE2);
                    return true;
                }
                if (y > trayTop - cell * 0.8f) {
                    int s = Math.max(0, Math.min(2, (int) (x / slotW)));
                    if (game.tray[s] != null && game.over == 0) {
                        drag = s;
                        back = -1;
                        dragScale = 0;
                        fingerX = x;
                        fingerY = y;
                        updateTarget();
                        Audio.get().play(Synth.S_PICK);
                        Haptics.buzz(8, 60);
                    }
                }
                return true;
            case MotionEvent.ACTION_MOVE:
                if (drag >= 0) {
                    fingerX = x;
                    fingerY = y;
                    int ogx = gx, ogy = gy;
                    boolean ov = valid;
                    updateTarget();
                    if (valid && (gx != ogx || gy != ogy || !ov)) Haptics.buzz(4, 30);
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (overlay != OV_NONE) {
                    Btn b = hitButton(x, y);
                    if (b != null && b == pressed) {
                        Audio.get().play(Synth.S_CLICK);
                        b.action.run();
                    }
                    pressed = null;
                    return true;
                }
                if (drag >= 0) drop();
                return true;
            case MotionEvent.ACTION_CANCEL:
                if (drag >= 0) { returnPiece(); }
                pressed = null;
                return true;
        }
        return true;
    }

    private RectF grow(RectF b) {
        RectF g = new RectF(b);
        g.inset(-cell * 0.25f, -cell * 0.25f);
        return g;
    }

    private Btn hitButton(float x, float y) {
        for (Btn b : buttons) if (b.r.contains(x, y)) return b;
        return null;
    }

    private void updateTarget() {
        Piece pc = game.tray[drag];
        float s = cell;
        float left = fingerX - pc.w * s / 2, top = pieceCenterY(pc, s) - pc.h * s / 2;
        float fxg = (left - boardX) / cell, fyg = (top - boardY) / cell;
        valid = false;
        float bestD = 0.8f;
        int[] xs = {(int) Math.floor(fxg), (int) Math.ceil(fxg)};
        int[] ys = {(int) Math.floor(fyg), (int) Math.ceil(fyg)};
        for (int ix : xs)
            for (int iy : ys) {
                if (!game.canPlace(pc, ix, iy)) continue;
                float dd = (float) Math.hypot(ix - fxg, iy - fyg);
                if (dd < bestD) { bestD = dd; gx = ix; gy = iy; valid = true; }
            }
        preview = valid ? game.previewClears(pc, gx, gy) : null;
    }

    private void returnPiece() {
        back = drag;
        backX = fingerX;
        backY = fingerY - cell;
        backT = 0;
        drag = -1;
        preview = null;
    }

    private void drop() {
        int s = drag;
        Piece pc = game.tray[s];
        if (!valid || pc == null) {
            Audio.get().play(Synth.S_BACK);
            returnPiece();
            return;
        }
        Game.Move m = game.place(s, gx, gy);
        drag = -1;
        preview = null;
        if (m == null) { returnPiece(); return; }
        if (tutorial) { tutorial = false; Prefs.setTutorialDone(); }
        onMove(m, pc, gx, gy);
    }

    // ------------------------------------------------------------------ move feedback

    private void killCell(int i, int col, float delay) {
        dieColor[i] = col;
        dieT[i] = -delay;
        float cx = cellX(i) + cell / 2, cy = cellY(i) + cell / 2;
        fx.burst(cx, cy, cell, th.blocks[Math.max(1, Math.min(8, col))], 1);
    }

    private void onMove(Game.Move m, Piece pc, int ox, int oy) {
        Context ctx = getContext();
        float dropCx = boardX + (ox + pc.w / 2f) * cell, dropCy = boardY + (oy + pc.h / 2f) * cell;
        for (int[] q : pc.cells) pop[Game.idx(ox + q[0], oy + q[1])] = 1;
        Audio.get().play(Synth.S_PLACE, 1f, 0.95f + rnd.nextFloat() * 0.1f);
        Haptics.buzz(12, 90);
        resetBlitz();

        if (m.groups > 0) {
            for (int i = 0; i < Game.CELLS; i++) {
                if (m.blasted[i] == 0) continue;
                float dist = (float) Math.hypot(cellX(i) + cell / 2 - dropCx, cellY(i) + cell / 2 - dropCy) / cell;
                killCell(i, m.blasted[i], dist * 0.03f);
            }
            for (int g = 0; g < 9; g++) {
                if ((m.rowsMask & (1 << g)) != 0) groupFlash[g] = 1;
                if ((m.colsMask & (1 << g)) != 0) groupFlash[9 + g] = 1;
                if ((m.boxesMask & (1 << g)) != 0) groupFlash[18 + g] = 1;
            }
            for (int i = 0; i < Game.CELLS; i++) if (m.fell[i] > 0) { fall[i] = m.fell[i]; fallV[i] = 0; }
            float power = m.groups + m.chain * 0.5f;
            shake = Math.max(shake, Math.min(1f, 0.25f + 0.2f * power));
            if (m.groups >= 2) { screenFlash = 0.6f; screenFlashColor = th.blocks[pc.color]; }
            Audio.get().play(Synth.S_BLAST, 1f, Math.min(1.6f, 1f + 0.07f * (m.streak - 1)));
            if (m.groups >= 2) Audio.get().play(Synth.S_COMBO, 0.9f, Math.min(1.5f, 0.9f + 0.1f * m.groups));
            Haptics.combo(m.groups);
            fx.ring(dropCx, dropCy, cell * (2 + m.groups), 0xFFFFFFFF, 0.5f);
            fx.text("+" + m.points, dropCx, dropCy, cell * 0.8f, 0xFFFFFFFF, 1.1f);
            if (m.groups >= 2) {
                String cs = ctx.getString(R.string.combo, m.groups);
                fx.text(cs, W / 2, boardY + B * 0.45f, fit(cs, cell * 1.1f, B), th.blocks[pc.color], 1.3f);
            }
            if (m.streak >= 3 && m.groups < 2) {
                String st = ctx.getString(R.string.streak, m.streak);
                fx.text(st, W / 2, boardY + B * 0.55f, fit(st, cell * 0.8f, B), 0xFFFFB443, 1.1f);
            }
            int praise = m.groups >= 4 ? R.string.praise_4 : m.groups == 3 ? R.string.praise_3 : m.groups == 2 ? R.string.praise_2
                    : m.streak >= 3 ? R.string.praise_streak : 0;
            if (praise != 0) cheer(ctx.getString(praise), m.groups >= 3 ? Mascot.WOW : Mascot.HAPPY);
            if (m.chain > 1) {
                String ch = ctx.getString(R.string.chain, m.chain);
                fx.text(ch, W / 2, boardY + B * 0.62f, fit(ch, cell * 0.8f, B), 0xFF35C4F2, 1.3f);
            }
        }
        if (m.bombsBlown > 0) {
            for (int i = 0; i < Game.CELLS; i++) if (m.exploded[i]) fx.ring(cellX(i) + cell / 2, cellY(i) + cell / 2, cell * 1.5f, 0xFFFFB443, 0.45f);
            Audio.get().play(Synth.S_BOMB);
            shake = 1;
            screenFlash = 0.8f;
            screenFlashColor = 0xFFFFB443;
        }
        if (m.perfect) {
            String pf = ctx.getString(R.string.perfect);
            fx.text(pf, W / 2, boardY + B * 0.35f, fit(pf, cell * 1.0f, B), th.accent, 2f);
            fx.confetti(W, H, 90, th.blocks);
            Audio.get().play(Synth.S_PERFECT);
            cheer(ctx.getString(R.string.praise_4), Mascot.WOW);
        }
        if (m.secretFound >= 0) {
            showBanner(ctx.getString(R.string.secret_found), ctx.getString(secretName(m.secretFound)) + "  +" + Game.SECRET_BONUS, 0xFF8E2DE2);
            fx.stars(W / 2, boardY + B * 0.32f, B * 0.5f, 26, th.accent);
            Audio.get().play(Synth.S_SECRET);
        }
        if (m.grown >= 0) {
            pop[m.grown] = 1;
            fx.stars(cellX(m.grown) + cell / 2, cellY(m.grown) + cell / 2, cell * 2, 6, 0xFF5BE07A);
            Audio.get().play(Synth.S_GROW, 0.8f, 1f);
        }
        if (m.newTray) for (int s = 0; s < 3; s++) trayAnim[s] = -0.12f * s;
        if (m.detonated >= 0) {
            float cx = cellX(m.detonated) + cell / 2, cy = cellY(m.detonated) + cell / 2;
            fx.ring(cx, cy, cell * 6, 0xFFFF6B3D, 0.8f);
            fx.burst(cx, cy, cell * 2, 0xFFFF6B3D, 4);
            fx.stars(cx, cy, cell * 4, 20, 0xFFFFD23F);
            Audio.get().play(Synth.S_BOMB);
            shake = 1.5f;
            screenFlash = 1f;
            screenFlashColor = 0xFFFF6B3D;
        }
        updateFits();
        if (game.over != 0) startGameOver();
    }

    private void updateFits() {
        for (int s = 0; s < 3; s++) fits[s] = game.fitsAnywhere(game.tray[s]);
    }

    private void cheer(String s, int mood) {
        cheerText = s;
        cheerMood = mood;
        cheerDigit = 1 + rnd.nextInt(9);
        cheerT = 0;
    }

    private void showBanner(String title, String body, int col) {
        bannerTitle = title;
        bannerText = body;
        bannerColor = col;
        bannerT = 0;
    }

    public static int secretName(int s) {
        switch (s) {
            case Game.SR_CENTER: return R.string.sr_center;
            case Game.SR_CROSS: return R.string.sr_cross;
            case Game.SR_CORNER: return R.string.sr_corner;
            case Game.SR_PERFECT: return R.string.sr_perfect;
            case Game.SR_TRIPLE: return R.string.sr_triple;
            case Game.SR_EDGE: return R.string.sr_edge;
            default: return R.string.sr_color;
        }
    }
}
