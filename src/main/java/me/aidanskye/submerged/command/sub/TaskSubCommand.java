package me.aidanskye.submerged.command.sub;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.doctor4t.wathe.cca.PlayerMoodComponent;
import me.aidanskye.submerged.command.argument.TaskArgumentType;
import me.aidanskye.submerged.game.task.utils.SubmergedTask;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Collection;
import java.util.Map;

public class TaskSubCommand {
    public static LiteralArgumentBuilder<ServerCommandSource> getTree() {
        return CommandManager.literal("task")
                .then(CommandManager.literal("set")
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .then(CommandManager.argument("task", TaskArgumentType.task())
                                        .executes(
                                                ctx -> setTask(
                                                        ctx.getSource(),
                                                        EntityArgumentType.getPlayers(ctx, "targets"),
                                                        TaskArgumentType.getTaskArgument(ctx, "task")
                                                )
                                        )
                                )
                        )
                )
                .then(CommandManager.literal("add")
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .then(CommandManager.argument("task", TaskArgumentType.task())
                                        .executes(
                                                ctx -> addTask(
                                                        ctx.getSource(),
                                                        EntityArgumentType.getPlayers(ctx, "targets"),
                                                        TaskArgumentType.getTaskArgument(ctx, "task")
                                                )
                                        )
                                )
                        )
                )
                .then(CommandManager.literal("clear")
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .executes(
                                        ctx -> clearTasks(
                                                ctx.getSource(),
                                                EntityArgumentType.getPlayers(ctx, "targets")
                                        )
                                )
                        )
                );
    }

    public static int setTask(ServerCommandSource source, Collection<ServerPlayerEntity> targets, PlayerMoodComponent.TrainTask task) {
        for (ServerPlayerEntity target : targets) {
            PlayerMoodComponent mood = PlayerMoodComponent.KEY.get(target);
            for (Map.Entry<PlayerMoodComponent.Task, PlayerMoodComponent.TrainTask> entry : mood.tasks.entrySet()) {
                if (entry.getValue() instanceof SubmergedTask submergedTask) {
                    submergedTask.onTaskFulfill(source.getPlayer());
                }
            }
            mood.tasks.clear();
            mood.tasks.put(task.getType(), task);
            if (task instanceof SubmergedTask submergedTask) {
                submergedTask.onTaskGenerated(target);
            }
            mood.sync();
        }
        source.sendMessage(Text.literal("Set the task of "+targets.size()+" player"+ (targets.size() == 1 ? "" : "s") +" to "+task.getName()+"!"));
        return 1;
    }

    public static int addTask(ServerCommandSource source, Collection<ServerPlayerEntity> targets, PlayerMoodComponent.TrainTask task) {
        for (ServerPlayerEntity target : targets) {
            PlayerMoodComponent mood = PlayerMoodComponent.KEY.get(target);
            mood.tasks.put(task.getType(), task);
            if (task instanceof SubmergedTask submergedTask) {
                submergedTask.onTaskGenerated(target);
            }
            mood.sync();
        }
        source.sendMessage(Text.literal("Added "+task.getName()+" to the tasks of " +targets.size()+" player"+ (targets.size() == 1 ? "" : "s") +"!"));
        return 1;
    }

    public static int clearTasks(ServerCommandSource source, Collection<ServerPlayerEntity> targets) {
        for (ServerPlayerEntity target : targets) {
            PlayerMoodComponent mood = PlayerMoodComponent.KEY.get(target);
            for (Map.Entry<PlayerMoodComponent.Task, PlayerMoodComponent.TrainTask> entry : mood.tasks.entrySet()) {
                if (entry.getValue() instanceof SubmergedTask submergedTask) {
                    submergedTask.onTaskFulfill(source.getPlayer());
                }
            }
            mood.tasks.clear();
            mood.sync();
        }
        source.sendMessage(Text.literal("Cleared the tasks of " +targets.size()+" player"+ (targets.size() == 1 ? "" : "s") +"!"));
        return 1;
    }
}
