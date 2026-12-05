package com.comp2042.model;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;

/**
 * The best score for each difficulty, kept in a small properties file so it survives closing the game.
 * A missing or damaged file never stops the game: any score that can't be read starts at 0
 */
public class HighScoreStore {

    private static final String FILE_NAME = ".dms-snake-highscores.properties";

    private final Path file;
    private final Map<Difficulty, Integer> best = new EnumMap<>(Difficulty.class);

    /**
     * Opens the store in the user's home folder.
     * For example, /Users/name/.dms-snake-highscores.properties.
     *
     * @return the store, holding any scores saved earlier
     */
    public static HighScoreStore inHomeFolder() {
        return new HighScoreStore(Path.of(System.getProperty("user.home"), FILE_NAME));
    }

    /**
     * Opens the store kept in the given file and reads it if it exists.
     *
     * @param file where the scores are saved. Tests pass a file in a temporary folder
     */
    public HighScoreStore(Path file) {
        this.file = file;
        load();
    }

    /**
     * {@return the best score for a difficulty, or 0 if none has been saved}
     *
     * @param difficulty the difficulty to look up
     */
    public int getBest(Difficulty difficulty) {
        return best.getOrDefault(difficulty, 0);
    }

    /**
     * Records a finished game's score.
     * If it beats the best for its difficulty it becomes the new best and the file is saved
     *
     * @param difficulty the difficulty the game was played on
     * @param points     the game's final score
     * @return true if this is a new best
     */
    public boolean submit(Difficulty difficulty, int points) {
        if (points <= getBest(difficulty)) {
            return false;
        }
        best.put(difficulty, points);
        save();
        return true;
    }

    // No file means a first run. A damaged file is read as far as it can be
    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        Properties saved = new Properties();
        try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            saved.load(in);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("High scores not read from " + file + ": " + e.getMessage());
            return;
        }
        for (Difficulty difficulty : Difficulty.values()) {
            String value = saved.getProperty(difficulty.name());
            if (value == null) {
                continue;
            }
            try {
                int score = Integer.parseInt(value.trim());
                if (score > 0) {
                    best.put(difficulty, score);
                }
            } catch (NumberFormatException e) {
                System.err.println("Ignoring high score " + difficulty.name() + "=" + value);
            }
        }
    }

    // A failed save loses only this score; the game carries on
    private void save() {
        Properties out = new Properties();
        best.forEach((difficulty, score) -> out.setProperty(difficulty.name(), Integer.toString(score)));
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            out.store(writer, "DMS Snake high scores");
        } catch (IOException e) {
            System.err.println("High scores not saved to " + file + ": " + e.getMessage());
        }
    }
}