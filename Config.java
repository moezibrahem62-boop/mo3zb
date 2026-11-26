package com.mo3z;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    public static boolean hud = true;
    public static boolean cps = true;
    public static boolean keystrokes = true;
    public static boolean toggleSprint = false;
    public static boolean fullbright = false;
    public static boolean armor = true;
    public static boolean lowFire = true;
    public static boolean combatHitbox = true;
    public static Theme theme = Theme.SAGE;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mo3z.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader reader = Files.newBufferedReader(FILE)) {
            p.load(reader);
        } catch (IOException e) {
            System.err.println("[mo3z] could not load config: " + e.getMessage());
            return;
        }
        hud = read(p, "hud", hud);
        cps = read(p, "cps", cps);
        keystrokes = read(p, "keystrokes", keystrokes);
        toggleSprint = read(p, "toggleSprint", toggleSprint);
        fullbright = read(p, "fullbright", fullbright);
        armor = read(p, "armor", armor);
        lowFire = read(p, "lowFire", lowFire);
        combatHitbox = read(p, "combatHitbox", combatHitbox);
        try {
            theme = Theme.valueOf(p.getProperty("theme", theme.name()));
        } catch (IllegalArgumentException ignored) {
            // unknown color name in the file: keep the default
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("hud", Boolean.toString(hud));
        p.setProperty("cps", Boolean.toString(cps));
        p.setProperty("keystrokes", Boolean.toString(keystrokes));
        p.setProperty("toggleSprint", Boolean.toString(toggleSprint));
        p.setProperty("fullbright", Boolean.toString(fullbright));
        p.setProperty("armor", Boolean.toString(armor));
        p.setProperty("lowFire", Boolean.toString(lowFire));
        p.setProperty("combatHitbox", Boolean.toString(combatHitbox));
        p.setProperty("theme", theme.name());
        try (Writer writer = Files.newBufferedWriter(FILE)) {
            p.store(writer, "mo3z client");
        } catch (IOException e) {
            System.err.println("[mo3z] could not save config: " + e.getMessage());
        }
    }

    private static boolean read(Properties p, String key, boolean fallback) {
        return Boolean.parseBoolean(p.getProperty(key, Boolean.toString(fallback)));
    }
}
