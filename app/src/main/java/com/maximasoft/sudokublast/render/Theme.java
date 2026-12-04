package com.maximasoft.sudokublast.render;

import android.graphics.Color;

/** Colour sets for the board, blocks and backgrounds. */
public final class Theme {
    public final int bgTop, bgBottom, board, boardEdge, cell, cellAlt, accent, text;
    /** index 1..7 = block colours, 8 = stone */
    public final int[] blocks;
    public final boolean neon;

    private Theme(int bgTop, int bgBottom, int board, int boardEdge, int cell, int cellAlt, int accent, int text,
                  boolean neon, int... blocks) {
        this.bgTop = bgTop; this.bgBottom = bgBottom; this.board = board; this.boardEdge = boardEdge;
        this.cell = cell; this.cellAlt = cellAlt; this.accent = accent; this.text = text; this.neon = neon;
        this.blocks = new int[9];
        System.arraycopy(blocks, 0, this.blocks, 1, 8);
    }

    public static final Theme[] ALL = {
            // Candy
            new Theme(0xFF2A1B6B, 0xFFB43C8F, 0xFF1D1450, 0xFF120C35, 0xFF2C2268, 0xFF342A78, 0xFFFFD23F, Color.WHITE, false,
                    0xFFFF5E7E, 0xFFFFA63D, 0xFFFFDD4A, 0xFF4FDB86, 0xFF35C4F2, 0xFF6C7BFF, 0xFFC46BFF, 0xFF8A8FA8),
            // Neon
            new Theme(0xFF05060F, 0xFF240B3D, 0xFF070812, 0xFF000000, 0xFF101326, 0xFF151a33, 0xFF00F0FF, Color.WHITE, true,
                    0xFFFF2E88, 0xFFFF9F1C, 0xFFF9F871, 0xFF2EFF8C, 0xFF00E5FF, 0xFF4D6BFF, 0xFFD500F9, 0xFF5C6370),
            // Ocean
            new Theme(0xFF03306B, 0xFF1AA6C9, 0xFF06275A, 0xFF031B40, 0xFF0B3C7A, 0xFF0F4689, 0xFFFFE066, Color.WHITE, false,
                    0xFFFF6F61, 0xFFFFB347, 0xFFFFE066, 0xFF5EE6A8, 0xFF7FDBFF, 0xFF8C9EFF, 0xFFE09BFF, 0xFF7A8CA3),
            // Jungle
            new Theme(0xFF0F3D2E, 0xFF6BA34A, 0xFF183A26, 0xFF0C2418, 0xFF245236, 0xFF2B5E3E, 0xFFFFD54F, Color.WHITE, false,
                    0xFFEF5350, 0xFFFF9800, 0xFFFFEB3B, 0xFF9CCC65, 0xFF4DD0E1, 0xFF7986CB, 0xFFBA68C8, 0xFF8D8A7E),
    };

    public static Theme get(int i) { return ALL[Math.max(0, Math.min(ALL.length - 1, i))]; }

    public static int shade(int c, float k) {
        int r = (int) Math.min(255, Color.red(c) * k), g = (int) Math.min(255, Color.green(c) * k), b = (int) Math.min(255, Color.blue(c) * k);
        return Color.argb(Color.alpha(c), r, g, b);
    }

    public static int mix(int a, int b, float t) {
        return Color.argb(
                (int) (Color.alpha(a) + (Color.alpha(b) - Color.alpha(a)) * t),
                (int) (Color.red(a) + (Color.red(b) - Color.red(a)) * t),
                (int) (Color.green(a) + (Color.green(b) - Color.green(a)) * t),
                (int) (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t));
    }

    public static int alpha(int c, float a) {
        return (c & 0x00FFFFFF) | ((int) (Math.max(0, Math.min(1, a)) * Color.alpha(c)) << 24);
    }
}
