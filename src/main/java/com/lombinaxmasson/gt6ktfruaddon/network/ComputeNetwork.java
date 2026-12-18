package com.lombinaxmasson.gt6ktfruaddon.network;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

import com.lombinaxmasson.gt6ktfruaddon.core.behavior.DimPos;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.PlayerMemory;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.PosCodec;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineBlock;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineEntity;
import gregtech.api.addon.platform.MachineBehaviorContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Reservations live for one server tick. Nothing in a level's ledger keeps unloaded chunks alive. */
public final class ComputeNetwork {
    static final long REACH = 512L;
    private static final PlayerMemory<DimPos> PENDING = new PlayerMemory<>(DimPos::dim);
    private static final Map<Level, Session> SESSIONS = new WeakHashMap<>();

    private static final class Session {
        long tick;
        ComputeLedger ledger;
        ComputeLedger previous;
    }

    private ComputeNetwork() {}

    private static Session session(Level level) {
        Session session = SESSIONS.computeIfAbsent(level, ignored -> new Session());
        long now = level.getGameTime();
        if (session.ledger == null || session.tick != now) {
            session.previous = session.tick + 1 == now ? session.ledger : null;
            session.tick = now;
            var world = new WeakReference<>(level);
            session.ledger = new ComputeLedger(pos -> source(world.get(), pos));
        }
        return session;
    }

    static void select(UUID player, MachineBehaviorContext context) {
        PENDING.put(player, new DimPos(context.level().dimension().location().toString(), context.pos()));
    }

    public static DimPos takePendingController(UUID player, String dim) {
        DimPos key = PENDING.get(player);
        return key != null && dim.equals(key.dim()) ? PENDING.remove(player) : null;
    }

    static void bind(UUID player, MachineBehaviorContext ctx) {
        DimPos target = takePendingController(player, ctx.level().dimension().location().toString());
        if (target != null && !target.pos().equals(ctx.pos())) {
            release(ctx);
            ctx.state().setString("controller", PosCodec.format(target.pos()));
        }
    }

    static BlockPos controller(MachineBehaviorContext ctx) {
        return PosCodec.parse(ctx.state().getString("controller"));
    }

    public static boolean isControllerOnline(Level level, BlockPos pos) { return source(level, pos) != null; }

    public static long available(MachineBehaviorContext ctx, BlockPos controller, String unit) {
        return session(ctx.level()).ledger.available(controller, unit);
    }

    public static boolean request(MachineBehaviorContext ctx, BlockPos controller, String unit, long amount) {
        return session(ctx.level()).ledger.request(ctx.pos(), controller, unit, amount);
    }

    /** Structure consumers activate matching local parts before requesting a remote remainder. */
    public static boolean reserve(MachineBehaviorContext ctx, String unit, long amount) {
        if (amount <= 0 || !ctx.structure().formed()) return false;
        var matching = parts(ctx).stream().filter(p -> p.unit().equals(unit)).toList();
        var supply = ComputeLedger.Source.build(unit, 0, amount, unit, amount, false, matching);
        return start(ctx, supply);
    }

    static boolean start(MachineBehaviorContext ctx, ComputeLedger.Source supply) {
        return session(ctx.level()).ledger.start(ctx.pos(), supply);
    }

    public static void release(MachineBehaviorContext ctx) {
        if (ctx.level() == null || ctx.level().isClientSide) return;
        var world = session(ctx.level());
        world.ledger.release(ctx.pos());
        if (world.previous != null) world.previous.release(ctx.pos());
    }

    static boolean active(MachineBehaviorContext ctx) {
        if (ctx.level() == null || ctx.level().isClientSide) return false;
        var world = session(ctx.level());
        return world.ledger.active(ctx.pos()) || world.previous != null && world.previous.active(ctx.pos());
    }

    private static ComputeLedger.Source source(Level level, BlockPos pos) {
        if (level == null || pos == null || !level.hasChunkAt(pos)
                || !(level.getBlockEntity(pos) instanceof MachineEntity machine)
                || !machine.structure().formed() || machine.isRemoved()) return null;
        return machine.behavior() instanceof ComputeArray array ? array.source(machine) : null;
    }

    static List<ComputeLedger.Part> parts(MachineBehaviorContext ctx) {
        var parts = new ArrayList<ComputeLedger.Part>();
        if (!ctx.structure().formed()) return parts;
        for (var cell : ctx.structure().cells()) {
            if (!(cell.state().getBlock() instanceof MachineBlock) || !ctx.level().hasChunkAt(cell.pos())
                    || !(ctx.level().getBlockEntity(cell.pos()) instanceof MachineEntity part)
                    || part.isRemoved() || !(part.behavior() instanceof ComputeNode node)) continue;
            parts.add(node.part(part));
        }
        return parts;
    }

    static boolean reachable(BlockPos from, BlockPos to) { return from.distSqr(to) <= REACH * REACH; }
}
