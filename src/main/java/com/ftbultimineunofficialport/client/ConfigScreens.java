package com.ftbultimineunofficialport.client;

import com.ftbultimineunofficialport.config.FTBUltimineClientConfig;
import com.ftbultimineunofficialport.config.FTBUltimineServerConfig;
import com.ftbultimineunofficialport.config.PanelPosition;
import com.ftbultimineunofficialport.net.SyncConfigToServerPacket;
import dev.architectury.networking.NetworkManager;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import static com.ftbultimineunofficialport.FTBUltimine.MOD_ID;

/** Cloth Config screens, isolated from server-side code so dedicated servers never load client GUI classes. */
public final class ConfigScreens {
    private ConfigScreens() {
    }

    public static Screen createClientConfigScreen(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable(MOD_ID + ".client_settings"))
                .setSavingRunnable(FTBUltimineClientConfig::save);
        ConfigEntryBuilder entries = builder.entryBuilder();

        ConfigCategory rendering = builder.getOrCreateCategory(Component.translatable(MOD_ID + ".client_settings.rendering"));
        rendering.addEntry(entries.startIntField(
                        Component.translatable(MOD_ID + ".client_settings.rendering.render_outline"), FTBUltimineClientConfig.RENDER_OUTLINE.get())
                .setDefaultValue(FTBUltimineClientConfig.RENDER_OUTLINE.defaultValue()).setMin(0)
                .setSaveConsumer(FTBUltimineClientConfig.RENDER_OUTLINE::set).build());
        rendering.addEntry(entries.startIntSlider(
                        Component.translatable(MOD_ID + ".client_settings.rendering.preview_line_alpha"), FTBUltimineClientConfig.PREVIEW_LINE_ALPHA.get(), 0, 255)
                .setDefaultValue(FTBUltimineClientConfig.PREVIEW_LINE_ALPHA.defaultValue())
                .setTooltip(Component.translatable(MOD_ID + ".client_settings.rendering.preview_line_alpha.tooltip"))
                .setSaveConsumer(FTBUltimineClientConfig.PREVIEW_LINE_ALPHA::set).build());

        ConfigCategory overlay = builder.getOrCreateCategory(Component.translatable(MOD_ID + ".client_settings.overlay"));
        overlay.addEntry(entries.startIntField(
                        Component.translatable(MOD_ID + ".client_settings.overlay.shape_menu_context_lines"), FTBUltimineClientConfig.SHAPE_MENU_CONTEXT_LINES.get())
                .setDefaultValue(FTBUltimineClientConfig.SHAPE_MENU_CONTEXT_LINES.defaultValue()).setMin(1).setMax(5)
                .setTooltip(Component.translatable(MOD_ID + ".client_settings.overlay.shape_menu_context_lines.tooltip"))
                .setSaveConsumer(FTBUltimineClientConfig.SHAPE_MENU_CONTEXT_LINES::set).build());
        overlay.addEntry(entries.startBooleanToggle(
                        Component.translatable(MOD_ID + ".client_settings.overlay.require_sneak_for_menu"), FTBUltimineClientConfig.REQUIRE_SNEAK_FOR_MENU.get())
                .setDefaultValue(FTBUltimineClientConfig.REQUIRE_SNEAK_FOR_MENU.defaultValue())
                .setTooltip(Component.translatable(MOD_ID + ".client_settings.overlay.require_sneak_for_menu.tooltip"))
                .setSaveConsumer(FTBUltimineClientConfig.REQUIRE_SNEAK_FOR_MENU::set).build());
        overlay.addEntry(entries.startEnumSelector(
                        Component.translatable(MOD_ID + ".client_settings.overlay.overlay_pos"), PanelPosition.class, FTBUltimineClientConfig.OVERLAY_POS.get())
                .setDefaultValue(FTBUltimineClientConfig.OVERLAY_POS.defaultValue())
                .setSaveConsumer(FTBUltimineClientConfig.OVERLAY_POS::set).build());
        overlay.addEntry(entries.startIntField(
                        Component.translatable(MOD_ID + ".client_settings.overlay.overlay_inset_x"), FTBUltimineClientConfig.OVERLAY_INSET_X.get())
                .setDefaultValue(FTBUltimineClientConfig.OVERLAY_INSET_X.defaultValue())
                .setTooltip(Component.translatable(MOD_ID + ".client_settings.overlay.overlay_inset_x.tooltip"))
                .setSaveConsumer(FTBUltimineClientConfig.OVERLAY_INSET_X::set).build());
        overlay.addEntry(entries.startIntField(
                        Component.translatable(MOD_ID + ".client_settings.overlay.overlay_inset_y"), FTBUltimineClientConfig.OVERLAY_INSET_Y.get())
                .setDefaultValue(FTBUltimineClientConfig.OVERLAY_INSET_Y.defaultValue())
                .setTooltip(Component.translatable(MOD_ID + ".client_settings.overlay.overlay_inset_y.tooltip"))
                .setSaveConsumer(FTBUltimineClientConfig.OVERLAY_INSET_Y::set).build());

        return builder.build();
    }

    public static Screen createServerConfigScreen(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable(MOD_ID + ".server_settings"))
                .setSavingRunnable(() -> NetworkManager.sendToServer(new SyncConfigToServerPacket(FTBUltimineServerConfig.toJsonString())));
        ConfigEntryBuilder entries = builder.entryBuilder();

        ConfigCategory features = builder.getOrCreateCategory(Component.translatable(MOD_ID + ".server_settings.features"));
        features.addEntry(entries.startBooleanToggle(Component.translatable(MOD_ID + ".server_settings.features.right_click_axe"), FTBUltimineServerConfig.RIGHT_CLICK_AXE.get())
                .setDefaultValue(true).setSaveConsumer(FTBUltimineServerConfig.RIGHT_CLICK_AXE::set).build());
        features.addEntry(entries.startBooleanToggle(Component.translatable(MOD_ID + ".server_settings.features.right_click_hoe"), FTBUltimineServerConfig.RIGHT_CLICK_HOE.get())
                .setDefaultValue(true).setSaveConsumer(FTBUltimineServerConfig.RIGHT_CLICK_HOE::set).build());
        features.addEntry(entries.startBooleanToggle(Component.translatable(MOD_ID + ".server_settings.features.right_click_shovel"), FTBUltimineServerConfig.RIGHT_CLICK_SHOVEL.get())
                .setDefaultValue(true).setSaveConsumer(FTBUltimineServerConfig.RIGHT_CLICK_SHOVEL::set).build());
        features.addEntry(entries.startBooleanToggle(Component.translatable(MOD_ID + ".server_settings.features.right_click_harvesting"), FTBUltimineServerConfig.RIGHT_CLICK_HARVESTING.get())
                .setDefaultValue(true).setSaveConsumer(FTBUltimineServerConfig.RIGHT_CLICK_HARVESTING::set).build());

        ConfigCategory costs = builder.getOrCreateCategory(Component.translatable(MOD_ID + ".server_settings.costs_limits"));
        costs.addEntry(entries.startIntField(Component.translatable(MOD_ID + ".server_settings.costs_limits.max_blocks"), FTBUltimineServerConfig.MAX_BLOCKS.get())
                .setDefaultValue(64).setMin(1).setMax(32768).setSaveConsumer(FTBUltimineServerConfig.MAX_BLOCKS::set).build());
        costs.addEntry(entries.startDoubleField(Component.translatable(MOD_ID + ".server_settings.costs_limits.exhaustion_per_block"), FTBUltimineServerConfig.EXHAUSTION_PER_BLOCK.get())
                .setDefaultValue(20.0).setMin(0.0).setMax(10000.0).setSaveConsumer(FTBUltimineServerConfig.EXHAUSTION_PER_BLOCK::set).build());
        costs.addEntry(entries.startDoubleField(Component.translatable(MOD_ID + ".server_settings.costs_limits.experience_per_block"), FTBUltimineServerConfig.EXPERIENCE_PER_BLOCK.get())
                .setDefaultValue(0.0).setMin(0.0).setMax(20000.0).setSaveConsumer(FTBUltimineServerConfig.EXPERIENCE_PER_BLOCK::set).build());
        costs.addEntry(entries.startBooleanToggle(Component.translatable(MOD_ID + ".server_settings.costs_limits.require_tool"), FTBUltimineServerConfig.REQUIRE_TOOL.get())
                .setDefaultValue(false).setSaveConsumer(FTBUltimineServerConfig.REQUIRE_TOOL::set).build());
        costs.addEntry(entries.startLongField(Component.translatable(MOD_ID + ".server_settings.costs_limits.ultimine_cooldown"), FTBUltimineServerConfig.ULTIMINE_COOLDOWN.get())
                .setDefaultValue(0L).setMin(0L).setSaveConsumer(FTBUltimineServerConfig.ULTIMINE_COOLDOWN::set).build());

        ConfigCategory misc = builder.getOrCreateCategory(Component.translatable(MOD_ID + ".server_settings.misc"));
        misc.addEntry(entries.startStrList(Component.translatable(MOD_ID + ".server_settings.misc.merge_tags"), FTBUltimineServerConfig.MERGE_TAGS_SHAPELESS.getValues())
                .setDefaultValue(FTBUltimineServerConfig.MERGE_TAGS_SHAPELESS.defaults).setSaveConsumer(FTBUltimineServerConfig.MERGE_TAGS_SHAPELESS::setValues).build());
        misc.addEntry(entries.startStrList(Component.translatable(MOD_ID + ".server_settings.misc.merge_tags_shaped"), FTBUltimineServerConfig.MERGE_TAGS_SHAPED.getValues())
                .setDefaultValue(FTBUltimineServerConfig.MERGE_TAGS_SHAPED.defaults).setSaveConsumer(FTBUltimineServerConfig.MERGE_TAGS_SHAPED::setValues).build());
        misc.addEntry(entries.startIntSlider(Component.translatable(MOD_ID + ".server_settings.misc.prevent_tool_break"), FTBUltimineServerConfig.PREVENT_TOOL_BREAK.get(), 0, 100)
                .setDefaultValue(0).setSaveConsumer(FTBUltimineServerConfig.PREVENT_TOOL_BREAK::set).build());
        misc.addEntry(entries.startBooleanToggle(Component.translatable(MOD_ID + ".server_settings.misc.cancel_on_block_break_fail"), FTBUltimineServerConfig.CANCEL_ON_BLOCK_BREAK_FAIL.get())
                .setDefaultValue(false).setSaveConsumer(FTBUltimineServerConfig.CANCEL_ON_BLOCK_BREAK_FAIL::set).build());

        return builder.build();
    }
}
