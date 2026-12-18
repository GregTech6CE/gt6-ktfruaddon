package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import gregtech.api.addon.machine.AddonMachine;
import gregtech.api.energy.EnergyInput;
import gregtech.api.energy.EnergyOutput;
import gregtech.api.machine.MachineCasing;
import gregtech.api.machine.MachineFace;
import gregtech.api.machine.MachineIo;

/** Local block and menu definition. Only recipe and fuel declarations go to the host. */
public record MachineSpec(MachineCasing casing, EnergyInput energy, EnergyInput auxiliary,
                          EnergyOutput output, MachineIo io, int maxRange, List<String> recipeMaps,
                          String gui, int energyX, int energyY, Progress progress,
                          List<ItemSlot> items, List<FluidSlot> fluids, List<Toggle> toggles, boolean hasBulkStorage) implements AddonMachine {
    public static final int TANK_WIDTH = 18;
    public int tankHeight() { return fluids.size() > 8 ? 26 : 54; }
    public enum SlotRole { INPUT, OUTPUT, ANY }
    public record ItemSlot(int x, int y, SlotRole role) {}
    public record FluidSlot(int capacity, int x, int y, SlotRole role) {}
    public record Toggle(String translationKey, int x, int y, boolean initiallyOn) {}
    public record Progress(int x, int y) {}

    public MachineSpec {
        String type = Objects.requireNonNullElse(casing.machineType(), casing.id());
        casing = casing.resolve(type, true, casing.tierSpecified() ? casing.tier() : 1);
        if (casing.tier() < 1 || maxRange < 0 || energy == null || energy.perTick() < 1)
            throw new IllegalArgumentException("Invalid machine " + casing.id());
        if (!energy.facesSpecified()) energy = energy.withFaces(MachineFace.exceptFront());
        if (auxiliary != null && (auxiliary.faces().isEmpty() || auxiliary.capacity() < 1 || auxiliary.dynamic()
                || auxiliary.type().equals(energy.type()) && !java.util.Collections.disjoint(
                        auxiliary.faces(), energy.faces())))
            throw new IllegalArgumentException("Invalid auxiliary input for " + casing.id());
        recipeMaps = List.copyOf(recipeMaps);
        items = List.copyOf(items);
        fluids = List.copyOf(fluids);
        toggles = List.copyOf(toggles);
        if (gui == null || toggles.size() > 16 || fluids.stream().anyMatch(t -> t.capacity() < 1))
            throw new IllegalArgumentException("Invalid menu for " + casing.id());
        var widgets = new ArrayList<Widget>();
        widgets.add(new Widget(energyX, energyY, 10, 54));
        widgets.add(new Widget(progress.x(), progress.y(), 24, 17));
        for (ItemSlot item : items) widgets.add(new Widget(item.x() - 1, item.y() - 1, 18, 18));
        for (FluidSlot tank : fluids) widgets.add(new Widget(tank.x(), tank.y(), TANK_WIDTH, fluids.size() > 8 ? 26 : 54));
        for (Toggle toggle : toggles) widgets.add(new Widget(toggle.x(), toggle.y(), 18, 18));
        for (int i = 0; i < widgets.size(); i++) {
            Widget w = widgets.get(i);
            if (w.x < 0 || w.y < 0 || w.x + w.width > 176 || w.y + w.height > 84
                    || widgets.subList(0, i).stream().anyMatch(w::overlaps))
                throw new IllegalArgumentException(casing.id() + " invalid or overlapping widget " + w);
        }
    }

    private record Widget(int x, int y, int width, int height) {
        boolean overlaps(Widget w) {
            return x < w.x + w.width && w.x < x + width && y < w.y + w.height && w.y < y + height;
        }
    }

    public String blockEntityPath() {
        return "be_" + casing.id().replace('/', '_');
    }

    public static Builder builder(MachineCasing casing) {
        return new Builder(casing);
    }

    public static final class Builder {
        private final MachineCasing casing;
        private final List<ItemSlot> items = new ArrayList<>();
        private final List<FluidSlot> fluids = new ArrayList<>();
        private final List<Toggle> toggles = new ArrayList<>();
        private List<String> maps = List.of();
        private EnergyInput input;
        private EnergyInput auxiliary;
        private EnergyOutput output;
        private MachineIo io;
        private boolean bulk;
        public Builder bulkStorage() { bulk = true; return this; }
        private int range;
        private String texture;
        private int energyX = 8;
        private int energyY = 8;
        private Progress progress = new Progress(80, 35);

        private Builder(MachineCasing casing) { this.casing = casing; }

        public Builder energy(EnergyInput value) { input = value; return this; }
        public Builder auxiliaryEnergy(EnergyInput value) { auxiliary = value; return this; }
        public Builder energyOutput(EnergyOutput value) { output = value; return this; }
        public Builder io(MachineIo value) { io = value; return this; }
        public Builder maxRange(int value) { range = value; return this; }
        public Builder recipeMaps(String... names) { maps = List.of(names); return this; }
        public Builder gui(String path) { texture = path; return this; }
        public Builder progress(int x, int y) { progress = new Progress(x, y); return this; }

        public Builder energyGauge(int x, int y) {
            energyX = x;
            energyY = y;
            return this;
        }

        public Builder item(int x, int y, SlotRole role) {
            items.add(new ItemSlot(x, y, Objects.requireNonNull(role)));
            return this;
        }

        public Builder fluid(int capacity, int x, int y, SlotRole role) {
            fluids.add(new FluidSlot(capacity, x, y, Objects.requireNonNull(role)));
            return this;
        }

        public Builder toggle(String key, int x, int y, boolean initial) {
            toggles.add(new Toggle(key, x, y, initial));
            return this;
        }

        public MachineSpec build() {
            return new MachineSpec(casing, input, auxiliary, output, io, range, maps, texture,
                    energyX, energyY, progress, items, fluids, toggles, bulk);
        }
    }
}
