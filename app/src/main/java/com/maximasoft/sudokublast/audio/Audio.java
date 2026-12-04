package com.maximasoft.sudokublast.audio;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

import com.maximasoft.sudokublast.Prefs;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Tiny streaming mixer: looping music with cross-fades plus sound-effect voices. */
public final class Audio {
    private static final Audio I = new Audio();

    public static Audio get() { return I; }

    private final short[][] music = new short[Synth.MOODS][];
    private final short[][] sounds = new short[Synth.SOUNDS][];
    private final ExecutorService gen = Executors.newSingleThreadExecutor();
    private final boolean[] requested = new boolean[Synth.MOODS];

    private volatile int wantMood = -1;
    private short[] curMusic, nextMusic;
    private int curPos, nextPos;
    private float xfade = 1;
    private int curMood = -1;
    private float musicVol;
    private volatile float duck = 1;

    private static final class Voice { short[] data; float pos, rate, vol; }
    private final Voice[] voices = new Voice[12];

    private Thread thread;
    private volatile boolean running, paused;
    private AudioTrack track;

    private Audio() {
        for (int i = 0; i < voices.length; i++) voices[i] = new Voice();
        gen.execute(() -> {
            for (int i = 0; i < Synth.SOUNDS; i++) sounds[i] = Synth.sound(i);
        });
    }

    public void playMusic(int mood) {
        wantMood = mood;
        if (mood < 0) return;
        synchronized (requested) {
            if (requested[mood]) return;
            requested[mood] = true;
        }
        gen.execute(() -> music[mood] = Synth.music(mood));
    }

    public void duck(float v) { duck = v; }

    public void play(int sound) { play(sound, 1f, 1f); }

    public void play(int sound, float vol, float rate) {
        short[] d = sounds[sound];
        if (d == null || !Prefs.sounds()) return;
        synchronized (voices) {
            Voice best = voices[0];
            for (Voice v : voices) {
                if (v.data == null) { best = v; break; }
                if (v.pos / v.data.length > best.pos / (best.data == null ? 1 : best.data.length)) best = v;
            }
            best.data = d;
            best.pos = 0;
            best.rate = rate;
            best.vol = vol;
        }
    }

    public synchronized void resume() {
        paused = false;
        if (running) {
            if (track != null) try { track.play(); } catch (Exception ignored) {}
            return;
        }
        running = true;
        thread = new Thread(this::loop, "mixer");
        thread.setPriority(Thread.MAX_PRIORITY);
        thread.start();
    }

    public synchronized void pause() {
        paused = true;
        if (track != null) {
            try { track.pause(); } catch (Exception ignored) {}
        }
    }

    private void loop() {
        int min = AudioTrack.getMinBufferSize(Synth.SR, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
        try {
            track = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                    .setAudioFormat(new AudioFormat.Builder().setSampleRate(Synth.SR)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setBufferSizeInBytes(Math.max(min * 2, 4096))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build();
            track.play();
        } catch (Exception e) {
            running = false;
            return;
        }
        final int n = 512;
        short[] out = new short[n];
        float[] mix = new float[n];
        while (running) {
            if (paused) {
                try { Thread.sleep(40); } catch (InterruptedException ignored) {}
                continue;
            }
            java.util.Arrays.fill(mix, 0);
            mixMusic(mix, n);
            mixVoices(mix, n);
            for (int i = 0; i < n; i++) {
                float v = mix[i];
                v = v > 1 ? 1 : (v < -1 ? -1 : v - v * v * v / 3f * 0.3f);
                out[i] = (short) (v * 30000);
            }
            track.write(out, 0, n);
        }
    }

    private void mixMusic(float[] mix, int n) {
        int want = wantMood;
        if (want != curMood && want >= 0 && music[want] != null && (nextMusic == null || xfade >= 1)) {
            nextMusic = music[want];
            nextPos = 0;
            xfade = 0;
            curMood = want;
        }
        float target = (Prefs.music() ? 0.42f : 0f) * duck;
        float step = n / (Synth.SR * 1.5f);
        for (int i = 0; i < n; i++) {
            musicVol += (target - musicVol) * 0.0006f;
            float a = 0, b = 0;
            if (curMusic != null) { a = curMusic[curPos] / 32768f; curPos = (curPos + 1) % curMusic.length; }
            if (nextMusic != null) { b = nextMusic[nextPos] / 32768f; nextPos = (nextPos + 1) % nextMusic.length; }
            float k = Math.min(1, xfade + step * i / n);
            mix[i] += (nextMusic != null ? a * (1 - k) + b * k : a) * musicVol;
        }
        if (nextMusic != null) {
            xfade += step;
            if (xfade >= 1) {
                curMusic = nextMusic;
                curPos = nextPos;
                nextMusic = null;
            }
        }
    }

    private void mixVoices(float[] mix, int n) {
        synchronized (voices) {
            for (Voice v : voices) {
                if (v.data == null) continue;
                short[] d = v.data;
                for (int i = 0; i < n; i++) {
                    int p = (int) v.pos;
                    if (p >= d.length - 1) { v.data = null; break; }
                    float fr = v.pos - p;
                    float s = (d[p] * (1 - fr) + d[p + 1] * fr) / 32768f;
                    mix[i] += s * v.vol * 0.75f;
                    v.pos += v.rate;
                }
            }
        }
    }
}
