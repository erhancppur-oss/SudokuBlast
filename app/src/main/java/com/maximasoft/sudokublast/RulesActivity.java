package com.maximasoft.sudokublast;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.maximasoft.sudokublast.engine.Rules;
import com.maximasoft.sudokublast.ui.MenuView;

/** Mix extra rules on top of the classic game: secret rule, living blocks, 3D, gravity, bombs, blitz. */
public class RulesActivity extends AppCompatActivity {
    private TextView bonus;

    private static final int[] NAMES = {R.string.rule_secret, R.string.rule_living, R.string.rule_3d,
            R.string.rule_gravity, R.string.rule_bombs, R.string.rule_blitz};
    private static final int[] DESCS = {R.string.rule_secret_d, R.string.rule_living_d, R.string.rule_3d_d,
            R.string.rule_gravity_d, R.string.rule_bombs_d, R.string.rule_blitz_d};
    private static final String[] ICONS = {"\uD83D\uDD75\uFE0F", "\uD83C\uDF31", "\uD83E\uDDCA", "\u2B07\uFE0F", "\uD83D\uDCA3", "\u23F1\uFE0F"};
    private static final int[] COLORS = {0xFF8E2DE2, 0xFF27C26C, 0xFF35A8F2, 0xFFFFA63D, 0xFFFF5E7E, 0xFFFF4FA3};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        FrameLayout root = new FrameLayout(this);
        MenuView bg = new MenuView(this);
        bg.configure(0.1f, 0.95f, false, false);
        root.addView(bg);
        ScrollView sv = new ScrollView(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.dp(this, 18);
        col.setPadding(pad, pad, pad, pad);
        sv.addView(col);
        root.addView(sv);
        setContentView(root);
        Ui.immersive(this, root);

        TextView title = Ui.text(this, "\uD83E\uDDE9 " + getString(R.string.rules), 32, 0xFFFFFFFF, Ui.BLACK);
        title.setGravity(Gravity.CENTER);
        title.setShadowLayer(Ui.dp(this, 4), 0, Ui.dp(this, 2), 0xAA000000);
        col.addView(title, Ui.wide(this, 4));
        TextView intro = Ui.text(this, getString(R.string.rules_intro), 15, 0xFFE6E0FF, Ui.BOLD);
        intro.setGravity(Gravity.CENTER);
        col.addView(intro, Ui.wide(this, 4));

        for (int k = 0; k < Rules.ALL.length; k++) {
            final int rule = Rules.ALL[k];
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setBackground(Ui.card(this, 0x33000000 | (COLORS[k] & 0x00FFFFFF) | 0x55000000));
            card.setPadding(pad * 2 / 3, pad / 2, pad / 2, pad / 2);
            TextView icon = Ui.text(this, ICONS[k], 30, 0xFFFFFFFF, Ui.BOLD);
            card.addView(icon, new LinearLayout.LayoutParams(Ui.dp(this, 52), ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView name = Ui.text(this, getString(NAMES[k]), 19, 0xFFFFFFFF, Ui.BLACK);
            TextView desc = Ui.text(this, getString(DESCS[k]), 13.5f, 0xFFF0EBFF, Ui.BOLD);
            texts.addView(name);
            texts.addView(desc);
            card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            SwitchCompat sw = new SwitchCompat(this);
            sw.setChecked((Prefs.rules() & rule) != 0);
            sw.setOnCheckedChangeListener((v, on) -> {
                Prefs.setRules(on ? Prefs.rules() | rule : Prefs.rules() & ~rule);
                com.maximasoft.sudokublast.audio.Audio.get().play(com.maximasoft.sudokublast.audio.Synth.S_CLICK);
                updateBonus();
            });
            card.addView(sw);
            card.setOnClickListener(v -> sw.toggle());
            col.addView(card, Ui.wide(this, 5));
        }

        bonus = Ui.text(this, "", 17, 0xFFFFD23F, Ui.BLACK);
        bonus.setGravity(Gravity.CENTER);
        bonus.setShadowLayer(Ui.dp(this, 3), 0, Ui.dp(this, 1), 0xAA000000);
        col.addView(bonus, Ui.wide(this, 8));
        updateBonus();

        col.addView(Ui.button(this, "\u25B6  " + getString(R.string.play_rules), 0xFFFF4FA3, 22, v -> {
            Prefs.saveGame(null);
            startActivity(new Intent(this, GameActivity.class));
            finish();
        }), Ui.wide(this, 6));
        col.addView(Ui.button(this, getString(R.string.back), 0xFF6C7BFF, 18, v -> finish()), Ui.wide(this, 4));
    }

    private void updateBonus() {
        int pc = Rules.bonusPercent(Prefs.rules());
        bonus.setText(getString(R.string.rules_bonus, pc));
    }
}
