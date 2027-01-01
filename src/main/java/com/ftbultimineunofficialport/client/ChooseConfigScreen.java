package com.ftbultimineunofficialport.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Vanilla replacement for the old FTB Library sidebar/config chooser screen. */
public class ChooseConfigScreen extends Screen {
    private static final int BTN_HEIGHT = 22;
    private static final int GAP = 5;
    private final Screen parent;

    public ChooseConfigScreen(Screen parent) {
        super(Component.translatable("ftbultimineunofficialport.config"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        int width = 200;
        int x = (this.width - width) / 2;
        int y = (this.height - (BTN_HEIGHT * 3 + GAP * 2)) / 2;

        addRenderableWidget(Button.builder(Component.translatable("ftbultimineunofficialport.client_settings"),
                        button -> FTBUltimineClient.editClientConfig())
                .pos(x, y).size(width, BTN_HEIGHT).build());
        y += BTN_HEIGHT + GAP;
        addRenderableWidget(Button.builder(Component.translatable("ftbultimineunofficialport.server_settings"),
                        button -> FTBUltimineClient.editServerConfig())
                .pos(x, y).size(width, BTN_HEIGHT).build());
        y += BTN_HEIGHT + GAP;
        addRenderableWidget(Button.builder(CommonComponents.GUI_BACK,
                        button -> onClose())
                .pos(x, y).size(width, BTN_HEIGHT).build());
    }

    @Override
    public void onClose() {
        this.minecraft.setScreenAndShow(parent);
    }
}
