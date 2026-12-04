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
 * Unit tests for {@link HighScoreStore}.
 * Each test gets its own empty temporary folder from JUnit.
 * This is so the real file in the home folder is never touched.
 */
class HighScoreStoreTest {

    @TempDir
    Path folder;

    private Path file;

    @BeforeEach
    void setUp() {
        file = folder.resolve("scores.properties");
    }

    // ----- Normal cases -----

    @Test
    @DisplayName("Scores saved by one store are read back by the next, per difficulty")
    void saveThenLoad() {
        HighScoreStore store = new HighScoreStore(file);
        assertTrue(store.submit(Difficulty.NORMAL, 120));
        assertTrue(store.submit(Difficulty.HARD, 40));

        HighScoreStore reopened = new HighScoreStore(file);

        assertAll(
                () -> assertEquals(120, reopened.getBest(Difficulty.NORMAL)),
                () -> assertEquals(40, reopened.getBest(Difficulty.HARD)),
                () -> assertEquals(0, reopened.getBest(Difficulty.EASY)));
    }

    @Test
    @DisplayName("A lower or equal score is not a new best and changes nothing")
    void lowerScoreIsNotABest() {
        HighScoreStore store = new HighScoreStore(file);
        store.submit(Difficulty.NORMAL, 120);

        assertFalse(store.submit(Difficulty.NORMAL, 80));
        assertFalse(store.submit(Difficulty.NORMAL, 120));
        assertEquals(120, new HighScoreStore(file).getBest(Difficulty.NORMAL));
    }

    // ----- Edge cases -----

    @Test
    @DisplayName("First run with no file: every best is 0 and no file is made yet")
    void firstRunNoFile() {
        HighScoreStore store = new HighScoreStore(file);

        for (Difficulty difficulty : Difficulty.values()) {
            assertEquals(0, store.getBest(difficulty));
        }
        assertFalse(Files.exists(file));
    }

    @Test
    @DisplayName("A game that scores 0 is not a best")
    void zeroIsNotABest() {
        assertFalse(new HighScoreStore(file).submit(Difficulty.EASY, 0));
        assertFalse(Files.exists(file));
    }

    // ----- Error cases -----

    @Test
    @DisplayName("Values that aren't scores fall back to 0; the good ones are kept")
    void corruptValuesFallBack() throws IOException {
        Files.writeString(file, "EASY=30\nNORMAL=lots\nHARD=-5\n");

        HighScoreStore store = new HighScoreStore(file);

        assertAll(
                () -> assertEquals(30, store.getBest(Difficulty.EASY)),
                () -> assertEquals(0, store.getBest(Difficulty.NORMAL)),
                () -> assertEquals(0, store.getBest(Difficulty.HARD)));
    }

    @Test
    @DisplayName("An unreadable file gives all 0, and the next best overwrites it")
    void unreadableFileFallsBack() throws IOException {
        Files.write(file, new byte[] {(byte) 0xC3, (byte) 0x28, (byte) 0xFF});   // not valid UTF-8

        HighScoreStore store = new HighScoreStore(file);
        assertEquals(0, store.getBest(Difficulty.NORMAL));

        assertTrue(store.submit(Difficulty.NORMAL, 50));
        assertEquals(50, new HighScoreStore(file).getBest(Difficulty.NORMAL));
    }

    @Test
    @DisplayName("If the file can't be written, the game carries on with the score in memory")
    void failedSaveDoesNotCrash() {
        HighScoreStore store = new HighScoreStore(folder);   // a folder, not a file

        assertTrue(assertDoesNotThrow(() -> store.submit(Difficulty.HARD, 70)));
        assertEquals(70, store.getBest(Difficulty.HARD));
    }
}