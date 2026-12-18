package com.lombinaxmasson.gt6ktfruaddon.research;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Random;

/** Server-side Fill the Pack rules from kTFRUAddon 37c60c5, ResearchTableFillInPack.PuzzleGame. */
final class FillPuzzle {
    private FillPuzzle() {}

    static BigInteger[] generate(int size, int count, Random rng) {
        int cells = size * size;
        int target = Math.min(count, cells);
        var board = new BitSet(cells);
        board.set(0, cells);
        var regions = new ArrayList<BitSet>();
        regions.add(board);
        var queue = new int[cells];
        while (regions.size() < target) {
            int largest = 0;
            for (int i = 1; i < regions.size(); i++) {
                if (regions.get(i).cardinality() > regions.get(largest).cardinality()) largest = i;
            }
            var remaining = regions.remove(largest);
            regions.add(split(remaining, size, rng, queue));
            regions.add(remaining);
        }
        var pieces = new BigInteger[regions.size()];
        for (int i = 0; i < pieces.length; i++) pieces[i] = normalize(regions.get(i), size);
        return pieces;
    }

    /** Grow a connected 40–60% share. Only the complement needs a connectivity check. */
    private static BitSet split(BitSet region, int size, Random rng, int[] queue) {
        int n = region.cardinality();
        int min = Math.max(1, (int) (n * 0.4));
        int max = Math.min(n - 1, (int) (n * 0.6));
        for (int attempt = 0; attempt < 5; attempt++) {
            int seed = region.nextSetBit(0);
            for (int skip = rng.nextInt(n); skip > 0; skip--) seed = region.nextSetBit(seed + 1);
            int target = min + rng.nextInt(max - min + 1);
            var piece = grow(region, size, seed, target, rng, queue);
            region.andNot(piece);
            if (grow(region, size, region.nextSetBit(0), n - target, null, queue).equals(region)) return piece;
            region.or(piece);
        }

        // The last vertex of a BFS is a leaf of its spanning tree. Detaching that one cell
        // always leaves the rest connected, even on a thin shape with articulation points.
        grow(region, size, region.nextSetBit(0), n, null, queue);
        int leaf = queue[n - 1];
        region.clear(leaf);
        var single = new BitSet();
        single.set(leaf);
        return single;
    }

    private static BitSet grow(BitSet region, int size, int seed, int target, Random rng, int[] queue) {
        var visited = new BitSet();
        visited.set(seed);
        queue[0] = seed;
        int count = 1;
        int[] neighbors = new int[4];
        for (int head = 0; head < count && count < target; head++) {
            int cell = queue[head];
            neighbors[0] = cell % size == size - 1 ? -1 : cell + 1;
            neighbors[1] = cell % size == 0 ? -1 : cell - 1;
            neighbors[2] = cell + size;
            neighbors[3] = cell - size;
            if (rng != null) {
                for (int i = 3; i > 0; i--) {
                    int j = rng.nextInt(i + 1);
                    int tmp = neighbors[i];
                    neighbors[i] = neighbors[j];
                    neighbors[j] = tmp;
                }
            }
            for (int next : neighbors) {
                if (next < 0 || !region.get(next) || visited.get(next)) continue;
                visited.set(next);
                queue[count++] = next;
                if (count == target) break;
            }
        }
        return visited;
    }

    private static BigInteger normalize(BitSet shape, int size) {
        int left = size;
        for (int i = shape.nextSetBit(0); i >= 0; i = shape.nextSetBit(i + 1)) left = Math.min(left, i % size);
        int offset = shape.nextSetBit(0) / size * size + left;
        BigInteger mask = BigInteger.ZERO;
        for (int i = shape.nextSetBit(0); i >= 0; i = shape.nextSetBit(i + 1)) mask = mask.setBit(i - offset);
        return mask;
    }

    /** Upstream transforms (x, y) to (y, -x), then moves the bounding box back to the origin. */
    static BigInteger rotate(BigInteger mask, int size) {
        var rotated = new BitSet();
        for (int i = 0; i < size * size; i++) {
            if (mask.testBit(i)) rotated.set((size - 1 - i % size) * size + i / size);
        }
        return normalize(rotated, size);
    }

    static long score(int size, int count) {
        count = Math.min(count, size * size);
        double complexity = Math.pow(size, 1.8);
        double ratio = count / (double) (size * size);
        double value = complexity * Math.exp(-8 * Math.pow(ratio - 0.25, 2))
                * (1 - Math.exp(-count / (size * 0.8)));
        double minimum = Math.sqrt(size + count / 4f);
        return Math.round(Math.pow(Math.max(minimum, Math.min(value, complexity * 10)), 1.3));
    }
}
