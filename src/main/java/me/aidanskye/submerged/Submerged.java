package me.aidanskye.submerged;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.game.GameFunctions;
import dev.doctor4t.wathe.index.WatheItems;
import dev.doctor4t.wathe.util.ShopEntry;
import me.aidanskye.submerged.cca.SubmergedPlayerWordleComponent;
import me.aidanskye.submerged.command.SubmergedCommand;
import me.aidanskye.submerged.command.argument.MapArgumentType;
import me.aidanskye.submerged.command.argument.TaskArgumentType;
import me.aidanskye.submerged.game.mapeffect.SubmergedMapEffects;
import me.aidanskye.submerged.game.modifier.SubmergedModifiers;
import me.aidanskye.submerged.game.task.utils.WordleManager;
import me.aidanskye.submerged.index.SubmergedBlocks;
import me.aidanskye.submerged.index.SubmergedEntities;
import me.aidanskye.submerged.index.SubmergedItemGroups;
import me.aidanskye.submerged.index.SubmergedItems;
import me.aidanskye.submerged.maps.SubmergedMaps;
import me.aidanskye.submerged.networking.SyncMapsS2CPayload;
import me.aidanskye.submerged.networking.TaskFailPayload;
import me.aidanskye.submerged.networking.WordleStartSpectatorGamePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.command.argument.serialize.ConstantArgumentSerializer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Set;

public class Submerged implements ModInitializer {
    public static final String MOD_ID = "submerged";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static @NotNull Identifier id(String name) {
        return Identifier.of(MOD_ID, name);
    }

    @Override
    public void onInitialize() {
        SubmergedItemGroups.initialize();
        SubmergedEntities.initialize();
        SubmergedBlocks.initialize();
        SubmergedItems.initialize();

        PayloadTypeRegistry.playS2C().register(SyncMapsS2CPayload.ID, SyncMapsS2CPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(TaskFailPayload.ID, TaskFailPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(WordleStartSpectatorGamePayload.ID, WordleStartSpectatorGamePayload.CODEC);

        SubmergedModifiers.initialize();

        WordleManager.initialize();

        ArgumentTypeRegistry.registerArgumentType(id("map"), MapArgumentType.class, ConstantArgumentSerializer.of(MapArgumentType::map));
        ArgumentTypeRegistry.registerArgumentType(id("task"), TaskArgumentType.class, ConstantArgumentSerializer.of(TaskArgumentType::task));

        CommandRegistrationCallback.EVENT.register(((dispatcher, registryAccess, environment) -> {
//            SetMapCommand.register(dispatcher);
            SubmergedCommand.register(dispatcher);
        }));
        SubmergedMapEffects.registerMapEffects();

        GameConstants.SHOP_ENTRIES.set(1, new ShopEntry(WatheItems.REVOLVER.getDefaultStack(), 250, ShopEntry.Type.WEAPON));
        GameConstants.SHOP_ENTRIES.set(9, new ShopEntry(WatheItems.BODY_BAG.getDefaultStack(), 100, ShopEntry.Type.TOOL));
        GameConstants.SHOP_ENTRIES.set(10, new ShopEntry(WatheItems.BLACKOUT.getDefaultStack(), 100, ShopEntry.Type.TOOL) {
            @Override
            public boolean onBuy(@NotNull PlayerEntity player) {
                return PlayerShopComponent.useBlackout(player);
            }
        });

        SubmergedMaps.loadMaps();

        ServerPlayConnectionEvents.JOIN.register((serverPlayNetworkHandler, packetSender, minecraftServer) -> {
            World world = serverPlayNetworkHandler.getPlayer().getWorld();
            NbtCompound nbt = new NbtCompound();

            for (Identifier id : SubmergedMaps.MAPS.keySet()) {
                nbt.putString("map_"+id.getPath(), id.toString());
            }

            SyncMapsS2CPayload payload = new SyncMapsS2CPayload(nbt);
            packetSender.sendPacket(payload);
            SubmergedPlayerWordleComponent.KEY.get(serverPlayNetworkHandler.getPlayer()).fullSync();
        });

        ServerPlayNetworking.registerGlobalReceiver(WordleStartSpectatorGamePayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            if (GameFunctions.isPlayerAliveAndSurvival(player) && GameWorldComponent.KEY.get(player.getWorld()).isRunning()) {
                return;
            }
            SubmergedPlayerWordleComponent wordle = SubmergedPlayerWordleComponent.KEY.get(player);
            if (wordle.solved || wordle.failed || !wordle.isSpectatorGame) {
                wordle.resetSpectatorGame();
                wordle.openScreen();
            }
            wordle.openScreen();
        });
    }

    public interface SubmergedDeathReasons {
        Identifier FELL_INTO_LAVA = Submerged.id("fell_into_lava");
        Identifier CRUSHED_BY_ELEVATOR = Submerged.id("elevator_crush");
        Identifier FELL_INTO_ELEVATOR = Submerged.id("elevator_fall");
        Identifier WORDLE_FAIL = Submerged.id("wordle_fail");
    }

    public static Map<Block, Block> BLACKOUT_BLOCKS = Map.of(
            Blocks.LIGHT, Blocks.AIR
    );

    public static Set<String> knifeSkins = Set.of(
            "bloody",
            "carrot",
            "dark_blade",
            "energy",
            "fork",
            "glass",
            "plasma",
            "butter",
            "zenith"
    );

    public static Set<String> revolverSkins = Set.of(
            "banana",
            "fish",
            "glass",
            "handgun",
            "ketchup",
            "marksman",
            "shark"
    );

//    public static void main(String[] args) {
//        System.out.println(new Color(Color.decode("#E8D401").getRGB()*-1).getRGB()*-1);
//    }

}
