package me.aidanskye.submerged.cca;

import me.aidanskye.submerged.Submerged;
import me.aidanskye.submerged.client.utils.WordleClientUtils;
import me.aidanskye.submerged.game.SubmergedConstants;
import me.aidanskye.submerged.game.task.utils.WordleManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.sync.C2SComponentPacketWriter;
import org.ladysnake.cca.api.v3.component.tick.CommonTickingComponent;
import org.ladysnake.cca.api.v3.entity.C2SSelfMessagingComponent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class SubmergedPlayerWordleComponent implements C2SSelfMessagingComponent, AutoSyncedComponent, CommonTickingComponent {
    public static final ComponentKey<SubmergedPlayerWordleComponent> KEY = ComponentRegistry.getOrCreate(Submerged.id("wordle"), SubmergedPlayerWordleComponent.class);
    public final PlayerEntity player;

    public String solution = "jimmy";
    public boolean solved = false;
    public boolean failed = false;

    public int time;
    private int currentGuess = 0;
    public String[] guesses = new String[6];
    public GuessType[][] guessTypes = new GuessType[6][5];

    public boolean isSpectatorGame = false;

    public SubmergedPlayerWordleComponent(PlayerEntity player) {
        this.player = player;
        this.time = 0;
    }

    public void sync() {
        KEY.sync(this.player);
    }
    public void fullSync() {
        KEY.sync(this.player, this::writeFullSyncPacket);
    }
    public void closeScreen() {
        KEY.sync(this.player, this::writeCloseScreenPacket);
    }
    public void openScreen() {
        KEY.sync(this.player, this::writeOpenScreenPacket);
    }

    public void reset() {
        solution = WordleManager.generateSolution();
        solved = false;
        failed = false;
        time = SubmergedConstants.WORDLE_TASK_DURATION;
        currentGuess = 0;
        guesses = new String[6];
        guessTypes = new GuessType[6][5];
        isSpectatorGame = false;
        fullSync();
    }

    public void resetSpectatorGame() {
        solution = WordleManager.generateSolution();
        solved = false;
        failed = false;
        time = 0;
        currentGuess = 0;
        guesses = new String[6];
        guessTypes = new GuessType[6][5];
        isSpectatorGame = true;
        fullSync();
    }

    @Override
    public void readFromNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        solution = tag.getString("solution");
        solved = tag.getBoolean("solved");
        failed = tag.getBoolean("failed");
        isSpectatorGame = tag.getBoolean("isSpectatorGame");
        time = tag.getInt("time");
        currentGuess = tag.getInt("currentGuess");
        guesses = tag.getString("guesses").split("/");
        guesses = getGuesses();
        for (int i = 0; i < 6; i++) {
            guessTypes[i] = readGuessTypesFromIntArry(tag.getIntArray("guessTypes"+i));
        }
    }

    @Override
    public void writeToNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        tag.putString("solution", solution);
        tag.putBoolean("solved", solved);
        tag.putBoolean("failed", failed);
        tag.putBoolean("isSpectatorGame", isSpectatorGame);
        tag.putInt("time", time);
        tag.putInt("currentGuess", currentGuess);
        tag.putString("guesses", String.join("/", getGuesses()));
        for (int i = 0; i < 6; i++) {
            tag.putIntArray("guessTypes"+i, getGuessTypesForGuess(i));
        }
    }

    @Override
    public void writeSyncPacket(RegistryByteBuf buf, ServerPlayerEntity player) {
        buf.writeVarInt(Action.SYNC.ordinal());
        buf.writeVarInt(time);
        buf.writeVarInt(currentGuess);
        buf.writeBoolean(solved);
        buf.writeBoolean(failed);
        buf.writeBoolean(isSpectatorGame);
    }

    public void writeFullSyncPacket(RegistryByteBuf buf, ServerPlayerEntity player) {
        buf.writeVarInt(Action.FULL_SYNC.ordinal());
        buf.writeString(String.join("/", getGuesses()));
        int[] combinedGuessTypes = new int[30]; //5x6
        for (int i = 0; i < 6; i++) {
            int[] types = getGuessTypesForGuess(i);
            for (int j = 0; j < 5; j++) {
                combinedGuessTypes[i*5+j] = types[j];
            }
        }
        buf.writeIntArray(combinedGuessTypes);
        buf.writeVarInt(time);
        buf.writeVarInt(currentGuess);
        buf.writeBoolean(solved);
        buf.writeBoolean(failed);
        buf.writeBoolean(isSpectatorGame);
    }

    public void writeInvalidGuessPacket(RegistryByteBuf buf, ServerPlayerEntity player) {
        buf.writeVarInt(Action.INVALID_GUESS.ordinal());
    }

    public void writeGuessPacket(RegistryByteBuf buf, ServerPlayerEntity player) {
        buf.writeVarInt(Action.GUESS.ordinal());
        buf.writeString(String.join("/", getGuesses()));
        int[] combinedGuessTypes = new int[30]; //5x6
        for (int i = 0; i < 6; i++) {
            int[] types = getGuessTypesForGuess(i);
            for (int j = 0; j < 5; j++) {
                combinedGuessTypes[i*5+j] = types[j];
            }
        }
        buf.writeIntArray(combinedGuessTypes);
        buf.writeVarInt(time);
        buf.writeVarInt(currentGuess);
        buf.writeBoolean(solved);
        buf.writeBoolean(failed);
        buf.writeBoolean(isSpectatorGame);
    }

    public void writeCloseScreenPacket(RegistryByteBuf buf, ServerPlayerEntity player) {
        buf.writeVarInt(Action.CLOSE_SCREEN.ordinal());
    }
    public void writeOpenScreenPacket(RegistryByteBuf buf, ServerPlayerEntity player) {
        buf.writeVarInt(Action.OPEN_SCREEN.ordinal());
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void applySyncPacket(RegistryByteBuf buf) {
        Action syncAction = Action.values()[buf.readVarInt()];
        if (syncAction == Action.GUESS || syncAction == Action.FULL_SYNC) {
            guesses = buf.readString().split("/");
            int[] combinedGuessTypeOrdinals = buf.readIntArray();
            for (int i = 0; i < 6; i++) {
                int[] row = Arrays.copyOfRange(combinedGuessTypeOrdinals, i*5, i*5+5);
                guessTypes[i] = readGuessTypesFromIntArry(row);
            }
        } else if (syncAction == Action.INVALID_GUESS) {
//            if (MinecraftClient.getInstance().currentScreen instanceof WordleScreen wordleScreen) {
//                wordleScreen.invalidGuess();
//            }
            WordleClientUtils.playInvalidGuessAnimation();
            return;
        } else if (syncAction == Action.CLOSE_SCREEN) {
//            MinecraftClient.getInstance().send(() -> MinecraftClient.getInstance().setScreen(null));
            WordleClientUtils.closeScreen();
            return;
        } else if (syncAction == Action.OPEN_SCREEN) {
//            if (MinecraftClient.getInstance().currentScreen == null) {
//                MinecraftClient.getInstance().send(() -> MinecraftClient.getInstance().setScreen(new WordleScreen()));
//            }
            WordleClientUtils.openWordleScreen();
            return;
        }
        time = buf.readVarInt();
        currentGuess = buf.readVarInt();
        solved = buf.readBoolean();
        failed = buf.readBoolean();
        isSpectatorGame = buf.readBoolean();
        if (syncAction == Action.GUESS) {
//            if (MinecraftClient.getInstance().currentScreen instanceof WordleScreen wordleScreen) {
//                wordleScreen.playGuessAnimation();
//            }
            WordleClientUtils.playGuessAnimation();
        }
    }

    @Environment(EnvType.CLIENT)
    public static void openScreenTest() {
        MinecraftClient.getInstance().player.sendMessage(Text.literal("hi"));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void sendC2SMessage(C2SComponentPacketWriter writer) {
        C2SSelfMessagingComponent.sendC2SMessage(KEY, writer);
    }

    @Environment(EnvType.CLIENT)
    public void sendC2SGuess(String guess) {
        sendC2SMessage(buf -> buf.writeString(guess));
    }

    @Override
    public void handleC2SMessage(RegistryByteBuf buf) {
        if (solved || failed) return;
        if (currentGuess >= 6) return;
        String guess = buf.readString();
        if (guess == null || guess.length() < 5 || !guess.matches("[A-Z]+")) {
            KEY.sync(player, this::writeInvalidGuessPacket);
            return;
        }
        guess = guess.toLowerCase();

        if (!WordleManager.isValidWord(guess)) {
            KEY.sync(player, this::writeInvalidGuessPacket);
            return;
        }

        guesses[currentGuess] = guess.toUpperCase();
        guessTypes[currentGuess] = processWordleGuess(guess, solution);
        currentGuess++;
        solved = guess.equals(solution);
        failed = !solved && currentGuess >= 6;
        KEY.sync(player, this::writeGuessPacket);
    }

    @Override
    public void tick() {
        if (isSpectatorGame) {
            if (currentGuess <= 0) { //time starts after first guess
                return;
            }
            if (solved || failed) return;
            if (time++ % 200 != 0) {
                return;
            }
            this.sync();
        } else {
            if (time <= 0 || solved || failed) return;
            if (time-- % 200 != 0) {
                return;
            }
            this.sync();
        }
    }

    @Override
    public boolean shouldSyncWith(ServerPlayerEntity player) {
        return player == this.player;
    }

    public GuessType[] processWordleGuess(String guess, String solution) {
        if (guess.length() < 5 || solution.length() < 5) {
            return null;
        }

        //the way I did this makes me feel stupid
        GuessType[] result = new GuessType[5];
        List<Character> tempSolution = charArrayToList(solution.toCharArray());

        for (int i = 0; i < 5; i++) {
            char guessChar = guess.charAt(i);
            if (tempSolution.get(i) == guessChar) {
                result[i] = GuessType.CORRECT;
                tempSolution.set(i, null);
            }
        }
        for (int i = 0; i < 5; i++) {
            if (result[i] != null) continue;
            char guessChar = guess.charAt(i);
            if (tempSolution.contains(guessChar)) {
                result[i] = GuessType.SEMI_CORRECT;
                tempSolution.set(tempSolution.indexOf(guessChar), null);
            } else {
                result[i] = GuessType.INCORRECT;
            }
        }
        return result;
    }

    public static List<Character> charArrayToList(char[] charArray) {
        ArrayList<Character> output = new ArrayList<>();
        for (char chr : charArray) {
            output.add(chr);
        }
        return output;
    }

    public int[] getGuessTypesForGuess(int guess) {
        if (guessTypes[guess] == null) {
            return new int[5];
        }
        int[] output = new int[5];
        for (int i = 0; i < 5; i++) {
            GuessType guessType = guessTypes[guess][i];
            if (guessType == null) {
                output[i] = GuessType.EMPTY.ordinal();
            } else {
                output[i] = guessType.ordinal();
            }
        }
        return output;
    }

    public static GuessType[] readGuessTypesFromIntArry(int[] types) {
        GuessType[] output = new GuessType[types.length];
        for (int i = 0; i < types.length; i++) {
            output[i] = GuessType.values()[types[i]];
        }
        return output;
    }

    @Nullable
    public static Integer findFirst(char[] list, char target) {
        for (int i = 0; i < list.length; i++) {
            char character = list[i];
            if (character == target) return i;
        }
        return null;
    }

    public String[] getGuesses() {
        String[] output = new String[6];
        for (int i = 0; i < guesses.length; i++) {
            String value = guesses[i];
            output[i] = Objects.requireNonNullElse(value, "");
        }
        return output;
    }

    public int getCurrentGuess() {
        return currentGuess;
    }

    public void setCurrentGuess(int currentGuess) {
        this.currentGuess = currentGuess;
    }

    public int getTime() {
        return this.time;
    }

    public void setTime(int time) {
        this.time = time;
        this.sync();
    }

    public enum GuessType {
        EMPTY,
        CORRECT,
        SEMI_CORRECT,
        INCORRECT;
    }

    public enum Action {
        SYNC,
        FULL_SYNC,
        INVALID_GUESS,
        GUESS,
        CLOSE_SCREEN,
        OPEN_SCREEN;
    }
}
