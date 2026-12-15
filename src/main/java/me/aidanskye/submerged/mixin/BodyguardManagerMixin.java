package me.aidanskye.submerged.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.doctor4t.wathe.cca.PlayerMoodComponent;
import dev.mapselect.role.bodyguard.BodyguardManager;
import me.aidanskye.submerged.game.task.utils.TaskUtils;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(BodyguardManager.class)
public abstract class BodyguardManagerMixin {

    //cause the switch statement to always return the same value, we ignore this value anyways, this is just to prevent custom tasks from causing a crash
    @WrapOperation(method = "recordTask", at = @At(value = "INVOKE", target = "Ldev/doctor4t/wathe/cca/PlayerMoodComponent$TrainTask;getType()Ldev/doctor4t/wathe/cca/PlayerMoodComponent$Task;"))
    private static PlayerMoodComponent.Task submerged$preventBodyguardManagerMatchExceptionCrashWithCustomTasks(PlayerMoodComponent.TrainTask instance, Operation<PlayerMoodComponent.Task> original) {
        return PlayerMoodComponent.Task.EAT;
    }

    @ModifyArg(method = "recordTask", at = @At(value = "INVOKE", target = "Ldev/mapselect/role/bodyguard/BodyguardManager;sendFeed(Lnet/minecraft/server/network/ServerPlayerEntity;Ljava/lang/String;)V"), index = 1)
    private static String submerged$addGexpressRecordTaskMessagesForCustomRoles(String line, @Local(argsOnly = true, name = "task") PlayerMoodComponent.TrainTask task, @Local(name = "target") ServerPlayerEntity target) {
        return target.getName().getString() + " " + TaskUtils.getTaskCompletionMessage(task.getType()) + ".";
    }
}
