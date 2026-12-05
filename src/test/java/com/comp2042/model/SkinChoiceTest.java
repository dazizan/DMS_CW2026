package com.comp2042.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link SkinChoice}.
 * Each test gets its own temporary folder, so the real files in the home folder are never touched
 */
class SkinChoiceTest {

    @TempDir
    Path folder;

    private Path file;
    private HighScoreStore scores;

    @BeforeEach
    void setUp() {
        file = folder.resolve("skin.properties");
        scores = new HighScoreStore(folder.resolve("scores.properties"));
    }

    // ----- Normal cases -----

    @Test
    @DisplayName("A picked skin is still picked when the game opens again")
    void pickThenReopen() {
        scores.submit(Difficulty.NORMAL, 160);

        assertTrue(new SkinChoice(file, scores).select(Skin.PURPLE));

        assertEquals(Skin.PURPLE, new SkinChoice(file, scores).get());
    }

    // ----- Edge cases -----

    @Test
    @DisplayName("First run with no file: green, and no file is made yet")
    void firstRunIsGreen() {
        assertEquals(Skin.GREEN, new SkinChoice(file, scores).get());
        assertFalse(Files.exists(file));
    }

    @Test
    @DisplayName("A locked skin is refused and the choice stays as it was")
    void lockedSkinIsRefused() {
        scores.submit(Difficulty.NORMAL, 160);
        SkinChoice choice = new SkinChoice(file, scores);
        choice.select(Skin.PURPLE);

        assertFalse(choice.select(Skin.GOLD));

        assertEquals(Skin.PURPLE, choice.get());
        assertEquals(Skin.PURPLE, new SkinChoice(file, scores).get());
    }

    @Test
    @DisplayName("A saved skin that is locked again, after the high scores were reset, gives green")
    void lockedAgainGivesGreen() {
        scores.submit(Difficulty.HARD, 250);
        new SkinChoice(file, scores).select(Skin.GOLD);

        HighScoreStore reset = new HighScoreStore(folder.resolve("new-scores.properties"));

        assertEquals(Skin.GREEN, new SkinChoice(file, reset).get());
    }

    // ----- Error cases -----

    @Test
    @DisplayName("A saved name that isn't a skin gives green")
    void unknownNameGivesGreen() throws IOException {
        Files.writeString(file, "skin=PINK\n");

        assertEquals(Skin.GREEN, new SkinChoice(file, scores).get());
    }

    @Test
    @DisplayName("If the file can't be written, the pick still holds until the game closes")
    void failedSaveDoesNotCrash() {
        scores.submit(Difficulty.NORMAL, 100);
        SkinChoice choice = new SkinChoice(folder, scores);   // a folder, not a file

        assertTrue(assertDoesNotThrow(() -> choice.select(Skin.BLUE)));
        assertEquals(Skin.BLUE, choice.get());
    }
}