package me.aidanskye.submerged.networking;

import me.aidanskye.submerged.Submerged;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record TaskFailPayload() implements CustomPayload {
    public static final Id<TaskFailPayload> ID = new Id<>(Submerged.id("taskfail"));
    public static final PacketCodec<PacketByteBuf, TaskFailPayload> CODEC = PacketCodec.unit(new TaskFailPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
