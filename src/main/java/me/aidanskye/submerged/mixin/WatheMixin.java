package me.aidanskye.submerged.mixin;

import dev.doctor4t.wathe.Wathe;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Wathe.class)
public class WatheMixin {

    @Inject(method = "executeSupporterCommand", at = @At("RETURN"), cancellable = true)
    private static void submerged$IWillPayAtSomePointISwear(ServerCommandSource source, Runnable runnable, CallbackInfoReturnable<Integer> cir) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null || !player.getClass().equals(ServerPlayerEntity.class)) return;
        if (cir.getReturnValueI() == 0) {
            runnable.run();
            cir.setReturnValue(1);
        }
    }

}
