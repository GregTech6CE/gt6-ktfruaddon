package com.lombinaxmasson.gt6ktfruaddon.power;

import java.util.Locale;
import java.util.Map;

import gregtech.api.addon.platform.AddonTool;
import gregtech.api.machine.MachineFace;
import gregtech.api.multiblock.StructureRole;
import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.energy.EnergyType;
import com.lombinaxmasson.gt6ktfruaddon.core.Gt6ce;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineEntity;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineItemPolicy;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.PacketReceiver;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.FlywheelStorage;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.LossTimer;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Transform battery. EU capacity is the filled cells in the eight slots.
 * RU capacity sums the inserted flywheels using the public material catalog. LU is the fixed
 * crystal capacity and is always sealed. A sealed machine supplies its
 * transformer parts in structure order and locks both directions of item IO.
 */
public final class TransformBattery extends BehaviorBase implements MachineItemPolicy, PacketReceiver {
    static final long LIGHT_CAPACITY = 367_001_600_000L;
    private static final Map<String, Long> CELLS = Map.of(
            "lead_acid_cell_filled", 512_000L,
            "alkaline_button_cell_filled", 2_048_000L,
            "nickel_cadmium_cell_filled", 2_048_000L,
            "lithium_cobalt_cell_filled", 8_192_000L,
            "lithium_manganese_cell_filled", 32_768_000L);

    private final String energy;
    private final double lossPercent;
    private final int amperes;
    private final boolean alwaysSealed;

    public TransformBattery(String energy, double lossPercent, int amperes, boolean alwaysSealed) {
        this.amperes = amperes;
        this.energy = energy;
        this.lossPercent = lossPercent;
        this.alwaysSealed = alwaysSealed;
    }

    @Override
    public void tick(MachineBehaviorContext context) {
        long computed = capacity(context);
        FlywheelStorage.resize(context, computed);
        if (computed <= 0) {
            context.panel().setProgress(0);
            context.panel().working(false);
            return;
        }
        long stored = context.energy().mainStored();
        if (stored > 0) LossTimer.lose(context, lossPercent);
        boolean running = context.structure().formed() && sealed(context);
        if (running && stored > 0) distribute(context);
        long cap = context.energy().mainCapacity();
        context.panel().setProgress(cap <= 0 ? 0 : Math.min(1.0F, context.energy().mainStored() / (float) cap));
        context.panel().working(running && context.energy().mainStored() > 0);
    }

    private void distribute(MachineBehaviorContext context) {
        for (var cell : context.structure().cells()) {
            if (cell.role() != StructureRole.ENERGY_INPUT || !context.level().isLoaded(cell.pos())
                    || !(context.level().getBlockEntity(cell.pos()) instanceof MachineEntity part)
                    || !TransformerParts.matches(part.definition().casing().machineType())) continue;
            var output = part.definition().output();
            long size = output.maxSize();
            long packets = packets(context.energy().mainStored(), size, output.maxAmount(),
                    part.energy().mainCapacity() - part.energy().mainStored());
            if (packets == 0 || !output.type().equals(EnergyType.of(energy))) continue;
            long sent = part.doInject(output.type(), null, size, packets, true);
            if (sent > 0) {
                context.energy().consumeMain(size * sent);
                if (context instanceof MachineEntity machine) machine.recordEmission(output.type(), size, sent);
            }
        }
    }

    static long packets(long stored, long size, long amperes, long room) {
        return stored > size * amperes && room >= size ? Math.min(amperes, room / size) : 0;
    }

    private boolean sealed(MachineBehaviorContext context) {
        return alwaysSealed || context.panel().toggle(0);
    }

    @Override public boolean canExtract(MachineBehaviorContext context, int slot) { return !sealed(context); }

    @Override
    public boolean onTool(MachineBehaviorContext context, AddonTool tool, Player player, InteractionHand hand,
                          MachineFace face) {
        if (tool == AddonTool.MONKEY_WRENCH && !alwaysSealed) {
            FlywheelStorage.resize(context, capacity(context));
            context.panel().setToggle(0, !sealed(context));
            return true;
        }
        if (tool != AddonTool.MAGNIFYING_GLASS || context.energy().mainCapacity() <= 0) return false;
        player.displayClientMessage(Component.literal(String.format(Locale.ROOT, "%.4f %%",
                context.energy().mainStored() * 100.0 / context.energy().mainCapacity())), false);
        return true;
    }

    @Override
    public boolean canInsert(MachineBehaviorContext context, int slot, ItemStack stack) {
        return !sealed(context);
    }

    private long capacity(MachineBehaviorContext context) {
        if (alwaysSealed) return LIGHT_CAPACITY;
        long cap = 0;
        for (int slot = 0; slot < context.inventory().slots(); slot++) {
            ItemStack stack = context.inventory().snapshot(slot);
            if (stack.isEmpty()) continue;
            if ("EU".equals(energy)) cap += cell(stack) * stack.getCount();
            if ("RU".equals(energy)) cap = FlywheelStorage.addWheels(cap, FlywheelStorage.wheel(stack), stack.getCount());
        }
        return cap;
    }

    private static long cell(ItemStack stack) {
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!Gt6ce.owns(id)) return 0;
        Long each = CELLS.get(id.getPath());
        return each == null ? 0 : each;
    }

    @Override
    public boolean acceptsEnergy(MachineBehaviorContext context, EnergyType type, MachineFace face, long size, long amount) {
        return EnergyType.of(energy).equals(type) && context.structure().formed() && sealed(context);
    }

    @Override
    public long receive(MachineBehaviorContext context, EnergyType type, long voltage, long packets, boolean execute) {
        long size = Math.abs(voltage);
        if (size <= 0 || packets <= 0 || !acceptsEnergy(context, type, null, voltage, packets)) return 0;
        long limit = context.energy().mainCapacity();
        if (limit <= 0 || limit != capacity(context)) return 0;
        long room = limit - context.energy().mainStored();
        long accepted = Math.min(Math.min(amperes, packets), Math.ceilDiv(Math.max(0, room), size));
        if (execute && accepted > 0)
            context.energy().generateMain(accepted > room / size ? room : size * accepted);
        return accepted;
    }
}
