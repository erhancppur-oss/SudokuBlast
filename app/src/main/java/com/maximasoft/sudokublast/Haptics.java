package com.maximasoft.sudokublast;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

/** Short vibrations for drops, blasts and combos. */
public final class Haptics {
    private static Vibrator vib;

    static void init(Context c) {
        if (Build.VERSION.SDK_INT >= 31) {
            VibratorManager vm = (VibratorManager) c.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            if (vm != null) vib = vm.getDefaultVibrator();
        } else {
            vib = (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
        }
    }

    public static void buzz(int ms, int amplitude) {
        if (vib == null || !Prefs.vibration() || !vib.hasVibrator()) return;
        try {
            vib.vibrate(VibrationEffect.createOneShot(ms, Math.max(1, Math.min(255, amplitude))));
        } catch (Exception ignored) {}
    }

    /** rumble pattern that grows with the combo size */
    public static void combo(int groups) {
        if (vib == null || !Prefs.vibration() || !vib.hasVibrator()) return;
        int n = Math.min(4, groups);
        long[] t = new long[n * 2];
        int[] a = new int[n * 2];
        for (int k = 0; k < n; k++) {
            t[k * 2] = k == 0 ? 0 : 45;
            t[k * 2 + 1] = 40 + 15 * k;
            a[k * 2] = 0;
            a[k * 2 + 1] = Math.min(255, 140 + 35 * k);
        }
        try { vib.vibrate(VibrationEffect.createWaveform(t, a, -1)); } catch (Exception ignored) {}
    }

    private Haptics() {}
}
