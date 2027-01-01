package com.ftbultimineunofficialport.net;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** Small codec helpers that replace FTB Library's NetworkHelper utilities. */
public final class PacketCodecs {
    private PacketCodecs() {
    }

    public static <E extends Enum<E>> StreamCodec<RegistryFriendlyByteBuf, E> enumCodec(Class<E> enumClass) {
        return new StreamCodec<>() {
            @Override
            public void encode(RegistryFriendlyByteBuf buf, E value) {
                buf.writeEnum(value);
            }

            @Override
            public E decode(RegistryFriendlyByteBuf buf) {
                return buf.readEnum(enumClass);
            }
        };
    }

    public static StreamCodec<RegistryFriendlyByteBuf, String> stringCodec() {
        return new StreamCodec<>() {
            @Override
            public void encode(RegistryFriendlyByteBuf buf, String value) {
                buf.writeUtf(value);
            }

            @Override
            public String decode(RegistryFriendlyByteBuf buf) {
                return buf.readUtf();
            }
        };
    }
}
