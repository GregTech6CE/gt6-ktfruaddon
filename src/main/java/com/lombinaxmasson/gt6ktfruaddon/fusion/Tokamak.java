package com.lombinaxmasson.gt6ktfruaddon.fusion;

import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineEntity;
import com.lombinaxmasson.gt6ktfruaddon.network.ComputeNetwork;
import gregtech.api.addon.platform.AddonTools;
import gregtech.api.addon.platform.BehaviorState;
import gregtech.api.addon.platform.EnergyBlock;
import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.energy.EnergyType;
import gregtech.api.machine.MachineFace;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/** Shared plasma, field and generator logic from FusionReactorTokamakExp and FusionReactorTokamakT1. */
final class Tokamak extends BehaviorBase {
    static final int STOPPED = 0, CHARGING = 1, RUNNING = 2, ERROR = 3, VOID_CHARGING = 4;
    private final TokamakTier tier;
    private final TokamakBatch batch;

    Tokamak(TokamakTier tier) {
        this.tier = tier;
        batch = new TokamakBatch(tier);
    }

    @Override public boolean canInsert(MachineBehaviorContext ctx, int slot, ItemStack stack) {
        return tier.slots.itemsIn().contains(slot) && stack != null && !stack.isEmpty();
    }

    @Override public boolean canFill(MachineBehaviorContext ctx, int tank, FluidStack stack) {
        return tier.slots.fluidsIn().contains(tank) && stack != null && !stack.isEmpty();
    }

    @Override public boolean acceptsEnergy(MachineBehaviorContext ctx, EnergyType type, MachineFace face,
                                           long size, long amount) {
        if (ctx.panel().toggle(0) || !ctx.structure().formed()) return false;
        if (EnergyType.EU.equals(type)) return size >= 16 && size <= tier.rate;
        int mode = ctx.state().getInt("mode");
        return EnergyType.LU.equals(type) && size > 0 && mode != STOPPED && mode != ERROR;
    }

    @Override public void tick(MachineBehaviorContext ctx) {
        var state = ctx.state();
        ctx.panel().working(false);
        state.setLong("outputRate", 0);
        if (ctx.panel().toggle(0)) {
            stop(ctx);
            return;
        }
        long charge = state.getLong("charge");
        if (!ctx.structure().formed()) {
            if (tier.unsafe(charge)) fail(ctx);
            return;
        }
        emit(ctx);
        push(ctx, tier.slots.fluidsOut().getFirst(), ctx.facing());
        if (tier == TokamakTier.EXPERIMENTAL) push(ctx, 3, ctx.facing().getOpposite());
        if (state.getBoolean("unloading") && !batch.discharge(ctx)) {
            state.setString("status", "blocked");
            return;
        }
        int mode = state.getInt("mode");
        int field = state.getInt("field");
        if (!ComputeNetwork.reserve(ctx, "Normal", tier.compute)) {
            field = tier.field(field, false, true);
            state.setInt("field", field);
            state.setString("status", "no_compute");
            if (field < 0 && tier.unsafe(charge)) fail(ctx);
            return;
        }
        long eu = ctx.energy().mainStored();
        if (mode == ERROR) {
            if (eu < tier.sustain) return;
            field = tier.field(field, true, false);
            state.setInt("mode", mode = STOPPED);
        }
        boolean empty = tier.slots.fluidsIn().stream().allMatch(i -> ctx.fluids().snapshot(i).isEmpty());
        if (mode != RUNNING && empty) {
            stop(ctx);
            return;
        }
        long incoming = drainLight(ctx);
        charge = tier.charge(charge, incoming);
        if (charge > tier.maxCharge) {
            fail(ctx);
            return;
        }
        state.setLong("charge", charge);
        // The original signed recipe EU/t is negative for every generating row.
        // Once a row is selected its field no longer requires external EU.
        field = tier.field(field, eu >= tier.sustain || mode == RUNNING || mode == CHARGING, mode != STOPPED);
        state.setInt("field", field);
        ctx.energy().consumeMain(eu);
        if (field < 0) {
            if (charge > 0) fail(ctx);
            return;
        }
        if (mode == RUNNING && (!advance(ctx, charge) || empty)) return;
        var row = batch.find(ctx);
        if (row == null || row.special() <= 0 || row.energyPerTick() <= 0
                || row.duration() > Long.MAX_VALUE / row.special()) {
            state.setInt("mode", VOID_CHARGING);
            state.setString("status", "no_recipe");
            ctx.panel().setProgress(0);
            return;
        }
        state.setLong("ignition", row.special());
        if (charge < row.special() || !batch.ignite(ctx, row)) {
            state.setInt("mode", CHARGING);
            state.setString("status", "charging");
            ctx.panel().setProgress(Math.min(1, charge / (float) row.special()));
            return;
        }
        // SourceRecipes stores the magnitude of Fusion.java's negative EU/t.
        state.setLong("voltage", row.energyPerTick());
        state.setLong("requiredWork", row.special() * row.duration());
        state.setLong("work", 0);
        state.setInt("mode", RUNNING);
        state.setString("status", "");
        ctx.panel().setProgress(0);
        ctx.panel().working(true);
    }

    /** Exact fixed-point equivalent of progress += charge / ignition. */
    static long advanceWork(long previous, long charge, long required) {
        return previous + Math.min(charge, required - previous);
    }

    private boolean advance(MachineBehaviorContext ctx, long charge) {
        var state = ctx.state();
        long required = state.getLong("requiredWork");
        long work = state.getLong("work");
        long voltage = state.getLong("voltage");
        if (required <= 0 || work < 0 || work >= required || voltage <= 0) {
            stop(ctx);
            return false;
        }
        if (charge <= 0) return false;
        work = advanceWork(work, charge, required);
        state.setLong("work", work);
        state.setLong("outputRate", voltage);
        state.setLong("buffer", tier.buffer(state.getLong("buffer"), voltage));
        state.setString("status", "");
        ctx.panel().working(true);
        ctx.panel().setProgress(work / (float) required);
        if (work < required) return false;
        state.setInt("mode", STOPPED);
        state.setBoolean("unloading", true);
        return batch.discharge(ctx);
    }

    private static long drainLight(MachineBehaviorContext ctx) {
        long incoming = ctx.energy().auxiliaryStored(EnergyType.LU);
        if (incoming > 0) ctx.energy().consumeAuxiliary(EnergyType.LU, incoming);
        return incoming;
    }

    private void stop(MachineBehaviorContext ctx) {
        var state = ctx.state();
        if (state.getInt("mode") == RUNNING) batch.clear(ctx);
        state.setLong("charge", 0);
        state.setLong("work", 0);
        state.setLong("ignition", 0);
        state.setInt("mode", STOPPED);
        state.setString("status", "");
        if (tier == TokamakTier.T1 && ctx.panel().toggle(0)) state.setInt("field", 0);
        ctx.panel().setProgress(0);
        drainLight(ctx);
        ComputeNetwork.release(ctx);
    }

    private void fail(MachineBehaviorContext ctx) {
        stop(ctx);
        batch.clear(ctx);
        var state = ctx.state();
        state.setInt("mode", ERROR);
        state.setInt("field", 0);
        state.setLong("buffer", 0);
        state.setString("status", "error");
        for (int i = 0; i < ctx.fluids().tanks(); i++)
            ctx.fluids().drain(i, Integer.MAX_VALUE, false);
        if (tier == TokamakTier.EXPERIMENTAL) {
            var center = ctx.pos().above(2).getCenter();
            ctx.level().explode(null, center.x, center.y, center.z, 2F, Level.ExplosionInteraction.BLOCK);
        }
    }

    /** The output capacitor is separate from incoming field EU. Debit only accepted packets. */
    private static void emit(MachineBehaviorContext ctx) {
        var state = ctx.state();
        long buffer = state.getLong("buffer");
        long voltage = state.getLong("voltage");
        if (voltage <= 0 || buffer < voltage) return;
        for (var side : Direction.values()) {
            var pos = ctx.pos().relative(side);
            if (!ctx.level().hasChunkAt(pos) || !(ctx.level().getBlockEntity(pos) instanceof EnergyBlock target)) continue;
            long count = buffer / voltage;
            long sent = Math.clamp(target.doEnergyInjection(EnergyType.EU, side.getOpposite(), voltage, count, true), 0L, count);
            if (sent <= 0) continue;
            buffer -= voltage * sent;
            state.setLong("buffer", buffer);
            if (ctx instanceof MachineEntity machine) machine.recordEmission(EnergyType.EU, voltage, sent);
            if (buffer < voltage) break;
        }
    }

    private static void push(MachineBehaviorContext ctx, int tank, Direction side) {
        var stack = ctx.fluids().snapshot(tank);
        var pos = ctx.pos().relative(side);
        if (stack.isEmpty() || !ctx.level().hasChunkAt(pos)) return;
        var receiver = ctx.level().getCapability(Capabilities.FluidHandler.BLOCK, pos, side.getOpposite());
        if (receiver == null) return;
        int amount = Math.clamp(receiver.fill(stack.copy(), FluidAction.EXECUTE), 0, stack.getAmount());
        if (amount > 0) ctx.fluids().drain(tank, amount, false);
    }

    @Override public boolean onUse(MachineBehaviorContext ctx, Player player, InteractionHand hand) {
        if (!AddonTools.isMagnifyingGlass(player.getItemInHand(hand))) return false;
        BehaviorState state = ctx.state();
        player.displayClientMessage(Component.translatable("gt6ktfruaddon.tokamak.status",
                state.getInt("field"), tier.maxField, state.getLong("charge"), state.getLong("ignition"),
                tier.compute, state.getLong("outputRate"), state.getLong("buffer")), false);
        return true;
    }

    @Override public void beforeBreak(MachineBehaviorContext ctx) {
        if (ctx.state().getInt("mode") == RUNNING) batch.clear(ctx);
        ComputeNetwork.release(ctx);
    }

    @Override public void onStructureBroken(MachineBehaviorContext ctx) { ComputeNetwork.release(ctx); }

    @Override public void onToggle(MachineBehaviorContext ctx, int index) {
        if (ctx.panel().toggle(0)) stop(ctx);
    }
}
