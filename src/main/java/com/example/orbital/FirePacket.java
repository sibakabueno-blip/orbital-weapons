package com.example.orbital;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record FirePacket(BlockPos pos, String weaponName) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<FirePacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("orbitalweapons", "fire"));

    public static final StreamCodec<RegistryFriendlyByteBuf, FirePacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            FirePacket::pos,
            net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8,
            FirePacket::weaponName,
            FirePacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
