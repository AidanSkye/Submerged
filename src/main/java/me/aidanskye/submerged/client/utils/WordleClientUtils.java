package me.aidanskye.submerged.client.utils;

import me.aidanskye.submerged.client.gui.screen.ingame.WordleScreen;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

//Apparently I don't know how @Environment works, so I need this class to stop the server from crashing
@Environment(EnvType.CLIENT)
public class WordleClientUtils {

    public static void closeScreen() {
        MinecraftClient.getInstance().send(() -> MinecraftClient.getInstance().setScreen(null));
    }

    public static void openWordleScreen() {
        if (MinecraftClient.getInstance().currentScreen == null) {
            MinecraftClient.getInstance().send(() -> MinecraftClient.getInstance().setScreen(new WordleScreen()));
        }
    }

    public static void playInvalidGuessAnimation() {
        if (MinecraftClient.getInstance().currentScreen instanceof WordleScreen wordleScreen) {
            wordleScreen.invalidGuess();
        }
    }

    public static void playGuessAnimation() {
        if (MinecraftClient.getInstance().currentScreen instanceof WordleScreen wordleScreen) {
            wordleScreen.playGuessAnimation();
        }
    }
}
