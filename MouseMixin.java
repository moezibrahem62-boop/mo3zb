package com.mo3z.mixin;

import com.mo3z.ClickCounter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void mo3z$countClick(long window, MouseInput input, int action, CallbackInfo ci) {
        if (action != GLFW.GLFW_PRESS || MinecraftClient.getInstance().currentScreen != null) return;
        if (input.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) ClickCounter.LEFT.click();
        if (input.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) ClickCounter.RIGHT.click();
    }
}
