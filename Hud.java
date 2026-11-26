package com.mo3z;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public final class Hud {
    private static final int WHITE = 0xFFFFFFFF;

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden || client.getDebugHud().shouldShowDebugHud()) return;

        if (Config.armor) {
            armor(context, client);
        }

        int y = 4;
        if (Config.hud) {
            y = line(context, "mo3z Client", y, Config.theme.color);
            y = line(context, "FPS: " + client.getCurrentFps(), y, WHITE);
            y = line(context, String.format("XYZ: %.1f / %.1f / %.1f",
                    client.player.getX(), client.player.getY(), client.player.getZ()), y, WHITE);
            y = line(context, "Facing: " + client.player.getHorizontalFacing().asString(), y, WHITE);
        }
        if (Config.cps) {
            y = line(context, "CPS: " + ClickCounter.LEFT.get() + " | " + ClickCounter.RIGHT.get(), y, WHITE);
        }
        if (Config.keystrokes) {
            int top = y + 4;
            var o = client.options;
            key(context, o.forwardKey, "W", 26, top, 20);
            key(context, o.leftKey, "A", 4, top + 22, 20);
            key(context, o.backKey, "S", 26, top + 22, 20);
            key(context, o.rightKey, "D", 48, top + 22, 20);
            key(context, o.attackKey, "LMB", 4, top + 44, 31);
            key(context, o.useKey, "RMB", 37, top + 44, 31);
            key(context, o.jumpKey, "SPACE", 4, top + 66, 64);
        }
    }

    /** Row of the worn armor pieces in the bottom left corner. */
    private static void armor(DrawContext context, MinecraftClient client) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int x = 2;
        int top = context.getScaledWindowHeight() - 31;
        for (EquipmentSlot slot : slots) {
            ItemStack stack = client.player.getEquippedStack(slot);
            if (stack.isEmpty()) continue;

            context.fill(x, top, x + 26, top + 29, 0x80000000);
            context.fill(x, top, x + 26, top + 1, Config.theme.color);
            context.drawItem(stack, x + 5, top + 2);
            context.drawStackOverlay(client.textRenderer, stack, x + 5, top + 2);
            if (stack.isDamageable()) {
                int left = (stack.getMaxDamage() - stack.getDamage()) * 100 / stack.getMaxDamage();
                context.drawCenteredTextWithShadow(client.textRenderer, left + "%",
                        x + 13, top + 20, left <= 20 ? 0xFFFF5555 : Config.theme.color);
            }
            x += 27;
        }
    }

    private static int line(DrawContext context, String text, int y, int color) {
        context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text, 4, y, color);
        return y + 11;
    }

    private static void key(DrawContext context, KeyBinding binding, String label, int x, int y, int width) {
        boolean down = binding.isPressed();
        context.fill(x, y, x + width, y + 20, down ? 0xC0FFFFFF : 0x80000000);
        context.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, label,
                x + width / 2, y + 6, down ? Config.theme.color : WHITE);
    }
}
