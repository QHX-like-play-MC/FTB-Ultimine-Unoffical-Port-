package com.ftbultimineunofficialport.net;

import dev.architectury.networking.NetworkManager;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import com.ftbultimineunofficialport.FTBUltimine;
import com.ftbultimineunofficialport.client.FTBUltimineClient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record EditConfigPacket(ConfigType configType) implements CustomPacketPayload {
    public static final Type<EditConfigPacket> TYPE = new Type<>(FTBUltimine.rl("edit_config_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, EditConfigPacket> STREAM_CODEC = StreamCodec.composite(
            PacketCodecs.enumCodec(ConfigType.class), EditConfigPacket::configType,
            EditConfigPacket::new
    );

    @Override
    public Type<EditConfigPacket> type() {
        return TYPE;
    }

    public static void handle(EditConfigPacket message, NetworkManager.PacketContext context) {
        EnvExecutor.runInEnv(Env.CLIENT, () -> () ->
                FTBUltimineClient.editConfig(context.getPlayer(), message.configType));
    }

    public enum ConfigType {
        CLIENT,
        SERVER,
        CHOOSE
    }
}
