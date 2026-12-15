package me.aidanskye.submerged.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.aidanskye.submerged.command.sub.*;
import me.aidanskye.submerged.maps.SubmergedMaps;
import me.aidanskye.submerged.networking.SyncMapsS2CPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class SubmergedCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(root("submerged"));
        dispatcher.register(root("sub"));
        dispatcher.register(root("s"));
    }

    public static LiteralArgumentBuilder<ServerCommandSource> root(String name) {
        return CommandManager.literal(name)
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("reloadMaps")
                        .executes(context -> reloadMaps(context.getSource()))
                )
                .then(SetMapSubCommand.getTree())
                .then(StartSubCommand.getTree())
                .then(StopSubCommand.getTree())
                .then(TaskSubCommand.getTree())
                .then(DebugSubCommand.getTree());
    }

    public static int reloadMaps(ServerCommandSource source) {
        SubmergedMaps.loadMaps();

        NbtCompound nbt = new NbtCompound();
        for (Identifier id : SubmergedMaps.MAPS.keySet()) {
            nbt.putString("map_"+id.getPath(), id.toString());
        }
        SyncMapsS2CPayload payload = new SyncMapsS2CPayload(nbt);

        for (ServerPlayerEntity player : source.getServer().getPlayerManager().getPlayerList()) {
            ServerPlayNetworking.send(player, payload);
        }
        return 1;
    }
}
