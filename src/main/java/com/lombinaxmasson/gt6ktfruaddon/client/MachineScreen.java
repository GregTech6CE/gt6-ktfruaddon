package com.lombinaxmasson.gt6ktfruaddon.client;

import java.util.List;
import java.util.function.Predicate;

import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineMenu;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineSpec;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/** The left part of each machine sheet is the panel, the right margin holds widget sprites. */
@EventBusSubscriber(modid = Ktfru.MODID, value = Dist.CLIENT)
public final class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    static final int TITLE_HEIGHT = 14;
    private final ResearchPanel research = new ResearchPanel();
    private static final int GAUGE_HEIGHT = 54;
    private static final int TANK_WIDTH = MachineSpec.TANK_WIDTH;
    private static final int ARROW_WIDTH = 24;
    private static final int ARROW_HEIGHT = 17;
    private static volatile Predicate<List<String>> recipeViewer = maps -> false;

    private final MachineSpec spec;
    private final ResourceLocation texture;

    @SubscribeEvent
    public static void register(RegisterMenuScreensEvent event) {
        event.register(MachineMenu.TYPE.get(), MachineScreen::new);
    }

    static void registerRecipeViewer(Predicate<List<String>> opener) {
        recipeViewer = opener;
    }

    private MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        spec = menu.definition();
        texture = ResourceLocation.parse(spec.gui());
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        // Some machines use the entire space above the player inventory for slots.
        graphics.fill(0, -TITLE_HEIGHT, imageWidth, 0, 0xFF32373B);
        graphics.drawString(font, font.substrByWidth(title, imageWidth - 8).getString(), 4, -11, 0xFFFFFF, false);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(texture, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        for (var slot : spec.items()) {
            graphics.blit(texture, leftPos + slot.x() - 1, topPos + slot.y() - 1, 176, 0, 18, 18);
        }
        if (!menu.view().isEmpty()) {
            if (!spec.fluids().isEmpty()) drawTank(graphics, 0);
            research.draw(graphics, font, menu.view(), leftPos, topPos);
            return;
        }
        int x = leftPos + spec.energyX();
        int y = topPos + spec.energyY();
        graphics.blit(texture, x, y, 194, 0, 10, GAUGE_HEIGHT);
        int energy = fillHeight(menu.stored(), menu.capacity(), GAUGE_HEIGHT);
        if (energy > 0) {
            int offset = GAUGE_HEIGHT - energy;
            graphics.blit(texture, x, y + offset, 204, offset, 10, energy);
        }
        for (int i = 0; i < spec.fluids().size(); i++) drawTank(graphics, i);

        x = leftPos + spec.progress().x();
        y = topPos + spec.progress().y();
        graphics.blit(texture, x, y, 176, 54, ARROW_WIDTH, ARROW_HEIGHT);
        int done = Math.round(menu.progress() * ARROW_WIDTH);
        if (done > 0) graphics.blit(texture, x, y, 176, 71, done, ARROW_HEIGHT);
        for (int i = 0; i < spec.toggles().size(); i++) {
            var toggle = spec.toggles().get(i);
            x = leftPos + toggle.x();
            y = topPos + toggle.y();
            graphics.blit(texture, x, y, menu.toggle(i) ? 194 : 176, 88, 18, 18);
            graphics.drawCenteredString(font, menu.toggle(i) ? "I" : "O", x + 9, y + 5, 0xFFFFFF);
            if (contains(toggle.x(), toggle.y(), 18, 18, mouseX, mouseY))
                graphics.renderOutline(x, y, 18, 18, 0xFFFFFFFF);
        }
    }

    private void drawTank(GuiGraphics graphics, int index) {
        var tank = spec.fluids().get(index);
        int x = leftPos + tank.x();
        int y = topPos + tank.y();
        graphics.blit(texture, x, y, 214, 0, TANK_WIDTH, spec.tankHeight());
        FluidStack stack = menu.tank(index);
        var appearance = IClientFluidTypeExtensions.of(stack.getFluid());
        var still = stack.isEmpty() ? null : appearance.getStillTexture(stack);
        if (still != null) {
            var sprite = minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(still);
            int tint = appearance.getTintColor(stack);
            int filled = fillHeight(stack.getAmount(), tank.capacity(), spec.tankHeight() - 2);
            for (int offset = 0; offset < filled; offset += 16) {
                int height = Math.min(16, filled - offset);
                int top = y + spec.tankHeight() - 1 - offset - height;
                graphics.blit(x + 1, top, 0, TANK_WIDTH - 2, height, sprite,
                        (tint >> 16 & 255) / 255f, (tint >> 8 & 255) / 255f, (tint & 255) / 255f, 1f);
            }
        }
        graphics.blit(texture, x, y, 232, 0, TANK_WIDTH, spec.tankHeight());
    }

    private static int fillHeight(long amount, long capacity, int height) {
        if (amount <= 0 || capacity <= 0) return 0;
        return Math.clamp((int) ((double) amount / capacity * height), 1, height);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        var lines = panelTooltip(mouseX, mouseY);
        if (!lines.isEmpty()) graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
    }

    private List<Component> panelTooltip(int x, int y) {
        if (!menu.view().isEmpty() && tankAt(x, y) < 0) return List.of();
        if (contains(spec.energyX(), spec.energyY(), 10, GAUGE_HEIGHT, x, y))
            return List.of(Component.literal(menu.stored() + " / " + menu.capacity() + " " + spec.energy().type()));
        if (onProgress(x, y)) return List.of(Component.literal(Math.round(100 * menu.progress()) + "%"));
        int tank = tankAt(x, y);
        if (tank >= 0) {
            var fluid = menu.tank(tank);
            Component amount = Component.literal(fluid.getAmount() + " / " + spec.fluids().get(tank).capacity() + " mB");
            return fluid.isEmpty() ? List.of(amount) : List.of(fluid.getHoverName(), amount);
        }
        int toggle = toggleAt(x, y);
        if (toggle < 0) return List.of();
        return List.of(Component.translatable(spec.toggles().get(toggle).translationKey()),
                Component.translatable(menu.toggle(toggle) ? "options.on" : "options.off"));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && minecraft.gameMode != null) {
            if (!menu.view().isEmpty() && mouseX >= leftPos && mouseX < leftPos + imageWidth
                    && mouseY >= topPos && mouseY < topPos + 82) {
                int action = research.click((int) mouseX - leftPos, (int) mouseY - topPos);
                if (action >= 0) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action);
                return true;
            }
            int toggle = toggleAt(mouseX, mouseY);
            if (toggle >= 0) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, toggle);
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1f));
                return true;
            }
            if (onProgress(mouseX, mouseY) && !spec.recipeMaps().isEmpty() && recipeViewer.test(spec.recipeMaps()))
                return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    FluidStack fluidAt(int mouseX, int mouseY) {
        int index = tankAt(mouseX, mouseY);
        return index < 0 ? FluidStack.EMPTY : menu.tank(index);
    }

    private int tankAt(int x, int y) {
        for (int i = 0; i < spec.fluids().size(); i++) {
            var slot = spec.fluids().get(i);
            if (contains(slot.x(), slot.y(), TANK_WIDTH, spec.tankHeight(), x, y)) return i;
        }
        return -1;
    }

    private int toggleAt(double x, double y) {
        for (int i = 0; i < spec.toggles().size(); i++) {
            var toggle = spec.toggles().get(i);
            if (contains(toggle.x(), toggle.y(), 18, 18, x, y)) return i;
        }
        return -1;
    }

    private boolean onProgress(double x, double y) {
        return contains(spec.progress().x(), spec.progress().y(), ARROW_WIDTH, ARROW_HEIGHT, x, y);
    }

    private boolean contains(int x, int y, int width, int height, double mouseX, double mouseY) {
        double dx = mouseX - leftPos - x;
        double dy = mouseY - topPos - y;
        return dx >= 0 && dx < width && dy >= 0 && dy < height;
    }
}
