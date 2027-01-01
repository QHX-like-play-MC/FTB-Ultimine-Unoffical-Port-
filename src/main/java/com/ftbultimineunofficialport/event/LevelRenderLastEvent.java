package com.ftbultimineunofficialport.event;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.minecraft.client.renderer.SubmitNodeCollector;

/** Bridge between Fabric's level-render event and the client outline renderer. */
public interface LevelRenderLastEvent {
    Event<LevelRenderLastEvent> EVENT = EventFactory.createLoop();

    void onRenderLast(SubmitNodeCollector collector);
}
