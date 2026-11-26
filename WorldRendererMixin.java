package com.mo3z.mixin;

import com.mo3z.CombatHitbox;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class WorldRendererMixin {
    @Inject(method = "collectGizmos", at = @At("HEAD"))
    private void mo3z$combatHitbox(CallbackInfo ci) {
        CombatHitbox.render((WorldRenderer) (Object) this);
    }
}
