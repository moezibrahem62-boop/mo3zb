package com.mo3z;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/** Fullbright using a night vision effect that exists only on this client. */
public final class Fullbright {
    private static StatusEffectInstance ours;

    public static void tick(ClientPlayerEntity player) {
        StatusEffectInstance current = player.getStatusEffect(StatusEffects.NIGHT_VISION);
        if (Config.fullbright) {
            if (current == null) {
                ours = new StatusEffectInstance(StatusEffects.NIGHT_VISION,
                        StatusEffectInstance.INFINITE, 0, false, false, false);
                player.addStatusEffect(ours);
            }
        } else if (ours != null) {
            // do not remove a real night vision potion
            if (current == ours) {
                player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            }
            ours = null;
        }
    }
}
