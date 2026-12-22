package com.katza.carspotter.models;

public enum CarRarity {
    COMMON("Common", 0xFF9E9E9E, 10),
    UNCOMMON("Uncommon", 0xFF4CAF50, 25),
    RARE("Rare", 0xFF2196F3, 50),
    EPIC("Epic", 0xFF9C27B0, 150),
    LEGENDARY("Legendary", 0xFFFF9800, 500),
    MYTHIC("Mythic", 0xFFF44336, 1500);

    private final String displayName;
    private final int colorHex;
    private final int xpValue;

    CarRarity(String displayName, int colorHex, int xpValue) {
        this.displayName = displayName;
        this.colorHex = colorHex;
        this.xpValue = xpValue;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getColorHex() {
        return colorHex;
    }

    public int getXpValue() {
        return xpValue;
    }

    public static CarRarity fromString(String name) {
        if (name == null) return COMMON;
        try {
            return valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            return COMMON;
        }
    }
}
