package com.lombinaxmasson.gt6ktfruaddon.research;

import java.util.List;

import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import gregtech.api.addon.platform.AddonItems;
import gregtech.api.addon.platform.MachineBehaviorContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** ResearchTrees on the addon's monitor. Evidence is submitted once, independently per monitor. */
final class QuantumResearch {
    private QuantumResearch() {}
    private static final List<String> EVIDENCE = List.of("quark_evidence_up", "quark_evidence_down",
            "quark_evidence_strange", "quark_evidence_charm", "quark_evidence_bottom", "quark_evidence_top");
    private static final List<String> ETCHED = List.of("etched_gold_retention_data", "etched_gold_addressing_data",
            "etched_gold_isolation_data", "etched_gold_verified_sample");
    private static final List<String> NUCLEAR = List.of("nuclear_binding_response_data", "nuclear_scale_confinement_data");

    static boolean submit(MachineBehaviorContext ctx, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (stack.isEmpty()) return false;
        var key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String id;
        int required;
        // GT6CE registers forms in the declaring addon's namespace, including Intellite.
        if (matches(stack, "nugget", "intellite")) {
            id = "nugget_intellite";
            required = 28;
        } else if (matches(stack, "dustTiny", "Naquadria")) {
            id = "dustTiny_Naquadria";
            required = 4;
        } else if (matches(stack, "dustAbsolutelyPure", "Naquadria")) {
            id = "dustAbsolutelyPure_Naquadria";
            required = 16;
        } else if (key.getNamespace().equals(Ktfru.MODID)) {
            id = key.getPath();
            if (EVIDENCE.contains(id) || ETCHED.contains(id)) required = 1;
            else if (NUCLEAR.contains(id)) required = 8;
            else if (id.equals("quantum_control_element")) required = 16;
            else return false;
        } else return false;
        var label = stack.getHoverName();
        int count = ctx.state().getInt(id);
        int accepted = Math.min(required - count, stack.getCount());
        if (accepted > 0) {
            ctx.state().setInt(id, count + accepted);
            if (!player.isCreative()) stack.shrink(accepted);
        }
        player.displayClientMessage(Component.translatable("gt6ktfruaddon.research.submitted",
                label, count + accepted, required), true);
        return true;
    }

    private static boolean matches(ItemStack item, String prefix, String material) {
        var required = AddonItems.stack(prefix, material);
        return required != null && ItemStack.isSameItemSameComponents(item, required);
    }

    static void advance(MachineBehaviorContext ctx) {
        if (ctx.level().getGameTime() % 20 != 0) return;
        var state = ctx.state();
        int nuggets = state.getInt("nugget_intellite");
        if (nuggets >= 4) unlock(ctx, "quantum_communication_relay");
        if (nuggets >= 12) unlock(ctx, "mirror_gold_synthesis");
        if (nuggets >= 28) unlock(ctx, "mirror_gold_quantumization", "quantum_gold_chamber");
        if (nuggets >= 28 && state.getInt("dustTiny_Naquadria") >= 4)
            unlock(ctx, "quantum_observation_tower", "quantum_state_analysis_station");
        // Existing saves may already have an analyzer and completed observation tasks.
        if (state.getLong("analysis") < 64) return;
        unlock(ctx, "quantum_compute_t1", "quantum_organic_production_unit");
        if (state.getLong("analysis") < QuantumStateAnalysisStation.SAMPLES_REQUIRED) return;
        unlock(ctx, "subquantum_interferometer", "subquantum_structure_analysis_station");
        long samples = state.getLong("interference");
        if (samples < 512 || !EVIDENCE.stream().allMatch(id -> state.getInt(id) >= 1)) return;
        unlock(ctx, "quark_coupler");
        if (samples < 768 || state.getInt("quantum_control_element") < 16
                || state.getInt("dustAbsolutelyPure_Naquadria") < 16) return;
        unlock(ctx, "quantum_compute_t2");
        if (!ETCHED.stream().allMatch(id -> state.getInt(id) >= 1)) return;
        unlock(ctx, "quantum_compute_t3", "spacetime_compute_t1", "quantum_compute_t4", "quantum_compute_center",
                "quantum_compute_node_naquadah", "quantum_compute_node_naquadria",
                "quantum_compute_node_enriched", "quantum_compute_node_trinaquadalloy");
        if (NUCLEAR.stream().allMatch(id -> state.getInt(id) >= 8)) unlock(ctx, "spacetime_compute_t2");
    }

    private static void unlock(MachineBehaviorContext ctx, String... ids) {
        for (String path : ids) {
            String id = Ktfru.MODID + ":" + path;
            if (!ResearchNetwork.isUnlocked(ctx.level(), ctx.pos(), id))
                ResearchNetwork.unlockItem(ctx.level(), ctx.pos(), id);
        }
    }
}
