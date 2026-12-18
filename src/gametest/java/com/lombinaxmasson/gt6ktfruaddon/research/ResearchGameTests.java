package com.lombinaxmasson.gt6ktfruaddon.research;

import java.util.ArrayList;
import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineEntity;
import gregtech.api.addon.platform.AddonFluids;
import gregtech.api.addon.platform.AddonTool;
import gregtech.api.energy.EnergyType;
import gregtech.api.machine.MachineFace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Ktfru.MODID)
@PrefixGameTestTemplate(false)
public final class ResearchGameTests {
    private static MachineEntity place(GameTestHelper test, int x, int z, String id) {
        var pos = test.absolutePos(new BlockPos(x, 2, z));
        var block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(Ktfru.MODID, id));
        test.getLevel().setBlockAndUpdate(pos, block.defaultBlockState());
        return (MachineEntity) test.getLevel().getBlockEntity(pos);
    }

    @GameTest(template = "machine_test")
    public static void puzzleToolsConfigureNextRound(GameTestHelper test) {
        var table = place(test, 1, 1, "research_table_circuit");
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        var game = (ResearchTable) table.behavior();
        game.view(table);
        test.assertValueEqual(table.state().getString("board").length(), 25, "initial grid");
        test.assertTrue(game.onTool(table, AddonTool.SCREWDRIVER, player, InteractionHand.MAIN_HAND, MachineFace.FRONT),
                "resize");
        test.assertTrue(game.onTool(table, AddonTool.MONKEY_WRENCH, player, InteractionHand.MAIN_HAND, MachineFace.FRONT),
                "piece count");
        test.assertValueEqual(table.state().getString("board").length(), 25, "active puzzle discarded");
        test.assertTrue(game.press(table, 664), "reset");
        test.assertValueEqual(table.state().getString("board").length(), 36, "new grid");
        test.assertValueEqual(table.state().getString("pieces").split(",").length, 11, "new pieces");
        player.setShiftKeyDown(true);
        game.onTool(table, AddonTool.SCREWDRIVER, player, InteractionHand.MAIN_HAND, MachineFace.FRONT);
        game.onTool(table, AddonTool.MONKEY_WRENCH, player, InteractionHand.MAIN_HAND, MachineFace.FRONT);
        test.assertValueEqual(ResearchGames.size(table.state()), 5, "sneaking resize");
        test.assertValueEqual(ResearchGames.count(table.state()), 10, "sneaking count");
        test.assertValueEqual(table.state().getLong("scores"), 0L, "settings credited points");
        test.succeed();
    }

    @GameTest(template = "machine_test")
    public static void researchCatalogResolvesRegisteredContent(GameTestHelper test) {
        var missing = new java.util.TreeSet<String>();
        for (var project : ResearchProjects.ALL) {
            if (ResearchProjects.print(ResearchProjects.printed(project)) != project) missing.add("print " + project.id());
            var items = new ArrayList<>(project.unlocks());
            for (var task : project.tasks()) {
                if (task.kind().startsWith("ItemConsume")) items.add(task.subject());
                if (task.kind().equals("FluidConsumeTaskSimple")) {
                    var fluid = AddonFluids.still(task.subject(), 1);
                    if (fluid == null || fluid.isEmpty()) missing.add(task.subject());
                }
            }
            for (String descriptor : items) {
                if (descriptor.startsWith("?")) continue;
                var key = ResearchProjects.itemId(descriptor);
                if (key.isEmpty() || !BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(key))) missing.add(descriptor);
            }
        }
        test.assertTrue(missing.isEmpty(), "unresolved research bindings " + missing);
        test.succeed();
    }

    @GameTest(template = "machine_test")
    public static void databaseChecksAndTypedInputs(GameTestHelper test) {
        var monitor = place(test, 1, 1, "research_monitor");
        var db = place(test, 2, 1, "research_database_online");
        var local = place(test, 3, 1, "research_database_item");
        var project = ResearchProjects.byId(73);
        String item = "gt6ktfruaddon:subquantum_interferometer";
        test.assertTrue(!ResearchNetwork.grants(test.getLevel(), db.pos(), item), "prerequisite bypass");
        monitor.state().setBoolean("completed.55", true);
        test.assertTrue(ResearchNetwork.grants(test.getLevel(), db.pos(), item), "online database");
        test.assertTrue(!ResearchNetwork.grants(test.getLevel(), local.pos(), item), "empty database");
        local.inventory().set(0, ResearchProjects.printed(project));
        test.assertTrue(ResearchNetwork.grants(test.getLevel(), local.pos(), item), "print rejected");
        local.inventory().set(0, ItemStack.EMPTY);
        test.assertTrue(!ResearchNetwork.grants(test.getLevel(), local.pos(), item), "stale print authorization");
        test.assertTrue(ResearchProjects.select(monitor.state(), 73), "select subatomic");
        test.assertValueEqual(monitor.doEnergyInjection(EnergyType.QU, Direction.UP, 32767, 1, true), 0L, "low voltage");
        test.assertValueEqual(monitor.doEnergyInjection(EnergyType.QU, Direction.UP, 32768, 3, false), 3L, "simulate");
        test.assertValueEqual(monitor.state().getLong("task.73.0"), 0L, "simulation spent energy");
        test.assertValueEqual(monitor.doEnergyInjection(EnergyType.QU, Direction.UP, 32768, 3, true), 3L, "pay");
        test.assertValueEqual(monitor.state().getLong("task.73.0"), 98304L, "payment");
        test.succeed();
    }
}
