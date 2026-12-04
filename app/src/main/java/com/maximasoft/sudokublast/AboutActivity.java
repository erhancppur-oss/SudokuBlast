package com.maximasoft.sudokublast;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.maximasoft.sudokublast.ui.AboutView;

public class AboutActivity extends AppCompatActivity {
    public static final String PRIVACY_URL = "https://erhancppur-oss.github.io/SudokuBlast/privacy.html";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(com.maximasoft.sudokublast.render.Theme.get(Prefs.theme()).bgBottom);
        AboutView stage = new AboutView(this, getString(R.string.version, BuildConfig.VERSION_NAME));
        root.addView(stage, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.dp(this, 20);
        col.setPadding(pad, 0, pad, pad);
        TextView about = Ui.text(this, getString(R.string.about_text), 14, 0xFFF0EBFF, Ui.BOLD);
        about.setGravity(Gravity.CENTER);
        about.setShadowLayer(Ui.dp(this, 3), 0, Ui.dp(this, 1), 0xAA000000);
        col.addView(about, Ui.wide(this, 4));
        LinearLayout row = new LinearLayout(this);
        LinearLayout.LayoutParams a = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        a.setMargins(0, 0, Ui.dp(this, 6), 0);
        row.addView(Ui.button(this, getString(R.string.privacy_policy), 0xFF8E4DFF, 15, v -> {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL))); } catch (Exception ignored) {}
        }), a);
        LinearLayout.LayoutParams c = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        c.setMargins(Ui.dp(this, 6), 0, 0, 0);
        row.addView(Ui.button(this, getString(R.string.back), 0xFFFF4FA3, 15, v -> finish()), c);
        col.addView(row, Ui.wide(this, 4));
        root.addView(col, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(root);
        Ui.immersive(this, root);
    }
}
