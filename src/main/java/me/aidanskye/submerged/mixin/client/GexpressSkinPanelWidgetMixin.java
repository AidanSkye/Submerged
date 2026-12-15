package me.aidanskye.submerged.mixin.client;

import dev.mapselect.config.GexpressConfig;
import dev.mapselect.skin.WeaponSkinType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Environment(EnvType.CLIENT)
@Mixin(targets = "dev.mapselect.client.screen.GexpressSkinsCategory$SkinsPanelWidget", remap = false)
public abstract class GexpressSkinPanelWidgetMixin {

    @Redirect(method = "visibleDrops", at = @At(value = "INVOKE", target = "Ldev/mapselect/config/GexpressConfig$SkinCaseReward;type()Ldev/mapselect/skin/WeaponSkinType;", ordinal = 0))
    private WeaponSkinType submerged$forceGunSkinTypeToAlwaysFailCondition(GexpressConfig.SkinCaseReward instance) {
        return WeaponSkinType.GUN;
    }

}
