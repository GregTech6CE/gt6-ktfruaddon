package com.lombinaxmasson.gt6ktfruaddon;

import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE;

import java.util.List;

import com.lombinaxmasson.gt6ktfruaddon.core.Gt6ce;
import com.lombinaxmasson.gt6ktfruaddon.generated.KtfruItems;
import com.lombinaxmasson.gt6ktfruaddon.heat.ArtisanTank;
import com.lombinaxmasson.gt6ktfruaddon.recipe.RecipeMaps;
import gregtech.api.addon.platform.AddonItems;
import gregtech.api.addon.platform.AddonRecipes;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineEntity;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineMenu;
import com.lombinaxmasson.gt6ktfruaddon.gas.GasMachines;
import com.lombinaxmasson.gt6ktfruaddon.registry.Features;
import gregtech.api.addon.platform.AddonFluids;
import gregtech.api.addon.platform.EnergyBlock;
import gregtech.api.energy.EnergyType;
import gregtech.api.machine.BlockFace;
import gregtech.api.material.GTValues;
import gregtech.api.material.MaterialKey;

import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Runs only with -PmachineGameTests. All processing goes through actual server block ticks. */
@GameTestHolder(Ktfru.MODID)
@PrefixGameTestTemplate(false)
public final class MachineGameTests {
    private static final String ROOM = "machine_test";
    private static final BlockPos CENTER = new BlockPos(2, 2, 2);

    @GameTest(template = ROOM, timeoutTicks = 100)
    public static void registeredControllersTickAndCreateTheirOwnMenus(GameTestHelper test) {
        var specs = Features.get().localMachines().keySet().stream().toList();
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        int batchSize = 16;
        for (int start = 0; start < specs.size(); start += batchSize) {
            int first = start;
            test.runAfterDelay(1 + 3 * (start / batchSize), () -> {
                for (int index = first; index < Math.min(first + batchSize, specs.size()); index++) {
                    var spec = specs.get(index);
                    String name = spec.casing().id();
                    var at = new BlockPos(1 + index % 4, 2, 1 + (index % batchSize) / 4);
                    var machine = place(test, at, name);
                    test.assertTrue(machine.definition() == spec, "wrong definition for " + name);
                    test.assertTrue(machine.getBlockState().is(BlockTags.MINEABLE_WITH_PICKAXE), name);
                    var menu = machine.createMenu(1, player.getInventory(), player);
                    test.assertValueEqual(menu.slots.size(), 36 + spec.items().size(), name);
                    test.assertValueEqual(machine.fluids().tanks(), spec.fluids().size(), name);
                    test.assertTrue(machine.getType().isValid(machine.getBlockState()), "wrong type for " + name);
                }
            });
        }
        test.runAfterDelay(4 + 3 * (specs.size() / batchSize), test::succeed);
    }

    @GameTest(template = ROOM)
    public static void mirrorRetargetsWithoutLoadingAnEmptySave(GameTestHelper test) {
        var mirror = place(test, CENTER, "sun_heater_mirror");
        var copy = place(test, CENTER.east(), "sun_heater_mirror");
        var lookup = test.getLevel().registryAccess();
        long first = CENTER.above(4).asLong();
        long second = CENTER.west(2).asLong();
        mirror.state().setBoolean("linked", true);
        mirror.state().setLong("target", first);
        copy.handleUpdateTag(mirror.getUpdateTag(lookup), lookup);
        test.assertTrue(copy.state().getBoolean("linked") && copy.state().getLong("target") == first, "chunk sync");
        copy.state().setInt("private", 123);
        mirror.state().setLong("target", second);
        copy.onDataPacket(null, mirror.getUpdatePacket(), lookup);
        test.assertTrue(copy.state().getLong("target") == second, "retarget packet");
        test.assertTrue(copy.state().getInt("private") == 123, "visual update discarded other state");
        mirror.state().setBoolean("linked", false);
        copy.onDataPacket(null, mirror.getUpdatePacket(), lookup);
        test.assertFalse(copy.state().getBoolean("linked"), "mirror remained linked");
        test.succeed();
    }

    @GameTest(template = ROOM)
    public static void readsPreviousMachineDataAndEnforcesSlotRoles(GameTestHelper test) {
        var level = test.getLevel();
        var machine = place(test, CENTER, GasMachines.BRONZE_COMPRESSOR);
        var legacy = new CompoundTag();
        var contents = new ListTag();
        var row = new CompoundTag();
        var gas = AddonFluids.still("Hydrogen", 250);
        row.putString("Fluid", BuiltInRegistries.FLUID.getKey(gas.getFluid()).toString());
        row.putInt("Amount", 250);
        contents.add(row);
        legacy.put("gt.fluids", contents);
        legacy.putLong("gt.energy", 32);
        legacy.putInt("gt.progress", 500);
        var behavior = new CompoundTag();
        var numbers = new CompoundTag();
        numbers.putLong("charge", 1L << 36);
        behavior.put("l", numbers);
        legacy.put("gt.behavior", behavior);
        machine.loadWithComponents(legacy, level.registryAccess());
        test.assertValueEqual(machine.fluids().snapshot(0).getAmount(), 250, "legacy gas");
        test.assertValueEqual(machine.energy().mainStored(), 32L, "legacy KU");
        test.assertValueEqual(machine.state().getLong("charge"), 1L << 36, "typed long");
        test.assertValueEqual(machine.state().getInt("charge"), 0, "typed int");
        test.assertValueEqual(machine.panel().progress(), 0.5f, "progress");

        var hopper = place(test, CENTER.east(), "void_hopper_bronze");
        var handler = level.getCapability(Capabilities.ItemHandler.BLOCK, hopper.pos(), Direction.WEST);
        var stack = new ItemStack(Items.COAL);
        test.assertTrue(handler.insertItem(0, stack, false).isEmpty(), "filter insertion");
        test.assertTrue(handler.extractItem(0, 1, false).isEmpty(), "pipe stole filter");
        test.assertTrue(!handler.insertItem(1, stack, false).isEmpty(), "pipe inserted into output");
        hopper.panel().setToggle(0, true);
        var data = hopper.saveWithFullMetadata(level.registryAccess());
        hopper.inventory().set(0, ItemStack.EMPTY);
        hopper.panel().setToggle(0, false);
        hopper.loadWithComponents(data, level.registryAccess());
        test.assertTrue(hopper.panel().toggle(0) && hopper.inventory().snapshot(0).is(Items.COAL), "filter reload");
        test.succeed();
    }

    @GameTest(template = ROOM)
    public static void compressorAndDrumKeepPressureAcrossReload(GameTestHelper test) {
        var level = test.getLevel();
        var pos = test.absolutePos(CENTER);
        var drum = pos.south();
        var compressor = place(test, CENTER, GasMachines.BRONZE_COMPRESSOR);
        level.setBlockAndUpdate(drum, local(GasMachines.STEEL_GAS_DRUM).defaultBlockState());
        var gas = AddonFluids.still("Hydrogen", 1000);
        var supply = fluids(level, pos);
        var outlet = fluids(level, drum);
        test.assertValueEqual(outlet.fill(gas, SIMULATE), 0, "ordinary drum fill simulation");
        test.assertValueEqual(outlet.fill(gas, EXECUTE), 0, "ordinary drum fill");
        test.assertValueEqual(supply.fill(gas, EXECUTE), 1000, "compressor fill");
        test.assertTrue(supply.drain(1, EXECUTE).isEmpty(), "compressor input must not drain");

        EnergyBlock motor = compressor;
        test.assertValueEqual(motor.doEnergyInjection(EnergyType.KU, Direction.UP, 32, 1, true), 0L, "wrong face");
        test.assertValueEqual(motor.doEnergyInjection(EnergyType.EU, Direction.DOWN, 32, 1, true), 0L, "wrong energy");
        test.assertValueEqual(motor.doEnergyInjection(EnergyType.KU, Direction.DOWN, 32, 1, false), 1L, "KU demand");
        test.assertValueEqual(compressor.energy().mainStored(), 0L, "simulated KU");
        test.assertValueEqual(motor.doEnergyInjection(EnergyType.KU, Direction.DOWN, 32, 1, true), 1L, "accepted packet");
        reload(test, pos);
        var restored = (MachineEntity) level.getBlockEntity(pos);
        test.assertValueEqual(restored.energy().mainStored(), 32L, "reloaded KU");
        test.assertValueEqual(fluids(level, pos).getFluidInTank(0).getAmount(), 1000, "reloaded hydrogen");
        test.runAfterDelay(4, () -> {
            test.assertValueEqual(restored.energy().mainStored(), 0L, "spent KU");
            test.assertValueEqual(fluids(level, pos).getFluidInTank(0).getAmount(), 680, "compressor remainder");
            test.assertValueEqual(outlet.getFluidInTank(0).getAmount(), 320, "ten mB per KU");
            reload(test, drum);
            var reloaded = fluids(level, drum);
            test.assertValueEqual(reloaded.drain(320, SIMULATE).getAmount(), 320, "stored gas");
            test.assertValueEqual(reloaded.drain(gas, EXECUTE).getAmount(), 320, "hydrogen extracted");
            test.assertTrue(reloaded.getFluidInTank(0).isEmpty(), "gas cannot drain twice");
            test.succeed();
        });
    }

    @GameTest(template = ROOM)
    public static void handCrankPowersAdjacentVoidHopper(GameTestHelper test) {
        var crank = place(test, CENTER, "manual_motor_bronze");
        var hopper = place(test, CENTER.north(), "void_hopper_bronze");
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        // 168 ticks of accumulated crank time puts output in the hopper's 16 RU input window.
        for (int click = 0; click < 21; click++) test.useBlock(CENTER, player);
        test.assertValueEqual(crank.state().getLong("time"), 168L, "crank clicks");
        var item = test.spawnItem(Items.DIAMOND, CENTER.above());
        test.runAfterDelay(5, () -> {
            test.assertTrue(!item.isAlive(), "the hopper did not collect the item");
            test.assertTrue(hopper.inventory().snapshot(1).is(Items.DIAMOND), "missing hopper output");
            test.assertTrue(crank.state().getLong("time") < 168, "crank timer did not advance");
            test.succeed();
        });
    }

    @GameTest(template = ROOM)
    public static void minerRequiresRoomForDropsAndBreaksOncePerTick(GameTestHelper test) {
        var miner = place(test, CENTER, "miner_lv");
        var pos = test.absolutePos(CENTER).below();
        var level = test.getLevel();
        var output = miner.inventory();
        level.setBlockAndUpdate(pos, Blocks.OAK_PLANKS.defaultBlockState());
        level.setBlockAndUpdate(pos.east(), Blocks.OAK_PLANKS.defaultBlockState());
        for (int i = 1; i < output.slots(); i++) output.set(i, new ItemStack(Items.STONE, 64));
        test.runAfterDelay(3, () -> {
            test.assertTrue(!miner.world().breakBlock(pos), "full outputs must prevent mining");
            test.assertTrue(level.getBlockState(pos).is(Blocks.OAK_PLANKS), "block lost on a full output");
            output.set(1, ItemStack.EMPTY);
            test.assertTrue(miner.world().breakBlock(pos), "expected successful break");
            test.assertTrue(level.getBlockState(pos).isAir(), "mined block still present");
            test.assertTrue(!miner.world().breakBlock(pos.east()), "mined twice in one tick");
            test.assertTrue(output.snapshot(1).is(Items.OAK_PLANKS), "wrong drop");
            test.assertValueEqual(output.snapshot(1).getCount(), 1, "drop count");
            test.succeed();
        });
    }

    @GameTest(template = ROOM)
    public static void openingMenuUsesServerLayoutDespiteBlockReplacement(GameTestHelper test) {
        var machine = place(test, CENTER, "void_hopper_bronze");
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        var data = new RegistryFriendlyByteBuf(Unpooled.buffer(), test.getLevel().registryAccess());
        try {
            machine.writeMenuData(data);
            place(test, CENTER, GasMachines.BRONZE_COMPRESSOR);
            var menu = MachineMenu.TYPE.get().create(2, player.getInventory(), data);
            test.assertTrue(menu.definition() == machine.definition(), "menu used the new block");
            test.assertValueEqual(menu.slots.size(), 36 + machine.inventory().slots(), "wrong slot count");
            test.assertTrue(!data.isReadable(), "leftover menu data");
        } finally {
            data.release();
        }
        test.succeed();
    }

    @GameTest(template = ROOM)
    public static void dynamoPaysForOutputAtRearHatch(GameTestHelper test) {
        var origin = CENTER.north();
        var level = test.getLevel();
        var dynamo = place(test, origin, "dynamo_stainless");
        var coil = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("gt6ce:large_copper_coil"));
        var shell = local("turbine_shell_stainless");
        for (int z = 0; z <= 3; z++) {
            var wall = z == 0 || z == 3 ? shell : coil;
            var center = dynamo.pos().south(z);
            for (var pos : BlockPos.betweenClosed(center.offset(-1, -1, 0), center.offset(1, 1, 0))) {
                if (!pos.equals(dynamo.pos())) level.setBlockAndUpdate(pos.immutable(), wall.defaultBlockState());
            }
        }
        var target = origin.south(4);
        var receiver = place(test, target, "transformer_small_ev");
        level.setBlockAndUpdate(receiver.pos(), receiver.getBlockState().rotate(net.minecraft.world.level.block.Rotation.CLOCKWISE_180));
        receiver.panel().setToggle(0, true);
        test.assertValueEqual(dynamo.doEnergyInjection(EnergyType.RU, Direction.NORTH, 4096, 1, true), 1L, "input RU");
        test.runAfterDelay(4, () -> {
            test.assertTrue(dynamo.structure().formed(), "dynamo shell " + dynamo.structure().diagnose());
            test.assertValueEqual(receiver.energy().mainStored(), 3685L, "rear output EU");
            test.assertValueEqual(dynamo.energy().mainStored(), 1L, "RU after conversion loss");
            test.succeed();
        });
    }

    @GameTest(template = ROOM)
    public static void gasValveLosesAndRecoversItsShell(GameTestHelper test) {
        var valve = place(test, CENTER, GasMachines.STEEL_GAS_TANK);
        var level = test.getLevel();
        var center = test.absolutePos(CENTER).south();
        var wall = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("gt6ce:dense_steel_wall"));
        test.assertTrue(wall != Blocks.AIR, "missing GT6CE wall");
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, -1, -1), center.offset(1, 1, 1))) {
            if (!pos.equals(center) && !pos.equals(valve.getBlockPos()))
                level.setBlockAndUpdate(pos.immutable(), wall.defaultBlockState());
        }
        test.runAfterDelay(4, () -> {
            test.assertTrue(valve.structure().formed(), "incomplete steel shell " + valve.structure().diagnose());
            level.removeBlock(center.above(), false);
        });
        test.runAfterDelay(8, () -> {
            test.assertTrue(!valve.structure().formed(), "removed wall still bound");
            level.setBlockAndUpdate(center.above(), wall.defaultBlockState());
        });
        test.runAfterDelay(12, () -> {
            test.assertTrue(valve.structure().formed(), "repaired shell failed to rebind");
            test.succeed();
        });
    }

    @GameTest(template = ROOM)
    public static void dustStorageConservesMaterialAcrossReload(GameTestHelper test) {
        var machine = place(test, CENTER, "dust_storage");
        var pos = machine.pos();
        var level = test.getLevel();
        var wall = BuiltInRegistries.BLOCK.getOptional(Gt6ce.id("tank_wall")).orElseThrow();
        for (int x = -2; x <= 2; x++) for (int y = 0; y <= 2; y++) for (int z = 0; z <= 2; z++) {
            if (x == 0 && y == 0 && z == 0) continue;
            boolean cell = y == 1 && z == 1 && Math.abs(x) <= 1;
            level.setBlockAndUpdate(pos.offset(x, y, z), (cell ? local("dust_storage_cell") : wall).defaultBlockState());
        }
        test.runAfterDelay(4, () -> {
            test.assertTrue(machine.structure().formed(), "dust storage structure");
            var io = machine.items(Direction.NORTH);
            var copper = AddonItems.stack("dust", "Copper");
            test.assertTrue(io.insertItem(0, copper, false).isEmpty(), "copper dust");
            var small = AddonItems.stack("dustSmall", "Iron", 4);
            test.assertTrue(io.insertItem(0, small, true).isEmpty(), "small dust simulation");
            test.assertTrue(io.extractItem(7, 64, true).isEmpty(), "simulation created inventory");
            test.assertTrue(io.insertItem(0, small, false).isEmpty(), "small dust insert");
            test.assertValueEqual(io.extractItem(7, 64, true).getCount(), 1, "one full dust");
            test.assertTrue(ItemStack.matches(io.extractItem(2, 64, false), copper), "clear first material");
            reload(test, pos);
            test.assertTrue(io.extractItem(7, 64, false).isEmpty(), "detached storage");
        });
        test.runAfterDelay(9, () -> {
            var io = ((MachineEntity) level.getBlockEntity(pos)).items(Direction.NORTH);
            var out = io.extractItem(7, 64, false);
            test.assertTrue(ItemStack.matches(out, AddonItems.stack("dust", "Iron")), "restored dust");
            test.assertTrue(io.extractItem(7, 64, false).isEmpty(), "duplicate dust");
            test.succeed();
        });
    }

    @GameTest(template = ROOM)
    public static void artisanTankRetainsHeatAndFluid(GameTestHelper test) {
        var level = test.getLevel();
        var pos = test.absolutePos(CENTER);
        for (var id : Features.get().artisanTanks().keySet()) {
            level.setBlockAndUpdate(pos, local(id).defaultBlockState());
            var tank = (ArtisanTank.Vessel) level.getBlockEntity(pos);
            var io = fluids(level, pos);
            var water = AddonFluids.still("Water", 15000);
            test.assertValueEqual(io.fill(water, SIMULATE), 14400, id);
            test.assertValueEqual(io.fill(water, EXECUTE), 14400, id);
            long initial = tank.temperature();
            tank.doInject(EnergyType.HU, Direction.UP, 1, 100, true);
            long hot = tank.temperature();
            test.assertTrue(hot > initial, "HU input");
            reload(test, pos);
            var restored = (ArtisanTank.Vessel) level.getBlockEntity(pos);
            test.assertValueEqual(restored.temperature(), hot, "saved heat");
            test.assertValueEqual(restored.handler().drain(15000, SIMULATE).getAmount(), 14400, id);
            test.assertValueEqual(restored.handler().drain(15000, EXECUTE).getAmount(), 14400, id);
            test.assertTrue(io.drain(1, EXECUTE).isEmpty(), "detached tank");
        }
        test.succeed();
    }

    @GameTest(template = ROOM)
    public static void organicSynthesisRequiresMatchingScan(GameTestHelper test) {
        var stick = new ItemStack(BuiltInRegistries.ITEM.get(Gt6ce.id("usb3_stick")));
        var inputs = List.of(stick, AddonItems.stack("dustAbsolutelyPure", "Carbon"),
                AddonItems.stack("dustAbsolutelyPure", "Nitrogen"), AddonItems.stack("dustAbsolutelyPure", "Sulfur"));
        var water = List.of(AddonFluids.still("Water", 1000));
        var map = AddonRecipes.map(RecipeMaps.ORGANIC);
        test.assertTrue(map.find(inputs, water, true, 5, 1) == null, "blank stick");
        Gt6ce.writeScan(stick, "PVC");
        test.assertTrue(map.find(inputs, water, true, 5, 1) == null, "missing chlorine");
        Gt6ce.writeScan(stick, "Plastic");
        var line = map.find(inputs, water, true, 5, 1);
        test.assertTrue(line != null && line.keptInputs().length == 1 && line.keptInputs()[0] == 0, "keep plastic scan");
        test.succeed();
    }

    @GameTest(template = ROOM)
    public static void earlyAssemblerUsesForgeEnergy(GameTestHelper test) {
        var machine = place(test, CENTER, "early_research_assembler");
        var wall = BuiltInRegistries.BLOCK.getOptional(Gt6ce.id("bronze_wall")).orElseThrow();
        for (int x = 0; x < 3; x++) for (int y = 0; y < 2; y++)
            test.getLevel().setBlockAndUpdate(machine.pos().offset(-x, y, 1), wall.defaultBlockState());
        test.getLevel().setBlockAndUpdate(machine.pos().west(), Blocks.CRAFTING_TABLE.defaultBlockState());
        test.getLevel().setBlockAndUpdate(machine.pos().west(2), wall.defaultBlockState());
        var energy = test.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, machine.pos(), Direction.EAST);
        test.assertTrue(energy != null && energy.canReceive() && !energy.canExtract(), "RF input");
        test.assertValueEqual(energy.receiveEnergy(64, true), 64, "simulation");
        test.assertValueEqual(machine.mainStored(), 0L, "simulation charged machine");
        test.assertValueEqual(energy.receiveEnergy(64, false), 64, "accepted FE");
        test.assertValueEqual(machine.mainStored(), 64L, "RF stored");
        test.runAfterDelay(1, () -> {
            var flows = machine.readings();
            test.assertValueEqual(flows.size(), 1, "RF meter");
            var packet = flows.keySet().iterator().next();
            test.assertTrue(!packet.output() && packet.size() == 64 && flows.get(packet) == 1L, "accepted FE only");
        });
        test.runAfterDelay(2, () -> {
            test.assertTrue(machine.readings().isEmpty(), "expired RF reading");
            test.assertTrue(machine.structure().formed(), "early assembler structure");
            test.succeed();
        });
    }

    @GameTest(template = ROOM)
    public static void interferometerDistinguishesGases(GameTestHelper test) {
        var map = AddonRecipes.map(RecipeMaps.SUBQUANTUM);
        var inputs = List.of(KtfruItems.stack("subquantum_interference_data", 1),
                KtfruItems.stack("quantum_control_element", 1), AddonItems.stack("dustAbsolutelyPure", "intellite", 4));
        for (var gas : List.of("Hydrogen", "Helium")) {
            var line = map.find(inputs, List.of(AddonFluids.still(gas, 8000)), true, 4, 4);
            var evidence = KtfruItems.stack(gas.equals("Hydrogen") ? "quark_evidence_up" : "quark_evidence_down", 8);
            test.assertTrue(line != null && ItemStack.matches(line.itemOutputs()[0], evidence), gas);
            test.assertTrue(map.find(inputs, List.of(AddonFluids.still(gas, 7999)), true, 4, 4) == null, "short " + gas);
        }
        test.succeed();
    }

    @GameTest(template = ROOM, timeoutTicks = 100)
    public static void monitorPersistsTasksAndRejectsCounterShortcut(GameTestHelper test) {
        var machine = place(test, CENTER, "research_monitor");
        var panel = (com.lombinaxmasson.gt6ktfruaddon.core.machine.InteractivePanel) machine.behavior();
        machine.state().setLong("analysis", 192);
        test.assertTrue(!panel.press(machine, 73), "missing project prerequisites");
        test.assertTrue(panel.press(machine, 1), "root did not unlock electronics");
        var table = place(test, CENTER.east(), "research_table_item");
        table.inventory().set(0, AddonItems.stack("wireFine", "Copper", 2));
        test.runAfterDelay(26, () -> {
            reload(test, machine.pos());
            var restored = (MachineEntity) test.getLevel().getBlockEntity(machine.pos());
            test.assertValueEqual(restored.state().getLong("task.1.0"), 2L, "submitted copper");
            test.assertValueEqual(restored.state().getInt("current_project"), 1, "selected project");
            test.assertTrue(!restored.state().getBoolean("completed.73"), "counter bypass");
            test.assertTrue(!restored.state().getString("tree").contains("subquantum_interferometer"), "legacy bypass");
            test.succeed();
        });
    }

    @GameTest(template = ROOM)
    public static void artisanTankAcceptsMoltenMetalFromAbove(GameTestHelper test) {
        var pos = test.absolutePos(CENTER);
        test.getLevel().setBlockAndUpdate(pos, local("artisan_tank_iridium").defaultBlockState());
        var tank = (ArtisanTank.Vessel) test.getLevel().getBlockEntity(pos);
        var iron = new MaterialKey("Iron");
        test.assertValueEqual(tank.fillMold(iron, GTValues.U, 1900, BlockFace.DOWN), 0L, "wrong mold side");
        test.assertValueEqual(tank.fillMold(iron, GTValues.U, 1900, BlockFace.UP), GTValues.U, "molten iron");
        test.assertValueEqual(tank.handler().getFluidInTank(0).getAmount(), 144, "one ingot");
        tank.doInject(EnergyType.CU, Direction.UP, 1, 1600, true);
        test.assertTrue(tank.handler().drain(144, EXECUTE).isEmpty(), "cold iron");
        tank.doInject(EnergyType.HU, Direction.UP, 1, 1600, true);
        test.assertValueEqual(tank.handler().drain(144, EXECUTE).getAmount(), 144, "reheated iron");
        test.succeed();
    }

    private static Block local(String id) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Ktfru.MODID, id)).orElseThrow();
    }

    private static MachineEntity place(GameTestHelper test, BlockPos relative, String id) {
        var pos = test.absolutePos(relative);
        test.getLevel().setBlockAndUpdate(pos, local(id).defaultBlockState());
        return (MachineEntity) test.getLevel().getBlockEntity(pos);
    }

    private static IFluidHandler fluids(ServerLevel level, BlockPos pos) {
        var handler = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, Direction.WEST);
        if (handler == null) throw new IllegalStateException("Missing fluid capability at " + pos);
        return handler;
    }

    private static void reload(GameTestHelper test, BlockPos pos) {
        var level = test.getLevel();
        var state = level.getBlockState(pos);
        var old = level.getBlockEntity(pos);
        var data = old.saveWithFullMetadata(level.registryAccess());
        var path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        test.assertValueEqual(data.getString("id"), Ktfru.MODID + ":be_" + path, "saved block entity id");
        level.removeBlock(pos, false);
        level.setBlockAndUpdate(pos, state);
        var fresh = level.getBlockEntity(pos);
        test.assertTrue(fresh != null && old != fresh, "expected a new block entity");
        fresh.loadWithComponents(data, level.registryAccess());
    }
}
