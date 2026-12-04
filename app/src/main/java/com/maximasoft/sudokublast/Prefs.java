package com.maximasoft.sudokublast;

import android.content.Context;
import android.content.SharedPreferences;

import com.maximasoft.sudokublast.engine.Rules;

/** Settings, rules, best scores and the saved game. */
public final class Prefs {
    private static SharedPreferences sp;

    public static void init(Context c) {
        if (sp == null) sp = c.getApplicationContext().getSharedPreferences("sudokublast", Context.MODE_PRIVATE);
    }

    private static boolean b(String k, boolean d) { return sp == null ? d : sp.getBoolean(k, d); }
    private static void pb(String k, boolean v) { sp.edit().putBoolean(k, v).apply(); }
    private static int i(String k, int d) { return sp == null ? d : sp.getInt(k, d); }
    private static void pi(String k, int v) { sp.edit().putInt(k, v).apply(); }
    private static long l(String k, long d) { return sp == null ? d : sp.getLong(k, d); }

    // ---- settings
    public static boolean music() { return b("music", true); }
    public static void setMusic(boolean v) { pb("music", v); }
    public static boolean sounds() { return b("sounds", true); }
    public static void setSounds(boolean v) { pb("sounds", v); }
    public static boolean vibration() { return b("vibe", true); }
    public static void setVibration(boolean v) { pb("vibe", v); }
    public static boolean shake() { return b("shake", true); }
    public static void setShake(boolean v) { pb("shake", v); }
    public static boolean hints() { return b("hints", true); }
    public static void setHints(boolean v) { pb("hints", v); }
    public static int theme() { return i("theme", 0); }
    public static void setTheme(int v) { pi("theme", v); }

    // ---- rules (3D look is on by default)
    public static int rules() { return i("rules", Rules.THREE_D); }
    public static void setRules(int v) { pi("rules", v); }

    // ---- scores & stats
    public static long best() { return l("best", 0); }
    public static boolean submit(long score) {
        if (score <= best()) return false;
        sp.edit().putLong("best", score).apply();
        return true;
    }
    public static int games() { return i("games", 0); }
    public static void addGame() { pi("games", games() + 1); }
    public static int bestCombo() { return i("best_combo", 0); }
    public static void submitCombo(int c) { if (c > bestCombo()) pi("best_combo", c); }
    public static int secrets() { return i("secrets", 0); }
    public static void addSecrets(int n) { if (n > 0) pi("secrets", secrets() + n); }
    public static boolean tutorialDone() { return b("tutorial", false); }
    public static void setTutorialDone() { pb("tutorial", true); }

    public static void resetScores() {
        sp.edit().remove("best").remove("games").remove("best_combo").remove("secrets").apply();
    }

    // ---- saved game
    public static String savedGame() { return sp == null ? null : sp.getString("save", null); }
    public static void saveGame(String s) {
        if (s == null) sp.edit().remove("save").apply(); else sp.edit().putString("save", s).apply();
    }

    private Prefs() {}
}
