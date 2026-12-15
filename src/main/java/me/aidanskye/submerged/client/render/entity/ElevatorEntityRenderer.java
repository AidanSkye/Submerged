package me.aidanskye.submerged.client.render.entity;

import me.aidanskye.submerged.entity.ElevatorEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class ElevatorEntityRenderer extends EntityRenderer<ElevatorEntity> {
    public ElevatorEntityRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public Identifier getTexture(ElevatorEntity entity) {
        return null;
    }
}
