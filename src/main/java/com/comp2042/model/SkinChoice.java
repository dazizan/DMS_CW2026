package com.comp2042.model;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * The skin the player picked on the Skins screen,
 * kept in a small properties file so it is still picked next time the game opens.
 * Only an unlocked skin can be picked.
 * A missing or damaged file, or a saved skin that is locked again because the high scores were reset, gives the green snake
 */
public class SkinChoice {

    private static final String FILE_NAME = ".dms-snake-skin.properties";
    private static final String KEY = "skin";

    private final Path file;
    private final HighScoreStore scores;
    private Skin skin = Skin.GREEN;

    /**
     * Opens the choice saved in the user's home folder, next to the high scores.
     *
     * @param scores the best scores that decide which skins are unlocked
     * @return the choice, holding any skin saved earlier
     */
    public static SkinChoice inHomeFolder(HighScoreStore scores) {
        return new SkinChoice(Path.of(System.getProperty("user.home"), FILE_NAME), scores);
    }

    /**
     * Opens the choice kept in the given file and reads it if it exists.
     *
     * @param file   where the choice is saved. Tests pass a file in a temporary folder
     * @param scores the best scores that decide which skins are unlocked
     */
    public SkinChoice(Path file, HighScoreStore scores) {
        this.file = file;
        this.scores = scores;
        load();
    }

    /**
     * {@return the picked skin, or green if it is locked}
     */
    public Skin get() {
        return skin.isUnlocked(scores) ? skin : Skin.GREEN;
    }

    /**
     * Picks a skin and saves the choice.
     * A locked skin is refused
     *
     * @param chosen the skin to use from the next game on
     * @return true if it was picked, false if it is locked
     */
    public boolean select(Skin chosen) {
        if (!chosen.isUnlocked(scores)) {
            return false;
        }
        skin = chosen;
        save();
        return true;
    }

    // No file means nothing picked yet. A name that isn't a skin is ignored
    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        Properties saved = new Properties();
        try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            saved.load(in);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Skin not read from " + file + ": " + e.getMessage());
            return;
        }
        String name = saved.getProperty(KEY);
        if (name == null) {
            return;
        }
        try {
            skin = Skin.valueOf(name.trim());
        } catch (IllegalArgumentException e) {
            System.err.println("Ignoring skin " + name);
        }
    }

    // A failed save keeps the choice for this session only; the game carries on
    private void save() {
        Properties out = new Properties();
        out.setProperty(KEY, skin.name());
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            out.store(writer, "DMS Snake skin");
        } catch (IOException e) {
            System.err.println("Skin not saved to " + file + ": " + e.getMessage());
        }
    }
}