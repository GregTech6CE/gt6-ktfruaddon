package com.lombinaxmasson.gt6ktfruaddon.client;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineEntity;
import com.lombinaxmasson.gt6ktfruaddon.registry.LocalMachines;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The pedestal stays in the block model. Only the sun-tracking geometry moves. */
@EventBusSubscriber(modid = Ktfru.MODID, value = Dist.CLIENT)
public final class MirrorRenderer implements BlockEntityRenderer<MachineEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Ktfru.MODID, "textures/sunboiler/mirror.png");

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(LocalMachines.entityType("sun_heater_mirror"),
                context -> new MirrorRenderer(false));
        event.registerBlockEntityRenderer(LocalMachines.entityType("sun_heater_mirror_large"),
                context -> new MirrorRenderer(true));
    }

    private final Map<MachineEntity, MirrorTracking> orientations = new WeakHashMap<>();
    private final boolean large;
    private final MirrorMesh mesh;
    private final BlockPos.MutableBlockPos sample = new BlockPos.MutableBlockPos();
    private final Long2IntOpenHashMap lights = new Long2IntOpenHashMap();

    private MirrorRenderer(boolean large) {
        this.large = large;
        // The dispatcher recreates renderers on resource reload, including resource pack changes.
        String file = large ? "mirror_large.obj" : "mirror.obj";
        var resource = ResourceLocation.fromNamespaceAndPath(Ktfru.MODID, "models/sunboiler/" + file);
        mesh = load(resource, large);
        lights.defaultReturnValue(-1);
    }

    private static MirrorMesh load(ResourceLocation resource, boolean large) {
        try (var reader = Minecraft.getInstance().getResourceManager().openAsReader(resource)) {
            return MirrorMesh.read(reader, large);
        } catch (IOException | NumberFormatException | IndexOutOfBoundsException ex) {
            LogUtils.getLogger().error("Cannot load sun mirror geometry {}", resource, ex);
            return new MirrorMesh(List.of(), List.of());
        }
    }

    @Override public AABB getRenderBoundingBox(MachineEntity machine) {
        BlockPos pos = machine.getBlockPos();
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        return large ? new AABB(x - 3, y - 2, z - 3, x + 4, y + 6, z + 4)
                : new AABB(x - 2, y - 1, z - 2, x + 3, y + 3, z + 3);
    }

    @Override public void render(MachineEntity machine, float partialTick, PoseStack poses, MultiBufferSource buffers,
                                 int packedLight, int overlay) {
        Level level = machine.getLevel();
        if (level == null || mesh.plate().isEmpty() || large && !machine.state().getBoolean("formed")) return;
        var origin = machine.getBlockPos();
        var target = machine.state().getBoolean("linked") ? BlockPos.of(machine.state().getLong("target")) : null;
        var tracking = orientations.computeIfAbsent(machine, key -> new MirrorTracking());
        Direction face = machine.facing();
        float home = face == Direction.EAST ? 180 : face.getStepZ() * 90;
        var aim = tracking.update(origin, target, level.getDayTime(), level.getGameTime() + (double) partialTick, home);
        var rotation = new Quaternionf().rotationY((float) Math.toRadians(aim.yaw()));
        var vertices = buffers.getBuffer(RenderType.entityCutout(TEXTURE));
        lights.clear();
        if (large) draw(mesh.bearing(), vertices, poses.last(), rotation, 0, 0, level, origin, overlay, packedLight);
        rotation.rotateZ((float) -Math.toRadians(aim.tilt()));
        draw(mesh.plate(), vertices, poses.last(), rotation, large ? 1.79f : 1.02f, large ? 1.79f : .99f,
                level, origin, overlay, packedLight);
    }

    private void draw(List<MirrorMesh.Vertex> mesh, VertexConsumer output, PoseStack.Pose pose, Quaternionf rotation,
                      float pivot, float height, Level level, BlockPos origin, int overlay, int fallbackLight) {
        var p = new Vector3f();
        var n = new Vector3f();
        for (var v : mesh) {
            p.set(v.position()).sub(0, pivot, 0).rotate(rotation).add(.5f, height, .5f);
            rotation.transform(v.normal(), n);
            int light = lightAt(level, origin, p, n, fallbackLight);
            pose.pose().transformPosition(p);
            pose.transformNormal(n, n);
            output.addVertex(p.x, p.y, p.z, -1, v.uv().x, v.uv().y, overlay, light, n.x, n.y, n.z);
        }
    }

    /** Blend sky and block light independently at the eight surrounding voxel centres. */
    private int lightAt(Level level, BlockPos origin, Vector3f p, Vector3f n, int fallback) {
        float x = p.x - .5f, y = p.y - .5f, z = p.z - .5f;
        int bx = (int) Math.floor(x), by = (int) Math.floor(y), bz = (int) Math.floor(z);
        float fx = x - bx, fy = y - by, fz = z - bz;
        float sky = 0, block = 0;
        Direction outward = Direction.getNearest(n.x, n.y, n.z);
        for (int i = 0; i < 8; i++) {
            int dx = i & 1, dy = i >> 1 & 1, dz = i >> 2;
            int sx = origin.getX() + bx + dx, sy = origin.getY() + by + dy, sz = origin.getZ() + bz + dz;
            float weight = (dx == 0 ? 1 - fx : fx) * (dy == 0 ? 1 - fy : fy) * (dz == 0 ? 1 - fz : fz);
            int light = sample(level, sx, sy, sz, fallback);
            // Parts inside an opaque controller should receive light from the outer surface.
            int outside = light < 0 ? sample(level, sx + outward.getStepX(), sy + outward.getStepY(),
                    sz + outward.getStepZ(), fallback) : light;
            sky += weight * Math.max(light >> 16 & 255, outside >> 16 & 255);
            block += weight * Math.max(light & 255, outside & 255);
        }
        return Math.round(sky) << 16 | Math.round(block);
    }

    private int sample(Level level, int x, int y, int z, int fallback) {
        long key = BlockPos.asLong(x, y, z);
        int light = lights.get(key);
        if (light != -1) return light;
        sample.set(x, y, z);
        if (!level.isLoaded(sample)) return fallback;
        var state = level.getBlockState(sample);
        light = LevelRenderer.getLightColor(level, state, sample);
        if (state.isSolidRender(level, sample)) light |= Integer.MIN_VALUE;
        lights.put(key, light);
        return light;
    }
}
