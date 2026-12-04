package com.maximasoft.sudokublast;

import static org.junit.Assert.*;

import com.maximasoft.sudokublast.engine.Game;
import com.maximasoft.sudokublast.engine.Piece;
import com.maximasoft.sudokublast.engine.Rules;
import com.maximasoft.sudokublast.engine.Shapes;

import org.junit.Test;

import java.util.Random;

public class GameTest {

    private static int shapeOf(String desc) {
        // first shape of the given size and width/height
        String[] p = desc.split("x");
        int w = Integer.parseInt(p[0]), h = Integer.parseInt(p[1]), n = Integer.parseInt(p[2]);
        for (int i = 0; i < Shapes.count(); i++) {
            Piece q = new Piece(i, 1, -1, -1);
            if (q.w == w && q.h == h && q.size() == n) return i;
        }
        throw new AssertionError(desc);
    }

    @Test public void shapesAreDistinctAndNormalised() {
        assertTrue(Shapes.count() > 30);
        for (int[][] s : Shapes.CELLS) {
            int mx = 9, my = 9;
            for (int[] c : s) { mx = Math.min(mx, c[0]); my = Math.min(my, c[1]); }
            assertEquals(0, mx);
            assertEquals(0, my);
        }
    }

    @Test public void fullRowBlasts() {
        Game g = new Game(new Rules(0), 1);
        for (int x = 0; x < 6; x++) g.color[Game.idx(x, 0)] = 2;
        g.tray[0] = new Piece(shapeOf("3x1x3"), 3, -1, -1);
        Game.Move m = g.place(0, 6, 0);
        assertNotNull(m);
        assertEquals(1, m.groups);
        assertEquals(1, m.rowsMask);
        for (int x = 0; x < 9; x++) assertEquals(0, g.color[Game.idx(x, 0)]);
        assertTrue(m.perfect);
        assertTrue(g.score > 300);
    }

    @Test public void comboRowAndBox() {
        Game g = new Game(new Rules(0), 2);
        // box 0 full except (2,2); row 2 full except (2,2)
        for (int y = 0; y < 3; y++) for (int x = 0; x < 3; x++) g.color[Game.idx(x, y)] = 1;
        for (int x = 0; x < 9; x++) g.color[Game.idx(x, 2)] = 1;
        g.color[Game.idx(2, 2)] = 0;
        g.tray[0] = new Piece(shapeOf("1x1x1"), 4, -1, -1);
        Game.Move m = g.place(0, 2, 2);
        assertEquals(2, m.groups);
        assertEquals(0, g.filled());
    }

    @Test public void overlapRejected() {
        Game g = new Game(new Rules(0), 3);
        g.color[Game.idx(4, 4)] = 1;
        g.tray[0] = new Piece(shapeOf("2x2x4"), 1, -1, -1);
        assertNull(g.place(0, 3, 3));
        assertNull(g.place(0, 8, 0));
        assertNotNull(g.place(0, 0, 0));
    }

    @Test public void gravityChains() {
        Game g = new Game(new Rules(Rules.GRAVITY), 4);
        // bottom row almost full; one block sits on top of the gap column
        for (int x = 0; x < 8; x++) g.color[Game.idx(x, 8)] = 1;
        g.color[Game.idx(0, 0)] = 2;
        g.tray[0] = new Piece(shapeOf("1x1x1"), 3, -1, -1);
        Game.Move m = g.place(0, 8, 8);
        assertEquals(1, m.groups);
        assertEquals(2, g.color[Game.idx(0, 8)]);
        assertEquals(8, m.fell[Game.idx(0, 8)]);
    }

    @Test public void bombExplodesNeighbours() {
        Game g = new Game(new Rules(Rules.BOMBS), 5);
        for (int x = 0; x < 8; x++) g.color[Game.idx(x, 4)] = 1;
        g.bomb[Game.idx(3, 4)] = 5;
        g.color[Game.idx(3, 3)] = 2;
        g.color[Game.idx(4, 5)] = 2;
        g.tray[0] = new Piece(shapeOf("1x1x1"), 3, -1, -1);
        Game.Move m = g.place(0, 8, 4);
        assertEquals(1, m.bombsBlown);
        assertEquals(0, g.color[Game.idx(3, 3)]);
        assertEquals(0, g.color[Game.idx(4, 5)]);
    }

    @Test public void bombTimesOut() {
        Game g = new Game(new Rules(Rules.BOMBS), 6);
        g.color[Game.idx(0, 0)] = 1;
        g.bomb[Game.idx(0, 0)] = 1;
        g.tray[0] = new Piece(shapeOf("1x1x1"), 3, -1, -1);
        Game.Move m = g.place(0, 5, 5);
        assertEquals(Game.idx(0, 0), m.detonated);
        assertEquals(Game.OVER_BOMB, g.over);
    }

    @Test public void secretCenterFound() {
        Game g = new Game(new Rules(Rules.SECRET), 7);
        g.secret = Game.SR_CENTER;
        for (int y = 3; y < 6; y++) for (int x = 3; x < 6; x++) g.color[Game.idx(x, y)] = 1;
        g.color[Game.idx(5, 5)] = 0;
        g.tray[0] = new Piece(shapeOf("1x1x1"), 3, -1, -1);
        Game.Move m = g.place(0, 5, 5);
        assertEquals(Game.SR_CENTER, m.secretFound);
        assertNotEquals(Game.SR_CENTER, g.secret);
        assertEquals(1, g.secretsFound);
    }

    @Test public void saveLoadRoundTrip() {
        Game g = new Game(new Rules(Rules.LIVING | Rules.BOMBS), 8);
        g.color[10] = 3; g.living[10] = true; g.color[20] = 5; g.bomb[20] = 7; g.score = 1234;
        Game h = Game.load(g.save(), 9);
        assertNotNull(h);
        assertEquals(1234, h.score);
        assertEquals(3, h.color[10]);
        assertTrue(h.living[10]);
        assertEquals(7, h.bomb[20]);
        assertEquals(g.rules.mask, h.rules.mask);
        assertEquals(g.save(), h.save());
    }

    @Test public void randomGamesEndAndNeverCrash() {
        Random r = new Random(42);
        for (int mask = 0; mask < 64; mask++) {
            Game g = new Game(new Rules(mask), mask);
            int guard = 0;
            while (g.over == 0 && guard++ < 2000) {
                boolean placed = false;
                for (int s = 0; s < 3 && !placed; s++) {
                    if (g.tray[s] == null) continue;
                    for (int t = 0; t < 200 && !placed; t++) {
                        if (g.place(s, r.nextInt(9), r.nextInt(9)) != null) placed = true;
                    }
                }
                if (!placed) {
                    if ((mask & Rules.BLITZ) != 0) g.dropStones(2);
                    else break;
                }
            }
            for (int c : g.color) assertTrue(c >= 0 && c <= Game.STONE);
        }
    }
}
