package com.lombinaxmasson.gt6ktfruaddon.fusion;

import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.Slots;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineSpec;
import com.lombinaxmasson.gt6ktfruaddon.recipe.RecipeMaps;
import gregtech.api.energy.EnergyInput;
import gregtech.api.energy.EnergyOutput;
import gregtech.api.energy.EnergyType;
import gregtech.api.machine.MachineCasing;
import gregtech.api.machine.MachineFace;

/** 30014 reads NBT_INPUT. 30015 declares 16,384 EU but keeps its field's 32,768 EU packet limit. */
enum TokamakTier {
    EXPERIMENTAL("fusion_tokamak_exp", RecipeMaps.FUSION_TOKAMAK_EXPERIMENTAL,
            1, 2, 2000, 2048, 2048, 1024, 512, 400, 16_777_216L),
    T1("fusion_tokamak_t1", RecipeMaps.FUSION_TOKAMAK,
            3, 6, 8000, 16384, 32768, 8192, 8192, 1000, 1_073_741_824L);

    final String id;
    final String map;
    final Slots slots;
    final int tankCapacity;
    final int nominal;
    final int rate;
    final int compute;
    final int sustain;
    final int maxField;
    final long maxCharge;

    TokamakTier(String id, String map, int items, int tanks, int tankCapacity, int nominal,
                int rate, int compute, int sustain, int maxField, long maxCharge) {
        this.id = id;
        this.map = map;
        slots = new Slots(Slots.range(0, items), Slots.range(items, items),
                Slots.range(0, tanks), Slots.range(tanks, tanks));
        this.tankCapacity = tankCapacity;
        this.nominal = nominal;
        this.rate = rate;
        this.compute = compute;
        this.sustain = sustain;
        this.maxField = maxField;
        this.maxCharge = maxCharge;
    }

    MachineSpec machine() {
        var builder = MachineSpec.builder(MachineCasing.builder(id, "StainlessSteel").machineType(id).build())
                .energy(EnergyInput.builder(EnergyType.EU, nominal).range(16, rate)
                        .faces(MachineFace.all()).capacity(rate).build())
                .auxiliaryEnergy(EnergyInput.builder(EnergyType.LU, nominal).anyPacket()
                        .faces(MachineFace.all()).capacity(maxCharge + 1).build())
                .energyOutput(EnergyOutput.builder(EnergyType.EU, 16_384, 320).faces(MachineFace.values()).build())
                .gui(Ktfru.PLACEHOLDER_GUI).recipeMaps(map).energyGauge(5, 4).progress(143, 34)
                .toggle("gt6ktfruaddon.wireless_receiver.stopped", 146, 5, false);
        int items = slots.itemsIn().size();
        for (int i = 0; i < items * 2; i++)
            builder.item(21 + 20 * i + (i >= items ? 4 : 0), 63, slots.itemRole(i));
        for (int i = 0; i < slots.fluidsIn().size() * 2; i++) {
            int col = i % 6;
            int x = this == T1 ? 20 + col * 20 : 20 + col * 20 + (i >= 2 ? 24 : 0);
            builder.fluid(tankCapacity, x, 4 + i / 6 * 28, slots.fluidRole(i));
        }
        return builder.build();
    }

    boolean unsafe(long charge) { return charge > (this == EXPERIMENTAL ? 1024L : 0L); }

    int field(int previous, boolean powered, boolean engaged) {
        return powered ? Math.min(maxField, previous + 4) : engaged ? Math.max(-1, previous - 1) : previous;
    }

    long charge(long stored, long incoming) {
        if (incoming > 0) return incoming > maxCharge - stored ? maxCharge + 1 : stored + incoming;
        return Math.max(0, Math.max(stored - 100, (long) (stored * .8f)));
    }

    long buffer(long stored, long voltage) { return Math.min(Math.max(rate, voltage) * 20, stored + voltage); }
}
