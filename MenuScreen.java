package com.mo3z;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

/** Dark menu with a category sidebar on the left and module switches on the right. */
public class MenuScreen extends Screen {
    private static final int SIDEBAR = 104;
    private static final int ROW = 34;
    private static final int TAB = 20;
    private static final int PANEL = 0xFF101612;
    private static final int SIDE = 0xFF0C110E;
    private static final int CARD = 0xFF161E19;
    private static final int HOVER = 0xFF1F2A23;
    private static final int LINE = 0xFF222C26;
    private static final int SWITCH_OFF = 0xFF38413B;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFF8A958F;
    private static final int DIM = 0xFF5C6761;

    private record Module(String name, String info, BooleanSupplier on, Runnable flip) {}

    private record Category(String name, List<Module> modules) {}

    private static final List<Category> CATEGORIES = List.of(
            new Category("Combat", List.of(
                    new Module("CPS", "Clicks per second",
                            () -> Config.cps, () -> Config.cps = !Config.cps),
                    new Module("Keystrokes", "Shows pressed keys",
                            () -> Config.keystrokes, () -> Config.keystrokes = !Config.keystrokes),
                    new Module("Combat Hitboxes", "Red hitbox on your target",
                            () -> Config.combatHitbox, () -> Config.combatHitbox = !Config.combatHitbox))),
            new Category("Visual", List.of(
                    new Module("Info HUD", "FPS and position",
                            () -> Config.hud, () -> Config.hud = !Config.hud),
                    new Module("Armor", "Worn armor, bottom left",
                            () -> Config.armor, () -> Config.armor = !Config.armor),
                    new Module("Low Fire", "Lower fire overlay",
                            () -> Config.lowFire, () -> Config.lowFire = !Config.lowFire),
                    new Module("Fullbright", "See in the dark",
                            () -> Config.fullbright, () -> Config.fullbright = !Config.fullbright))),
            new Category("Movement", List.of(
                    new Module("Toggle Sprint", "Sprint while walking forward",
                            () -> Config.toggleSprint, () -> Config.toggleSprint = !Config.toggleSprint))),
            new Category("Theme", List.of()));

    private static int selected = 0; // remembered while the game is running

    // position of each switch knob, from 0 (off) to 1 (on)
    private final Map<String, Float> knobs = new HashMap<>();
    private long lastFrame = System.nanoTime();

    public MenuScreen() {
        super(Text.literal("mo3z Client"));
    }

    private int panelWidth() {
        return Math.min(420, width - 10);
    }

    private int panelHeight() {
        return Math.min(222, height - 10);
    }

    private int left() {
        return (width - panelWidth()) / 2;
    }

    private int top() {
        return (height - panelHeight()) / 2;
    }

    private int contentX() {
        return left() + SIDEBAR + 10;
    }

    private int contentWidth() {
        return panelWidth() - SIDEBAR - 20;
    }

    private int rowY(int index) {
        return top() + 44 + index * ROW;
    }

    // the last tab (Theme) sits under its own "GENERAL" label
    private int tabY(int index) {
        int general = index == CATEGORIES.size() - 1 ? 18 : 0;
        return top() + 46 + index * (TAB + 2) + general;
    }

    // theme colors are shown in two columns
    private int colorX(int index) {
        return contentX() + (index % 2) * (contentWidth() / 2 + 2);
    }

    private int colorY(int index) {
        return top() + 48 + (index / 2) * 28;
    }

    private int colorWidth() {
        return contentWidth() / 2 - 2;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        long now = System.nanoTime();
        float step = Math.min(1.0F, (now - lastFrame) / 1_000_000_000.0F * 14.0F);
        lastFrame = now;

        int x = left();
        int y = top();
        int accent = Config.theme.color;

        // window and sidebar
        Draw.round(context, x - 1, y - 1, panelWidth() + 2, panelHeight() + 2, 11, LINE);
        Draw.round(context, x, y, panelWidth(), panelHeight(), 10, SIDE);
        Draw.round(context, x + SIDEBAR, y, panelWidth() - SIDEBAR, panelHeight(), 10, PANEL);
        context.fill(x + SIDEBAR, y, x + SIDEBAR + 10, y + panelHeight(), PANEL);
        context.fill(x + SIDEBAR, y, x + SIDEBAR + 1, y + panelHeight(), LINE);

        Draw.round(context, x + 10, y + 12, 8, 8, 4, accent);
        context.drawTextWithShadow(textRenderer, title, x + 23, y + 12, WHITE);
        context.drawTextWithShadow(textRenderer, "MODULES", x + 10, y + 33, DIM);
        context.drawTextWithShadow(textRenderer, "GENERAL", x + 10, tabY(CATEGORIES.size() - 1) - 12, DIM);

        for (int i = 0; i < CATEGORIES.size(); i++) {
            Category tab = CATEGORIES.get(i);
            int ty = tabY(i);
            boolean active = i == selected;
            if (active || inside(mouseX, mouseY, x + 6, ty, SIDEBAR - 12, TAB)) {
                Draw.round(context, x + 6, ty, SIDEBAR - 12, TAB, 6, active ? HOVER : CARD);
            }
            Draw.round(context, x + 12, ty + 7, 6, 6, 3, active ? accent : DIM);
            context.drawTextWithShadow(textRenderer, tab.name(), x + 24, ty + 6, active ? WHITE : GRAY);
            if (!tab.modules().isEmpty()) {
                String count = String.valueOf(tab.modules().size());
                context.drawTextWithShadow(textRenderer, count,
                        x + SIDEBAR - 12 - textRenderer.getWidth(count), ty + 6, DIM);
            }
        }

        Category category = CATEGORIES.get(selected);
        List<Module> modules = category.modules();
        String heading = modules.isEmpty() ? category.name() : category.name() + " Modules";
        long enabled = modules.stream().filter(m -> m.on().getAsBoolean()).count();
        String subtitle = modules.isEmpty() ? "Pick a color"
                : modules.size() + " modules - " + enabled + " enabled";
        context.drawTextWithShadow(textRenderer, heading, contentX(), y + 12, WHITE);
        context.drawTextWithShadow(textRenderer, subtitle, contentX(), y + 25, GRAY);
        context.fill(contentX(), y + 39, contentX() + contentWidth(), y + 40, LINE);

        if (modules.isEmpty()) {
            Theme[] themes = Theme.values();
            for (int i = 0; i < themes.length; i++) {
                int cx = colorX(i);
                int cy = colorY(i);
                boolean chosen = themes[i] == Config.theme;
                boolean hover = inside(mouseX, mouseY, cx, cy, colorWidth(), 22);
                Draw.round(context, cx, cy, colorWidth(), 22, 7, chosen || hover ? HOVER : CARD);
                Draw.round(context, cx + 6, cy + 5, 12, 12, 6, themes[i].color);
                context.drawTextWithShadow(textRenderer, themes[i].label, cx + 24, cy + 7,
                        chosen ? themes[i].color : GRAY);
            }
            return;
        }

        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            int rx = contentX();
            int ry = rowY(i);
            if (inside(mouseX, mouseY, rx, ry, contentWidth(), ROW)) {
                Draw.round(context, rx, ry + 1, contentWidth(), ROW - 2, 6, CARD);
            }
            context.drawTextWithShadow(textRenderer, module.name(), rx + 6, ry + 6, WHITE);
            context.drawTextWithShadow(textRenderer,
                    textRenderer.trimToWidth(module.info(), contentWidth() - 44), rx + 6, ry + 19, GRAY);
            context.fill(rx, ry + ROW, rx + contentWidth(), ry + ROW + 1, LINE);

            // sliding switch
            float target = module.on().getAsBoolean() ? 1.0F : 0.0F;
            float position = knobs.getOrDefault(module.name(), target);
            position += (target - position) * step;
            knobs.put(module.name(), position);

            float sx = rx + contentWidth() - 32;
            float sy = ry + 10;
            Draw.round(context, sx, sy, 26, 14, 7, Draw.mix(SWITCH_OFF, accent, position));
            Draw.round(context, sx + 1.5F + position * 12, sy + 1.5F, 11, 11, 5.5F, WHITE);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT) return super.mouseClicked(click, doubled);

        for (int i = 0; i < CATEGORIES.size(); i++) {
            if (inside(click.x(), click.y(), left() + 5, tabY(i), SIDEBAR - 10, TAB)) {
                selected = i;
                return true;
            }
        }

        List<Module> modules = CATEGORIES.get(selected).modules();
        if (modules.isEmpty()) {
            Theme[] themes = Theme.values();
            for (int i = 0; i < themes.length; i++) {
                if (inside(click.x(), click.y(), colorX(i), colorY(i), colorWidth(), 22)) {
                    Config.theme = themes[i];
                    Config.save();
                    return true;
                }
            }
        }
        for (int i = 0; i < modules.size(); i++) {
            if (inside(click.x(), click.y(), contentX(), rowY(i), contentWidth(), ROW)) {
                modules.get(i).flip().run();
                Config.save();
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    private static boolean inside(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
