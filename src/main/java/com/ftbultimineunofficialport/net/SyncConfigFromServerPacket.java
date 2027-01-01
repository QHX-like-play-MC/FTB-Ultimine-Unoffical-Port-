package com.ftbultimineunofficialport.net;

import dev.architectury.networking.NetworkManager;
import com.ftbultimineunofficialport.FTBUltimine;
import com.ftbultimineunofficialport.config.FTBUltimineServerConfig;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SyncConfigFromServerPacket(String json) implements CustomPacketPayload {
    public static final Type<SyncConfigFromServerPacket> TYPE = new Type<>(FTBUltimine.rl("sync_config_from_server_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncConfigFromServerPacket> STREAM_CODEC = StreamCodec.composite(
            PacketCodecs.stringCodec(), SyncConfigFromServerPacket::json,
            SyncConfigFromServerPacket::new
    );

    @Override
    public Type<SyncConfigFromServerPacket> type() {
        return TYPE;
    }

    public static void handle(SyncConfigFromServerPacket message, NetworkManager.PacketContext context) {
        context.queue(() -> {
            FTBUltimineServerConfig.applyJsonString(message.json());
            FTBUltimine.LOGGER.info("received server config settings");
        });
    }
}
