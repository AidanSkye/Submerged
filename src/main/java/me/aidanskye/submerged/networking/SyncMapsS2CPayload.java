package me.aidanskye.submerged.networking;

import me.aidanskye.submerged.Submerged;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record SyncMapsS2CPayload(NbtCompound mapIds) implements CustomPayload {
    public static final Id<SyncMapsS2CPayload> ID = new Id<>(Submerged.id("sync_maps_s2c"));
    public static final PacketCodec<PacketByteBuf, SyncMapsS2CPayload> CODEC = PacketCodec.tuple(PacketCodecs.NBT_COMPOUND, SyncMapsS2CPayload::mapIds, SyncMapsS2CPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
