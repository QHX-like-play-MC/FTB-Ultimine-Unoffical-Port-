package com.ftbultimineunofficialport.config;

import com.google.gson.JsonObject;
import dev.architectury.platform.Platform;

import java.nio.file.Path;

import static com.ftbultimineunofficialport.FTBUltimine.MOD_ID;

/** Client-side settings, stored as JSON instead of FTB Library SNBT. */
public final class FTBUltimineClientConfig {
    public static final String FILE_NAME = MOD_ID + "-client.json";

    public static final ConfigValue<Integer> RENDER_OUTLINE = new ConfigValue<>(256);
    public static final ConfigValue<Integer> PREVIEW_LINE_ALPHA = new ConfigValue<>(45);
    public static final ConfigValue<Integer> SHAPE_MENU_CONTEXT_LINES = new ConfigValue<>(2);
    public static final ConfigValue<Boolean> REQUIRE_SNEAK_FOR_MENU = new ConfigValue<>(true);
    public static final ConfigValue<PanelPosition> OVERLAY_POS = new ConfigValue<>(PanelPosition.TOP_LEFT);
    public static final ConfigValue<Integer> OVERLAY_INSET_X = new ConfigValue<>(2);
    public static final ConfigValue<Integer> OVERLAY_INSET_Y = new ConfigValue<>(2);

    private FTBUltimineClientConfig() {
    }

    public static Path getFile() {
        return Platform.getGameFolder().resolve("config").resolve(FILE_NAME);
    }

    public static void load() {
        JsonObject json = ConfigIO.read(getFile());
        JsonObject rendering = ConfigIO.child(json, "rendering");
        JsonObject overlay = ConfigIO.child(json, "overlay");

        RENDER_OUTLINE.set(ConfigIO.getInt(rendering, "render_outline", 256));
        PREVIEW_LINE_ALPHA.set(ConfigIO.getInt(rendering, "preview_line_alpha", 45));
        SHAPE_MENU_CONTEXT_LINES.set(ConfigIO.getInt(overlay, "shape_menu_context_lines", 2));
        REQUIRE_SNEAK_FOR_MENU.set(ConfigIO.getBoolean(overlay, "require_sneak_for_menu", true));
        OVERLAY_INSET_X.set(ConfigIO.getInt(overlay, "overlay_inset_x", 2));
        OVERLAY_INSET_Y.set(ConfigIO.getInt(overlay, "overlay_inset_y", 2));

        try {
            OVERLAY_POS.set(PanelPosition.valueOf(ConfigIO.getString(overlay, "overlay_pos", PanelPosition.TOP_LEFT.name())));
        } catch (IllegalArgumentException ignored) {
            OVERLAY_POS.set(PanelPosition.TOP_LEFT);
        }
    }

    public static void save() {
        JsonObject json = new JsonObject();
        JsonObject rendering = ConfigIO.child(json, "rendering");
        JsonObject overlay = ConfigIO.child(json, "overlay");

        rendering.addProperty("render_outline", RENDER_OUTLINE.get());
        rendering.addProperty("preview_line_alpha", PREVIEW_LINE_ALPHA.get());
        overlay.addProperty("shape_menu_context_lines", SHAPE_MENU_CONTEXT_LINES.get());
        overlay.addProperty("require_sneak_for_menu", REQUIRE_SNEAK_FOR_MENU.get());
        overlay.addProperty("overlay_pos", OVERLAY_POS.get().name());
        overlay.addProperty("overlay_inset_x", OVERLAY_INSET_X.get());
        overlay.addProperty("overlay_inset_y", OVERLAY_INSET_Y.get());

        ConfigIO.write(getFile(), json);
    }
}
