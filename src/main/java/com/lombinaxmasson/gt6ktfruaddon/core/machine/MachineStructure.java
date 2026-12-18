package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.Gt6ce;
import gregtech.api.addon.platform.BoundPart;
import gregtech.api.addon.platform.EnergyPart;
import gregtech.api.addon.platform.StructureAccess;
import gregtech.api.addon.platform.StructureCell;
import gregtech.api.addon.platform.StructureProblem;
import gregtech.api.multiblock.CellMatch;
import gregtech.api.multiblock.LayoutCell;
import gregtech.api.multiblock.PortChannel;
import gregtech.api.multiblock.StructureLayout;
import gregtech.api.multiblock.StructureRole;
import gregtech.api.platform.machine.MachineControl;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Server-only structure ownership for local machines. No inventory is copied into a casing. */
public final class MachineStructure implements StructureAccess {
    // Values contain no world or block entity references. Two dimensions may have identical coordinates.
    private record Claim(BlockPos controller, StructureRole role, Block block) {}
    private static final Map<Level, Map<BlockPos, Claim>> CLAIMS = new WeakHashMap<>();

    /** First failed cell of a required layout or the next optional repeat copy. */
    private record Mismatch(Direction front, BlockPos pos, BlockState observed) {
        boolean unchanged(Level level, Direction facing) {
            return facing == front && (level.isLoaded(pos) ? level.getBlockState(pos) : null) == observed;
        }
    }

    private final MachineEntity owner;
    private StructureLayout layout;
    private final Map<BlockPos, Claim> claimed = new HashMap<>();
    private List<StructureCell> cells = List.of();
    private Map<String, Integer> counts = Map.of();
    private List<Mismatch> mismatches = List.of();
    private Direction front;

    MachineStructure(MachineEntity owner, StructureLayout layout) {
        this.owner = owner;
        this.layout = layout;
    }

    public static MachineEntity controller(Level level, BlockPos pos) {
        var claim = CLAIMS.getOrDefault(level, Map.of()).get(pos);
        if (claim == null || !level.isLoaded(pos) || !level.isLoaded(claim.controller())
                || !level.getBlockState(pos).is(claim.block())) return null;
        if (level.getBlockEntity(claim.controller()) instanceof MachineEntity entity && !entity.isRemoved()
                && entity.structure().formed()) return entity;
        return null;
    }

    public StructureLayout layout() {
        if (owner.behavior() instanceof VariableLayout variable) return variable.selectedLayout(owner);
        return owner.behavior() instanceof BulkStorage bulk ? bulk.selectedLayout() : layout;
    }

    /** The scanner and the builder wand must resolve the same cell, including repeat layers. */
    public static BlockPos position(BlockPos origin, Direction front, LayoutCell cell, int up) {
        return origin.relative(front.getClockWise(), cell.right()).above(up).relative(front.getOpposite(), cell.back());
    }

    public static ResourceLocation partId(CellMatch.Part part) {
        var local = ResourceLocation.fromNamespaceAndPath(Ktfru.MODID, part.name());
        return BuiltInRegistries.BLOCK.containsKey(local) ? local : Gt6ce.id(part.name());
    }

    @Override public boolean formed() { return layout == null || front != null; }
    @Override public List<StructureCell> cells() { return cells; }
    @Override public int repeats(String key) { return key == null ? 0 : counts.getOrDefault(key, 0); }

    // Only plain casings are used by the local controllers. Functional parts belong to recipe machines.
    @Override public List<BoundPart> parts() { return List.of(); }
    @Override public List<EnergyPart> energyParts() { return List.of(); }
    @Override public boolean conditionsMet() { return true; }

    @Override
    public List<StructureProblem> diagnose() {
        if (layout == null) return List.of();
        if (!available()) return List.of(new StructureProblem.Unavailable(owner.getBlockPos()));
        return List.copyOf(new LayoutScan(layout, owner.getBlockPos(), owner.facing(), this::read).problems);
    }

    boolean check() {
        StructureLayout selected = layout();
        if (selected != layout) {
            invalidate();
            layout = selected;
        }
        if (layout == null) return true;
        if (!available()) {
            invalidate();
            return false;
        }
        Level level = owner.getLevel();
        if (unchanged(level)) return formed();

        var blocked = new ArrayList<Mismatch>();
        var scan = new LayoutScan(layout, owner.getBlockPos(), owner.facing(), (pos, cell) -> {
            var result = read(pos, cell);
            if (result == null || result.choice() == null) {
                blocked.add(new Mismatch(owner.facing(), pos, result == null ? null : level.getBlockState(pos)));
            }
            return result;
        });
        if (!scan.problems.isEmpty()) {
            invalidate();
            if (scan.problems.getFirst() instanceof StructureProblem.WrongBlock
                    || scan.problems.getFirst() instanceof StructureProblem.Unloaded)
                mismatches = List.of(blocked.getLast());
            return false;
        }
        var next = new ArrayList<StructureCell>(scan.accepted.size());
        for (var entry : scan.accepted) {
            next.add(new StructureCell(entry.pos(), entry.cell().role(), level.getBlockState(entry.pos())));
        }
        if (front == owner.facing() && cells.equals(next) && counts.equals(scan.counts)) {
            mismatches = blocked;
            return true;
        }

        invalidate();
        var world = CLAIMS.computeIfAbsent(level, ignored -> new HashMap<>());
        for (int i = 0; i < next.size(); i++) {
            if (!(scan.accepted.get(i).found().choice() instanceof CellMatch.Part)) continue;
            var cell = next.get(i);
            var claim = new Claim(owner.getBlockPos(), cell.role(), cell.state().getBlock());
            claimed.put(cell.pos(), claim);
            world.put(cell.pos(), claim);
        }
        cells = List.copyOf(next);
        counts = Map.copyOf(scan.counts);
        mismatches = blocked;
        front = owner.facing();
        notifyPorts(level);
        return true;
    }

    private boolean available() {
        Level level = owner.getLevel();
        return level != null && !level.isClientSide && !owner.isRemoved() && owner.facing().getAxis().isHorizontal();
    }

    private boolean unchanged(Level level) {
        Direction facing = owner.facing();
        if (front != facing && mismatches.isEmpty()) return false;
        // Revisit possible host claims even when the casing block itself did not change.
        if ((level.getGameTime() + owner.getBlockPos().asLong()) % 20 == 0) return false;
        for (var mismatch : mismatches) {
            if (!mismatch.unchanged(level, facing)) return false;
        }
        for (var cell : cells) {
            if (!level.isLoaded(cell.pos()) || level.getBlockState(cell.pos()) != cell.state()) return false;
        }
        return true;
    }

    void invalidate() {
        mismatches = List.of();
        if (front == null) return;
        front = null;
        cells = List.of();
        counts = Map.of();
        Level level = owner.getLevel();
        if (level != null) {
            var world = CLAIMS.get(level);
            if (world != null) claimed.forEach(world::remove);
            notifyPorts(level);
        }
        claimed.clear();
    }

    private void notifyPorts(Level level) {
        claimed.forEach((pos, claim) -> {
            if (hasTransport(claim.role()) && level.isLoaded(pos)) level.invalidateCapabilities(pos);
        });
    }

    private LayoutScan.Found read(BlockPos pos, LayoutCell cell) {
        Level level = owner.getLevel();
        if (!level.isLoaded(pos)) return null;
        BlockState state = level.getBlockState(pos);
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        var choice = match(level, pos, state, id, cell.match());
        StructureProblem problem = null;
        if (choice instanceof CellMatch.Part) {
            Claim previous = CLAIMS.getOrDefault(level, Map.of()).get(pos);
            if (previous != null && !previous.controller().equals(owner.getBlockPos())) {
                problem = new StructureProblem.Occupied(pos, previous.controller());
            } else if (controlled(level, pos) || !cell.ports().rules().isEmpty() || cell.design() >= 0) {
                // Never silently grant unrestricted transport for a layout requiring finer filters.
                problem = new StructureProblem.Rejected(pos);
            }
        }
        return new LayoutScan.Found(id, choice, problem);
    }

    private static boolean controlled(Level level, BlockPos pos) {
        var part = level.getBlockEntity(pos);
        return part != null && MachineControl.find(part, Direction.UP) != null;
    }

    private static CellMatch match(Level level, BlockPos pos, BlockState state, ResourceLocation id, CellMatch match) {
        if (match instanceof CellMatch.OneOf one) {
            for (var option : one.members()) {
                var chosen = match(level, pos, state, id, option);
                if (chosen != null) return chosen;
            }
            return null;
        }
        boolean matches = switch (match) {
            case CellMatch.Air air -> state.isAir();
            case CellMatch.Part part -> id.equals(partId(part));
            case CellMatch.Block block -> block.id().equals(id.toString());
            case CellMatch.Tag tag -> state.is(TagKey.create(Registries.BLOCK, ResourceLocation.parse(tag.id())));
            case CellMatch.AnyOpaque opaque -> state.isSolidRender(level, pos);
            case CellMatch.AnyFluid fluid -> !state.getFluidState().isEmpty() && (fluid.tag() == null
                    || state.getFluidState().is(TagKey.create(Registries.FLUID, ResourceLocation.parse(fluid.tag()))));
            case CellMatch.OneOf one -> throw new IllegalStateException();
        };
        return matches ? match : null;
    }

    /** Register before the host's fallback port providers. All unclaimed lookups fall through to GT6CE. */
    public static void registerPorts(RegisterCapabilitiesEvent event, List<StructureLayout> layouts) {
        Set<Block> blocks = new HashSet<>();
        for (StructureLayout layout : layouts) {
            for (var cell : layout.cells()) collect(blocks, cell);
            for (var group : layout.repeats()) for (var cell : group.cells()) collect(blocks, cell);
        }
        if (blocks.isEmpty()) return;
        Block[] targets = blocks.toArray(Block[]::new);
        event.registerBlock(Capabilities.ItemHandler.BLOCK, (level, pos, state, be, side) -> {
            var port = port(level, pos);
            return port == null ? null : port.items();
        }, targets);
        event.registerBlock(Capabilities.FluidHandler.BLOCK, (level, pos, state, be, side) -> {
            var port = port(level, pos);
            return port == null ? null : port.fluids();
        }, targets);
    }

    private static boolean hasTransport(StructureRole role) {
        return role.allows(PortChannel.ITEM_INPUT) || role.allows(PortChannel.ITEM_OUTPUT)
                || role.allows(PortChannel.FLUID_INPUT) || role.allows(PortChannel.FLUID_OUTPUT);
    }

    private static void collect(Set<Block> blocks, LayoutCell cell) {
        if (!hasTransport(cell.role())) return;
        var options = cell.match() instanceof CellMatch.OneOf one ? one.members() : List.of(cell.match());
        for (var option : options) {
            if (!(option instanceof CellMatch.Part part)) continue;
            BuiltInRegistries.BLOCK.getOptional(partId(part)).ifPresent(blocks::add);
        }
    }

    private static MachinePort port(Level level, BlockPos pos) {
        if (level.isClientSide) return null;
        var world = CLAIMS.get(level);
        if (world == null) return null;
        Claim claim = world.get(pos);
        if (claim == null || !hasTransport(claim.role()) || !level.isLoaded(claim.controller())
                || !(level.getBlockEntity(claim.controller()) instanceof MachineEntity machine)) return null;
        BlockPos at = pos.immutable();
        return new MachinePort(machine, claim.role(), () -> world.get(at) == claim
                && !machine.isRemoved() && level.isLoaded(claim.controller()) && level.isLoaded(at)
                && level.getBlockState(at).is(claim.block()) && !controlled(level, at));
    }
}
