package com.lombinaxmasson.gt6ktfruaddon.research;

import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.PosCodec;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.InteractivePanel;
import com.lombinaxmasson.gt6ktfruaddon.network.ComputeNetwork;
import gregtech.api.addon.platform.AddonTool;
import gregtech.api.addon.platform.AddonTools;
import gregtech.api.addon.platform.BehaviorState;
import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.machine.MachineFace;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** ResearchTableBase resolves a horizontal chain. All rewards are earned on the server. */
public final class ResearchTable extends BehaviorBase implements InteractivePanel {
    private final String id;
    private final String game;

    public ResearchTable(String id) {
        this.id = id;
        game = switch (id) {
            case "research_table_identify" -> "MiniGameIdentifyTask";
            case "research_table_circuit" -> "MiniGameFillTask";
            case "research_table_current_control" -> "MiniGameCurrentControlTask";
            default -> "";
        };
    }

    boolean database() { return online() || id.equals("research_database_item"); }
    boolean online() { return id.equals("research_database_online"); }

    @Override public boolean canInsert(MachineBehaviorContext ctx, int slot, ItemStack item) {
        if (item == null || item.isEmpty()) return false;
        return id.equals("research_table_item") && slot == 0
                || id.equals("research_database_item") && ResearchProjects.print(item) != null;
    }

    @Override public void tick(MachineBehaviorContext ctx) {
        if (database()) return;
        if (!game.isEmpty() && ctx.state().getLong("scores") <= 0) return;
        var pos = ResearchNetwork.findAdjacentMonitor(ctx.level(), ctx.pos());
        var state = ResearchNetwork.monitor(ctx.level(), pos);
        boolean running = switch (id) {
            case "research_table_item" -> item(ctx, state);
            case "research_table_compute" -> compute(ctx, state);
            case "research_table_printer" -> print(ctx, state);
            default -> score(ctx, state);
        };
        ctx.panel().working(running);
        if (!running) {
            ctx.panel().setProgress(0);
            ctx.state().setInt("ticks", 0);
        }
    }

    private boolean score(MachineBehaviorContext ctx, BehaviorState state) {
        var work = ResearchProjects.find(state, game, t -> true);
        if (work == null) return false;
        long bank = ctx.state().getLong("scores");
        ctx.state().setLong("scores", bank - work.accept(bank));
        return true;
    }

    private boolean item(MachineBehaviorContext ctx, BehaviorState state) {
        var input = ctx.inventory().snapshot(0);
        if (input.isEmpty()) return false;
        var work = ResearchProjects.find(state, "ItemConsumeTaskSimple", t -> t.matches(input));
        if (work == null) return false;
        if (elapsed(ctx, work.project().field(work.index()), 10) && work.accept(1) == 1)
            ctx.inventory().extract(0, 1, false);
        return true;
    }

    private boolean print(MachineBehaviorContext ctx, BehaviorState state) {
        if (state == null || !ctx.inventory().snapshot(0).isEmpty()) return false;
        var project = ResearchProjects.active(state);
        if (project == null || project.id() == 0 || !project.complete(state)) return false;
        if (elapsed(ctx, project.key(), 100)) ctx.inventory().set(0, ResearchProjects.printed(project));
        return true;
    }

    private boolean elapsed(MachineBehaviorContext ctx, String job, int interval) {
        int progress = job.equals(ctx.state().getString("job")) ? ctx.state().getInt("ticks") + 1 : 1;
        ctx.state().setString("job", job);
        ctx.state().setInt("ticks", progress % interval);
        ctx.panel().setProgress((float) progress / interval);
        return progress >= interval;
    }

    private boolean compute(MachineBehaviorContext ctx, BehaviorState state) {
        var work = ResearchProjects.find(state, "ComputeTask", t -> true);
        var controller = PosCodec.parse(ctx.state().getString("controller"));
        if (work == null || controller == null) {
            ComputeNetwork.release(ctx);
            return false;
        }
        String unit = work.task().subject();
        long count = Math.min(work.remaining(), ComputeNetwork.available(ctx, controller, unit));
        if (count <= 0 || !ComputeNetwork.request(ctx, controller, unit, count)) return false;
        work.accept(count);
        ctx.panel().setProgress((float) work.progress() / work.task().required());
        return true;
    }

    @Override public boolean onTool(MachineBehaviorContext ctx, AddonTool tool, Player player,
                                    InteractionHand hand, MachineFace face) {
        if (game.isEmpty()) return false;
        var state = ctx.state();
        if (tool == AddonTool.MAGNIFYING_GLASS) {
            player.displayClientMessage(Component.translatable("gt6ktfruaddon.ui.scores", state.getLong("scores")), false);
            return true;
        }
        if (!game.equals("MiniGameFillTask")) return false;
        int change = player.isShiftKeyDown() ? -1 : 1;
        if (tool == AddonTool.SCREWDRIVER) state.setInt("size", Math.clamp(ResearchGames.size(state) + change, 4, 24));
        else if (tool == AddonTool.MONKEY_WRENCH) state.setInt("count", Math.clamp(ResearchGames.count(state) + change, 4, 63));
        else return false;
        player.displayClientMessage(Component.translatable("gt6ktfruaddon.ui.puzzle_next",
                ResearchGames.size(state), ResearchGames.count(state)), true);
        return true;
    }

    @Override public boolean onUse(MachineBehaviorContext ctx, Player player, InteractionHand hand) {
        if (!id.equals("research_table_compute") || !AddonTools.isMagnifyingGlass(player.getItemInHand(hand))) return false;
        var controller = ComputeNetwork.takePendingController(player.getUUID(), ctx.level().dimension().location().toString());
        if (controller == null) return false;
        ctx.state().setString("controller", PosCodec.format(controller.pos()));
        return true;
    }

    @Override public String view(MachineBehaviorContext ctx) {
        return game.isEmpty() ? "" : ResearchGames.view(ctx, game);
    }

    @Override public boolean press(MachineBehaviorContext ctx, int button) {
        return !game.isEmpty() && ResearchGames.press(ctx, game, button);
    }
}
