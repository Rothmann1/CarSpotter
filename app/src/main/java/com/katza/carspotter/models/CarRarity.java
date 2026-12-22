package com.katza.carspotter.models;

import android.graphics.Color;

public enum CarRarity {
    COMMON("Common", Color.parseColor("#9E9E9E"), 10),
    UNCOMMON("Uncommon", Color.parseColor("#4CAF50"), 25),
    RARE("Rare", Color.parseColor("#2196F3"), 50),
    EPIC("Epic", Color.parseColor("#9C27B0"), 150),
    LEGENDARY("Legendary", Color.parseColor("#FF9800"), 500),
    MYTHIC("Mythic", Color.parseColor("#F44336"), 1500);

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
