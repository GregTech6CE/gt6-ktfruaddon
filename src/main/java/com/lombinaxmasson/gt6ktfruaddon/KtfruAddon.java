package com.lombinaxmasson.gt6ktfruaddon;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;

import gregtech.api.addon.machine.AddonMachine;
import gregtech.api.addon.machine.CompressedGasTankDeclaration;
import gregtech.api.addon.GregTechAddon;
import gregtech.api.addon.GregTechAddons;
import gregtech.api.addon.material.MaterialDeclaration;
import gregtech.api.addon.platform.AddonFluids;
import gregtech.api.addon.platform.AddonItems;
import gregtech.api.material.GregTechMaterials;
import com.lombinaxmasson.gt6ktfruaddon.core.Gt6ce;
import com.lombinaxmasson.gt6ktfruaddon.content.Materials;
import com.lombinaxmasson.gt6ktfruaddon.generated.KtfruItems;
import com.lombinaxmasson.gt6ktfruaddon.registry.Features;
import com.lombinaxmasson.gt6ktfruaddon.registry.LocalMachines;
import com.lombinaxmasson.gt6ktfruaddon.registry.Recipes;
import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers the addon's own machines directly. GT discovers materials and the other
 * machine declarations through ServiceLoader and calls {@code onRecipesReady} for recipes.
 */
@Mod(Ktfru.MODID)
public final class KtfruAddon {
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Ktfru.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CREATIVE_TAB =
            CREATIVE_MODE_TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.gt6ktfruaddon"))
                    .withTabsBefore(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                    .icon(() -> stack("heat_mixer_lv"))
                    .withSearchBar()
                    .displayItems((parameters, output) -> {
                        Features features = Features.get();
                        for (AddonMachine machine : features.machines())
                            if (!machine.casing().id().equals("dream_brain")) accept(output, machine.casing().id());
                        for (CompressedGasTankDeclaration drum : features.gasTanks())
                            accept(output, drum.id());
                        for (String id : features.derivedBlockIds()) accept(output, id);
                        for (var item : KtfruItems.BY_PATH.values()) output.accept(item.get());
                        acceptStack(output, AddonItems.stack("flywheel", "Iron", 1));
                        acceptStack(output, AddonItems.stack("bladeLargeTurbine", "Steel", 1));
                        acceptStack(output, AddonItems.stack("dustCommercialPure", "Iron", 1));
                        acceptStack(output, AddonItems.stack("dustAnalyticalPure", "Iron", 1));
                        acceptStack(output, AddonItems.stack("dustAbsolutelyPure", "Iron", 1));
                        for (MaterialDeclaration material : new Materials().materials()) {
                            if (material.has(MaterialDeclaration.Feature.DUST) || material.has(MaterialDeclaration.Feature.METAL))
                                acceptStack(output, AddonItems.stack("dust", material.name(), 1));
                            if (material.has(MaterialDeclaration.Feature.METAL))
                                acceptStack(output, AddonItems.stack("ingot", material.name(), 1));
                            if (material.has(MaterialDeclaration.Feature.LIQUID) || material.has(MaterialDeclaration.Feature.GAS))
                                acceptFluid(output, material);
                        }
                    })
                    .build());

    public KtfruAddon(IEventBus modEventBus, ModContainer modContainer) {
        CREATIVE_MODE_TABS.register(modEventBus);
        KtfruItems.ITEMS.register(modEventBus);
        LocalMachines.register(modEventBus);
        GregTechAddons.register(new GregTechAddon() {
            @Override
            public String id() {
                return Ktfru.MODID;
            }

            @Override
            public void onRecipesReady(Context context) {
                LOGGER.info("gt6ktfruaddon: ready on {} {}", context.platform(), context.minecraftVersion());
                if (GregTechMaterials.find("AmmoniumDichromate").isEmpty()
                        || AddonItems.stack("dust", "AmmoniumDichromate", 1).isEmpty())
                    throw new IllegalStateException("ammonium dichromate dust is missing");
                if (GregTechMaterials.find("Methanol").isEmpty() || GregTechMaterials.find("Acetylene").isEmpty())
                    throw new IllegalStateException("surface fluid materials are missing");
                FluidStack methanol = AddonFluids.still("GenLiquid_Methanol", 250);
                if (methanol == null || methanol.isEmpty())
                    throw new IllegalStateException("methanol fluid is missing");
                FluidStack acetylene = AddonFluids.still("GenGas_Acetylene", 250);
                if (acetylene == null || acetylene.isEmpty())
                    throw new IllegalStateException("acetylene gas is missing");
                if (fluidItem(methanol) == Items.AIR)
                    throw new IllegalStateException("methanol fluid item is missing");
                if (fluidItem(acetylene) == Items.AIR)
                    throw new IllegalStateException("acetylene fluid item is missing");
                Recipes.register();
                com.lombinaxmasson.gt6ktfruaddon.registry.OreProcessingRows.register();
                requireDeclaredIdsRegistered();
                if (AddonItems.stack("flywheel", "Iron", 1).isEmpty()
                        || AddonItems.stack("dustCommercialPure", "Iron", 1).isEmpty()
                        || KtfruItems.stack("nickel_catalyst_cluster", 1).isEmpty())
                    throw new IllegalStateException("kTFRU prefix or catalyst item is missing");
                FluidStack hydrogen = AddonFluids.still("Hydrogen", 250);
                if (hydrogen == null || hydrogen.isEmpty())
                    throw new IllegalStateException("GT fluid field Hydrogen is missing");
            }
        });
    }

    /**
     * Every block and item this addon declares has to be registered once GT6CE has dispatched
     * the recipe lifecycle. The ids come from the declarations, so a new machine is covered
     * without touching this method. All missing ids are reported at once.
     */
    private static void requireDeclaredIdsRegistered() {
        List<String> ids = new ArrayList<>(Features.get().blockIds());
        ids.addAll(KtfruItems.BY_PATH.keySet());
        List<String> missing = ids.stream().filter(id -> stack(id).isEmpty()).toList();
        if (!missing.isEmpty()) {
            throw new IllegalStateException(missing.size() + " declared blocks or items are not registered: "
                    + String.join(", ", missing));
        }
    }

    private static void acceptFluid(CreativeModeTab.Output output, MaterialDeclaration material) {
        String field = (material.has(MaterialDeclaration.Feature.GAS) ? "GenGas_" : "GenLiquid_") + material.name();
        FluidStack fluid = AddonFluids.still(field, 250);
        Item item = fluidItem(fluid);
        if (item != Items.AIR) output.accept(new ItemStack(item));
    }

    private static Item fluidItem(FluidStack fluid) {
        if (fluid == null || fluid.isEmpty()) return Items.AIR;
        var id = BuiltInRegistries.FLUID.getKey(fluid.getFluid());
        if (id == null) return Items.AIR;
        return BuiltInRegistries.ITEM.get(Gt6ce.fluidItem(id));
    }

    private static void acceptStack(CreativeModeTab.Output output, ItemStack stack) {
        if (stack != null && !stack.isEmpty()) output.accept(stack);
    }

    private static void accept(CreativeModeTab.Output output, String path) {
        acceptStack(output, stack(path));
    }

    private static ItemStack stack(String path) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(Ktfru.MODID, path));
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }
}
