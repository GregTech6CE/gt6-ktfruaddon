package com.lombinaxmasson.gt6ktfruaddon.network;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import gregtech.api.addon.platform.MachineInventoryAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

/** itemComputer.COMPUTE_POWER is authoritative, including values that differ from the item tooltips. */
public record ComputeHardware(String unit, long provided, long requested) {
    private static final Map<String, ComputeHardware> ITEMS = items();

    private static Map<String, ComputeHardware> items() {
        var result = new HashMap<String, ComputeHardware>();
        String[] computers = {
                "computer_tf3386", "computer_tf3386_s", "computer_tf3586", "computer_tf3586_s",
                "computer_gt1000", "computer_gt1090", "computer_gt2000", "computer_gt2090",
                "computer_gt3660", "computer_gt3680", "computer_gt3699",
                "computer_gt3660_v2", "computer_gt3680_v2", "computer_gt3699_v2",
                "computer_gt3660_v3", "computer_gt3680_v3", "computer_gt3699_v3",
                "computer_gt3660_v4", "computer_gt3680_v4", "computer_gt3699_v4",
                "computer_gt3680_v3_e", "computer_gt3699_v3_e", "computer_gt3680_v4_e", "computer_gt3699_v4_e",
                "computer_basic_circuits", "computer_good_circuits", "computer_advanced_circuits",
                "computer_elite_circuits", "computer_master_circuits", "computer_ultimate_circuits",
                "under_clocked_novice_computer", "under_clocked_moderate_computer", "under_clocked_advanced_computer",
                "under_clocked_elite_computer", "under_clocked_master_computer", "under_clocked_ultimate_computer"
        };
        long[] capacity = {
                40, 60, 840, 1020, 6530, 8160, 34220, 40370, 102890, 125540, 161320,
                256330, 305680, 561300, 453110, 533120, 1100230, 806320, 911310, 1830770,
                939090, 1566570, 1025630, 2285670, 35, 1020, 2160, 11820, 42390, 126230,
                2000, 10000, 30000, 150000, 500000, 1500000
        };
        for (int i = 0; i < computers.length; i++)
            result.put(computers[i], new ComputeHardware("Normal", capacity[i], 0));
        String[] types = {"Normal", "Biology", "Quantum", "Spacetime"};
        long[] provided = {2000, 20000, 200000, 2000000, 1000, 10000, 100000, 1000000,
                500, 5000, 50000, 500000, 200, 2000, 20000, 200000};
        long[] requested = {3000, 26000, 240000, 2200000, 1500, 13000, 120000, 1100000,
                750, 6500, 60000, 550000, 300, 2600, 24000, 220000};
        for (int i = 0; i < provided.length; i++) {
            String type = types[i / 4];
            String id = "wireless_compute_node_" + type.toLowerCase(Locale.ROOT) + "_t" + (i % 4 + 1);
            result.put(id, new ComputeHardware(type, provided[i], requested[i]));
        }
        return Map.copyOf(result);
    }

    static ComputeHardware find(String id) { return ITEMS.get(id); }

    /** Returns the whole stack's offer and rent. Unrelated items are not hardware. */
    public static ComputeHardware of(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!Ktfru.MODID.equals(id.getNamespace())) return null;
        var entry = find(id.getPath());
        return entry == null ? null : entry.times(stack.getCount());
    }

    ComputeHardware times(int count) {
        return new ComputeHardware(unit, provided * count, requested * count);
    }

    // Both compute clusters expose Normal power only. Every installed wireless card still rents its own unit.
    static ComputeLedger.Part cluster(BlockPos pos, BlockPos controller, MachineInventoryAccess inventory) {
        var rent = new HashMap<String, Long>();
        long total = 0;
        for (int i = 0; i < inventory.slots(); i++) {
            var card = of(inventory.snapshot(i));
            if (card == null) continue;
            if (card.unit.equals("Normal")) total += card.provided;
            if (card.requested > 0) rent.merge(card.unit, card.requested, Long::sum);
        }
        return new ComputeLedger.Part(pos, "Normal", total, -1, controller, Map.copyOf(rent));
    }
}
