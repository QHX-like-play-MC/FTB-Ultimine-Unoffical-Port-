package com.ftbultimineunofficialport.net;

import dev.architectury.networking.NetworkManager;

public class FTBUltimineNet {
    public static void init() {
        NetworkManager.registerS2C(SendShapePacket.TYPE, SendShapePacket.STREAM_CODEC, SendShapePacket::handle);
        NetworkManager.registerS2C(SyncConfigFromServerPacket.TYPE, SyncConfigFromServerPacket.STREAM_CODEC, SyncConfigFromServerPacket::handle);
        NetworkManager.registerS2C(EditConfigPacket.TYPE, EditConfigPacket.STREAM_CODEC, EditConfigPacket::handle);
        NetworkManager.registerS2C(SyncUltimineTimePacket.TYPE, SyncUltimineTimePacket.STREAM_CODEC, SyncUltimineTimePacket::handle);

        NetworkManager.registerC2S(KeyPressedPacket.TYPE, KeyPressedPacket.STREAM_CODEC, KeyPressedPacket::handle);
        NetworkManager.registerC2S(ModeChangedPacket.TYPE, ModeChangedPacket.STREAM_CODEC, ModeChangedPacket::handle);
        NetworkManager.registerC2S(SyncConfigToServerPacket.TYPE, SyncConfigToServerPacket.STREAM_CODEC, SyncConfigToServerPacket::handle);
    }
}
