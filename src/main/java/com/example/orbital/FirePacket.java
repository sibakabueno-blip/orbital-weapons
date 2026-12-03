package com.example.orbital;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record FirePacket(
    String weaponName,
    double x,
    double y,
    double z,
    boolean cutscenesEnabled,
    boolean showToAll,
    String duration,
    String cameraMode
) implements CustomPayload {
    public static final Id<FirePacket> ID = new Id<>(Identifier.of(OrbitalMod.MOD_ID, "fire_strike"));

    public static final PacketCodec<PacketByteBuf, FirePacket> CODEC = PacketCodec.of(
        (value, buf) -> {
            buf.writeString(value.weaponName());
            buf.writeDouble(value.x());
            buf.writeDouble(value.y());
            buf.writeDouble(value.z());
            buf.writeBoolean(value.cutscenesEnabled());
            buf.writeBoolean(value.showToAll());
            buf.writeString(value.duration());
            buf.writeString(value.cameraMode());
        },
        buf -> new FirePacket(
            buf.readString(),
            buf.readDouble(),
            buf.readDouble(),
            buf.readDouble(),
            buf.readBoolean(),
            buf.readBoolean(),
            buf.readString(),
            buf.readString()
        )
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
