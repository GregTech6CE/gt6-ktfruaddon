package com.lombinaxmasson.gt6ktfruaddon.client;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.lombinaxmasson.gt6ktfruaddon.core.machine.PuzzleShape;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** Local browsing never changes the shared monitor selection. Only the start button requests a change. */
final class ResearchPanel {
    private static final int INK = 0xff102127, TEXT = 0xffe4f2f4, GREEN = 0xff80edb8, AMBER = 0xffffce75;
    private static final int[] COLORS = {0xff8bc6ff, 0xffc894ff, 0xff60dfb7, 0xfff3cb63, 0xffed8796,
            0xffb7d777, 0xffe0956e, 0xff96a9e9, 0xff7fdee8, 0xffd4b788};
    private int project = Integer.MIN_VALUE;
    private int taskPage;
    private static final int PIECES_PER_PAGE = 4;
    private int piecePage;
    private Puzzle puzzle;
    private String previousView;
    private String[] data;
    private final List<Hit> hits = new ArrayList<>();
    private record Hit(int x, int y, int w, int h, int action) {}

    private static String label(String name) {
        return Component.translatable("gt6ktfruaddon.ui." + name).getString();
    }

    private void button(GuiGraphics g, Font font, int x, int y, int w, String label, int action) {
        g.fill(x, y, x + w, y + 12, 0xff275562);
        g.drawCenteredString(font, label, x + w / 2, y + 2, TEXT);
        hits.add(new Hit(x, y, w, 12, action));
    }

    int click(int x, int y) {
        if (puzzle != null && x >= 7 && x < 79 && y >= 6 && y < 78) {
            // Invert the rounded cell boundaries even when the side does not divide 72.
            int col = Math.ceilDiv((x - 6) * puzzle.size, 72) - 1;
            int row = Math.ceilDiv((y - 5) * puzzle.size, 72) - 1;
            return row * puzzle.size + col;
        }
        for (Hit hit : hits) if (x >= hit.x && x < hit.x + hit.w && y >= hit.y && y < hit.y + hit.h) {
            switch (hit.action) {
                case -2 -> { project--; taskPage = 0; }
                case -3 -> { project++; taskPage = 0; }
                case -4 -> taskPage++;
                case -5 -> project = Integer.MIN_VALUE;
                case -6 -> piecePage--;
                case -7 -> piecePage++;
                case -8 -> piecePage = puzzle.selected / PIECES_PER_PAGE;
                default -> { return hit.action; }
            }
            return -1;
        }
        return -1;
    }

    void draw(GuiGraphics g, Font font, String view, int left, int top) {
        hits.clear();
        if (!view.equals(previousView)) {
            previousView = view;
            data = view.split("\\|", -1);
            Puzzle next = data[0].equals("MiniGameFillTask") ? Puzzle.parse(data) : null;
            if (next == null || next.selected < 0 && next.board.chars().allMatch(c -> c == '.')) piecePage = 0;
            else if (next.selected >= 0 && (puzzle == null || puzzle.selected != next.selected))
                piecePage = next.selected / PIECES_PER_PAGE;
            puzzle = next;
        }
        g.pose().pushPose();
        g.pose().translate(left, top, 0);
        if (data[0].equals("projects")) {
            g.fill(3, 3, 152, 81, INK);
            projects(g, font, data);
        } else {
            g.fill(3, 3, 173, 81, INK);
            game(g, font, data);
        }
        g.pose().popPose();
    }

    private void projects(GuiGraphics g, Font font, String[] data) {
        int n = data.length - 2;
        if (project == Integer.MIN_VALUE) {
            project = 0;
            for (int i = 0; i < n; i++) if (data[i + 2].startsWith(data[1] + ",")) project = i;
            taskPage = 0;
        }
        project = Math.floorMod(project, n);
        String[] rows = data[project + 2].split(";");
        String[] info = rows[0].split(",");
        int id = Integer.parseInt(info[0]);
        boolean current = info[0].equals(data[1]);
        button(g, font, 6, 5, 13, "<", -2);
        button(g, font, 136, 5, 13, ">", -3);
        String title = (project + 1) + "/" + n + " " + info[1];
        g.drawCenteredString(font, font.plainSubstrByWidth(title, 114), 77, 7, current ? GREEN : TEXT);
        boolean locked = info[2].equals("0");
        String status = switch (info[2]) {
            case "2" -> label("done");
            case "1" -> label(current ? "current" : "available");
            default -> label("needs") + " " + String.join(" ", Arrays.copyOfRange(info, 3, info.length));
        };
        g.drawString(font, font.plainSubstrByWidth(status, 140), 7, 20, locked ? AMBER : GREEN, false);
        var lines = new ArrayList<String>();
        for (int i = 1; i < rows.length; i++) {
            int sep = rows[i].indexOf(':');
            String text = label(rows[i].substring(0, sep)) + " " + rows[i].substring(sep + 1)
                    .replace("?", label("missing") + " ").replace("gt6ktfruaddon:", "").replace(':', ' ');
            while (!text.isEmpty()) {
                String line = font.plainSubstrByWidth(text, 140);
                if (line.isEmpty()) break;
                lines.add(line);
                text = text.substring(line.length());
            }
        }
        int pages = Math.max(1, Math.ceilDiv(lines.size(), 3));
        taskPage %= pages;
        for (int i = 0; i < 3 && taskPage * 3 + i < lines.size(); i++)
            g.drawString(font, lines.get(taskPage * 3 + i), 7, 31 + i * 11, TEXT, false);
        button(g, font, 6, 66, 39, label("locate"), -5);
        if (pages > 1) button(g, font, 48, 66, 46, (taskPage + 1) + "/" + pages + " >", -4);
        if (!current && info[2].equals("1")) button(g, font, 97, 66, 52, label("start"), id);
    }

    private void game(GuiGraphics g, Font font, String[] data) {
        if (data[0].equals("MiniGameFillTask")) {
            fill(g, font);
            return;
        }
        boolean color = data[0].equals("MiniGameIdentifyTask");
        int selected = Integer.parseInt(data[4]);
        String[] palette = data[3].split(",");
        int size = color ? Integer.parseInt(palette[0]) : 8;
        int step = 72 / size;
        for (int i = 0; i < size * size; i++) {
            int x = 7 + i % size * step;
            int y = 6 + i / size * step;
            if (color) {
                int rgb = Integer.parseInt(palette[i == Integer.parseInt(palette[3]) ? 1 : 2]);
                g.fill(x, y, x + step - 1, y + step - 1, 0xff000000 | rgb);
            } else {
                char c = data[3].charAt(i);
                int rgb = c == '.' ? 0xff32474e : COLORS[(c - 'A') % COLORS.length];
                g.fill(x, y, x + step - 1, y + step - 1, rgb);
                if (c != '.') {
                    g.drawString(font, String.valueOf(c), x + 1, y, INK, false);
                    if (selected == i) g.renderOutline(x, y, step, step, TEXT);
                }
            }
            hits.add(new Hit(x, y, step, step, i));
        }
        g.drawString(font, label(data[0]), 83, 7, GREEN, false);
        g.drawString(font, "Lv." + data[1] + "   +" + data[2], 83, 19, TEXT, false);
        g.drawWordWrap(font, Component.literal(label(color ? "pick" : "pair")), 83, 34, 83, AMBER);
        button(g, font, 127, 66, 42, label("reset"), 111);
    }

    private record Puzzle(int size, String board, int selected, BigInteger[] masks) {
        static Puzzle parse(String[] data) {
            if (data.length != 6) return null;
            int size = (int) Math.sqrt(data[3].length());
            if (size < 4 || size > 24 || size * size != data[3].length()) return null;
            String[] shapes = data[5].split(",", -1);
            if (shapes.length < 4 || shapes.length > 63) return null;
            try {
                int selected = Integer.parseInt(data[4]);
                if (selected < -1 || selected >= shapes.length) return null;
                var masks = new BigInteger[shapes.length];
                for (int i = 0; i < shapes.length; i++) {
                    masks[i] = new BigInteger(shapes[i]);
                    if (masks[i].signum() <= 0 || masks[i].bitLength() > size * size) return null;
                }
                return new Puzzle(size, data[3], selected, masks);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
    }

    @SuppressWarnings("deprecation") // Batch up to 576 cells and their previews in one GUI draw.
    private void fill(GuiGraphics g, Font font) {
        button(g, font, 127, 67, 42, label("reset"), 664);
        if (puzzle == null) return;
        int pages = Math.ceilDiv(puzzle.masks.length, PIECES_PER_PAGE);
        piecePage = Math.floorMod(piecePage, pages);
        g.drawManaged(() -> {
            int size = puzzle.size;
            for (int i = 0; i < puzzle.board.length(); i++) {
                int id = PuzzleShape.index(puzzle.board.charAt(i));
                int x = i % size, y = i / size;
                g.fill(7 + x * 72 / size, 6 + y * 72 / size,
                        7 + (x + 1) * 72 / size - 1, 6 + (y + 1) * 72 / size - 1,
                        id < 0 ? 0xff32474e : COLORS[id % COLORS.length]);
            }
            if (puzzle.selected >= 0) {
                preview(g, puzzle.selected, 142, 5, 27);
                hits.add(new Hit(142, 5, 27, 27, -8));
            }
            for (int slot = 0; slot < PIECES_PER_PAGE; slot++) {
                int id = piecePage * PIECES_PER_PAGE + slot;
                if (id >= puzzle.masks.length) break;
                int x = 83 + slot * 22;
                preview(g, id, x, 33, 20);
                hits.add(new Hit(x, 33, 20, 20, 600 + id));
            }
        });
        g.drawString(font, label(data[0]), 83, 7, GREEN, false);
        g.drawString(font, font.plainSubstrByWidth("+" + data[2], 57), 83, 20, TEXT, false);
        if (puzzle.selected < 0) {
            g.drawCenteredString(font, puzzle.size + "×" + puzzle.size, 155, 7, TEXT);
            g.drawCenteredString(font, "×" + puzzle.masks.length, 155, 20, AMBER);
        }
        if (pages > 1) {
            button(g, font, 83, 54, 16, "<", -6);
            g.drawCenteredString(font, (piecePage + 1) + "/" + pages, 126, 56, TEXT);
            button(g, font, 153, 54, 16, ">", -7);
        }
        button(g, font, 84, 67, 39, label("rotate"), 663);
    }

    private void preview(GuiGraphics g, int id, int x, int y, int box) {
        BigInteger mask = puzzle.masks[id];
        int size = puzzle.size;
        // The server normalizes the top and left edges of every shape after rotation.
        int height = Math.ceilDiv(mask.bitLength(), size);
        int width = 0;
        for (int i = 0; i < mask.bitLength(); i++) if (mask.testBit(i)) width = Math.max(width, i % size + 1);
        int extent = Math.max(width, height);
        int span = Math.min(box - 2, extent * 5);
        int left = x + (box - width * span / extent) / 2;
        int top = y + (box - height * span / extent) / 2;
        int rgb = puzzle.board.indexOf(PuzzleShape.tile(id)) >= 0 ? 0xff45606a : COLORS[id % COLORS.length];
        g.fill(x, y, x + box, y + box, 0xff1d363e);
        for (int i = 0; i < mask.bitLength(); i++) if (mask.testBit(i)) {
            int col = i % size, row = i / size;
            int dx = left + col * span / extent, dy = top + row * span / extent;
            g.fill(dx, dy, Math.max(dx + 1, left + (col + 1) * span / extent),
                    Math.max(dy + 1, top + (row + 1) * span / extent), rgb);
        }
        if (id == puzzle.selected) g.renderOutline(x, y, box, box, TEXT);
    }
}
