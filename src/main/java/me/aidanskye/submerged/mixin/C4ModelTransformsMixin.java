package me.aidanskye.submerged.mixin;

import dev.mapselect.client.render.C4ModelTransforms;
import dev.mapselect.role.bombspecialist.C4PlacementPreset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(C4ModelTransforms.class)
public class C4ModelTransformsMixin {

    @ModifyVariable(method = "applyPlacement", at = @At("HEAD"), argsOnly = true, name = "preset")
    private static C4PlacementPreset submerged$fixC4GroundPlacement(C4PlacementPreset preset) {
        return null;
    }

    @ModifyVariable(method = "applySurfacePlacement", at = @At("HEAD"), argsOnly = true, name = "preset")
    private static C4PlacementPreset submerged$fixC4GroundPlacement2(C4PlacementPreset preset) {
        return null;
    }

}
