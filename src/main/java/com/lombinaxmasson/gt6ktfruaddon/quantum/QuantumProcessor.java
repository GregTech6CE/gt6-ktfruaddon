package com.lombinaxmasson.gt6ktfruaddon.quantum;

import java.util.List;

import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.PosCodec;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.RecipeRunner;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.StateChanges;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.Slots;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineSpec;
import com.lombinaxmasson.gt6ktfruaddon.network.ComputeNetwork;
import com.lombinaxmasson.gt6ktfruaddon.recipe.RecipeMaps;
import gregtech.api.addon.platform.AddonTools;
import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.energy.EnergyInput;
import gregtech.api.energy.EnergyType;
import gregtech.api.machine.MachineCasing;
import gregtech.api.machine.MachineFace;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

/** 30083, 30086 and 30087. A bound compute controller supplies the required work each tick. */
final class QuantumProcessor extends BehaviorBase {
    static final String ORGANIC = "quantum_organic_production_unit";
    static final String INTERFEROMETER = "subquantum_interferometer";
    static final String COUPLER = "quark_coupler";

    private record Process(String map, int inputs, int outputs, int tanks, String unit, long compute) {
        Slots slots() {
            return new Slots(Slots.range(0, inputs), Slots.range(inputs, outputs), Slots.range(0, tanks), List.of());
        }
    }

    private static Process process(String id) {
        return switch (id) {
            case ORGANIC -> new Process(RecipeMaps.ORGANIC, 5, 1, 1, "Normal", 65536);
            case INTERFEROMETER -> new Process(RecipeMaps.SUBQUANTUM, 4, 4, 1, "Normal", 524288);
            case COUPLER -> new Process(RecipeMaps.QUARK_COUPLING, 12, 3, 0, "Quantum", 1048576);
            default -> throw new IllegalArgumentException(id);
        };
    }

    static MachineSpec machine(String id, long nominal, long min, long max) {
        var process = process(id);
        var layout = MachineSpec.builder(MachineCasing.builder(id, "Trinaquadalloy").machineType(id).build())
                .energy(EnergyInput.builder(EnergyType.QU, nominal).range(min, max)
                        .faces(MachineFace.values()).capacity(max).build())
                .gui(Ktfru.PLACEHOLDER_GUI).recipeMaps(process.map).energyGauge(4, 10).progress(99, 29);
        int columns = process.tanks == 0 ? 4 : 3;
        for (int i = 0; i < process.inputs; i++)
            layout.item(19 + 18 * (i % columns), 11 + 18 * (i / columns), MachineSpec.SlotRole.INPUT);
        for (int i = 0; i < process.outputs; i++)
            layout.item(132 + 18 * (i % 2), 20 + 18 * (i / 2), MachineSpec.SlotRole.OUTPUT);
        if (process.tanks > 0) layout.fluid(16000, 76, 10, MachineSpec.SlotRole.INPUT);
        return layout.build();
    }

    private final Process process;
    private final RecipeRunner runner;

    QuantumProcessor(String id) {
        process = process(id);
        runner = new RecipeRunner(process.slots(), List.of(process.map)).overclock(8, Long.MAX_VALUE);
    }

    @Override public void tick(MachineBehaviorContext ctx) {
        ctx.panel().working(false);
        if (!ctx.structure().formed()) { runner.idle(ctx); return; }
        var line = runner.find(ctx);
        if (line == null) {
            StateChanges.setString(ctx.state(), "status", "");
            runner.idle(ctx);
            return;
        }
        if (ctx.energy().mainStored() < line.energyPerTick()) {
            StateChanges.setString(ctx.state(), "status", "no_energy");
            return;
        }
        if (!runner.canComplete(ctx, line)) {
            StateChanges.setString(ctx.state(), "status", "blocked");
            return;
        }
        var controller = PosCodec.parse(ctx.state().getString("controller"));
        if (!ComputeNetwork.allocate(ctx.level(), controller, process.unit, process.compute)) {
            StateChanges.setString(ctx.state(), "status", "no_compute");
            return;
        }
        StateChanges.setString(ctx.state(), "status", "");
        runner.tick(ctx);
    }

    @Override public boolean onUse(MachineBehaviorContext ctx, Player player, InteractionHand hand) {
        if (!AddonTools.isMagnifyingGlass(player.getItemInHand(hand))) return false;
        var pending = ComputeNetwork.takePendingController(player.getUUID(), ctx.level().dimension().location().toString());
        if (pending != null) ctx.state().setString("controller", PosCodec.format(pending.pos()));
        player.displayClientMessage(Component.translatable("gt6ktfruaddon.quantum.compute",
                process.unit, process.compute, ctx.state().getString("controller")), false);
        return true;
    }

    @Override public boolean canInsert(MachineBehaviorContext ctx, int slot, ItemStack stack) {
        if (slot < 0 || slot >= process.inputs || stack.isEmpty()) return false;
        if (process.map.equals(RecipeMaps.ORGANIC)) return (slot == 0) == OrganicSynthesis.isScan(stack);
        return true;
    }

    @Override public boolean canFill(MachineBehaviorContext ctx, int tank, FluidStack stack) {
        return tank == 0 && process.tanks > 0 && !stack.isEmpty();
    }
}
