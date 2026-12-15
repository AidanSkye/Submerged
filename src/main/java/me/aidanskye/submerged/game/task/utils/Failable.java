package me.aidanskye.submerged.game.task.utils;

import net.minecraft.entity.player.PlayerEntity;

public interface Failable {
    boolean isFailed(PlayerEntity player);

    /**
     * This method is called when a player fails this task, but <b>before it is removed from their task list</b>.
     */
    default void onTaskFail(PlayerEntity player) {}

    /**
     * The amount of mood a player should lose when they fail this task.
     * @return The amount of mood a player should lose when this task is failed as a float between 0 and 1.
     * <p>By default, this is 0.</p>
     */
    default float getFailMoodLoss(PlayerEntity player) {
        return 0;
    }
}
