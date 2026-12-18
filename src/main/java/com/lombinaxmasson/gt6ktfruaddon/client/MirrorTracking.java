package com.lombinaxmasson.gt6ktfruaddon.client;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

/** Per-placement orientation. No reference back to the machine or the client world. */
final class MirrorTracking {
    private double lastTime = Double.NaN;
    private float yaw;
    private float tilt;

    record Aim(float yaw, float tilt) {}

    Aim update(BlockPos origin, BlockPos target, long dayTime, double time, float home) {
        if (Double.isNaN(lastTime) || time < lastTime) {
            yaw = home;
            tilt = 0;
            lastTime = time;
        }
        var goal = target == null ? new Aim(home, 0) : aim(origin, target, dayTime, yaw);
        // Match the source's 1.5° yaw / 1° tilt per tick and ease in over the last ten ticks.
        double elapsed = Math.min(200, time - lastTime);
        lastTime = time;
        yaw = Mth.wrapDegrees(yaw + approach(Mth.wrapDegrees(goal.yaw - yaw), 1.5f, elapsed));
        tilt += approach(goal.tilt - tilt, 1, elapsed);
        return new Aim(yaw, tilt);
    }

    private static float approach(float delta, float rate, double elapsed) {
        double distance = Math.abs(delta);
        double linear = Math.min(elapsed, Math.max(0, distance / rate - 10));
        double remaining = (distance - rate * linear) * Math.pow(.9, elapsed - linear);
        return Math.copySign((float) Math.min(rate * elapsed, distance - remaining), delta);
    }

    static Aim aim(BlockPos origin, BlockPos target, long dayTime, float currentYaw) {
        int tick = Math.floorMod(dayTime, 24000);
        if (tick > 12000) return new Aim(currentYaw, 0);
        double x = (double) target.getX() - origin.getX();
        double y = (double) target.getY() + 3 - origin.getY();
        double z = (double) target.getZ() - origin.getZ();
        double length = Math.sqrt(x * x + y * y + z * z);
        if (length == 0) return new Aim(currentYaw, 0);

        // The mirror normal bisects the directions to the sun and the receiver.
        // This is the null vector of the two constraints in SunHeaterMirror.updateRotates().
        double angle = tick * Math.PI / 12000;
        x = x / length + Math.cos(angle);
        y = y / length + Math.sin(angle);
        z /= length;
        if (y < 0) {
            x = -x;
            y = -y;
            z = -z;
        }
        double horizontal = Math.hypot(x, z);
        if (horizontal < 1.0e-8) return new Aim(currentYaw, 0);
        return new Aim((float) -Math.toDegrees(Math.atan2(z, x)),
                (float) Math.toDegrees(Math.atan2(horizontal, y)));
    }
}
