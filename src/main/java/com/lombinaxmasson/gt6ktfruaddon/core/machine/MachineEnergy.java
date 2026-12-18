package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import java.util.Collection;
import java.util.LinkedHashSet;

import gregtech.api.addon.platform.EnergyAccess;
import gregtech.api.addon.platform.EnergyBlock;
import gregtech.api.addon.platform.MachineBehavior;
import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.energy.EnergyOutput;
import gregtech.api.energy.EnergyTransfer;
import gregtech.api.energy.EnergyType;
import gregtech.api.machine.MachineFace;
import gregtech.api.multiblock.PortChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The placed block is the public GT energy endpoint. Its algorithm decides when to emit. */
abstract class MachineEnergy extends BlockEntity implements EnergyBlock, EnergyAccess, MachineBehaviorContext {
    private final EnergyBuffer main;
    private final EnergyBuffer extra;
    private final EnergyOutput output;
    final MachineMeter meter = new MachineMeter();

    public java.util.Map<MachineMeter.Packet, Long> readings() {
        return level == null ? java.util.Map.of() : meter.readings(level.getGameTime());
    }

    private long offeredSize;
    private long offeredPackets;

    MachineEnergy(BlockEntityType<?> type, BlockPos pos, BlockState state, MachineSpec spec) {
        super(type, pos, state);
        main = new EnergyBuffer(spec.energy());
        extra = spec.auxiliary() == null ? null : new EnergyBuffer(spec.auxiliary());
        output = spec.output();
    }

    abstract MachineBehavior behavior();

    MachineFace relative(Direction side) {
        if (side == null) return null;
        if (side == Direction.UP) return MachineFace.TOP;
        if (side == Direction.DOWN) return MachineFace.BOTTOM;
        if (side == facing()) return MachineFace.FRONT;
        if (side == facing().getOpposite()) return MachineFace.BACK;
        return side == facing().getClockWise() ? MachineFace.LEFT : MachineFace.RIGHT;
    }

    private boolean open(EnergyBuffer buffer, Direction side) {
        return buffer != null && (side == null || buffer.input.faces().contains(relative(side)));
    }

    private EnergyBuffer input(EnergyType type, Direction side) {
        if (side == null && main.accepts(type)) return main;
        if (open(extra, side) && extra.accepts(type)) return extra;
        return open(main, side) && main.accepts(type) ? main : null;
    }

    @Override public boolean isEnergyType(EnergyType type, Direction side, boolean emitting) {
        if (isRemoved() || type == null) return false;
        return emitting ? output != null && output.type().equals(type)
                && (side == null || output.faces().contains(relative(side))) : input(type, side) != null;
    }

    @Override public Collection<EnergyType> getEnergyTypes(Direction side) {
        var types = new LinkedHashSet<EnergyType>();
        if (open(main, side)) {
            if (main.type().wildcard()) types.addAll(EnergyBuffer.DYNAMIC_TYPES);
            else types.add(main.type());
        }
        if (open(extra, side)) types.add(extra.type());
        if (output != null && isEnergyType(output.type(), side, true)) types.add(output.type());
        return types;
    }

    @Override public long getEnergyDemanded(EnergyType type, Direction side, long size) {
        var buffer = input(type, side);
        if (buffer == null) return 0;
        if (behavior() instanceof PacketReceiver receiver)
            return receiver.receive(this, type, size, buffer.demand(size), false);
        return buffer.demand(size);
    }

    @Override public long getEnergySizeInputRecommended(EnergyType type, Direction side) {
        var buffer = input(type, side);
        return buffer == null ? 0 : buffer.input.perTick();
    }

    @Override public long getEnergySizeInputMin(EnergyType type, Direction side) {
        var buffer = input(type, side);
        return buffer == null ? 0 : buffer.minimum();
    }

    @Override public long getEnergySizeInputMax(EnergyType type, Direction side) {
        var buffer = input(type, side);
        return buffer == null ? 0 : buffer.maximum();
    }

    @Override public long getEnergySizeOutputRecommended(EnergyType type, Direction side) {
        return isEnergyType(type, side, true) ? output.maxSize() : 0;
    }

    @Override public long getEnergySizeOutputMax(EnergyType type, Direction side) {
        return getEnergySizeOutputRecommended(type, side);
    }

    @Override public long getEnergySizeOutputMin(EnergyType type, Direction side) {
        return isEnergyType(type, side, true) ? output.minSize() : 0;
    }

    @Override public long doInject(EnergyType type, Direction side, long size, long amount, boolean execute) {
        var buffer = input(type, side);
        if (isRemoved() || buffer == null || amount <= 0 || buffer.demand(size) == 0
                || !behavior().acceptsEnergy(this, type, relative(side), size, amount)) return 0;
        long packets = behavior() instanceof PacketReceiver receiver
                ? receiver.receive(this, type, size, amount, execute) : buffer.receive(type, size, amount, execute);
        if (execute && packets > 0) {
            meter.record(level.getGameTime(), false, type, size, packets);
            setChanged();
        }
        return packets;
    }

    @Override public long getEnergyOffered(EnergyType type, Direction side, long size) {
        if (offeredPackets == 0 || size != offeredSize || !isEnergyType(type, side, true)) return 0;
        return Math.min(offeredPackets, main.stored() / Math.abs(size));
    }

    @Override public long doExtract(EnergyType type, Direction side, long size, long amount, boolean execute) {
        if (amount <= 0) return 0;
        long sent = Math.min(amount, getEnergyOffered(type, side, size));
        if (execute && sent > 0) {
            offeredPackets -= sent;
            meter.record(level.getGameTime(), true, type, size, sent);
            consumeMain(EnergyTransfer.requestUnits(size, sent));
        }
        return sent;
    }

    @Override public long getEnergyStored(EnergyType type, Direction side) {
        var buffer = input(type, side);
        return buffer == null ? 0 : buffer.stored();
    }

    @Override public long getEnergyCapacity(EnergyType type, Direction side) {
        var buffer = input(type, side);
        return buffer == null ? 0 : buffer.limit();
    }

    @Override public EnergyAccess energy() { return this; }
    @Override public long mainStored() { return main.stored(); }
    @Override public long mainCapacity() { return main.capacity(); }
    public long bufferCapacity() { return main.limit(); }

    @Override public void setMainCapacity(long units) {
        if (main.capacity() == units) return;
        main.resize(units);
        setChanged();
    }

    @Override public boolean consumeMain(long units) {
        if (!main.spend(units)) return false;
        if (units > 0) setChanged();
        return true;
    }

    @Override public long generateMain(long units) {
        long accepted = main.add(units);
        if (accepted > 0) setChanged();
        return accepted;
    }

    @Override public long auxiliaryStored(EnergyType type) {
        return extra != null && extra.accepts(type) ? extra.stored() : 0;
    }

    @Override public boolean consumeAuxiliary(EnergyType type, long units) {
        if (extra == null || !extra.accepts(type) || !extra.spend(units)) return false;
        if (units > 0) setChanged();
        return true;
    }

    void beginEnergyTick() {
        offeredPackets = 0;
        for (Direction side : Direction.values()) {
            BlockPos pos = worldPosition.relative(side);
            if ((!open(main, side) && !open(extra, side)) || !level.hasChunkAt(pos)
                    || !(level.getBlockEntity(pos) instanceof EnergyBlock source) || source instanceof MachineEntity) continue;
            pull(source, side, main);
            pull(source, side, extra);
        }
    }

    private void pull(EnergyBlock source, Direction side, EnergyBuffer buffer) {
        if (!open(buffer, side)) return;
        long size = buffer.input.perTick();
        Direction from = side.getOpposite();
        for (var type : source.getEnergyTypes(from)) {
            if (input(type, side) != buffer || !source.isEnergyEmittingTo(type, from, false)) continue;
            long request = Math.min(buffer.demand(size), source.getEnergyOffered(type, from, size));
            if (request <= 0) continue;
            // A custom receiver can limit a batch or require a minimum total before accepting it.
            if (behavior() instanceof PacketReceiver)
                request = Math.min(request, source.doEnergyExtraction(type, from, size, request, false));
            if (request > 0) pullPackets(source, this, type, side, size, request);
        }
    }

    static void pullPackets(EnergyBlock source, EnergyBlock target, EnergyType type,
                            Direction side, long size, long request) {
        long accepted = target.doInject(type, side, size, request, false);
        if (accepted <= 0) return;
        long received = source.doEnergyExtraction(type, side.getOpposite(), size, accepted, true);
        // doInject dispatches the receiver and records the executed transfer exactly once.
        if (received > 0) target.doInject(type, side, size, Math.min(received, accepted), true);
    }

    void finishEnergyTick() {
        long before = main.stored();
        main.finishTick();
        if (before != main.stored()) setChanged();
        if (offeredPackets > 0) offeredPackets = Math.min(offeredPackets, main.stored() / Math.abs(offeredSize));
    }

    private long available(long size, long count) {
        EnergyTransfer.requestUnits(size, count);
        if (count == 0) return 0;
        if (output == null || size < 0 && !output.allowNegative() || Math.abs(size) < output.minSize()
                || Math.abs(size) > output.maxSize() || count > output.maxAmount())
            throw new IllegalArgumentException("Invalid output " + size + " x " + count);
        return Math.min(count, main.stored() / Math.abs(size));
    }

    private long send(BlockPos target, Direction side, long size, long packets) {
        if (packets == 0 || !level.hasChunkAt(target) || !(level.getBlockEntity(target) instanceof EnergyBlock receiver)
                || receiver == this) return 0;
        long sent = Math.clamp(receiver.doEnergyInjection(output.type(), side, size, packets, true), 0, packets);
        consumeMain(EnergyTransfer.requestUnits(size, sent));
        meter.record(level.getGameTime(), true, output.type(), size, sent);
        return sent;
    }

    @Override public EnergyTransfer emitFromFaces(long size, long count) {
        long packets = available(size, count);
        long sent = 0;
        for (Direction side : Direction.values()) {
            if (sent == packets) break;
            if (output.faces().contains(relative(side)))
                sent += send(worldPosition.relative(side), side.getOpposite(), size, packets - sent);
        }
        offeredSize = size;
        offeredPackets = packets - sent;
        return EnergyTransfer.fromPackets(size, count, sent);
    }

    @Override public EnergyTransfer emitTo(BlockPos target, Direction side, long size, long count) {
        long packets = available(size, count);
        if (!structure().formed() || !structure().cells().isEmpty() && (side == null
                || !worldPosition.equals(target.relative(side)) && structure().cells().stream().noneMatch(cell ->
                cell.pos().equals(target.relative(side)) && cell.role().allows(PortChannel.ENERGY_OUTPUT))))
            packets = 0;
        return EnergyTransfer.fromPackets(size, count, send(target, side, size, packets));
    }

    @Override public EnergyTransfer emitFromPorts(long size, long count) {
        long packets = available(size, count);
        long sent = 0;
        for (var cell : structure().cells()) {
            if (!cell.role().allows(PortChannel.ENERGY_OUTPUT)) continue;
            for (Direction side : Direction.values()) {
                if (sent == packets) break;
                sent += send(cell.pos().relative(side), side.getOpposite(), size, packets - sent);
            }
        }
        return EnergyTransfer.fromPackets(size, count, sent);
    }

    @Override public EnergyTransfer transferToPart(String name, long size, long count) {
        long packets = available(size, count);
        if (packets == 0) return new EnergyTransfer(size, count, 0);
        var result = supplyPart(name, output.type(), size, packets);
        consumeMain(result.transferredUnits());
        return new EnergyTransfer(size, count, result.transferredUnits());
    }

    @Override public EnergyTransfer supplyPart(String name, EnergyType type, long size, long count) {
        long units = EnergyTransfer.requestUnits(size, count);
        for (var part : structure().energyParts()) {
            if (part.condition() || !part.name().equals(name) || output == null || !output.type().equals(type)) continue;
            part.setOutput(size, count);
            return new EnergyTransfer(size, count, part.charge(units));
        }
        return new EnergyTransfer(size, count, 0);
    }

    void saveEnergy(CompoundTag tag) {
        tag.putLong("gt.energy", main.stored());
        tag.putLong("gt.capacity", main.capacity());
        if (main.input.dynamic() && !main.type().wildcard()) tag.putString("gt.energy_type", main.type().name());
        if (extra != null) tag.putLong("gt.aux_energy", extra.stored());
    }

    void loadEnergy(CompoundTag tag) {
        main.resize(tag.contains("gt.capacity") ? Math.max(0, tag.getLong("gt.capacity")) : main.input.capacity());
        main.restore(tag.getLong("gt.energy"), tag.getString("gt.energy_type"));
        if (extra != null) extra.restore(tag.getLong("gt.aux_energy"), "");
        offeredPackets = 0;
    }
}
