package com.maximasoft.sudokublast;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.ads.AdView;
import com.maximasoft.sudokublast.audio.Audio;
import com.maximasoft.sudokublast.audio.Synth;
import com.maximasoft.sudokublast.engine.Rules;
import com.maximasoft.sudokublast.ui.MenuView;

public class MainActivity extends AppCompatActivity {
    private LinearLayout column;
    private MenuView menu;
    private AdView banner;
    private FrameLayout adBox;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF1A1240);
        FrameLayout stage = new FrameLayout(this);
        menu = new MenuView(this);
        menu.configure(0.16f, 0.9f, true, true);
        stage.addView(menu, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER_HORIZONTAL);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Ui.dp(this, 270), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        lp.topMargin = Ui.dp(this, 40);
        stage.addView(column, lp);
        root.addView(stage, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        adBox = new FrameLayout(this);
        root.addView(adBox, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(root);
        Ui.immersive(this, root);
        AdManager.gatherConsent(this);
        banner = AdManager.loadBanner(this, adBox);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Audio.get().playMusic(Synth.M_MENU);
        menu.refreshTheme();
        buildButtons();
        if (banner != null) banner.resume();
    }

    @Override
    protected void onPause() {
        if (banner != null) banner.pause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (banner != null) banner.destroy();
        super.onDestroy();
    }

    private void buildButtons() {
        column.removeAllViews();
        if (Prefs.savedGame() != null) {
            column.addView(Ui.button(this, "\u25B6  " + getString(R.string.continue_game), 0xFF27C26C, 22,
                    v -> startActivity(new Intent(this, GameActivity.class).putExtra(GameActivity.EXTRA_CONTINUE, true))), Ui.wide(this, 6));
        }
        TextView play = Ui.button(this, getString(R.string.play), 0xFFFF4FA3, 28, v -> {
            Prefs.saveGame(null);
            startActivity(new Intent(this, GameActivity.class));
        });
        column.addView(play, Ui.wide(this, 6));
        play.animate().scaleX(1.04f).scaleY(1.04f).setDuration(700).withEndAction(new Runnable() {
            boolean up = true;
            @Override public void run() {
                up = !up;
                play.animate().scaleX(up ? 1.04f : 1f).scaleY(up ? 1.04f : 1f).setDuration(700).withEndAction(this).start();
            }
        }).start();
        int active = Integer.bitCount(Prefs.rules() & ~Rules.THREE_D);
        String rules = "\uD83E\uDDE9  " + getString(R.string.rules) + (active > 0 ? "  (" + active + ")" : "");
        column.addView(Ui.button(this, rules, 0xFF8E4DFF, 20, v -> startActivity(new Intent(this, RulesActivity.class))), Ui.wide(this, 6));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        half.setMargins(0, 0, Ui.dp(this, 6), 0);
        row.addView(Ui.button(this, "\u2699\uFE0F", 0xFF35A8F2, 22, v -> startActivity(new Intent(this, SettingsActivity.class))), half);
        LinearLayout.LayoutParams half2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        half2.setMargins(Ui.dp(this, 6), 0, 0, 0);
        row.addView(Ui.button(this, "\u2139\uFE0F", 0xFFFFA63D, 22, v -> startActivity(new Intent(this, AboutActivity.class))), half2);
        column.addView(row, Ui.wide(this, 6));
        row.getChildAt(0).setContentDescription(getString(R.string.settings));
        row.getChildAt(1).setContentDescription(getString(R.string.about));

        TextView best = Ui.text(this, "\u265B  " + getString(R.string.best) + ": " + Prefs.best(), 18, 0xFFFFD23F, Ui.BLACK);
        best.setGravity(Gravity.CENTER);
        best.setShadowLayer(Ui.dp(this, 3), 0, Ui.dp(this, 1), 0xAA000000);
        column.addView(best, Ui.wide(this, 8));
    }
}
