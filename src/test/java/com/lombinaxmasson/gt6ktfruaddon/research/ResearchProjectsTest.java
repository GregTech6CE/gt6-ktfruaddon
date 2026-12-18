package com.lombinaxmasson.gt6ktfruaddon.research;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.HashMap;

import com.lombinaxmasson.gt6ktfruaddon.core.machine.PuzzleShape;
import gregtech.api.addon.platform.BehaviorState;
import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.energy.EnergyType;
import org.junit.jupiter.api.Test;

class ResearchProjectsTest {
    private final HashMap<String, Object> data = new HashMap<>();
    private final BehaviorState state = (BehaviorState) Proxy.newProxyInstance(getClass().getClassLoader(),
            new Class<?>[]{BehaviorState.class}, (object, method, args) -> {
                String key = (String) args[0];
                return switch (method.getName()) {
                    case "getInt" -> data.getOrDefault(key, 0);
                    case "getBoolean" -> data.getOrDefault(key, false);
                    case "getLong" -> data.getOrDefault(key, 0L);
                    case "getString" -> data.getOrDefault(key, "");
                    case "setInt", "setLong", "setBoolean", "setString" -> data.put(key, args[1]);
                    default -> throw new AssertionError(method);
                };
            });
    private final MachineBehaviorContext context = (MachineBehaviorContext) Proxy.newProxyInstance(
            getClass().getClassLoader(), new Class<?>[]{MachineBehaviorContext.class}, (object, method, args) -> {
                if (method.getName().equals("state")) return state;
                throw new AssertionError(method);
            });

    @Test void inventoryOfSourceTasks() {
        assertEquals(74, ResearchProjects.ALL.size());
        var all = ResearchProjects.ALL.stream().flatMap(p -> p.tasks().stream()).toList();
        assertEquals(383, all.size());
        assertEquals(1, all.stream().filter(task -> task.subject().startsWith("?")).count());
        assertEquals(3, all.stream().filter(task -> task.subject().equals("plate/Polycarbonate")).count());
        assertEquals(87, all.stream().filter(t -> t.kind().startsWith("MiniGame")).count());
        assertEquals(160, ResearchProjects.ALL.stream().mapToInt(p -> p.unlocks().size()).sum());
        assertTrue(ResearchProjects.byId(5).tasks().stream().anyMatch(t -> t.subject().startsWith("?ST.make")
                && t.required() == 2));
        var monitor = new ResearchMonitor();
        assertTrue(monitor.view(context).length() < 200);
        assertTrue(ResearchProjects.select(state, 1));
        var work = ResearchProjects.find(state, "ItemConsumeTaskSimple", ignored -> true);
        work.accept(13);
        String display = monitor.displayView(monitor.view(context));
        assertTrue(display.startsWith("projects|1|0,"));
        assertTrue(display.contains("wireFine/Copper:13/32"));
        assertTrue(display.contains(";unlocks:"));
        work.accept(19);
        display = monitor.displayView(monitor.view(context));
        assertTrue(display.contains("wireFine/Copper:32/32"));
        assertTrue(display.contains("|3," + ResearchProjects.byId(3).name() + ",1;"));
    }

    @Test void switchingProjectsKeepsProgressButCannotApplyOldWork() {
        assertFalse(ResearchProjects.select(state, 3));
        assertTrue(ResearchProjects.select(state, 1));
        var work = ResearchProjects.find(state, "ItemConsumeTaskSimple", t -> true);
        assertEquals(12, work.accept(12));
        assertTrue(ResearchProjects.select(state, 2));
        assertEquals(0, work.accept(20));
        assertTrue(ResearchProjects.select(state, 1));
        assertEquals(20, work.accept(Long.MAX_VALUE));
        assertTrue(ResearchProjects.select(state, 3));
        assertEquals(0, work.accept(1));
    }

    @Test void subatomicObservationNeedsAllFourPayments() {
        var monitor = new ResearchMonitor();
        state.setLong("analysis", 192);
        assertFalse(monitor.press(context, 73));
        state.setBoolean("completed.55", true);
        assertTrue(monitor.press(context, 73));
        assertEquals(0, monitor.receive(context, EnergyType.EU, 32768, 16384, true));
        assertEquals(0, monitor.receive(context, EnergyType.QU, 32767, 16384, true));
        assertEquals(16384, monitor.receive(context, EnergyType.QU, 32768, Long.MAX_VALUE, false));
        assertEquals(0L, state.getLong("task.73.0"));
        assertEquals(16384, monitor.receive(context, EnergyType.QU, 32768, Long.MAX_VALUE, true));
        assertEquals(536870912L, state.getLong("task.73.0"));
        assertEquals(128, QuantumResearch.task(state, false).accept(192));
        assertNull(QuantumResearch.task(state, true));
        assertNull(ResearchProjects.find(state, "ComputeTask", t -> "Normal".equals(t.subject())));
        assertEquals(4194304, ResearchProjects.find(state, "ComputeTask", t -> true).accept(Long.MAX_VALUE));
        assertFalse(ResearchProjects.byId(73).complete(state));
        assertEquals(512, ResearchProjects.find(state, "MiniGameIdentifyTask", t -> true).accept(512));
        assertTrue(ResearchProjects.byId(73).complete(state));
        assertFalse(monitor.press(context, 73));
    }

    @Test void linkPathsCannotLeaveBoardOrCrossOccupiedCells() {
        char[] board = new char[64];
        Arrays.fill(board, 'B');
        board[0] = board[7] = 'A';
        assertFalse(ResearchGames.connect(board, 0, 7));
        Arrays.fill(board, 8, 16, '.');
        assertTrue(ResearchGames.connect(board, 0, 7));
        board[12] = 'C';
        assertFalse(ResearchGames.connect(board, 0, 7));
        assertFalse(ResearchGames.connect(board, 0, 0));
    }

    @Test void adjustablePuzzleKeepsSettingsAndValidatesLargeButtonIds() {
        var game = "MiniGameFillTask";
        assertEquals(5, ResearchGames.size(state));
        assertEquals(10, ResearchGames.count(state));
        state.setInt("size", 24);
        state.setInt("count", 63);
        ResearchGames.start(state, game, 1);
        assertEquals(63, state.getString("pieces").split(",").length);
        assertEquals(576, state.getString("board").length());
        assertEquals(6, ResearchGames.view(context, game).split("\\|").length);
        for (int i = 0; i < 63; i++) {
            assertEquals(i, PuzzleShape.index(PuzzleShape.tile(i)));
            assertNotEquals('|', PuzzleShape.tile(i));
            assertNotEquals('.', PuzzleShape.tile(i));
        }
        assertFalse(ResearchGames.press(context, game, 599));
        assertFalse(ResearchGames.press(context, game, 665));
        assertTrue(ResearchGames.press(context, game, 662));
        state.setString("pieces", "1,".repeat(62) + "3");
        assertFalse(ResearchGames.press(context, game, 575));
        assertEquals(".".repeat(576), state.getString("board"));
        assertTrue(ResearchGames.press(context, game, 663));
        assertTrue(ResearchGames.press(context, game, 551));
        assertEquals(PuzzleShape.tile(62), state.getString("board").charAt(575));
        assertTrue(ResearchGames.press(context, game, 575));
        assertEquals(".".repeat(576), state.getString("board"));
        state.setInt("size", 4);
        assertTrue(ResearchGames.press(context, game, 664));
        assertEquals(16, state.getString("pieces").split(",").length);
        assertEquals(0, state.getLong("scores"));
    }

    @Test void gamesOnlyCreditLegalMoves() {
        var game = "MiniGameIdentifyTask";
        ResearchGames.start(state, game, 1);
        assertFalse(ResearchGames.press(context, game, 100));
        assertTrue(ResearchGames.press(context, game, state.getInt("target")));
        assertEquals(2, state.getInt("level"));
        assertEquals(1, state.getLong("scores"));
        ResearchGames.press(context, game, (state.getInt("target") + 1) % 25);
        assertEquals(1, state.getInt("level"));
        assertEquals(1, state.getLong("scores"));
        game = "MiniGameFillTask";
        ResearchGames.start(state, game, 1);
        state.setString("pieces", "15,1,31,15,1,7,3,7,1,1");
        int[] places = {0, 4, 5, 10, 14, 15, 18, 20, 23, 24};
        for (int i = 0; i < 10; i++) {
            assertTrue(ResearchGames.press(context, game, 600 + i));
            assertTrue(ResearchGames.press(context, game, places[i]));
        }
        assertEquals(1 + FillPuzzle.score(5, 10), state.getLong("scores"));
        assertEquals(".".repeat(25), state.getString("board"));
    }
}
