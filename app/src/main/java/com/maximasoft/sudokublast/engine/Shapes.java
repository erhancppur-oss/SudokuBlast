package com.maximasoft.sudokublast.engine;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Every block shape the tray can offer (all rotations / mirrors), with spawn weights and difficulty. */
public final class Shapes {
    /** cells as {x,y} pairs, normalised to start at 0,0 */
    public static final int[][][] CELLS;
    /** relative spawn weight */
    public static final float[] WEIGHT;
    /** 0 = easy, 1 = medium, 2 = hard (big/awkward) */
    public static final int[] TIER;

    private static final List<int[][]> cells = new ArrayList<>();
    private static final List<Float> weights = new ArrayList<>();
    private static final List<Integer> tiers = new ArrayList<>();

    static {
        add(0, 3f, false, "X");
        add(0, 4f, false, "XX");
        add(0, 4f, false, "XXX");
        add(1, 3f, false, "XXXX");
        add(2, 2f, false, "XXXXX");
        add(0, 5f, false, "XX", "XX");
        add(2, 1.2f, false, "XXX", "XXX", "XXX");
        add(1, 1.6f, false, "XX", "XX", "XX");
        add(0, 3f, false, "X.", "XX");
        add(1, 3f, true, "X.", "X.", "XX");
        add(1, 2.4f, false, "XXX", ".X.");
        add(1, 2.4f, true, "XX.", ".XX");
        add(2, 1.4f, false, "X..", "X..", "XXX");
        add(1, 1.2f, false, "X.", ".X");
        add(2, 0.8f, false, "X..", ".X.", "..X");
        add(2, 1f, false, ".X.", "XXX", ".X.");
        add(2, 1.2f, false, "X.X", "XXX");
        CELLS = cells.toArray(new int[0][][]);
        WEIGHT = new float[weights.size()];
        TIER = new int[tiers.size()];
        for (int i = 0; i < WEIGHT.length; i++) { WEIGHT[i] = weights.get(i); TIER[i] = tiers.get(i); }
    }

    /** adds a base shape with all its distinct rotations (and mirrors); the weight is shared among them */
    private static void add(int tier, float weight, boolean mirror, String... rows) {
        List<int[][]> variants = new ArrayList<>();
        int[][] base = parse(rows);
        for (int m = 0; m < (mirror ? 2 : 1); m++) {
            int[][] s = m == 0 ? base : mirrorX(base);
            for (int r = 0; r < 4; r++) {
                s = normalise(s);
                boolean dup = false;
                for (int[][] v : variants) if (same(v, s)) { dup = true; break; }
                for (int[][] v : cells) if (same(v, s)) { dup = true; break; }
                if (!dup) variants.add(s);
                s = rotate(s);
            }
        }
        for (int[][] v : variants) {
            cells.add(v);
            weights.add(weight / variants.size());
            tiers.add(tier);
        }
    }

    private static int[][] parse(String... rows) {
        List<int[]> out = new ArrayList<>();
        for (int y = 0; y < rows.length; y++)
            for (int x = 0; x < rows[y].length(); x++)
                if (rows[y].charAt(x) == 'X') out.add(new int[]{x, y});
        return out.toArray(new int[0][]);
    }

    private static int[][] rotate(int[][] s) {
        int[][] r = new int[s.length][];
        for (int i = 0; i < s.length; i++) r[i] = new int[]{-s[i][1], s[i][0]};
        return r;
    }

    private static int[][] mirrorX(int[][] s) {
        int[][] r = new int[s.length][];
        for (int i = 0; i < s.length; i++) r[i] = new int[]{-s[i][0], s[i][1]};
        return r;
    }

    private static int[][] normalise(int[][] s) {
        int mx = Integer.MAX_VALUE, my = Integer.MAX_VALUE;
        for (int[] c : s) { mx = Math.min(mx, c[0]); my = Math.min(my, c[1]); }
        int[][] r = new int[s.length][];
        for (int i = 0; i < s.length; i++) r[i] = new int[]{s[i][0] - mx, s[i][1] - my};
        Arrays.sort(r, (a, b) -> a[1] != b[1] ? a[1] - b[1] : a[0] - b[0]);
        return r;
    }

    private static boolean same(int[][] a, int[][] b) {
        if (a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) if (a[i][0] != b[i][0] || a[i][1] != b[i][1]) return false;
        return true;
    }

    public static int count() { return CELLS.length; }

    private Shapes() {}
}
