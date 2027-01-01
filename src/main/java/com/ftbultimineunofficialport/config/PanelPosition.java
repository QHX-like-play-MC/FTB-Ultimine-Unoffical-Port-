package com.ftbultimineunofficialport.config;

/** Replacement for FTB Library's PanelPositioning enum. */
public enum PanelPosition {
    TOP_LEFT, TOP_CENTER, TOP_RIGHT,
    CENTER_LEFT, CENTER, CENTER_RIGHT,
    BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT;

    public record Pos(int x, int y) {
    }

    public Pos getPanelPos(int screenWidth, int screenHeight, int width, int height, int insetX, int insetY) {
        int x = switch (this) {
            case TOP_LEFT, CENTER_LEFT, BOTTOM_LEFT -> insetX;
            case TOP_CENTER, CENTER, BOTTOM_CENTER -> (screenWidth - width) / 2;
            case TOP_RIGHT, CENTER_RIGHT, BOTTOM_RIGHT -> screenWidth - width - insetX;
        };
        int y = switch (this) {
            case TOP_LEFT, TOP_CENTER, TOP_RIGHT -> insetY;
            case CENTER_LEFT, CENTER, CENTER_RIGHT -> (screenHeight - height) / 2;
            case BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT -> screenHeight - height - insetY;
        };
        return new Pos(x, y);
    }
}
