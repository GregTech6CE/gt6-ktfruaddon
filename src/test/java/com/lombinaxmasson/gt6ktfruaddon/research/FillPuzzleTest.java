package com.lombinaxmasson.gt6ktfruaddon.research;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigInteger;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;
import org.junit.jupiter.api.Test;

final class FillPuzzleTest {
    @Test void connectedAndNormalizedAtAllSizes() {
        assertTimeout(Duration.ofSeconds(5), () -> {
            var rng = new Random(37);
            for (int size = 4; size <= 24; size++) {
                for (int count : new int[]{4, 10, 27, 63}) {
                    var pieces = FillPuzzle.generate(size, count, rng);
                    assertEquals(Math.min(size * size, count), pieces.length);
                    int total = 0;
                    for (var shape : pieces) {
                        assertTrue(shape.signum() > 0 && shape.bitLength() <= size * size);
                        assertTrue(shape.getLowestSetBit() < size);
                        assertTrue(touchesLeftEdge(shape, size));
                        assertEquals(shape.bitCount(), flood(shape, size));
                        total += shape.bitCount();
                        BigInteger rotated = shape;
                        for (int n = 0; n < 4; n++) rotated = FillPuzzle.rotate(rotated, size);
                        assertEquals(shape, rotated);
                    }
                    assertEquals(size * size, total);
                }
            }
        });
    }

    private static boolean touchesLeftEdge(BigInteger shape, int size) {
        for (int i = 0; i < shape.bitLength(); i += size) if (shape.testBit(i)) return true;
        return false;
    }

    private static int flood(BigInteger shape, int size) {
        var queue = new ArrayDeque<Integer>();
        int first = shape.getLowestSetBit();
        queue.add(first);
        shape = shape.clearBit(first);
        int visited = 0;
        while (!queue.isEmpty()) {
            int i = queue.remove();
            visited++;
            for (int next : new int[]{i - size, i + size, i - 1, i + 1}) {
                if (next < 0 || Math.abs(next % size - i % size) > 1 || !shape.testBit(next)) continue;
                shape = shape.clearBit(next);
                queue.add(next);
            }
        }
        return visited;
    }

    @Test void piecesCanReconstructTheOriginalSquareWithoutRotation() {
        var shapes = FillPuzzle.generate(5, 10, new Random(101));
        assertArrayEquals(shapes, FillPuzzle.generate(5, 10, new Random(101)));
        Arrays.sort(shapes, Comparator.comparingInt(BigInteger::bitCount).reversed());
        assertTrue(fits(shapes, 0, BigInteger.ZERO));
    }

    private static boolean fits(BigInteger[] shapes, int index, BigInteger board) {
        if (index == shapes.length) return board.bitCount() == 25;
        var shape = shapes[index];
        int width = 0;
        for (int i = 0; i < shape.bitLength(); i++) if (shape.testBit(i)) width = Math.max(width, i % 5 + 1);
        for (int offset = 0; offset + shape.bitLength() <= 25; offset++) {
            if (offset % 5 + width > 5) continue;
            var moved = shape.shiftLeft(offset);
            if (board.and(moved).signum() == 0 && fits(shapes, index + 1, board.or(moved))) return true;
        }
        return false;
    }

    @Test void rotationMatchesSourceCoordinatesAndNormalizesAnOffsetShape() {
        var shape = BigInteger.ZERO.setBit(6).setBit(7).setBit(8).setBit(11);
        var expected = BigInteger.ZERO.setBit(0).setBit(5).setBit(10).setBit(11);
        assertEquals(expected, FillPuzzle.rotate(shape, 5));
    }

    @Test void scoreUsesActualPieceCount() {
        assertEquals(17, FillPuzzle.score(4, 4));
        assertEquals(4, FillPuzzle.score(4, 63));
        assertEquals(31, FillPuzzle.score(5, 10));
        assertEquals(325, FillPuzzle.score(12, 36));
        assertEquals(1314, FillPuzzle.score(24, 63));
    }
}
