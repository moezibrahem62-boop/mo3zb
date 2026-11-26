package com.mo3z;

/** Colors the player can pick from the menu. */
public enum Theme {
    SAGE("Sage", 0xFF8FC29A),
    BLUE("Blue", 0xFF6AA6FF),
    YELLOW("Yellow", 0xFFF2C744),
    ORANGE("Orange", 0xFFEB8A25),
    RED("Red", 0xFFFF5555),
    GREEN("Green", 0xFF55E07A),
    PURPLE("Purple", 0xFFB57BFF),
    PINK("Pink", 0xFFFF77CC),
    WHITE("White", 0xFFE8E8E8);

    public final String label;
    public final int color;

    Theme(String label, int color) {
        this.label = label;
        this.color = color;
    }

    public Theme step(int direction) {
        Theme[] all = values();
        return all[Math.floorMod(ordinal() + direction, all.length)];
    }
}
