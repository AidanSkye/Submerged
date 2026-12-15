package me.aidanskye.submerged.game.task;

import dev.doctor4t.wathe.cca.PlayerMoodComponent;
import me.aidanskye.submerged.Submerged;
import me.aidanskye.submerged.game.task.utils.ConditionalTask;
import me.aidanskye.submerged.game.task.utils.SubmergedTask;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;

public class JobTask implements SubmergedTask, ConditionalTask {
    public boolean fulfilled = false;

    @Override
    public boolean isFulfilled(PlayerEntity player) {
        return this.fulfilled;
    }

    @Override
    public Identifier getId() {
        return Submerged.id("job");
    }

    @Override
    public PlayerMoodComponent.Task getType() {
        return PlayerMoodComponent.Task.valueOf("SUBMERGED_JOB");
    }

    @Override
    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putInt("type", PlayerMoodComponent.Task.valueOf("SUBMERGED_JOB").ordinal());
        return nbt;
    }

    @Override
    public PlayerMoodComponent.TrainTask getDefaultState() {
        return new JobTask();
    }

    @Override
    public boolean canBeGenerated(PlayerEntity player) {
        return false;
    }
}
