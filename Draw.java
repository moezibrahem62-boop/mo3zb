package com.mo3z;

import net.minecraft.client.gui.DrawContext;

/** Rounded shapes, drawn at four times the GUI resolution so the corners look smooth. */
public final class Draw {
    private static final int SCALE = 4;

    public static void round(DrawContext context, float x, float y, float w, float h, float radius, int color) {
        int left = Math.round(x * SCALE);
        int top = Math.round(y * SCALE);
        int right = Math.round((x + w) * SCALE);
        int bottom = Math.round((y + h) * SCALE);
        int r = Math.min(Math.round(radius * SCALE), Math.min(right - left, bottom - top) / 2);

        context.getMatrices().pushMatrix();
        context.getMatrices().scale(1.0F / SCALE, 1.0F / SCALE);
        context.fill(left, top + r, right, bottom - r, color);
        for (int i = 0; i < r; i++) {
            double distance = r - i - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * r - distance * distance));
            context.fill(left + inset, top + i, right - inset, top + i + 1, color);
            context.fill(left + inset, bottom - i - 1, right - inset, bottom - i, color);
        }
        context.getMatrices().popMatrix();
    }

    /** Mixes two opaque colors, amount goes from 0 to 1. */
    public static int mix(int from, int to, float amount) {
        int result = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int a = (from >> shift) & 0xFF;
            int b = (to >> shift) & 0xFF;
            result |= Math.round(a + (b - a) * amount) << shift;
        }
        return result;
    }
}
