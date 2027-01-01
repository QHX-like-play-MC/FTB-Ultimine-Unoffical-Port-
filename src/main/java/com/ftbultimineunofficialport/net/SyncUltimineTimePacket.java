package com.ftbultimineunofficialport.net;

import dev.architectury.networking.NetworkManager;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import com.ftbultimineunofficialport.CooldownTracker;
import com.ftbultimineunofficialport.FTBUltimine;
import com.ftbultimineunofficialport.client.FTBUltimineClient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SyncUltimineTimePacket(long when, TimeType timetype) implements CustomPacketPayload {
    public static final Type<SyncUltimineTimePacket> TYPE = new Type<>(FTBUltimine.rl("sync_ultimine_time_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncUltimineTimePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, SyncUltimineTimePacket::when,
            PacketCodecs.enumCodec(TimeType.class), SyncUltimineTimePacket::timetype,
            SyncUltimineTimePacket::new
    );

    @Override
    public Type<SyncUltimineTimePacket> type() {
        return TYPE;
    }

    public static void handle(SyncUltimineTimePacket message, NetworkManager.PacketContext context) {
        context.queue(() -> {
            switch (message.timetype) {
                case LAST_USED -> EnvExecutor.runInEnv(Env.CLIENT, () -> () ->
                        CooldownTracker.setLastUltimineTime(FTBUltimineClient.getClientPlayer(), message.when));
                case COOLDOWN -> CooldownTracker.setClientCooldownTime(message.when);
            }
        });
    }

    public enum TimeType {
        COOLDOWN,
        LAST_USED
    }
}
