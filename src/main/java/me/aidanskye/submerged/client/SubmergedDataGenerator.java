package me.aidanskye.submerged.client;

import me.aidanskye.submerged.client.datagen.SubmergedLootTableProvider;
import me.aidanskye.submerged.client.datagen.SubmergedModelProvider;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

@Environment(EnvType.CLIENT)
public class SubmergedDataGenerator implements DataGeneratorEntrypoint {

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
        FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
        pack.addProvider(SubmergedModelProvider::new);
        pack.addProvider(SubmergedLootTableProvider::new);
    }
}
