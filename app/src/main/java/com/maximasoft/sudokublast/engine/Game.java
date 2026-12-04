package com.maximasoft.sudokublast.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Sudoku Blast rules: a 9x9 board without digits, three shapes in the tray. Filling a row, a column or
 * a 3x3 box blasts it. Optional rules (see {@link Rules}) add secrets, living blocks, gravity, bombs and a timer.
 * Pure Java so it can be unit-tested without Android.
 */
public final class Game {
    public static final int N = 9, CELLS = 81;
    public static final int STONE = 8;
    public static final int BOMB_TIMER = 9;

    // secret rules
    public static final int SR_CENTER = 0, SR_CROSS = 1, SR_CORNER = 2, SR_PERFECT = 3, SR_TRIPLE = 4,
            SR_EDGE = 5, SR_COLOR = 6;
    public static final int SECRETS = 7;
    public static final int SECRET_BONUS = 300;

    public static final int OVER_NO_SPACE = 1, OVER_BOMB = 2;

    /** 0 empty, 1..7 colours, 8 stone */
    public final int[] color = new int[CELLS];
    /** bomb countdown, 0 = none */
    public final int[] bomb = new int[CELLS];
    public final boolean[] living = new boolean[CELLS];
    public final Piece[] tray = new Piece[3];

    public final Rules rules;
    private final Random rnd;

    public long score;
    public int streak;
    public int moves;
    public int secret = -1;
    public int secretsFound;
    public int revives;
    public int over;          // 0 = playing
    public int bestCombo;
    public int linesCleared;

    /** what one move did, so the view can animate it */
    public static final class Move {
        /** colour of every cell blasted this move (0 = untouched) */
        public final int[] blasted = new int[CELLS];
        /** cells blown up by a bomb (subset of blasted) */
        public final boolean[] exploded = new boolean[CELLS];
        public int rowsMask, colsMask, boxesMask;
        public int groups, points, streak, chain;
        public boolean perfect;
        public int secretFound = -1;
        public int bombsBlown;
        /** rows each cell fell (gravity), indexed by final position */
        public final int[] fell = new int[CELLS];
        public int grown = -1;
        public boolean secretFoundColour;
        public int detonated = -1;
        public boolean newTray;
        public final List<Integer> stones = new ArrayList<>();
    }

    public Game(Rules rules, long seed) {
        this.rules = rules;
        this.rnd = new Random(seed);
        if (rules.has(Rules.SECRET)) secret = rnd.nextInt(SECRETS);
        refill();
    }

    // ------------------------------------------------------------------ queries

    public static int idx(int x, int y) { return y * N + x; }

    public boolean canPlace(Piece p, int ox, int oy) {
        if (p == null) return false;
        for (int[] c : p.cells) {
            int x = ox + c[0], y = oy + c[1];
            if (x < 0 || y < 0 || x >= N || y >= N || color[idx(x, y)] != 0) return false;
        }
        return true;
    }

    public boolean fitsAnywhere(Piece p) {
        if (p == null) return false;
        for (int y = 0; y <= N - p.h; y++)
            for (int x = 0; x <= N - p.w; x++)
                if (canPlace(p, x, y)) return true;
        return false;
    }

    public boolean anyMove() {
        for (Piece p : tray) if (fitsAnywhere(p)) return true;
        return false;
    }

    public int filled() {
        int n = 0;
        for (int c : color) if (c != 0) n++;
        return n;
    }

    /** cells that would be blasted if p were dropped at ox,oy (for the glowing preview) */
    public boolean[] previewClears(Piece p, int ox, int oy) {
        boolean[] full = new boolean[CELLS];
        if (!canPlace(p, ox, oy)) return null;
        boolean[] occ = new boolean[CELLS];
        for (int i = 0; i < CELLS; i++) occ[i] = color[i] != 0;
        for (int[] c : p.cells) occ[idx(ox + c[0], oy + c[1])] = true;
        boolean any = false;
        for (int g = 0; g < 27; g++) {
            if (groupFull(occ, g)) {
                any = true;
                for (int i : group(g)) full[i] = true;
            }
        }
        return any ? full : null;
    }

    /** group 0..8 rows, 9..17 columns, 18..26 boxes */
    public static int[] group(int g) {
        int[] r = new int[N];
        for (int k = 0; k < N; k++) {
            if (g < 9) r[k] = idx(k, g);
            else if (g < 18) r[k] = idx(g - 9, k);
            else {
                int b = g - 18, bx = (b % 3) * 3, by = (b / 3) * 3;
                r[k] = idx(bx + k % 3, by + k / 3);
            }
        }
        return r;
    }

    private static boolean groupFull(boolean[] occ, int g) {
        for (int i : group(g)) if (!occ[i]) return false;
        return true;
    }

    // ------------------------------------------------------------------ moves

    /** drops tray piece {@code slot} at ox,oy; returns null if it does not fit */
    public Move place(int slot, int ox, int oy) {
        Piece p = tray[slot];
        if (over != 0 || !canPlace(p, ox, oy)) return null;
        Move m = new Move();
        for (int i = 0; i < p.cells.length; i++) {
            int c = idx(ox + p.cells[i][0], oy + p.cells[i][1]);
            color[c] = p.color;
            if (i == p.bombAt) bomb[c] = BOMB_TIMER;
            if (i == p.livingAt) living[c] = true;
        }
        tray[slot] = null;
        moves++;
        long gained = p.size();

        long clearPts = resolve(m);

        // living blocks grow every third move
        if (rules.has(Rules.LIVING) && moves % 3 == 0) {
            m.grown = grow();
            if (m.grown >= 0) clearPts += resolve(m);
        }

        if (m.groups > 0) {
            streak++;
            m.streak = streak;
            linesCleared += m.groups;
            bestCombo = Math.max(bestCombo, m.groups);
            float mult = 1f + (streak - 1) * 0.5f;
            clearPts = Math.round(clearPts * mult);
            boolean empty = filled() == 0;
            if (empty) { m.perfect = true; clearPts += 300; }
        } else {
            streak = 0;
        }

        // secret rule
        if (secret >= 0 && m.groups > 0 && secretHit(secret, m)) {
            m.secretFound = secret;
            secretsFound++;
            clearPts += SECRET_BONUS;
            int next;
            do next = rnd.nextInt(SECRETS); while (next == secret);
            secret = next;
        }

        clearPts = clearPts * (100 + Rules.bonusPercent(rules.mask)) / 100;
        gained += clearPts;
        m.points = (int) gained;
        score += gained;

        // bombs tick
        if (rules.has(Rules.BOMBS)) {
            for (int i = 0; i < CELLS; i++) {
                if (bomb[i] > 0 && color[i] != 0) {
                    bomb[i]--;
                    if (bomb[i] == 0 && m.detonated < 0) m.detonated = i;
                } else bomb[i] = 0;
            }
            if (m.detonated >= 0) { over = OVER_BOMB; return m; }
        }

        if (tray[0] == null && tray[1] == null && tray[2] == null) {
            refill();
            m.newTray = true;
        }
        if (!anyMove()) over = OVER_NO_SPACE;
        return m;
    }

    /** blasts every full group (repeating while gravity makes new ones); returns raw clear points */
    private long resolve(Move m) {
        long pts = 0;
        while (true) {
            boolean[] occ = new boolean[CELLS];
            for (int i = 0; i < CELLS; i++) occ[i] = color[i] != 0;
            List<Integer> full = new ArrayList<>();
            for (int g = 0; g < 27; g++) if (groupFull(occ, g)) full.add(g);
            if (full.isEmpty()) break;

            boolean[] kill = new boolean[CELLS];
            for (int g : full) {
                if (g < 9) m.rowsMask |= 1 << g;
                else if (g < 18) m.colsMask |= 1 << (g - 9);
                else m.boxesMask |= 1 << (g - 18);
                for (int i : group(g)) kill[i] = true;
                if (isSameColour(g)) m.secretFoundColour = true;
            }
            // bombs that get blasted explode their 3x3 neighbourhood
            boolean again = true;
            while (again) {
                again = false;
                for (int i = 0; i < CELLS; i++) {
                    if (kill[i] && bomb[i] > 0) {
                        bomb[i] = 0;
                        m.bombsBlown++;
                        pts += 40;
                        int bx = i % N, by = i / N;
                        for (int dy = -1; dy <= 1; dy++)
                            for (int dx = -1; dx <= 1; dx++) {
                                int x = bx + dx, y = by + dy;
                                if (x < 0 || y < 0 || x >= N || y >= N) continue;
                                int j = idx(x, y);
                                if (color[j] != 0 && !kill[j]) {
                                    kill[j] = true;
                                    m.exploded[j] = true;
                                    if (bomb[j] > 0) again = true;
                                }
                            }
                    }
                }
            }
            int g = full.size();
            m.groups += g;
            int cells = 0;
            for (int i = 0; i < CELLS; i++) {
                if (!kill[i]) continue;
                cells++;
                m.blasted[i] = color[i];
                if (living[i]) pts += 5;
                color[i] = 0;
                bomb[i] = 0;
                living[i] = false;
            }
            pts += (long) 18 * g * g + cells;
            if (m.chain > 0) pts += 60L * m.chain;

            if (!rules.has(Rules.GRAVITY)) break;
            m.chain++;
            if (!applyGravity(m)) break;
        }
        return pts;
    }

    private boolean isSameColour(int g) {
        int c = -1;
        for (int i : group(g)) {
            int v = color[i];
            if (v == STONE) return false;
            if (c < 0) c = v; else if (c != v) return false;
        }
        return true;
    }

    /** blocks fall down inside each column; returns true if anything moved */
    private boolean applyGravity(Move m) {
        boolean moved = false;
        for (int x = 0; x < N; x++) {
            int write = N - 1;
            for (int y = N - 1; y >= 0; y--) {
                int i = idx(x, y);
                if (color[i] == 0) continue;
                if (write != y) {
                    int j = idx(x, write);
                    color[j] = color[i]; bomb[j] = bomb[i]; living[j] = living[i];
                    m.fell[j] = m.fell[i] + (write - y);
                    color[i] = 0; bomb[i] = 0; living[i] = false; m.fell[i] = 0;
                    moved = true;
                }
                write--;
            }
        }
        return moved;
    }

    private boolean secretHit(int s, Move m) {
        switch (s) {
            case SR_CENTER: return (m.boxesMask & (1 << 4)) != 0;
            case SR_CROSS: return m.rowsMask != 0 && m.colsMask != 0;
            case SR_CORNER: return (m.boxesMask & (1 | 4 | 64 | 256)) != 0;
            case SR_PERFECT: return filled() == 0;
            case SR_TRIPLE: return m.groups >= 3;
            case SR_EDGE: return (m.rowsMask & (1 | 256)) != 0 || (m.colsMask & (1 | 256)) != 0;
            case SR_COLOR: return m.secretFoundColour;
        }
        return false;
    }

    /** a random living block spawns a child next to it; returns the new cell or -1 */
    private int grow() {
        List<int[]> options = new ArrayList<>();
        for (int i = 0; i < CELLS; i++) {
            if (!living[i] || color[i] == 0) continue;
            int x = i % N, y = i / N;
            int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int[] dd : d) {
                int nx = x + dd[0], ny = y + dd[1];
                if (nx < 0 || ny < 0 || nx >= N || ny >= N) continue;
                int j = idx(nx, ny);
                if (color[j] == 0) options.add(new int[]{i, j});
            }
        }
        if (options.isEmpty()) return -1;
        int[] o = options.get(rnd.nextInt(options.size()));
        color[o[1]] = color[o[0]];
        living[o[1]] = true;
        return o[1];
    }

    /** blitz timer ran out: grey stones drop into random empty cells */
    public Move dropStones(int count) {
        Move m = new Move();
        if (over != 0) return m;
        List<Integer> empty = new ArrayList<>();
        for (int i = 0; i < CELLS; i++) if (color[i] == 0) empty.add(i);
        for (int k = 0; k < count && !empty.isEmpty(); k++) {
            int i = empty.remove(rnd.nextInt(empty.size()));
            color[i] = STONE;
            m.stones.add(i);
        }
        streak = 0;
        if (!anyMove()) over = OVER_NO_SPACE;
        return m;
    }

    // ------------------------------------------------------------------ tray

    private void refill() {
        // make sure at least one of the three pieces fits (fair, but still challenging)
        for (int attempt = 0; attempt < 30; attempt++) {
            for (int s = 0; s < 3; s++) tray[s] = randomPiece();
            if (anyMove()) return;
        }
        tray[0] = new Piece(0, 1 + rnd.nextInt(7), -1, -1);
    }

    private Piece randomPiece() {
        // the bigger, awkward shapes become more common as the score climbs
        float hard = Math.min(1f, score / 4000f);
        float total = 0;
        float[] w = new float[Shapes.count()];
        for (int i = 0; i < w.length; i++) {
            float f = Shapes.TIER[i] == 0 ? 1.3f - 0.5f * hard : Shapes.TIER[i] == 1 ? 1f : 0.55f + 0.7f * hard;
            w[i] = Shapes.WEIGHT[i] * f;
            total += w[i];
        }
        float r = rnd.nextFloat() * total;
        int shape = 0;
        for (int i = 0; i < w.length; i++) {
            r -= w[i];
            if (r <= 0) { shape = i; break; }
        }
        int size = Shapes.CELLS[shape].length;
        int bombAt = -1, livingAt = -1;
        if (rules.has(Rules.BOMBS) && moves > 4 && rnd.nextFloat() < 0.16f) bombAt = rnd.nextInt(size);
        if (rules.has(Rules.LIVING) && rnd.nextFloat() < 0.22f) {
            livingAt = rnd.nextInt(size);
            if (livingAt == bombAt) livingAt = -1;
        }
        return new Piece(shape, 1 + rnd.nextInt(7), bombAt, livingAt);
    }

    /** rewarded ad: new pieces */
    public void refreshTray() {
        for (int s = 0; s < 3; s++) tray[s] = null;
        refill();
        if (over == OVER_NO_SPACE && anyMove()) over = 0;
    }

    /** rewarded ad after game over: the three fullest boxes are blasted and a fresh tray is dealt */
    public Move revive() {
        Move m = new Move();
        revives++;
        Integer[] boxes = {0, 1, 2, 3, 4, 5, 6, 7, 8};
        int[] fill = new int[9];
        for (int b = 0; b < 9; b++) for (int i : group(18 + b)) if (color[i] != 0) fill[b]++;
        java.util.Arrays.sort(boxes, (a, b) -> fill[b] - fill[a]);
        for (int k = 0; k < 3; k++) {
            m.boxesMask |= 1 << boxes[k];
            for (int i : group(18 + boxes[k])) {
                if (color[i] != 0) m.blasted[i] = color[i];
                color[i] = 0; bomb[i] = 0; living[i] = false;
            }
        }
        // defuse every remaining bomb a little
        for (int i = 0; i < CELLS; i++) if (bomb[i] > 0) bomb[i] = Math.max(bomb[i], 5);
        over = 0;
        for (int s = 0; s < 3; s++) tray[s] = null;
        refill();
        m.newTray = true;
        return m;
    }

    /** debug / store screenshots: a board one move away from a triple blast */
    public void demoBoard() {
        java.util.Arrays.fill(color, 0);
        for (int y = 6; y < 9; y++)
            for (int x = 0; x < 9; x++)
                if (!((x == 4 || x == 5) && y >= 7)) color[idx(x, y)] = 1 + (x + y) % 7;
        int[] extra = {2, 3, 10, 11, 12, 19, 28, 29, 37, 33, 34, 42, 43, 44, 24, 25, 16};
        for (int i : extra) color[i] = 1 + i % 7;
        if (rules.has(Rules.LIVING)) { living[11] = true; living[43] = true; living[60] = true; }
        if (rules.has(Rules.BOMBS)) { bomb[29] = 4; bomb[66] = 2; }
        int sq = 0;
        for (int i = 0; i < Shapes.count(); i++) if (Shapes.CELLS[i].length == 4 && new Piece(i, 1, -1, -1).w == 2 && new Piece(i, 1, -1, -1).h == 2) sq = i;
        tray[0] = new Piece(sq, 5, -1, -1);
        score = 2480;
        streak = 2;
    }

    // ------------------------------------------------------------------ save / load

    public String save() {
        StringBuilder sb = new StringBuilder("v1;");
        sb.append(rules.mask).append(';').append(score).append(';').append(streak).append(';').append(moves).append(';')
                .append(secret).append(';').append(secretsFound).append(';').append(revives).append(';')
                .append(bestCombo).append(';').append(linesCleared).append(';');
        for (int i = 0; i < CELLS; i++) sb.append((char) ('0' + color[i]));
        sb.append(';');
        for (int i = 0; i < CELLS; i++) sb.append((char) ('0' + bomb[i]));
        sb.append(';');
        for (int i = 0; i < CELLS; i++) sb.append(living[i] ? '1' : '0');
        for (Piece p : tray) {
            sb.append(';');
            if (p == null) sb.append('-');
            else sb.append(p.shape).append(',').append(p.color).append(',').append(p.bombAt).append(',').append(p.livingAt);
        }
        return sb.toString();
    }

    public static Game load(String s, long seed) {
        try {
            String[] f = s.split(";");
            if (!"v1".equals(f[0])) return null;
            Game g = new Game(new Rules(Integer.parseInt(f[1])), seed);
            g.score = Long.parseLong(f[2]);
            g.streak = Integer.parseInt(f[3]);
            g.moves = Integer.parseInt(f[4]);
            g.secret = Integer.parseInt(f[5]);
            g.secretsFound = Integer.parseInt(f[6]);
            g.revives = Integer.parseInt(f[7]);
            g.bestCombo = Integer.parseInt(f[8]);
            g.linesCleared = Integer.parseInt(f[9]);
            for (int i = 0; i < CELLS; i++) {
                g.color[i] = f[10].charAt(i) - '0';
                g.bomb[i] = f[11].charAt(i) - '0';
                g.living[i] = f[12].charAt(i) == '1';
            }
            for (int t = 0; t < 3; t++) {
                String p = f[13 + t];
                if (p.equals("-")) { g.tray[t] = null; continue; }
                String[] q = p.split(",");
                int shape = Integer.parseInt(q[0]);
                if (shape < 0 || shape >= Shapes.count()) return null;
                g.tray[t] = new Piece(shape, Integer.parseInt(q[1]), Integer.parseInt(q[2]), Integer.parseInt(q[3]));
            }
            if (g.tray[0] == null && g.tray[1] == null && g.tray[2] == null) g.refill();
            if (!g.anyMove()) return null;
            return g;
        } catch (Exception e) {
            return null;
        }
    }
}
