package me.aidanskye.submerged.game.task.utils;

import net.minecraft.entity.player.PlayerEntity;

public interface ConditionalTask {
    /**
     * Whether this task is allowed to be given to this player.
     * <p>If this task is map dependent, this method should return: {@snippet file=canBeGeneratedSnippet}</p>
     */
    boolean canBeGenerated(PlayerEntity player);
}
