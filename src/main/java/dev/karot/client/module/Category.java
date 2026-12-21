package dev.karot.client.module;

public enum Category {
    OPTIMIZATION("Optimization"),
    EFFECTS("Effects"),
    HUD("HUD"),
    PVP("PvP"),
    CONTROLS("Controls");

    public final String title;

    Category(String title) { this.title = title; }
}
