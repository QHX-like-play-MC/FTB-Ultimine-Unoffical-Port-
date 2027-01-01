package com.ftbultimineunofficialport.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screens.Screen;

/** ModMenu entry point: opens the vanilla config chooser, which hosts Cloth Config screens. */
public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return (Screen parent) -> new ChooseConfigScreen(parent);
    }
}
