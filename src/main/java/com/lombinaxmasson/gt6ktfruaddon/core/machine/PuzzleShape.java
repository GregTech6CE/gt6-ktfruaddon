package com.lombinaxmasson.gt6ktfruaddon.core.machine;

/** One character per grid cell. Keep the empty marker and the panel delimiter out of tile IDs. */
public final class PuzzleShape {
    private static final String TILES = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+";

    public static char tile(int id) { return TILES.charAt(id); }
    public static int index(char cell) { return TILES.indexOf(cell); }

    private PuzzleShape() {}
}
