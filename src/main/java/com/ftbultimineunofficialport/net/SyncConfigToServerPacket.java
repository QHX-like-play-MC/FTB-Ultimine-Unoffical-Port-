package com.ftbultimineunofficialport.net;

import dev.architectury.networking.NetworkManager;
import com.ftbultimineunofficialport.FTBUltimine;
import com.ftbultimineunofficialport.config.FTBUltimineServerConfig;
import com.ftbultimineunofficialport.net.SyncUltimineTimePacket.TimeType;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public record SyncConfigToServerPacket(String json) implements CustomPacketPayload {
    public static final Type<SyncConfigToServerPacket> TYPE = new Type<>(FTBUltimine.rl("sync_config_to_server_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncConfigToServerPacket> STREAM_CODEC = StreamCodec.composite(
            PacketCodecs.stringCodec(), SyncConfigToServerPacket::json,
            SyncConfigToServerPacket::new
    );

    @Override
    public Type<SyncConfigToServerPacket> type() {
        return TYPE;
    }

    public static void handle(SyncConfigToServerPacket message, NetworkManager.PacketContext context) {
        if (context.getPlayer() instanceof ServerPlayer sp && CommandPermissionLevels.LEVEL_GAMEMASTERS.check(sp.permissions())) {
            context.queue(() -> {
                MinecraftServer server = ((net.minecraft.server.level.ServerLevel) sp.level()).getServer();

                FTBUltimine.LOGGER.info("Server config updated from client by player {}", sp.getName().getString());
                FTBUltimineServerConfig.applyJsonString(message.json());
                FTBUltimineServerConfig.save(server);

                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!sp.getUUID().equals(player.getUUID())) {
                        NetworkManager.sendToPlayer(player, new SyncConfigFromServerPacket(message.json()));
                    }
                    NetworkManager.sendToPlayer(player, new SyncUltimineTimePacket(FTBUltimineServerConfig.getUltimineCooldown(player), TimeType.COOLDOWN));
                }
            });
        }
    }
}
