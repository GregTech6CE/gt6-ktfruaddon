package com.lombinaxmasson.gt6ktfruaddon.research;

import gregtech.api.addon.platform.AddonTools;
import gregtech.api.addon.platform.MachineBehaviorContext;
import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.DimPos;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.PosCodec;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.StateChanges;
import com.lombinaxmasson.gt6ktfruaddon.network.ComputeNetwork;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Quantum state analyzer (30081). Turns quantum observation data into analysis progress on the
 * bound research monitor, at 65,536 Normal compute per tick and one sample every 20 ticks.
 * The source reads the compute part inside its structure; this addon binds a compute controller
 * and allocates from it, the same way the AI centers do.
 */
public final class QuantumStateAnalysisStation extends BehaviorBase {
    public static final long COMPUTE_PER_TICK = 65_536L;
    public static final int SAMPLES_REQUIRED = 64 + 128;
    public static final int CYCLE_TICKS = 20;

    static final String UNFORMED = "unformed";
    static final String NO_MONITOR = "no_monitor";
    static final String COMPLETE = "complete";
    static final String NO_COMPUTE = "no_compute";
    static final String NO_SAMPLE = "no_sample";
    static final String RUNNING = "running";

    private final boolean subquantum;
    private final long compute;
    private final int limit;
    private final ResourceLocation sample;

    public QuantumStateAnalysisStation() { this(false); }

    public QuantumStateAnalysisStation(boolean subquantum) {
        this.subquantum = subquantum;
        compute = subquantum ? 262144 : COMPUTE_PER_TICK;
        limit = subquantum ? 512 + 256 : SAMPLES_REQUIRED;
        sample = ResourceLocation.fromNamespaceAndPath(Ktfru.MODID,
                subquantum ? "subquantum_interference_data" : "quantum_observation_data");
    }

    private long progress(MachineBehaviorContext context, BlockPos monitor) {
        return subquantum ? ResearchNetwork.interference(context.level(), monitor)
                : ResearchNetwork.analysis(context.level(), monitor);
    }

    @Override
    public void tick(MachineBehaviorContext context) {
        if (!context.structure().formed()) {
            status(context, UNFORMED);
            context.panel().working(false);
            return;
        }
        BlockPos monitor = resolveMonitor(context);
        if (monitor == null || !ResearchNetwork.isMonitorOnline(context.level(), monitor)) {
            status(context, NO_MONITOR);
            context.panel().working(false);
            return;
        }
        long analysis = progress(context, monitor);
        context.panel().setProgress((float) analysis / limit);
        if (analysis >= limit) {
            status(context, COMPLETE);
            context.panel().working(false);
            return;
        }
        if (!hasSample(context)) {
            status(context, NO_SAMPLE);
            context.panel().working(false);
            return;
        }
        BlockPos controller = PosCodec.parse(context.state().getString("controller"));
        if (controller == null
                || !ComputeNetwork.isControllerOnline(context.level(), controller)
                || !ComputeNetwork.allocate(context.level(), controller, "Normal", compute)) {
            status(context, NO_COMPUTE);
            context.panel().working(false);
            return;
        }
        status(context, RUNNING);
        context.panel().working(true);
        int ticks = context.state().getInt("analysis_ticks") + 1;
        context.state().setInt("analysis_ticks", ticks % CYCLE_TICKS);
        if (ticks < CYCLE_TICKS) return;
        int batch = Math.min((int) (limit - analysis), subquantum ? 4 : 1);
        batch = Math.min(batch, context.inventory().snapshot(0).getCount());
        int count = context.inventory().extract(0, batch, false).getCount();
        if (subquantum) ResearchNetwork.addInterference(context.level(), monitor, count);
        else ResearchNetwork.addAnalysis(context.level(), monitor, count);
    }

    @Override
    public boolean canInsert(MachineBehaviorContext context, int slot, ItemStack stack) {
        return slot == 0 && isSample(stack);
    }

    @Override
    public boolean onUse(MachineBehaviorContext context, Player player, InteractionHand hand) {
        if (!AddonTools.isMagnifyingGlass(player.getItemInHand(hand))) return false;
        String dim = context.level().dimension().location().toString();
        DimPos pendingMonitor = ResearchNetwork.takePendingMonitor(player.getUUID(), dim);
        if (pendingMonitor != null) {
            StateChanges.setString(context.state(), "monitor", PosCodec.format(pendingMonitor.pos()));
        }
        DimPos pendingController = ComputeNetwork.takePendingController(player.getUUID(), dim);
        if (pendingController != null) {
            StateChanges.setString(context.state(), "controller", PosCodec.format(pendingController.pos()));
        }
        BlockPos monitor = resolveMonitor(context);
        String label = monitor == null ? "none" : PosCodec.format(monitor);
        String current = context.state().getString("status");
        if (current.isEmpty()) current = UNFORMED;
        long analysis = monitor == null ? 0L : progress(context, monitor);
        player.displayClientMessage(Component.translatable("gt6ktfruaddon.analysis.status",
                context.structure().formed() ? 1 : 0,
                label,
                Component.translatable("gt6ktfruaddon.analysis." + current),
                compute,
                analysis,
                limit), false);
        return true;
    }

    private boolean hasSample(MachineBehaviorContext context) {
        return isSample(context.inventory().snapshot(0));
    }

    private boolean isSample(ItemStack stack) {
        return stack != null && !stack.isEmpty() && sample.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    private static void status(MachineBehaviorContext context, String status) {
        StateChanges.setString(context.state(), "status", status);
    }

    private static BlockPos resolveMonitor(MachineBehaviorContext context) {
        BlockPos saved = PosCodec.parse(context.state().getString("monitor"));
        if (saved != null && ResearchNetwork.isMonitorOnline(context.level(), saved)) {
            return saved;
        }
        BlockPos adjacent = ResearchNetwork.findAdjacentMonitor(context.level(), context.pos());
        if (adjacent != null) {
            StateChanges.setString(context.state(), "monitor", PosCodec.format(adjacent));
            return adjacent;
        }
        return saved;
    }
}
