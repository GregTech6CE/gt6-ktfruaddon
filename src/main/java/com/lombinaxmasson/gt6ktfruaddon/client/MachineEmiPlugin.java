package com.lombinaxmasson.gt6ktfruaddon.client;

import java.util.List;
import java.util.Locale;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.EmiStackInteraction;
import dev.emi.emi.api.widget.Bounds;
import net.minecraft.resources.ResourceLocation;

/** Loaded by EMI only. The machine screen itself has no recipe viewer dependency. */
@EmiEntrypoint
public final class MachineEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        MachineScreen.registerRecipeViewer(MachineEmiPlugin::showRecipes);
        registry.addStackProvider(MachineScreen.class, (screen, x, y) -> {
            var stack = screen.fluidAt(x, y);
            if (stack.isEmpty()) return EmiStackInteraction.EMPTY;
            return new EmiStackInteraction(EmiStack.of(stack.getFluid(), stack.getComponentsPatch(), stack.getAmount()));
        });
        registry.addExclusionArea(MachineScreen.class, (screen, areas) -> areas.accept(
                new Bounds(screen.getGuiLeft(), screen.getGuiTop() - MachineScreen.TITLE_HEIGHT,
                        screen.getXSize(), MachineScreen.TITLE_HEIGHT)));
    }

    private static boolean showRecipes(List<String> maps) {
        var manager = EmiApi.getRecipeManager();
        for (String map : maps) {
            var id = ResourceLocation.fromNamespaceAndPath("gt6ce", map.toLowerCase(Locale.ROOT));
            for (var category : manager.getCategories()) {
                if (id.equals(category.getId()) && !manager.getRecipes(category).isEmpty()) {
                    EmiApi.displayRecipeCategory(category);
                    return true;
                }
            }
        }
        return false;
    }
}
