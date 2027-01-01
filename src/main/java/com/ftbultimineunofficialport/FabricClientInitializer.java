package com.ftbultimineunofficialport;

import com.ftbultimineunofficialport.client.FTBUltimineClient;
import com.ftbultimineunofficialport.event.LevelRenderLastEvent;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

/** Client-only entry point: nothing here is loaded on a dedicated server. */
public class FabricClientInitializer implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FTBUltimine.instance.proxy = new FTBUltimineClient();

        // TODO: remove once #6 gets fixed
        LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.register(
                ctx -> LevelRenderLastEvent.EVENT.invoker().onRenderLast(ctx.submitNodeCollector()));
    }
}
