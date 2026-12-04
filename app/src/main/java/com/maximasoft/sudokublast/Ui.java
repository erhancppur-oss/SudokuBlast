package com.maximasoft.sudokublast;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.maximasoft.sudokublast.audio.Audio;
import com.maximasoft.sudokublast.audio.Synth;

/** Small helpers for the chunky, candy-coloured Android views used outside the game screen. */
public final class Ui {
    public static final Typeface BLACK = Typeface.create("sans-serif-black", Typeface.BOLD);
    public static final Typeface BOLD = Typeface.create("sans-serif", Typeface.BOLD);

    public static int dp(Context c, float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }

    /** edge-to-edge: immersive bars and padding for cut-outs / navigation */
    public static void immersive(Activity a, View root) {
        WindowCompat.setDecorFitsSystemWindows(a.getWindow(), false);
        WindowInsetsControllerCompat ic = WindowCompat.getInsetsController(a.getWindow(), a.getWindow().getDecorView());
        ic.hide(WindowInsetsCompat.Type.statusBars());
        ic.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets i = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(i.left, i.top, i.right, i.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    public static TextView text(Context c, String s, float sp, int color, Typeface tf) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTypeface(tf);
        return t;
    }

    /** chunky 3D-ish pill button with a darker bottom edge and a squish on press */
    @SuppressLint("ClickableViewAccessibility")
    public static TextView button(Context c, String label, int color, float sp, View.OnClickListener l) {
        TextView b = new TextView(c);
        b.setText(label);
        b.setTextSize(sp);
        b.setTextColor(Color.WHITE);
        b.setTypeface(BLACK);
        b.setGravity(Gravity.CENTER);
        b.setShadowLayer(dp(c, 2), 0, dp(c, 1.5f), 0x66000000);
        int edge = dp(c, 5);
        float rad = dp(c, 28);
        GradientDrawable bottom = new GradientDrawable();
        bottom.setColor(darker(color, 0.6f));
        bottom.setCornerRadius(rad);
        GradientDrawable top = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{lighter(color, 0.25f), color});
        top.setCornerRadius(rad);
        LayerDrawable ld = new LayerDrawable(new android.graphics.drawable.Drawable[]{bottom, top});
        ld.setLayerInset(1, 0, 0, 0, edge);
        b.setBackground(ld);
        b.setPadding(dp(c, 20), dp(c, 12), dp(c, 20), dp(c, 12) + edge);
        b.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) v.animate().scaleX(0.94f).scaleY(0.94f).setDuration(70).start();
            else if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL)
                v.animate().scaleX(1).scaleY(1).setDuration(160).start();
            return false;
        });
        b.setOnClickListener(v -> {
            Audio.get().play(Synth.S_CLICK);
            l.onClick(v);
        });
        return b;
    }

    public static GradientDrawable card(Context c, int color) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(c, 20));
        return g;
    }

    public static LinearLayout.LayoutParams wide(Context c, int marginDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(c, marginDp), 0, dp(c, marginDp));
        return lp;
    }

    public static int darker(int c, float k) {
        return Color.argb(Color.alpha(c), (int) (Color.red(c) * k), (int) (Color.green(c) * k), (int) (Color.blue(c) * k));
    }

    public static int lighter(int c, float k) {
        return Color.argb(Color.alpha(c), (int) (Color.red(c) + (255 - Color.red(c)) * k),
                (int) (Color.green(c) + (255 - Color.green(c)) * k), (int) (Color.blue(c) + (255 - Color.blue(c)) * k));
    }

    private Ui() {}
}
