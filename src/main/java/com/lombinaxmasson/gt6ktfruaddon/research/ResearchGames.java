package com.lombinaxmasson.gt6ktfruaddon.research;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

import com.lombinaxmasson.gt6ktfruaddon.core.machine.PuzzleShape;
import gregtech.api.addon.platform.BehaviorState;
import gregtech.api.addon.platform.MachineBehaviorContext;

/** Button numbers describe moves only. All board checks, level changes and scores are server-side. */
final class ResearchGames {
    private ResearchGames() {}

    static String view(MachineBehaviorContext ctx, String game) {
        var s = ctx.state();
        if (s.getInt("level") == 0) start(s, game, 1);
        return game + "|" + s.getInt("level") + "|" + s.getLong("scores") + "|"
                + s.getString("board") + "|" + s.getInt("selected") + "|" + s.getString("pieces");
    }

    static boolean press(MachineBehaviorContext ctx, String game, int button) {
        var s = ctx.state();
        if (button < 0 || s.getInt("level") == 0) return false;
        boolean puzzle = game.equals("MiniGameFillTask");
        if (button == (puzzle ? 664 : 111)) {
            start(s, game, 1);
            return true;
        }
        int level = s.getInt("level");
        switch (game) {
            case "MiniGameIdentifyTask" -> {
                int size = Math.min(10, 5 + (level - 1) / 3);
                if (button >= size * size) return false;
                if (button == s.getInt("target")) {
                    reward(s, Math.max(1L, Math.round(1 + .15 * level * level)));
                    start(s, game, level + 1);
                } else start(s, game, 1);
            }
            case "MiniGameCurrentControlTask" -> {
                if (button >= 64) return false;
                char[] board = s.getString("board").toCharArray();
                if (board[button] == '.') return false;
                int from = s.getInt("selected");
                if (from == button) s.setInt("selected", -1);
                else if (from < 0 || board[from] != board[button] || !connect(board, from, button))
                    s.setInt("selected", button);
                else {
                    board[from] = board[button] = '.';
                    reward(s, 10L * level);
                    s.setInt("selected", -1);
                    s.setString("board", new String(board));
                    if (new String(board).equals(".".repeat(64))) start(s, game, level + 1);
                }
            }
            case "MiniGameFillTask" -> { return fill(s, button); }
            default -> { return false; }
        }
        return true;
    }

    static void start(BehaviorState s, String game, int level) {
        s.setInt("level", level);
        s.setInt("selected", -1);
        Random rng = new Random();
        switch (game) {
            case "MiniGameIdentifyTask" -> {
                int size = Math.min(10, 5 + (level - 1) / 3);
                int difference = Math.max(1, 36 - level * 2);
                int color = rng.nextInt(1 << 24);
                int other = 0;
                for (int shift = 0; shift < 24; shift += 8) {
                    int value = (color >> shift) & 255;
                    int diff = rng.nextBoolean() ? difference : -difference;
                    if (value + diff < 0 || value + diff > 255) diff = -diff;
                    other |= (value + diff) << shift;
                }
                int target = rng.nextInt(size * size);
                s.setInt("target", target);
                s.setString("board", size + "," + color + "," + other + "," + target);
            }
            case "MiniGameCurrentControlTask" -> {
                var tiles = new ArrayList<Character>();
                for (int i = 0; i < 32; i++) {
                    char type = (char) ('A' + rng.nextInt(16));
                    tiles.add(type);
                    tiles.add(type);
                }
                Collections.shuffle(tiles, rng);
                var grid = new StringBuilder();
                tiles.forEach(tile -> grid.append(tile.charValue()));
                s.setString("board", grid.toString());
            }
            case "MiniGameFillTask" -> {
                int size = size(s);
                var masks = FillPuzzle.generate(size, count(s), rng);
                var pieces = new java.util.StringJoiner(",");
                for (var mask : masks) pieces.add(mask.toString());
                s.setString("board", ".".repeat(size * size));
                s.setString("pieces", pieces.toString());
            }
        }
    }

    private static void reward(BehaviorState s, long amount) {
        long bank = s.getLong("scores");
        s.setLong("scores", bank + Math.min(Long.MAX_VALUE - bank, amount));
    }

    // The original board forbids routes outside the 8x8 grid. Enumerate both possible bend axes.
    static boolean connect(char[] board, int a, int b) {
        if (a == b || board[a] == '.' || board[a] != board[b]) return false;
        for (int i = 0; i < 8; i++) {
            if (route(board, a, a / 8 * 8 + i, b / 8 * 8 + i, b)
                    || route(board, a, i * 8 + a % 8, i * 8 + b % 8, b)) return true;
        }
        return false;
    }

    private static boolean route(char[] board, int a, int x, int y, int b) {
        return clear(board, a, x, a, b) && clear(board, x, y, a, b) && clear(board, y, b, a, b);
    }

    private static boolean clear(char[] board, int start, int end, int a, int b) {
        int step = Integer.compare(end, start) * (start / 8 == end / 8 ? 1 : 8);
        for (int pos = start; ; pos += step) {
            if (pos != a && pos != b && board[pos] != '.') return false;
            if (pos == end) return true;
        }
    }

    static int size(BehaviorState state) {
        int saved = state.getInt("size");
        return saved == 0 ? 5 : Math.clamp(saved, 4, 24);
    }

    static int count(BehaviorState state) {
        int saved = state.getInt("count");
        return saved == 0 ? 10 : Math.clamp(saved, 4, 63);
    }

    // Settings apply to the next puzzle. The current board keeps its own dimensions and score.
    private static boolean fill(BehaviorState s, int button) {
        int id = s.getInt("selected");
        char[] grid = s.getString("board").toCharArray();
        int size = (int) Math.sqrt(grid.length);
        if (size < 4 || size > 24 || size * size != grid.length) return false;
        String[] masks = s.getString("pieces").split(",");
        boolean cell = button < grid.length;
        if (button >= 600 && button < 663 || cell && grid[button] != '.') {
            id = cell ? PuzzleShape.index(grid[button]) : button - 600;
            if (id < 0 || id >= masks.length) return false;
            char tile = PuzzleShape.tile(id);
            for (int i = 0; i < grid.length; i++) if (grid[i] == tile) grid[i] = '.';
            s.setString("board", new String(grid));
            s.setInt("selected", id);
            return true;
        }
        if (id < 0 || id >= masks.length) return false;
        var mask = new BigInteger(masks[id]);
        if (button == 663) {
            masks[id] = FillPuzzle.rotate(mask, size).toString();
            s.setString("pieces", String.join(",", masks));
            return true;
        }
        if (!cell) return false;
        // Mutate a local copy. An out-of-bounds move must leave the whole piece in hand.
        for (int i = 0; i < mask.bitLength(); i++) if (mask.testBit(i)) {
            if (button + i >= grid.length || button % size + i % size >= size || grid[button + i] != '.')
                return false;
            grid[button + i] = PuzzleShape.tile(id);
        }
        String result = new String(grid);
        s.setString("board", result);
        s.setInt("selected", -1);
        if (!result.contains(".")) {
            reward(s, FillPuzzle.score(size, masks.length));
            start(s, "MiniGameFillTask", 1);
        }
        return true;
    }
}
