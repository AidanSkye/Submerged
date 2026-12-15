package me.aidanskye.submerged.game.task;

import dev.doctor4t.wathe.cca.PlayerMoodComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.game.GameFunctions;
import me.aidanskye.submerged.Submerged;
import me.aidanskye.submerged.cca.SubmergedPlayerWordleComponent;
import me.aidanskye.submerged.game.SubmergedConstants;
import me.aidanskye.submerged.game.task.utils.ConditionalTask;
import me.aidanskye.submerged.game.task.utils.Failable;
import me.aidanskye.submerged.game.task.utils.SubmergedTask;
import me.aidanskye.submerged.index.SubmergedItems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.predicate.item.ItemPredicate;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class WordleTask implements SubmergedTask, ConditionalTask, Failable {
    private static final Random RANDOM = new Random();

    private int graceTime;
    private int solveDelay;
    private int failDelay;
    public boolean fulfilled = false;
    public boolean failed = false;

    public WordleTask(int graceTime, int solveDelay, int failDelay) {
        this.graceTime = graceTime;
        this.solveDelay = solveDelay;
        this.failDelay = failDelay;
    }

    @Override
    public void tick(@NotNull PlayerEntity player) {
        if (graceTime-- > 0) {
            return;
        }

        SubmergedPlayerWordleComponent wordle = SubmergedPlayerWordleComponent.KEY.get(player);
        if (wordle.solved) {
            if (solveDelay-- > 0) {
                return;
            }
            this.fulfilled = true;
            return;
        }

        if (wordle.failed) {
            if (failDelay-- > 0) {
                return;
            }
            this.failed = true;
            return;
        }

        if (wordle.time <= 0) {
            this.failed = true;
        }
    }

    @Override
    public boolean isFulfilled(PlayerEntity player) {
        return fulfilled;
    }

    @Override
    public Identifier getId() {
        return Submerged.id("wordle");
    }

    @Override
    public PlayerMoodComponent.Task getType() {
        return PlayerMoodComponent.Task.valueOf("SUBMERGED_WORDLE");
    }

    @Override
    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putInt("type", PlayerMoodComponent.Task.valueOf("SUBMERGED_WORDLE").ordinal());
        nbt.putInt("graceTime", this.graceTime);
        nbt.putInt("solveDelay", this.solveDelay);
        nbt.putInt("failDelay", this.failDelay);
        return nbt;
    }

    @Override
    public PlayerMoodComponent.TrainTask getDefaultState() {
        return new WordleTask(SubmergedConstants.WORDLE_TASK_GRACETIME, SubmergedConstants.WORDLE_TASK_SOLVE_DELAY, SubmergedConstants.WORDLE_TASK_FAIL_DELAY);
    }

    @Override
    public boolean canBeGenerated(PlayerEntity player) {
        return RANDOM.nextFloat() < 0.04; //put dis in a config or smth idk me lazy
    }

    @Override
    public float getMoodDrain(PlayerEntity player) {
        return GameConstants.MOOD_DRAIN/2; //since this task can last 3 minutes, I decided it should not drain mood as much since the consequence of failing it is death anyways
    }

    @Override
    public float getFailMoodLoss(PlayerEntity player) {
        return 1f; //this is here in case I ever change the fail punishment from death to full sanity loss
    }

    @Override
    public boolean isFailed(PlayerEntity player) {
        return failed;
    }

    @Override
    public void onTaskGenerated(PlayerEntity player) {
        SubmergedPlayerWordleComponent.KEY.get(player).reset();
        player.giveItemStack(new ItemStack(SubmergedItems.WORDLE));
    }

    @Override
    public void onTaskFulfill(PlayerEntity player) {
        player.getInventory().remove(ItemPredicate.Builder.create().items(SubmergedItems.WORDLE).build(), -1, player.playerScreenHandler.getCraftingInput());
        player.currentScreenHandler.sendContentUpdates();
        player.playerScreenHandler.onContentChanged(player.getInventory());
        SubmergedPlayerWordleComponent.KEY.get(player).closeScreen();
    }

    @Override
    public void onTaskFail(PlayerEntity player) {
        player.getInventory().remove(ItemPredicate.Builder.create().items(SubmergedItems.WORDLE).build(), -1, player.playerScreenHandler.getCraftingInput());
        player.currentScreenHandler.sendContentUpdates();
        player.playerScreenHandler.onContentChanged(player.getInventory());
        SubmergedPlayerWordleComponent.KEY.get(player).closeScreen();
        GameFunctions.killPlayer(player, true, null, Submerged.SubmergedDeathReasons.WORDLE_FAIL);
    }
}
