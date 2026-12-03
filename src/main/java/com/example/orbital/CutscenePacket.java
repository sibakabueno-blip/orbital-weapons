package com.example.orbital;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record CutscenePacket(
    String weaponName,
    double x,
    double y,
    double z,
    String duration,
    String cameraMode
) implements CustomPayload {
    public static final Id<CutscenePacket> ID = new Id<>(Identifier.of(OrbitalMod.MOD_ID, "start_cutscene"));

    public static final PacketCodec<PacketByteBuf, CutscenePacket> CODEC = PacketCodec.of(
        (value, buf) -> {
            buf.writeString(value.weaponName());
            buf.writeDouble(value.x());
            buf.writeDouble(value.y());
            buf.writeDouble(value.z());
            buf.writeString(value.duration());
            buf.writeString(value.cameraMode());
        },
        buf -> new CutscenePacket(
            buf.readString(),
            buf.readDouble(),
            buf.readDouble(),
            buf.readDouble(),
            buf.readString(),
            buf.readString()
        )
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
