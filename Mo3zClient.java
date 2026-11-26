package com.mo3z;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Mo3zClient implements ClientModInitializer {
    private boolean shiftWasDown;

    @Override
    public void onInitializeClient() {
        Config.load();
        ClientTickEvents.START_CLIENT_TICK.register(this::tick);
        HudElementRegistry.addLast(Identifier.of("mo3z", "hud"), (context, tickCounter) -> Hud.render(context));
    }

    private void tick(MinecraftClient client) {
        // Right Shift opens the menu. It is not a key binding, so it is not listed in Controls.
        boolean shiftDown = InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
        if (shiftDown && !shiftWasDown && client.currentScreen == null) {
            client.setScreen(new MenuScreen());
        }
        shiftWasDown = shiftDown;

        if (client.player == null || client.world == null) return;

        Fullbright.tick(client.player);
        sprint(client);
    }

    private static void sprint(MinecraftClient client) {
        var player = client.player;
        if (Config.toggleSprint
                && client.options.forwardKey.isPressed()
                && !player.isSneaking()
                && !player.isUsingItem()
                && !player.horizontalCollision
                && player.getHungerManager().getFoodLevel() > 6) {
            player.setSprinting(true);
        }
    }
}
