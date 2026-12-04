package com.maximasoft.sudokublast;

import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.os.LocaleListCompat;

import com.maximasoft.sudokublast.audio.Audio;
import com.maximasoft.sudokublast.audio.Synth;
import com.maximasoft.sudokublast.render.Theme;
import com.maximasoft.sudokublast.ui.MenuView;

public class SettingsActivity extends AppCompatActivity {
    private static final String[][] LANGS = {
            {"", null}, {"en", "English"}, {"tr", "Türkçe"}, {"de", "Deutsch"}, {"es", "Español"}, {"fr", "Français"},
            {"it", "Italiano"}, {"pt", "Português"}, {"ru", "Русский"}, {"ar", "العربية"}, {"hi", "हिन्दी"},
            {"in", "Bahasa Indonesia"}, {"ja", "日本語"}, {"ko", "한국어"}, {"zh", "中文"},
    };
    private static final int[] THEMES = {R.string.theme_candy, R.string.theme_neon, R.string.theme_ocean, R.string.theme_jungle};

    private LinearLayout col;
    private MenuView bg;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        FrameLayout root = new FrameLayout(this);
        bg = new MenuView(this);
        bg.configure(0.1f, 0.95f, false, false);
        root.addView(bg);
        ScrollView sv = new ScrollView(this);
        col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.dp(this, 20);
        col.setPadding(pad, pad, pad, pad);
        sv.addView(col);
        root.addView(sv);
        setContentView(root);
        Ui.immersive(this, root);
        build();
    }

    private void build() {
        col.removeAllViews();
        TextView title = Ui.text(this, "\u2699\uFE0F " + getString(R.string.settings), 32, 0xFFFFFFFF, Ui.BLACK);
        title.setGravity(Gravity.CENTER);
        title.setShadowLayer(Ui.dp(this, 4), 0, Ui.dp(this, 2), 0xAA000000);
        col.addView(title, Ui.wide(this, 6));

        // language
        String cur = AppCompatDelegate.getApplicationLocales().toLanguageTags();
        String curName = getString(R.string.language_system);
        for (String[] l : LANGS) if (!l[0].isEmpty() && cur.startsWith(l[0])) curName = l[1];
        label(getString(R.string.language));
        col.addView(Ui.button(this, "\uD83C\uDF10  " + curName, 0xFF35A8F2, 18, v -> pickLanguage()), Ui.wide(this, 4));

        toggle("\uD83C\uDFB5  " + getString(R.string.music), Prefs.music(), on -> Prefs.setMusic(on));
        toggle("\uD83D\uDD0A  " + getString(R.string.sounds), Prefs.sounds(), on -> Prefs.setSounds(on));
        toggle("\uD83D\uDCF3  " + getString(R.string.vibration), Prefs.vibration(), on -> {
            Prefs.setVibration(on);
            if (on) Haptics.buzz(30, 150);
        });
        toggle("\uD83D\uDCA5  " + getString(R.string.shake), Prefs.shake(), on -> Prefs.setShake(on));
        toggle("\uD83D\uDC46  " + getString(R.string.hints), Prefs.hints(), on -> Prefs.setHints(on));

        label(getString(R.string.theme));
        LinearLayout row = new LinearLayout(this);
        for (int t = 0; t < THEMES.length; t++) {
            final int id = t;
            Theme th = Theme.get(t);
            String name = (Prefs.theme() == t ? "\u2714 " : "") + getString(THEMES[t]);
            TextView btn = Ui.button(this, name, new int[]{0xFFFF5E7E, 0xFFB000E0, 0xFF1A9EC9, 0xFF5E9B3E}[t], 13, v -> {
                Prefs.setTheme(id);
                bg.refreshTheme();
                build();
            });
            btn.setPadding(Ui.dp(this, 4), btn.getPaddingTop(), Ui.dp(this, 4), btn.getPaddingBottom());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            lp.setMargins(Ui.dp(this, 3), 0, Ui.dp(this, 3), 0);
            row.addView(btn, lp);
        }
        col.addView(row, Ui.wide(this, 4));

        if (AdManager.privacyOptionsRequired()) {
            col.addView(Ui.button(this, getString(R.string.privacy), 0xFF8E4DFF, 16,
                    v -> AdManager.showPrivacyOptions(this)), Ui.wide(this, 6));
        }
        col.addView(Ui.button(this, getString(R.string.reset_scores), 0xFFE04B5A, 16, v ->
                new AlertDialog.Builder(this)
                        .setMessage(R.string.reset_confirm)
                        .setPositiveButton(R.string.yes, (d, w) -> Prefs.resetScores())
                        .setNegativeButton(R.string.no, null)
                        .show()), Ui.wide(this, 6));
        col.addView(Ui.button(this, getString(R.string.back), 0xFFFF4FA3, 18, v -> finish()), Ui.wide(this, 8));
    }

    private void label(String s) {
        TextView t = Ui.text(this, s, 15, 0xFFE6E0FF, Ui.BLACK);
        t.setShadowLayer(Ui.dp(this, 2), 0, Ui.dp(this, 1), 0xAA000000);
        LinearLayout.LayoutParams lp = Ui.wide(this, 2);
        lp.topMargin = Ui.dp(this, 10);
        col.addView(t, lp);
    }

    private interface OnToggle { void set(boolean on); }

    private void toggle(String name, boolean value, OnToggle cb) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(Ui.card(this, 0x40000000));
        int p = Ui.dp(this, 14);
        row.setPadding(p, p / 2, p / 2, p / 2);
        TextView t = Ui.text(this, name, 18, 0xFFFFFFFF, Ui.BLACK);
        row.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        SwitchCompat sw = new SwitchCompat(this);
        sw.setChecked(value);
        sw.setOnCheckedChangeListener((v, on) -> {
            cb.set(on);
            Audio.get().play(Synth.S_CLICK);
        });
        row.addView(sw);
        row.setOnClickListener(v -> sw.toggle());
        col.addView(row, Ui.wide(this, 4));
    }

    private void pickLanguage() {
        String[] names = new String[LANGS.length];
        for (int i = 0; i < LANGS.length; i++) names[i] = LANGS[i][1] == null ? getString(R.string.language_system) : LANGS[i][1];
        new AlertDialog.Builder(this)
                .setTitle(R.string.language)
                .setItems(names, (d, which) -> {
                    String tag = LANGS[which][0];
                    AppCompatDelegate.setApplicationLocales(tag.isEmpty() ? LocaleListCompat.getEmptyLocaleList()
                            : LocaleListCompat.forLanguageTags(tag));
                })
                .show();
    }
}
