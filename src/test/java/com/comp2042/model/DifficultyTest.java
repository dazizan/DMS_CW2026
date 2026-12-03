package com.comp2042.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Difficulty}: the settings button steps through the
 * levels with next() and shows each one's getLabel().
 */
class DifficultyTest {

    @ParameterizedTest(name = "{0} is followed by {1}")
    @CsvSource({"EASY, NORMAL", "NORMAL, HARD", "HARD, EASY"})
    void nextStepsThroughEveryLevelAndWrapsAround(Difficulty current, Difficulty expected) {
        assertEquals(expected, current.next());
    }

    @ParameterizedTest(name = "{0} is shown as {1}")
    @CsvSource({"EASY, Easy", "NORMAL, Normal", "HARD, Hard"})
    void labelIsWhatTheSettingsButtonShows(Difficulty difficulty, String label) {
        assertEquals(label, difficulty.getLabel());
    }
}