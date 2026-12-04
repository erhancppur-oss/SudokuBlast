package com.maximasoft.sudokublast.audio;

import java.util.Random;

/** All music and sound effects are synthesised at runtime (no audio files). */
public final class Synth {
    public static final int SR = 22050;

    public static final int M_MENU = 0, M_GAME = 1;
    public static final int MOODS = 2;

    public static final int S_PICK = 0, S_PLACE = 1, S_BLAST = 2, S_COMBO = 3, S_SECRET = 4, S_BOMB = 5,
            S_OVER = 6, S_CLICK = 7, S_TICK = 8, S_BEST = 9, S_GROW = 10, S_STONE = 11, S_BACK = 12, S_PERFECT = 13;
    public static final int SOUNDS = 14;

    static double midi(double n) { return 440 * Math.pow(2, (n - 69) / 12.0); }

    // ------------------------------------------------------------------ instruments (add into looping buffers)

    static void pluck(float[] b, int start, double f, float dur, float vel) {
        int n = (int) (dur * SR);
        double ph = 0, inc = f / SR;
        float env = vel, dec = (float) Math.pow(0.001, 1.0 / n);
        for (int i = 0; i < n; i++) {
            float a = i < 60 ? i / 60f : 1;
            double s = Math.sin(ph * 2 * Math.PI) + 0.35 * Math.sin(ph * 4 * Math.PI) * env / vel + 0.12 * Math.sin(ph * 6 * Math.PI);
            b[(start + i) % b.length] += (float) (s * env * a * 0.5);
            env *= dec;
            ph += inc;
        }
    }

    static void bell(float[] b, int start, double f, float dur, float vel) {
        int n = (int) (dur * SR);
        double ph = 0, ph2 = 0;
        float env = vel, dec = (float) Math.pow(0.0005, 1.0 / n);
        for (int i = 0; i < n; i++) {
            float a = i < 40 ? i / 40f : 1;
            double mod = Math.sin(ph2 * 2 * Math.PI) * 1.8 * env / vel;
            b[(start + i) % b.length] += (float) (Math.sin(ph * 2 * Math.PI + mod) * env * a * 0.4);
            env *= dec;
            ph += f / SR;
            ph2 += f * 3.5 / SR;
        }
    }

    static void pad(float[] b, int start, double f, float dur, float vel) {
        int n = (int) (dur * SR);
        double p1 = 0, p2 = 0, p3 = 0;
        for (int i = 0; i < n; i++) {
            float t = i / (float) n;
            float env = Math.min(1, t * 5) * Math.min(1, (1 - t) * 4) * vel;
            double s = Math.sin(p1 * 2 * Math.PI) + Math.sin(p2 * 2 * Math.PI) * 0.7 + Math.sin(p3 * 2 * Math.PI) * 0.25;
            b[(start + i) % b.length] += (float) (s * env * 0.18);
            p1 += f / SR; p2 += f * 1.004 / SR; p3 += f * 2.002 / SR;
        }
    }

    static void bass(float[] b, int start, double f, float dur, float vel) {
        int n = (int) (dur * SR);
        double ph = 0;
        for (int i = 0; i < n; i++) {
            float t = i / (float) n;
            float env = Math.min(1, i / 80f) * (1 - t) * vel;
            double s = Math.sin(ph * 2 * Math.PI) + 0.25 * Math.sin(ph * 4 * Math.PI);
            b[(start + i) % b.length] += (float) (s * env * 0.55);
            ph += f / SR;
        }
    }

    static void kick(float[] b, int start, float vel) {
        int n = (int) (0.22 * SR);
        double ph = 0;
        for (int i = 0; i < n; i++) {
            float t = i / (float) n;
            double f = 45 + 110 * Math.pow(1 - t, 4);
            b[(start + i) % b.length] += (float) (Math.sin(ph * 2 * Math.PI) * (1 - t) * (1 - t) * vel * 0.9);
            ph += f / SR;
        }
    }

    static void hat(float[] b, int start, float vel, Random r, float len) {
        int n = (int) (len * SR);
        float last = 0;
        for (int i = 0; i < n; i++) {
            float w = r.nextFloat() * 2 - 1;
            float hp = w - last;
            last = w;
            float env = (float) Math.pow(1 - i / (float) n, 3);
            b[(start + i) % b.length] += hp * env * vel * 0.18f;
        }
    }

    static void clap(float[] b, int start, float vel, Random r) {
        int n = (int) (0.16 * SR);
        for (int i = 0; i < n; i++) {
            float t = i / (float) n;
            float burst = (i % 700 < 350 && i < 2100) ? 1 : 0.6f;
            b[(start + i) % b.length] += (r.nextFloat() * 2 - 1) * (1 - t) * (1 - t) * burst * vel * 0.3f;
        }
    }

    static void echo(float[] b, int delay, float fb) {
        float[] o = b.clone();
        for (int pass = 0; pass < 2; pass++)
            for (int i = 0; i < b.length; i++) o[i] += o[(i - delay + b.length) % b.length] * fb;
        System.arraycopy(o, 0, b, 0, b.length);
    }

    // ------------------------------------------------------------------ music

    private static final int[][] PROG = {{0, 4, 7}, {-3, 0, 4}, {-7, -3, 0}, {-5, -1, 2}}; // I vi IV V (in C)
    private static final int[] PENTA = {0, 2, 4, 7, 9, 12, 14, 16};

    public static short[] music(int mood) {
        Random r = new Random(mood == M_GAME ? 911 : 77);
        double bpm = mood == M_GAME ? 118 : 92;
        int beat = (int) (SR * 60 / bpm);
        int bars = 8;
        float[] b = new float[beat * 4 * bars];
        int root = 60; // C4
        // melody motif (2 bars of eighths) reused with variation
        int[] motif = new int[16];
        for (int i = 0; i < 16; i++) motif[i] = r.nextFloat() < 0.28f ? -1 : PENTA[r.nextInt(PENTA.length)];
        for (int bar = 0; bar < bars; bar++) {
            int[] ch = PROG[bar % 4];
            int s = bar * beat * 4;
            if (mood == M_GAME) {
                for (int q = 0; q < 4; q++) {
                    int t = s + q * beat;
                    kick(b, t, q % 2 == 0 ? 1f : 0.7f);
                    if (q % 2 == 1) clap(b, t, 0.8f, r);
                    hat(b, t + beat / 2, 0.8f, r, 0.05f);
                    hat(b, t, 0.4f, r, 0.03f);
                    bass(b, t, midi(root - 24 + ch[0]), 0.42f * beat * 2 / SR, 0.9f);
                    bass(b, t + beat / 2, midi(root - 12 + ch[0]), 0.2f * beat * 2 / SR, 0.45f);
                }
                for (int k = 0; k < 8; k++) { // chord arpeggio
                    int n = ch[k % 3] + (k >= 4 ? 12 : 0);
                    pluck(b, s + k * beat / 2, midi(root + n), 0.35f, 0.32f);
                }
                if (bar >= 2) {
                    for (int k = 0; k < 8; k++) {
                        int m = motif[(bar % 2) * 8 + k];
                        if (m < 0) continue;
                        if (bar >= 6 && k % 2 == 1) m += 2;
                        bell(b, s + k * beat / 2, midi(root + 12 + m), 0.5f, 0.42f);
                    }
                }
            } else {
                for (int n : ch) pad(b, s, midi(root - 12 + n), (beat * 4f) / SR + 0.15f, 0.8f);
                bass(b, s, midi(root - 24 + ch[0]), beat * 3.5f / SR, 0.5f);
                for (int k = 0; k < 8; k++) {
                    int m = motif[(bar % 2) * 8 + k];
                    if (k % 2 == 1 && m >= 0) bell(b, s + k * beat / 2, midi(root + 12 + m), 0.9f, 0.28f);
                    else if (k % 2 == 0) pluck(b, s + k * beat / 2, midi(root + ch[(k / 2) % 3] + 12), 0.6f, 0.16f);
                    hat(b, s + k * beat / 2, 0.25f, r, 0.04f);
                }
            }
        }
        echo(b, beat * 3 / 4, 0.22f);
        return toPcm(b, mood == M_GAME ? 0.55f : 0.6f);
    }

    // ------------------------------------------------------------------ effects

    public static short[] sound(int id) {
        Random r = new Random(id * 31L);
        float[] b;
        switch (id) {
            case S_PICK: b = new float[(int) (0.12 * SR)]; sweep(b, 500, 900, 0.5f, true); break;
            case S_PLACE: {
                b = new float[(int) (0.16 * SR)];
                kick(b, 0, 0.5f);
                pluckOnce(b, 0, midi(76), 0.12f, 0.45f);
                break;
            }
            case S_BLAST: {
                b = new float[(int) (0.6 * SR)];
                noise(b, 0, 0.35f, 0.8f, r, true);
                int[] arp = {72, 76, 79, 84};
                for (int k = 0; k < 4; k++) bellOnce(b, k * SR / 22, midi(arp[k]), 0.4f, 0.4f);
                break;
            }
            case S_COMBO: {
                b = new float[(int) (0.9 * SR)];
                int[] arp = {72, 76, 79, 84, 88, 91};
                for (int k = 0; k < 6; k++) bellOnce(b, k * SR / 18, midi(arp[k]), 0.5f, 0.45f);
                noise(b, 0, 0.3f, 0.5f, r, true);
                break;
            }
            case S_SECRET: {
                b = new float[(int) (1.3 * SR)];
                int[] arp = {79, 83, 86, 91, 95, 98};
                for (int k = 0; k < 6; k++) bellOnce(b, k * SR / 12, midi(arp[k]), 0.7f, 0.4f);
                break;
            }
            case S_BOMB: {
                b = new float[(int) (0.9 * SR)];
                kickOnce(b, 0, 1f, 30);
                noise(b, 0, 0.8f, 1f, r, false);
                break;
            }
            case S_OVER: {
                b = new float[(int) (1.4 * SR)];
                int[] d = {72, 67, 64, 60};
                for (int k = 0; k < 4; k++) pluckOnce(b, k * SR / 4, midi(d[k]), 0.5f, 0.5f);
                break;
            }
            case S_CLICK: b = new float[(int) (0.06 * SR)]; pluckOnce(b, 0, midi(84), 0.05f, 0.35f); break;
            case S_TICK: b = new float[(int) (0.06 * SR)]; pluckOnce(b, 0, midi(96), 0.04f, 0.25f); break;
            case S_BEST: {
                b = new float[(int) (1.6 * SR)];
                int[] arp = {72, 76, 79, 84, 79, 84, 88};
                for (int k = 0; k < arp.length; k++) bellOnce(b, k * SR / 9, midi(arp[k]), 0.6f, 0.4f);
                break;
            }
            case S_GROW: b = new float[(int) (0.3 * SR)]; sweep(b, 300, 1200, 0.35f, false); break;
            case S_STONE: {
                b = new float[(int) (0.3 * SR)];
                kickOnce(b, 0, 0.8f, 60);
                noise(b, 0, 0.12f, 0.4f, r, false);
                break;
            }
            case S_BACK: b = new float[(int) (0.15 * SR)]; sweep(b, 500, 250, 0.35f, true); break;
            default: { // S_PERFECT
                b = new float[(int) (2.0 * SR)];
                int[] arp = {60, 64, 67, 72, 76, 79, 84, 88, 91, 96};
                for (int k = 0; k < arp.length; k++) bellOnce(b, k * SR / 14, midi(arp[k]), 0.8f, 0.35f);
                noise(b, 0, 0.6f, 0.4f, r, true);
                break;
            }
        }
        return toPcm(b, 0.9f);
    }

    private static void pluckOnce(float[] b, int start, double f, float dur, float vel) {
        float[] t = new float[(int) (dur * SR)];
        pluck(t, 0, f, dur, vel);
        for (int i = 0; i < t.length && start + i < b.length; i++) b[start + i] += t[i];
    }

    private static void bellOnce(float[] b, int start, double f, float dur, float vel) {
        float[] t = new float[(int) (dur * SR)];
        bell(t, 0, f, dur, vel);
        for (int i = 0; i < t.length && start + i < b.length; i++) b[start + i] += t[i];
    }

    private static void kickOnce(float[] b, int start, float vel, double low) {
        int n = Math.min(b.length - start, (int) (0.35 * SR));
        double ph = 0;
        for (int i = 0; i < n; i++) {
            float t = i / (float) n;
            double f = low + 140 * Math.pow(1 - t, 5);
            b[start + i] += (float) (Math.sin(ph * 2 * Math.PI) * (1 - t) * vel);
            ph += f / SR;
        }
    }

    private static void noise(float[] b, int start, float dur, float vel, Random r, boolean bright) {
        int n = Math.min(b.length - start, (int) (dur * SR));
        float lp = 0, last = 0;
        for (int i = 0; i < n; i++) {
            float w = r.nextFloat() * 2 - 1;
            lp += (w - lp) * (bright ? 0.6f : 0.08f);
            float v = bright ? lp - last : lp * 2.5f;
            last = lp;
            float env = (float) Math.pow(1 - i / (float) n, 2.5);
            b[start + i] += v * env * vel * 0.6f;
        }
    }

    private static void sweep(float[] b, double f0, double f1, float vel, boolean square) {
        double ph = 0;
        for (int i = 0; i < b.length; i++) {
            float t = i / (float) b.length;
            double f = f0 + (f1 - f0) * t;
            double s = Math.sin(ph * 2 * Math.PI);
            if (square) s = Math.signum(s) * 0.4 + s * 0.4;
            b[i] += (float) (s * (1 - t) * Math.min(1, i / 50f) * vel);
            ph += f / SR;
        }
    }

    private static short[] toPcm(float[] b, float gain) {
        float peak = 0.0001f;
        for (float v : b) peak = Math.max(peak, Math.abs(v));
        float g = gain / peak;
        short[] o = new short[b.length];
        for (int i = 0; i < b.length; i++) {
            float v = b[i] * g;
            v = (float) Math.tanh(v * 1.1);
            o[i] = (short) (v * 32000);
        }
        return o;
    }

    private Synth() {}
}
