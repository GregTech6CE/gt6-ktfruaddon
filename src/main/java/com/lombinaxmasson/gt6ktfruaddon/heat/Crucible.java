package com.lombinaxmasson.gt6ktfruaddon.heat;

import java.util.HashMap;
import java.util.Map;

import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;
import gregtech.api.addon.platform.AddonItems;
import gregtech.api.addon.platform.AddonTools;
import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.addon.recipe.CrucibleContent;
import gregtech.api.addon.recipe.CrucibleMold;
import gregtech.api.energy.EnergyType;
import gregtech.api.machine.BlockFace;
import gregtech.api.machine.MachineFace;
import gregtech.api.material.GTValues;
import gregtech.api.material.GregTechMaterials;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** ElectromagnetCrucible, source 30032. Material in the field and unprocessed items are separate. */
public final class Crucible extends BehaviorBase {
    private final Map<String, CrucibleMaterial> materials = new HashMap<>();
    private final CrucibleCharge charge = new CrucibleCharge(
            name -> materials.computeIfAbsent(name, CrucibleMaterial::resolve));
    private boolean pouring;

    @Override
    public boolean acceptsEnergy(MachineBehaviorContext context, EnergyType type, MachineFace face, long size, long amount) {
        return type.equals(EnergyType.EU) && !context.panel().toggle(0)
                && (context.state().getLong("temp") < CrucibleCharge.MAX || context.energy().mainStored() == 0);
    }

    @Override
    public boolean canInsert(MachineBehaviorContext context, int slot, ItemStack stack) {
        return slot == 0 && stack != null && !stack.isEmpty();
    }

    @Override
    public void tick(MachineBehaviorContext context) {
        var state = context.state();
        charge.read(state);
        long energy = context.energy().mainStored();
        boolean enabled = context.structure().formed() && !context.panel().toggle(0);
        if (charge.advance(energy, enabled)) {
            context.level().playSound(null, context.pos(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1F, 1F);
        }
        if (energy > 0) context.energy().consumeMain(energy);
        if (enabled) {
            var stack = context.inventory().snapshot(0);
            if (!stack.isEmpty() && charge.feed(AddonItems.composition(stack))) {
                stack.shrink(1);
                context.inventory().set(0, stack);
            }
        }
        charge.write(state);
        context.panel().working(enabled && energy > 0);
        if (enabled) CrucibleScreen.automatic(context, this);
        context.panel().setProgress(charge.total() / (float) CrucibleCharge.CAPACITY);
    }

    @Override
    public CrucibleContent crucibleContent(MachineBehaviorContext context) {
        if (!context.structure().formed()) return CrucibleContent.EMPTY;
        charge.read(context.state());
        return charge.molten();
    }

    @Override
    public boolean fillMoldAtSide(MachineBehaviorContext context, CrucibleMold mold, Direction crucibleSide,
                                  Direction moldSide) {
        if (pouring || mold == null || moldSide == null || !context.structure().formed()) return false;
        pouring = true;
        try {
            charge.read(context.state());
            if (!charge.pour(mold, BlockFace.of(moldSide.ordinal()))) return false;
            charge.write(context.state());
            return true;
        } finally {
            pouring = false;
        }
    }

    @Override
    public boolean onUse(MachineBehaviorContext context, Player player, InteractionHand hand) {
        if (!AddonTools.isMagnifyingGlass(player.getItemInHand(hand))) return false;
        charge.read(context.state());
        var liquid = charge.molten();
        var message = Component.translatable("gt6ktfruaddon.crucible.temperature",
                charge.temperature() / 1000.0, Component.translatable(liquid.present()
                        ? "gt6ktfruaddon.crucible.molten" : "gt6ktfruaddon.crucible.solid"));
        message.append(" " + charge.total() / (double) GTValues.U + " / 320 U");
        if (liquid.present()) GregTechMaterials.find(liquid.material()).ifPresent(material ->
                message.append(" ").append(Component.translatableWithFallback(
                        material.info().translationKey(), material.info().displayName())));
        player.displayClientMessage(message, false);
        return true;
    }
}
