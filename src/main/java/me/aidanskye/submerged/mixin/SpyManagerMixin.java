package me.aidanskye.submerged.mixin;

import dev.doctor4t.wathe.cca.PlayerMoodComponent;
import dev.mapselect.role.spy.SpyManager;
import me.aidanskye.submerged.game.task.utils.TaskUtils;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpyManager.class)
public abstract class SpyManagerMixin {

    @Shadow
    private static void sendToSpies(ServerPlayerEntity target, String line) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    //for some reason Greyifier decided to use Task instead of TrainTask for this method, so the mixin has to be different from the other two
    //alright I give up, I'm just gonna overwrite the method, can't be bothered
    @Inject(method = "recordTask(Lnet/minecraft/entity/player/PlayerEntity;Ldev/doctor4t/wathe/cca/PlayerMoodComponent$Task;)V", at = @At(value = "HEAD"), cancellable = true)
    private static void submerged$preventSpyManagerMatchExceptionCrashWithCustomTasks(PlayerEntity player, PlayerMoodComponent.Task task, CallbackInfo ci) {
        if (player instanceof ServerPlayerEntity target) {
            if (task != null) {
                String action = TaskUtils.getTaskCompletionMessage(task);
                String name = target.getName().getString();
                sendToSpies(target, name + " " + action + ".");
            }
        }
        ci.cancel();
    }
}
