package com.fastvisual.modules;

public enum Category {
    COMBAT("Combat Visuals"),
    WORLD("World & Sky"),
    HUD("HUD");

    private final String title;

    Category(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
