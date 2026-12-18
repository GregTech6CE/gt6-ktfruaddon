package com.lombinaxmasson.gt6ktfruaddon.quantum;

import java.util.List;
import java.util.UUID;

import gregtech.api.addon.platform.AddonTools;
import gregtech.api.addon.platform.AddonItems;
import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.energy.EnergyType;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineEntity;
import com.lombinaxmasson.gt6ktfruaddon.network.ComputeNetwork;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.DimPos;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.PlayerMemory;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.PosCodec;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.RecipeRunner;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.Slots;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.StateChanges;
import com.lombinaxmasson.gt6ktfruaddon.recipe.RecipeMaps;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Paired quantum communication relay ({@code QuantumCommunicationRelay}, 30074).
 * Accepts EU through {@code auxiliaryEnergy}, stores up to 32,768,000 QU in the main buffer,
 * adds 65,536 QU per completed recipe while paired in the same dimension, and emits 128 QU/tick from the top face.
 */
public final class QuantumRelay extends BehaviorBase {
    public static final long QU_PER_TICK = 128L;
    public static final long QU_PER_RECIPE = 65_536L;
    public static final long ENERGY_CAPACITY = 32_768_000L;
    static final long COMPUTE = 65_536L;
    private long advanced = Long.MIN_VALUE;

    private static final RelayPairing PAIRING = new RelayPairing();
    private record Mark(DimPos key, long revision) {}
    private static final PlayerMemory<Mark> PENDING = new PlayerMemory<>(mark -> mark.key().dim());

    private record Endpoint(gregtech.api.addon.platform.BehaviorState state) implements RelayPairing.Endpoint {
        public BlockPos partner() { return PosCodec.parse(state.getString("partner")); }
        public long revision() { return state.getLong("partner_revision"); }
        public void link(BlockPos partner, long revision) {
            StateChanges.setString(state, "partner", PosCodec.format(partner));
            StateChanges.setLong(state, "partner_revision", revision);
            StateChanges.setLong(state, "progress", 0);
        }
    }

    static final Slots SLOTS = new Slots(List.of(0), List.of(1), List.of(), List.of());
    private boolean completed;
    private final RecipeRunner runner = new RecipeRunner(SLOTS, List.of(RecipeMaps.QUANTUM_COMMUNICATION))
            .energy("EU").overclock(5, 1).after(ctx -> completed = true);

    @Override
    public void tick(MachineBehaviorContext context) {
        if (context.panel().toggle(0)) {
            context.panel().working(false);
            return;
        }
        if (context.energy().mainCapacity() != ENERGY_CAPACITY) {
            context.energy().setMainCapacity(ENERGY_CAPACITY);
        }
        String dim = context.level().dimension().location().toString();
        DimPos self = new DimPos(dim, context.pos().immutable());
        if (context.energy().mainStored() >= QU_PER_TICK) {
            context.energy().emitFromFaces(QU_PER_TICK, 1);
        }
        long now = context.level().getGameTime();
        context.panel().working(advanced == now);
        PAIRING.update(self, new Endpoint(context.state()), now, key -> context.level().hasChunkAt(key.pos()));
        if (!ComputeNetwork.reserve(context, "Normal", COMPUTE)
                || !PAIRING.paired(self, now, key -> context.level().hasChunkAt(key.pos()))) return;
        var pos = PosCodec.parse(context.state().getString("partner"));
        if (pos == null || !(context.level().getBlockEntity(pos) instanceof MachineEntity peer)
                || !(peer.behavior() instanceof QuantumRelay relay) || !peer.structure().formed() || peer.panel().toggle(0)
                || advanced == now || relay.advanced == now) return;

        // QuantumEntry.java:31 owns the output. Its opposite row (:38) has no
        // output and cannot be looked up in the host's output-required table.
        var line = runner.find(context);
        if (line == null || !runner.canComplete(context, line)) return;
        var reagent = AddonItems.stack("dustAnalyticalPure", "Naquadria", 4);
        var stack = peer.inventory().snapshot(0);
        if (reagent == null || reagent.isEmpty() || stack.getCount() < reagent.getCount()
                || !ItemStack.isSameItemSameComponents(stack, reagent)) return;
        long cost = line.energyPerTick();
        long power = context.energy().auxiliaryStored(EnergyType.EU);
        long otherPower = peer.energy().auxiliaryStored(EnergyType.EU);
        if (cost <= 0 || power < cost || otherPower < cost || !ComputeNetwork.reserve(peer, "Normal", COMPUTE)) return;
        if (context.state().getLong("progress") != peer.state().getLong("progress")) runner.idle(context);
        // Both sides have already passed input, output, power and compute checks.
        completed = false;
        runner.tick(context);
        long spent = power - context.energy().auxiliaryStored(EnergyType.EU);
        if (spent > 0) peer.energy().consumeAuxiliary(EnergyType.EU, spent);
        if (completed) {
            stack.shrink(reagent.getCount());
            peer.inventory().set(0, stack);
            context.energy().generateMain(QU_PER_RECIPE);
        }
        if (spent <= 0 && !completed) return;
        advanced = relay.advanced = now;
        StateChanges.setLong(peer.state(), "progress", context.state().getLong("progress"));
        peer.panel().setProgress(context.panel().progress());
        peer.panel().working(true);
    }

    @Override public void onStructureBroken(MachineBehaviorContext context) { ComputeNetwork.release(context); }
    @Override public void onToggle(MachineBehaviorContext context, int index) {
        if (context.panel().toggle(0)) ComputeNetwork.release(context);
    }

    @Override
    public void beforeBreak(MachineBehaviorContext context) {
        ComputeNetwork.release(context);
        String dim = context.level().dimension().location().toString();
        PAIRING.remove(new DimPos(dim, context.pos().immutable()));

    }

    @Override
    public boolean canInsert(MachineBehaviorContext context, int slot, ItemStack stack) {
        return slot == 0 && stack != null && !stack.isEmpty();
    }

    @Override
    public boolean onUse(MachineBehaviorContext context, Player player, InteractionHand hand) {
        if (!AddonTools.isMagnifyingGlass(player.getItemInHand(hand))) return false;
        String dim = context.level().dimension().location().toString();
        BlockPos here = context.pos().immutable();
        DimPos self = new DimPos(dim, here);
        PAIRING.update(self, new Endpoint(context.state()), context.level().getGameTime(),
                key -> context.level().hasChunkAt(key.pos()));
        Mark pending = PENDING.get(player.getUUID());
        if (player.isShiftKeyDown() || pending == null || pending.key().pos().equals(here)) {
            PENDING.put(player.getUUID(), new Mark(self, context.state().getLong("partner_revision")));
            player.displayClientMessage(Component.translatable("gt6ktfruaddon.quantum_relay.recorded",
                    here.getX(), here.getY(), here.getZ()), false);
            return true;
        }
        if (!dim.equals(pending.key().dim())) {
            PENDING.remove(player.getUUID());
            player.displayClientMessage(Component.translatable("gt6ktfruaddon.quantum_relay.same_dimension"), false);
            return true;
        }
        PENDING.remove(player.getUUID());
        PAIRING.pair(self, new Endpoint(context.state()), pending.key(), pending.revision(), context.level().getGameTime(),
                key -> context.level().hasChunkAt(key.pos()));
        player.displayClientMessage(Component.translatable("gt6ktfruaddon.quantum_relay.linked",
                pending.key().pos().getX(), pending.key().pos().getY(), pending.key().pos().getZ(),
                context.energy().mainStored(), ENERGY_CAPACITY), false);
        return true;

    }

}
