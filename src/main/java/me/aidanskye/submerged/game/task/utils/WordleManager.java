package me.aidanskye.submerged.game.task.utils;

import com.google.common.io.Files;
import me.aidanskye.submerged.Submerged;
import net.fabricmc.loader.api.FabricLoader;
import org.apache.commons.io.IOUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.*;

public class WordleManager {
    public static Random random;
    public static Set<String> allowedGuesses = new HashSet<>();
    public static List<String> possibleSolutions = new ArrayList<>();

    private static final Path WORDLE_PATH = FabricLoader.getInstance().getConfigDir().resolve("submerged").resolve("wordle");
    private static final File WORDLE_FOLDER = WORDLE_PATH.toFile();
    private static final File ALLOWED_GUESSES_FILE = WORDLE_PATH.resolve("allowed_guesses.txt").toFile();
    private static final File POSSIBLE_SOLUTIONS_FILE = WORDLE_PATH.resolve("possible_solutions.txt").toFile();

    public static void initialize() {
        try {
            if (!WORDLE_FOLDER.exists()) {
                WORDLE_FOLDER.mkdirs();
            }
            if (!ALLOWED_GUESSES_FILE.exists()) {
                try (
                        InputStream stream = Submerged.class.getClassLoader().getResourceAsStream("wordle/allowed_guesses.txt");
                        OutputStream outputStream = new FileOutputStream(ALLOWED_GUESSES_FILE);
                ) {
                    if (stream == null) {
                        Submerged.LOGGER.error("There was an error creating default wordle configs! (InputStream = null)");
                        return;
                    }
                    IOUtils.copy(stream, outputStream);
                } catch (Exception e) {
                    Submerged.LOGGER.error("There was an error creating default wordle configs!");
                    Submerged.LOGGER.error(e.toString());
                }
            }
            if (!POSSIBLE_SOLUTIONS_FILE.exists()) {
                try (
                        InputStream stream = Submerged.class.getClassLoader().getResourceAsStream("wordle/possible_solutions.txt");
                        OutputStream outputStream = new FileOutputStream(POSSIBLE_SOLUTIONS_FILE);
                ) {
                    if (stream == null) {
                        Submerged.LOGGER.error("There was an error creating default wordle configs! (InputStream = null)");
                        return;
                    }
                    IOUtils.copy(stream, outputStream);
                } catch (Exception e) {
                    Submerged.LOGGER.error("There was an error creating default wordle configs!");
                    Submerged.LOGGER.error(e.toString());
                }
            }

            allowedGuesses = new HashSet<>(Files.readLines(ALLOWED_GUESSES_FILE, StandardCharsets.UTF_8));
            possibleSolutions = Files.readLines(POSSIBLE_SOLUTIONS_FILE, StandardCharsets.UTF_8);
            Submerged.LOGGER.info("Loaded {} possible wordle solutions and {} allowed guesses", possibleSolutions.size(), allowedGuesses.size());
            random = new Random();
        } catch (Exception e) {
            Submerged.LOGGER.error("There was an error loading wordle configs!");
            Submerged.LOGGER.error(e.toString());
        }
    }

    public static String generateSolution() {
        if (possibleSolutions == null || possibleSolutions.isEmpty()) {
            Submerged.LOGGER.error("Wordle possible solutions list is not set! Returned default value.");
            Submerged.LOGGER.error("Check config/submerged/possible_solutions.txt and then run /submerged debug reloadWordle");
            return "jimmy";
        }
        return possibleSolutions.get(random.nextInt(possibleSolutions.size()));
    }

    public static boolean isValidWord(String word) {
        if (word == null || word.length() != 5) return false;
        if (allowedGuesses == null || allowedGuesses.isEmpty()) {
            Submerged.LOGGER.error("Wordle allowed guesses list is not set!");
            Submerged.LOGGER.error("Check config/submerged/allowed_guesses.txt and then run /submerged debug reloadWordle");
            return false;
        }
        return allowedGuesses.contains(word);
    }
}
