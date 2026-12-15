package me.aidanskye.submerged.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.doctor4t.wathe.Wathe;
import dev.doctor4t.wathe.cca.PlayerMoodComponent;
import me.aidanskye.submerged.Submerged;
import me.aidanskye.submerged.game.task.utils.TaskUtils;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TaskArgumentType implements ArgumentType<Identifier> {
    private static final Collection<String> EXAMPLES = Stream.of(Wathe.id("eat"), Submerged.id("shower"), Submerged.id("swim"))
            .map(Object::toString)
            .collect(Collectors.toList());
    private static final DynamicCommandExceptionType INVALID_TASK_EXCEPTION = new DynamicCommandExceptionType(
            id -> Text.stringifiedTranslatable("submerged.argument.task.invalid", id)
    );

    public Identifier parse(StringReader stringReader) throws CommandSyntaxException {
        return Identifier.fromCommandInput(stringReader);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return context.getSource() instanceof CommandSource
                ? CommandSource.suggestIdentifiers(getTaskIds(), builder)
                : Suggestions.empty();
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public static TaskArgumentType task() {
        return new TaskArgumentType();
    }

    public static PlayerMoodComponent.TrainTask getTaskArgument(CommandContext<ServerCommandSource> context, String name) throws CommandSyntaxException {
        Identifier identifier = context.getArgument(name, Identifier.class);
        PlayerMoodComponent.TrainTask task = TaskUtils.getTaskFromId(identifier);
        if (task == null) {
            throw INVALID_TASK_EXCEPTION.create(identifier);
        } else {
            return task;
        }
    }

    private static List<Identifier> getTaskIds() {
        return Arrays.stream(PlayerMoodComponent.Task.values()).map(TaskUtils::getTaskId).toList();
    }
}
