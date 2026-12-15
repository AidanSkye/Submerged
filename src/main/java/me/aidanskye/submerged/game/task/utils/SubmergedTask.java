package me.aidanskye.submerged.game.task.utils;

import dev.doctor4t.wathe.cca.PlayerMoodComponent;
import dev.doctor4t.wathe.game.GameConstants;
import me.aidanskye.submerged.command.sub.TaskSubCommand;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;

public interface SubmergedTask extends PlayerMoodComponent.TrainTask {

    /**
     * @return the default TrainTask object used in certain checks and when this task is given to a player.
     * <p>Almost every time this will just be a new instance of this task.</p>
     */
    PlayerMoodComponent.TrainTask getDefaultState();

    Identifier getId();

    default String getName() {
        return getId().getPath();
    }

    /**
     * This method is called right after this task is added to a player's task list.
     * <p>This method is also called whenever this task is added to a player by the {@link TaskSubCommand}<br>
     * see {@link TaskSubCommand#addTask} or {@link TaskSubCommand#setTask} for more info.</p>
     */
    default void onTaskGenerated(PlayerEntity player) {}

    /**
     * This method is called when a player completes this task, but <b>before it is removed from their task list</b>.
     * <p>This method is also called whenever this task is removed from a player by the {@link TaskSubCommand}<br>
     * see {@link TaskSubCommand#setTask} or {@link TaskSubCommand#clearTasks} for more info.</p>
     */
    default void onTaskFulfill(PlayerEntity player) {}

    /**
     * The amount of mood this task should drain from players per tick while they have this task.
     * <p>By default, this method returns {@link GameConstants#MOOD_DRAIN}</p>
     * <p>Remember that a player's mood is a float between 0 and 1</p>
     * <p>Be careful as <b>this method is called on the client and server side</b>.</p>
     * @return The amount of mood this task drains per tick as a float between 0 and 1.
     */
    default float getMoodDrain(PlayerEntity player) {
        return GameConstants.MOOD_DRAIN;
    }

    /**
     * The amount of mood a player should gain from completing this task.
     * <p>By default, this method returns {@link GameConstants#MOOD_GAIN}</p>
     * <p>Remember that a player's mood is a float between 0 and 1</p>
     * @return The amount of mood a player should gain upon completing this task as a float between 0 and 1.
     */
    default float getMoodGain(PlayerEntity player) {
        return GameConstants.MOOD_GAIN;
    }
}
