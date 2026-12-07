package entities;

import java.awt.Color;

public enum Element {
    NONE(Color.WHITE, ""),
    FIRE(new Color(255, 130, 40), "BURN"),
    ICE(new Color(85, 235, 255), "FROST"),
    LIGHTNING(new Color(255, 230, 65), "SHOCK"),
    POISON(new Color(110, 235, 90), "POISON"),
    DARK(new Color(195, 110, 255), "DARK"),
    HOLY(new Color(255, 240, 165), "HOLY");

    public final Color color;
    public final String tag;

    Element(Color color, String tag) {
        this.color = color;
        this.tag = tag;
    }
}
