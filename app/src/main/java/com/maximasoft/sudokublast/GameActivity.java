package com.maximasoft.sudokublast;

import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.ads.AdView;
import com.maximasoft.sudokublast.audio.Audio;
import com.maximasoft.sudokublast.audio.Synth;
import com.maximasoft.sudokublast.engine.Game;
import com.maximasoft.sudokublast.engine.Rules;
import com.maximasoft.sudokublast.ui.GameView;

public class GameActivity extends AppCompatActivity implements GameView.Host, SensorEventListener {
    public static final String EXTRA_CONTINUE = "continue";

    private GameView view;
    private AdView banner;
    private SensorManager sensors;
    private boolean leaving;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(com.maximasoft.sudokublast.render.Theme.get(Prefs.theme()).bgBottom);
        view = new GameView(this, this);
        root.addView(view, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        FrameLayout ad = new FrameLayout(this);
        root.addView(ad, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(root);
        Ui.immersive(this, root);

        Game g = null;
        if (getIntent().getBooleanExtra(EXTRA_CONTINUE, false) && Prefs.savedGame() != null)
            g = Game.load(Prefs.savedGame(), System.nanoTime());
        if (g == null) g = new Game(new Rules(Prefs.rules()), System.nanoTime());
        if (BuildConfig.DEBUG && getIntent().hasExtra("demo")) {
            g = new Game(new Rules(getIntent().getIntExtra("demo", Rules.THREE_D)), 5);
            g.demoBoard();
            if (getIntent().getBooleanExtra("over", false)) {
                for (int i = 0; i < Game.CELLS; i++) if (g.color[i] == 0 && i % 2 == 0) g.color[i] = 1 + i % 7;
                g.over = Game.OVER_NO_SPACE;
            }
            Prefs.setTutorialDone();
        }
        view.setGame(g);
        banner = AdManager.loadBanner(this, ad);
        sensors = (SensorManager) getSystemService(SENSOR_SERVICE);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                if (view.paused()) view.resume();
                else if (view.playing()) view.pause();
                else onMenu();
            }
        });
        Audio.get().playMusic(Synth.M_GAME);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Audio.get().playMusic(Synth.M_GAME);
        if (banner != null) banner.resume();
        Sensor acc = sensors == null ? null : sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        if (acc != null && view.game() != null && view.game().rules.has(Rules.THREE_D))
            sensors.registerListener(this, acc, SensorManager.SENSOR_DELAY_GAME);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (banner != null) banner.pause();
        if (sensors != null) sensors.unregisterListener(this);
        if (!leaving) view.pause();
        save();
    }

    @Override
    protected void onDestroy() {
        if (banner != null) banner.destroy();
        super.onDestroy();
    }

    private void save() {
        Game g = view.game();
        if (g == null) return;
        Prefs.saveGame(g.over == 0 ? g.save() : null);
    }

    @Override
    public void onSensorChanged(SensorEvent e) {
        view.setTilt(Math.max(-1, Math.min(1, -e.values[0] / 5f)), Math.max(-1, Math.min(1, (e.values[1] - 6f) / 5f)));
    }

    @Override public void onAccuracyChanged(Sensor s, int a) {}

    // ---- GameView.Host

    @Override
    public void onGameOver(Game g, boolean newBest) {
        Prefs.addGame();
        Prefs.submitCombo(g.bestCombo);
        Prefs.addSecrets(g.secretsFound);
        Prefs.saveGame(null);
    }

    @Override
    public void onRevive() {
        AdManager.showRewarded(this, () -> view.revived(), () -> {});
    }

    @Override
    public void onRefresh() {
        view.pause();
        AdManager.showRewarded(this, () -> { view.resume(); view.refreshed(); }, view::resume);
    }

    @Override
    public boolean rewardedReady() { return AdManager.rewardedReady(); }

    @Override
    public void onPlayAgain() {
        Prefs.saveGame(null);
        Runnable start = () -> {
            view.setGame(new Game(new Rules(Prefs.rules()), System.nanoTime()));
            Audio.get().duck(1f);
        };
        if (view.game() != null && view.game().over != 0) AdManager.onGameEnd(this, Prefs.games(), start);
        else start.run();
    }

    @Override
    public void onMenu() {
        leaving = true;
        save();
        Audio.get().duck(1f);
        Runnable go = () -> {
            startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
            finish();
        };
        if (view.game() != null && view.game().over != 0) AdManager.onGameEnd(this, Prefs.games(), go);
        else go.run();
    }
}
