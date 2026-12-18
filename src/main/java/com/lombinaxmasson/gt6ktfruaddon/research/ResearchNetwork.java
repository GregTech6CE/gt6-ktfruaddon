package com.lombinaxmasson.gt6ktfruaddon.research;

import java.util.UUID;

import gregtech.api.addon.platform.MachineBehaviorContext;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.DimPos;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.PlayerMemory;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineEntity;
import gregtech.api.addon.platform.BehaviorState;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

/** Research monitor index and pairing state. Access is confined to the server thread. */
public final class ResearchNetwork {
    private static final Direction[] HORIZONTAL = {
            Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
    };

    private static final PlayerMemory<DimPos> PENDING_MONITOR = new PlayerMemory<>(DimPos::dim);

    private ResearchNetwork() {}

    public static DimPos takePendingMonitor(UUID player, String dim) {
        DimPos key = PENDING_MONITOR.get(player);
        if (key != null && dim.equals(key.dim())) {
            PENDING_MONITOR.remove(player);
            return key;
        }
        return null;
    }

    static MachineEntity machine(Level level, BlockPos pos) {
        if (pos == null || level == null || !level.hasChunkAt(pos)) return null;
        return level.getBlockEntity(pos) instanceof MachineEntity m && !m.isRemoved() ? m : null;
    }

    public static BlockPos findAdjacentMonitor(Level level, BlockPos pos) {
        if (level == null || pos == null) return null;
        // Tables can form horizontal chains. Never traverse unloaded chunks or keep a stale monitor.
        var seen = new java.util.HashSet<BlockPos>();
        var queue = new java.util.ArrayDeque<BlockPos>();
        queue.add(pos);
        seen.add(pos);
        while (!queue.isEmpty()) {
            BlockPos at = queue.remove();
            for (Direction side : HORIZONTAL) {
                BlockPos neighbor = at.relative(side);
                if (!seen.add(neighbor)) continue;
                var entity = machine(level, neighbor);
                if (entity == null) continue;
                if (entity.behavior() instanceof ResearchMonitor) return neighbor;
                if (entity.behavior() instanceof ResearchTable && seen.size() <= 512) queue.add(neighbor);
            }
        }
        return null;
    }

    static BehaviorState monitor(Level level, BlockPos pos) {
        var machine = machine(level, pos);
        return machine != null && machine.behavior() instanceof ResearchMonitor ? machine.state() : null;
    }

    public static boolean isMonitorOnline(Level level, BlockPos monitorPos) {
        return monitor(level, monitorPos) != null;
    }

    static ResearchProjects.Work work(Level level, BlockPos pos, String kind) {
        return ResearchProjects.find(monitor(level, pos), kind, task -> true);
    }

    static boolean database(Level level, BlockPos pos) {
        var entry = machine(level, pos);
        return entry != null && entry.behavior() instanceof ResearchTable table && table.database();
    }

    static boolean grants(Level level, BlockPos pos, String id) {
        var db = machine(level, pos);
        if (db == null || !(db.behavior() instanceof ResearchTable table) || !table.database()) return false;
        if (table.online()) return ResearchProjects.onlineGrants(monitor(level, findAdjacentMonitor(level, pos)), id);
        for (int i = 0; i < db.inventory().slots(); i++) {
            var project = ResearchProjects.print(db.inventory().snapshot(i));
            if (project != null && project.grants(id)) return true;
        }
        return false;
    }

    static void remember(UUID player, MachineBehaviorContext context) {
        String dim = context.level().dimension().location().toString();
        PENDING_MONITOR.put(player, new DimPos(dim, context.pos().immutable()));
    }

}
