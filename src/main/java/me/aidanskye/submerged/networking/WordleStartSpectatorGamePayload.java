package me.aidanskye.submerged.networking;

import me.aidanskye.submerged.Submerged;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record WordleStartSpectatorGamePayload() implements CustomPayload {
    public static final Id<WordleStartSpectatorGamePayload> ID = new Id<>(Submerged.id("startwordlespectator"));
    public static final PacketCodec<PacketByteBuf, WordleStartSpectatorGamePayload> CODEC = PacketCodec.unit(new WordleStartSpectatorGamePayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
