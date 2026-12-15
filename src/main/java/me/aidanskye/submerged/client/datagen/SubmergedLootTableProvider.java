package me.aidanskye.submerged.client.datagen;

import me.aidanskye.submerged.index.SubmergedBlocks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;

@Environment(EnvType.CLIENT)
public class SubmergedLootTableProvider extends FabricBlockLootTableProvider {
    public SubmergedLootTableProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generate() {
        addDrop(SubmergedBlocks.redBalloonBlock);
        addDrop(SubmergedBlocks.greenBalloonBlock);
        addDrop(SubmergedBlocks.blueBalloonBlock);
        addDrop(SubmergedBlocks.yellowBalloonBlock);
        addDrop(SubmergedBlocks.redAndYellowBalloonBlock);
        addDrop(SubmergedBlocks.greenAndBlueBalloonBlock);
    }
}
