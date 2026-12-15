package me.aidanskye.submerged.mixin;

import dev.doctor4t.wathe.cca.PlayerMoodComponent;
import me.aidanskye.submerged.game.task.JobTask;
import me.aidanskye.submerged.game.task.ShowerTask;
import me.aidanskye.submerged.game.task.SwimTask;
import me.aidanskye.submerged.game.task.WordleTask;
import net.minecraft.nbt.NbtCompound;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.function.Function;

@Mixin(PlayerMoodComponent.Task.class)
public enum TaskMixin {
    SUBMERGED_JOB(nbt -> new JobTask()),
    SUBMERGED_SWIM(nbt -> new SwimTask(nbt.getInt("timer"))),
    SUBMERGED_SHOWER(nbt -> new ShowerTask(nbt.getInt("timer"))),
    SUBMERGED_WORDLE(nbt -> new WordleTask(nbt.getInt("graceTime"), nbt.getInt("solveDelay"), nbt.getInt("failDelay")));

    @Shadow
    TaskMixin(@NotNull Function<NbtCompound, PlayerMoodComponent.TrainTask> function) {
    }
}
