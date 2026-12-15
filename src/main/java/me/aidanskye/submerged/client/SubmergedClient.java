package me.aidanskye.submerged.client;

import dev.doctor4t.wathe.client.gui.MoodRenderer;
import me.aidanskye.submerged.cca.SubmergedPlayerWordleComponent;
import me.aidanskye.submerged.client.gui.screen.ingame.MapVotingScreen;
import me.aidanskye.submerged.client.gui.screen.ingame.WordleScreen;
import me.aidanskye.submerged.client.index.SubmergedEntityModelLayers;
import me.aidanskye.submerged.client.render.entity.BonnieEntityRenderer;
import me.aidanskye.submerged.client.render.entity.ChicaEntityRenderer;
import me.aidanskye.submerged.client.render.entity.ElevatorEntityRenderer;
import me.aidanskye.submerged.client.render.entity.FreddyEntityRenderer;
import me.aidanskye.submerged.index.SubmergedBlocks;
import me.aidanskye.submerged.index.SubmergedEntities;
import me.aidanskye.submerged.maps.SubmergedMaps;
import me.aidanskye.submerged.networking.SyncMapsS2CPayload;
import me.aidanskye.submerged.networking.TaskFailPayload;
import me.aidanskye.submerged.networking.WordleStartSpectatorGamePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3i;

@Environment(EnvType.CLIENT)
public class SubmergedClient implements ClientModInitializer {
    public MinecraftClient client;

    public static KeyBinding wordleKeybind;

    public static KeyBinding pos1Keybind;
    public static KeyBinding pos2Keybind;
    public static KeyBinding resultKeybind;

    public static Vec3i pos1 = Vec3i.ZERO;
    public static Vec3i pos2 = Vec3i.ZERO;

    @Override
    public void onInitializeClient() {
        client = MinecraftClient.getInstance();
        SubmergedEntityModelLayers.registerModelLayers();

        EntityRendererRegistry.register(SubmergedEntities.ELEVATOR, ElevatorEntityRenderer::new);
        EntityRendererRegistry.register(SubmergedEntities.FREDDY, FreddyEntityRenderer::new);
        EntityRendererRegistry.register(SubmergedEntities.BONNIE, BonnieEntityRenderer::new);
        EntityRendererRegistry.register(SubmergedEntities.CHICA, ChicaEntityRenderer::new);

        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getTranslucent(), SubmergedBlocks.CROSS_GLASS);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, phase) -> {
            dispatcher.register(ClientCommandManager.literal("map_voting_gui").executes(context -> {
//                client.setScreen(new MapVotingScreen(Submerged.id("map1"), Submerged.id("map2"), Submerged.id("map3")));
                client.send(() -> client.setScreen(new MapVotingScreen(null, null, null)));
                return 1;
            }));
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, phase) -> {
            dispatcher.register(ClientCommandManager.literal("wordle").executes(context -> {
                client.send(() -> client.setScreen(new WordleScreen()));
                return 1;
            }));
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncMapsS2CPayload.ID, (payload, context) -> {
            ClientWorld level = context.client().world;

            NbtCompound nbt = payload.mapIds();

            SubmergedMaps.MAP_IDS.clear();
            for (String key : nbt.getKeys()) {
                if (key.startsWith("map")) {
                    SubmergedMaps.MAP_IDS.add(Identifier.of(nbt.getString(key)));
                }
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(TaskFailPayload.ID, (payload, context) -> {
            MoodRenderer.arrowProgress = -1f;
        });

        ClientTickEvents.START_WORLD_TICK.register(clientWorld -> {
            ClientPlayerEntity player = MinecraftClient.getInstance().player;
            if (player != null) {
                WordleScreen.timeRenderer.update();
            }
        });

        wordleKeybind = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.submerged.wordle",
                InputUtil.Type.KEYSYM,
                InputUtil.UNKNOWN_KEY.getCode(),
                "key.category.submerged.misc"
        ));

        pos1Keybind = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.submerged.pos1",
                InputUtil.Type.KEYSYM,
                InputUtil.UNKNOWN_KEY.getCode(),
                "key.category.submerged.debug"
        ));
        pos2Keybind = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.submerged.pos2",
                InputUtil.Type.KEYSYM,
                InputUtil.UNKNOWN_KEY.getCode(),
                "key.category.submerged.debug"
        ));
        resultKeybind = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.submerged.result",
                InputUtil.Type.KEYSYM,
                InputUtil.UNKNOWN_KEY.getCode(),
                "key.category.submerged.debug"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (wordleKeybind.wasPressed()) {
                if (client.player != null) {
                    SubmergedPlayerWordleComponent wordle = new SubmergedPlayerWordleComponent(client.player);
                    if (!wordle.failed && !wordle.solved) {
                        if (wordle.time > 0 || wordle.isSpectatorGame) {
                            client.send(() -> client.setScreen(new WordleScreen()));
                            return;
                        }
                    }

                    ClientPlayNetworking.send(new WordleStartSpectatorGamePayload());
                }
            }

            while (pos1Keybind.wasPressed()) {
                if (client.player != null && client.player.isCreative()) {
                    HitResult hit = client.crosshairTarget;
                    if (hit != null &&  hit.getType() == HitResult.Type.BLOCK) {
                        BlockHitResult blockHit = (BlockHitResult) hit;
                        pos1 = blockHit.getBlockPos();
                    }
                    client.player.sendMessage(Text.literal("Pos 1"), false);
                }
            }
            while (pos2Keybind.wasPressed()) {
                if (client.player != null && client.player.isCreative()) {
                    HitResult hit = client.crosshairTarget;
                    if (hit != null &&  hit.getType() == HitResult.Type.BLOCK) {
                        BlockHitResult blockHit = (BlockHitResult) hit;
                        pos2 = blockHit.getBlockPos();
                    }
                    client.player.sendMessage(Text.literal("Pos 2"), false);
                }
            }
            while (resultKeybind.wasPressed()) {
                if (client.player != null && client.player.isCreative()) {
                    Vec3i result = pos2.subtract(pos1);
                    client.player.sendMessage(Text.literal("Result: "+result.getX()+", "+result.getY()+", "+result.getZ()).setStyle(Style.EMPTY.withClickEvent(
                            new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, String.join(", ", String.valueOf(result.getX()), String.valueOf(result.getY()), String.valueOf(result.getZ())))
                    )), false);
                }
            }
        });
    }
}
