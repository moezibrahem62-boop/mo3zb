package com.mo3z.mixin;

import com.mo3z.Config;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Low fire: draws the on-fire overlay further down the screen. */
@Mixin(InGameOverlayRenderer.class)
public class InGameOverlayRendererMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void mo3z$lower(MatrixStack matrices, VertexConsumerProvider vertexConsumers, Sprite sprite,
                                   CallbackInfo ci) {
        matrices.push();
        if (Config.lowFire) {
            matrices.translate(0.0F, -0.3F, 0.0F);
        }
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void mo3z$restore(MatrixStack matrices, VertexConsumerProvider vertexConsumers, Sprite sprite,
                                     CallbackInfo ci) {
        matrices.pop();
    }
}
