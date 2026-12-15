package me.aidanskye.submerged.game.task.utils;

import dev.doctor4t.wathe.Wathe;
import dev.doctor4t.wathe.cca.PlayerMoodComponent;
import dev.doctor4t.wathe.game.GameConstants;
import me.aidanskye.submerged.Submerged;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public class TaskUtils {

    //ig this is the one thing that Greyifier can't do, turn 3+ instances of the same exact code into one method, wow! Amazing right?
    public static String getTaskCompletionMessage(PlayerMoodComponent.Task task) {
        return Text.translatable("task."+task.setFunction.apply(new NbtCompound()).getName()+".completed").getString();
    }

    @Nullable
    public static PlayerMoodComponent.TrainTask getDefaultTaskState(PlayerMoodComponent.Task task) {
        PlayerMoodComponent.TrainTask trainTask = task.setFunction.apply(new NbtCompound());
        if (trainTask instanceof SubmergedTask submergedTask) {
            return submergedTask.getDefaultState();
        }
        return switch (task.name()) {
            case "SLEEP" -> new PlayerMoodComponent.SleepTask(GameConstants.SLEEP_TASK_DURATION);
            case "OUTSIDE" -> new PlayerMoodComponent.OutsideTask(GameConstants.OUTSIDE_TASK_DURATION);
            case "EAT" -> new PlayerMoodComponent.EatTask();
            case "DRINK" -> new PlayerMoodComponent.DrinkTask();
            default -> {
                Submerged.LOGGER.error("Attempted to get default task state for unregistered task {}", task.name());
                yield null;
            }
        };
    }

    @Nullable
    public static Identifier getTaskId(PlayerMoodComponent.Task task) {
        PlayerMoodComponent.TrainTask trainTask = getDefaultTaskState(task);
        if (trainTask == null) return null;

        if (trainTask instanceof SubmergedTask submergedTask) {
            return submergedTask.getId();
        }
        return Wathe.id(trainTask.getName());
    }

    @Nullable
    public static PlayerMoodComponent.TrainTask getTaskFromId(Identifier id) {
        for (PlayerMoodComponent.Task task : PlayerMoodComponent.Task.values()) {
            PlayerMoodComponent.TrainTask trainTask = getDefaultTaskState(task);
            if (trainTask == null) return null;

            if (trainTask instanceof SubmergedTask submergedTask) {
                if (id.equals(submergedTask.getId())) return submergedTask;
                continue;
            }

            if (id.equals(Wathe.id(trainTask.getName()))) {
                return trainTask;
            }
        }
        return null;
    }
}
