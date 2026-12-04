package com.maximasoft.sudokublast.engine;

/** One block shape in the tray. */
public final class Piece {
    public final int shape;
    public final int[][] cells;
    public final int color;      // 1..7
    public final int bombAt;     // index into cells carrying a bomb, or -1
    public final int livingAt;   // index into cells that is alive, or -1
    public final int w, h;

    public Piece(int shape, int color, int bombAt, int livingAt) {
        this.shape = shape;
        this.cells = Shapes.CELLS[shape];
        this.color = color;
        this.bombAt = bombAt;
        this.livingAt = livingAt;
        int mw = 0, mh = 0;
        for (int[] c : cells) { mw = Math.max(mw, c[0] + 1); mh = Math.max(mh, c[1] + 1); }
        w = mw;
        h = mh;
    }

    public int size() { return cells.length; }
}
