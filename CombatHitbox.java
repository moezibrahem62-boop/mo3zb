package com.mo3z;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

/**
 * Red hitbox around the player or mob under the crosshair.
 * Only within normal reach, hidden behind walls, and never for invisible targets.
 */
public final class CombatHitbox {
    private static final int RED = 0xFFFF2020;

    public static void render(WorldRenderer renderer) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!Config.combatHitbox || client.player == null || client.options.hudHidden) return;
        if (!(client.crosshairTarget instanceof EntityHitResult hit)) return;

        Entity target = hit.getEntity();
        if (!(target instanceof LivingEntity) || !target.isAlive() || target.isInvisible()) return;

        // move the box smoothly between two game ticks
        float progress = client.getRenderTickCounter().getTickProgress(false);
        Vec3d offset = target.getLerpedPos(progress).subtract(target.getX(), target.getY(), target.getZ());
        Box box = target.getBoundingBox().offset(offset);

        try (var scope = renderer.startDrawingGizmos()) {
            GizmoDrawing.box(box, DrawStyle.stroked(RED, 2.5F));
        }
    }
}
