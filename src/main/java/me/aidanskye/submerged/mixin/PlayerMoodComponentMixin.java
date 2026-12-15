package me.aidanskye.submerged.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.doctor4t.wathe.cca.PlayerMoodComponent;
import dev.doctor4t.wathe.game.GameConstants;
import me.aidanskye.submerged.game.SubmergedConstants;
import me.aidanskye.submerged.game.modifier.SubmergedModifiers;
import me.aidanskye.submerged.game.task.JobTask;
import me.aidanskye.submerged.game.task.WordleTask;
import me.aidanskye.submerged.game.task.utils.*;
import me.aidanskye.submerged.networking.TaskFailPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import org.agmas.harpymodloader.component.WorldModifierComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Map;

@Mixin(PlayerMoodComponent.class)
public abstract class PlayerMoodComponentMixin implements TaskFulfillmentMethods {

    @Shadow
    @Final
    public Map<PlayerMoodComponent.Task, PlayerMoodComponent.TrainTask> tasks;

    @Shadow
    @Final
    private PlayerEntity player;

    @Shadow
    public abstract void setMood(float mood);

    @Shadow
    private float mood;

    @Shadow
    public abstract float getMood();

    //this injection point is hell :sob:
    //someone please send help
    //alright, I know this mixin kinda sucks, but it works and that's all I wanted, I've already spent like 5 hours on this one fucking mixin
    @Inject(method = "generateTask", at = @At(value = "INVOKE", target = "Ljava/util/Map$Entry;getValue()Ljava/lang/Object;", shift = At.Shift.AFTER), cancellable = true)
    private void submerged$replaceTaskSwitchStatement(CallbackInfoReturnable<PlayerMoodComponent.TrainTask> cir, @Local(name = "random") float random, @Local(name = "entry") Map.Entry<PlayerMoodComponent.Task, Float> entry, @Local(name = "total") float total) {
//        Submerged.LOGGER.info("{} - {}: {} - {} // total={}", this.player.getName().getString(), entry.getKey().toString(), random, entry.getValue(), total);
        if ((random - entry.getValue()) <= 0) { //shouldn't be necessary, but it is for some reason idk I'm gonna kms
//            Submerged.LOGGER.info("{} - RETURNING TASK: {}", this.player.getName().getString(), entry.getKey().toString());
            cir.setReturnValue(TaskUtils.getDefaultTaskState(entry.getKey()));
        }
    }

    @WrapOperation(method = "generateTask", at = @At(value = "INVOKE", target = "Ldev/doctor4t/wathe/cca/PlayerMoodComponent$Task;values()[Ldev/doctor4t/wathe/cca/PlayerMoodComponent$Task;"))
    private PlayerMoodComponent.Task[] submerged$onlyGenerateTasksThatCanBeGenerated(Operation<PlayerMoodComponent.Task[]> original) {
        PlayerMoodComponent.Task[] unfilteredTasks = original.call();

        ArrayList<PlayerMoodComponent.Task> tasks = new ArrayList<>();

        for (PlayerMoodComponent.Task task : unfilteredTasks) {
            PlayerMoodComponent.TrainTask trainTask = ((PlayerMoodComponent.Task) task).setFunction.apply(new NbtCompound());
            if (!(trainTask instanceof ConditionalTask) || ((ConditionalTask) trainTask).canBeGenerated(this.player)) tasks.add(task);
        }

        return tasks.toArray(new PlayerMoodComponent.Task[0]);
    }

    @Override
    public void submerged$getAJob() {
        if (this.tasks.get(PlayerMoodComponent.Task.valueOf("SUBMERGED_JOB")) instanceof JobTask jobTask) jobTask.fulfilled = true;
    }

    @Override
    public void submerged$wordle() {
        if (this.tasks.get(PlayerMoodComponent.Task.valueOf("SUBMERGED_WORDLE")) instanceof WordleTask wordleTask) wordleTask.fulfilled = true;
    }
    @Override
    public void submerged$failWordle() {
        if (this.tasks.get(PlayerMoodComponent.Task.valueOf("SUBMERGED_WORDLE")) instanceof WordleTask wordleTask) wordleTask.failed = true;
    }


    @Definition(id = "shouldSync", local = @Local(name = "shouldSync", type = boolean.class))
    @Expression("shouldSync = true")
    @Inject(method = "serverTick", at = @At(value = "MIXINEXTRAS:EXPRESSION", ordinal = 1))
    private void submerged$onFulfillTask(CallbackInfo ci, @Local(name = "task") PlayerMoodComponent.TrainTask task) {
        if (task instanceof SubmergedTask submergedTask) {
            submergedTask.onTaskFulfill(this.player);
        }
    }

    @Inject(method = "serverTick", at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;", ordinal = 0))
    private void submerged$onTaskGenerate(CallbackInfo ci, @Local(name = "task") PlayerMoodComponent.TrainTask task) {
        if (task instanceof SubmergedTask submergedTask) {
            submergedTask.onTaskGenerated(this.player);
        }
    }

    //custom mood gain/drain
    @WrapOperation(method = "serverTick", at = @At(value = "INVOKE", target = "Ldev/doctor4t/wathe/cca/PlayerMoodComponent;setMood(F)V", ordinal = 0))
    private void submerged$customTaskMoodDrain(PlayerMoodComponent instance, float mood, Operation<Void> original) {
        float drain = 0f;

        Map<PlayerMoodComponent.Task, PlayerMoodComponent.TrainTask> tasks = instance.tasks;
        for (PlayerMoodComponent.TrainTask task : tasks.values()) {
            if (task instanceof SubmergedTask submergedTask) {
                drain += submergedTask.getMoodDrain(this.player);
            } else {
                drain += GameConstants.MOOD_DRAIN;
            }
        }
        this.setMood(this.getMood() - drain);
    }

    //Multitasker stuff
    @WrapOperation(method = "generateTask", at = @At(value = "INVOKE", target = "Ljava/util/Map;isEmpty()Z"))
    private boolean submerged$editTaskLimitForMultitasker(Map<PlayerMoodComponent.Task, PlayerMoodComponent.TrainTask> instance, Operation<Boolean> original) {
        return original.call(instance) || (WorldModifierComponent.KEY.get(this.player.getWorld()).isModifier(this.player, SubmergedModifiers.MULTITASKER) && instance.size() < SubmergedConstants.MULTITASKER_TASK_LIMIT);
    }

//    @WrapOperation(method = "generateTask", at = @At(value = "INVOKE", target = "Ljava/util/Map;isEmpty()Z"))
//    private boolean submerged$editTaskLimitForMultitasker(Map<PlayerMoodComponent.Task, PlayerMoodComponent.TrainTask> instance, Operation<Boolean> original) {
//        if (!WorldModifierComponent.KEY.get(this.player.getWorld()).isModifier(this.player, SubmergedModifiers.MULTITASKER)) return original.call(instance);
//        return original.call(instance) || (WorldModifierComponent.KEY.get(this.player.getWorld()).isModifier(this.player, SubmergedModifiers.MULTITASKER) && instance.size() < SubmergedConstants.MULTITASKER_TASK_AMOUNT);
//    }

    @WrapOperation(method = "serverTick", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(II)I"))
    private int submerged$multitaskerTaskCooldown(int a, int b, Operation<Integer> original) {
        if (SubmergedConstants.MULTITASKER_TASK_COOLDOWN_MULTIPLIER != 1 && WorldModifierComponent.KEY.get(this.player.getWorld()).isModifier(this.player, SubmergedModifiers.MULTITASKER)) {
            return Math.max(Math.round(original.call(a, b)*SubmergedConstants.MULTITASKER_TASK_COOLDOWN_MULTIPLIER), 2);
        }
        return original.call(a, b);
    }

    //failable tasks, wowie! (I have no idea if I'll even use this besides the wordle joke)
    @Inject(method = "serverTick", at = @At(value = "INVOKE", target = "Ldev/doctor4t/wathe/cca/PlayerMoodComponent$TrainTask;tick(Lnet/minecraft/entity/player/PlayerEntity;)V", shift = At.Shift.AFTER))
    private void submerged$failTasks(CallbackInfo ci, @Local(name = "task") PlayerMoodComponent.TrainTask task, @Local(name = "removals") ArrayList<PlayerMoodComponent.Task> removals, @Local(name = "shouldSync") boolean shouldSync) {
        if (task instanceof Failable failableTask && failableTask.isFailed(this.player)) {
            removals.add(task.getType());
            this.setMood(this.getMood() - failableTask.getFailMoodLoss(this.player));
            if (this.player instanceof ServerPlayerEntity tempPlayer)
                ServerPlayNetworking.send(tempPlayer, new TaskFailPayload());
            shouldSync = true;
            failableTask.onTaskFail(player);
        }
    }
}
