package com.maximasoft.sudokublast.engine;

/** Optional rules that can be mixed on top of the classic game. */
public final class Rules {
    public static final int SECRET = 1, LIVING = 2, THREE_D = 4, GRAVITY = 8, BOMBS = 16, BLITZ = 32;
    public static final int[] ALL = {SECRET, LIVING, THREE_D, GRAVITY, BOMBS, BLITZ};

    public final int mask;

    public Rules(int mask) { this.mask = mask; }

    public boolean has(int rule) { return (mask & rule) != 0; }

    /** extra score (percent) for the harder rules */
    public static int bonusPercent(int mask) {
        int p = 0;
        if ((mask & LIVING) != 0) p += 20;
        if ((mask & BOMBS) != 0) p += 30;
        if ((mask & BLITZ) != 0) p += 30;
        if ((mask & SECRET) != 0) p += 10;
        return p;
    }
}
