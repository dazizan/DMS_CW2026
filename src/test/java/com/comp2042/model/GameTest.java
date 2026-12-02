package com.comp2042.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Game}: scoring, the win check, difficulty settings
 * and the silver coin penalty (regression tests for bug B1).
 */
class GameTest {

    // 20 x 20 board = 400 cells, minus the 2 the snake starts on
    private static final int WIDTH = 20;
    private static final int HEIGHT = 20;
    private static final int FULL_MAX_SCORE = WIDTH * HEIGHT - 2;   // 398

    private Game game;

    @BeforeEach
    void setUp() {
        game = new Game(WIDTH, HEIGHT, true, 'N');
    }

    // ----- Normal cases -----

    @Test
    @DisplayName("A new game is won when every free cell is filled")
    void newGameMaxScoreIsCellsMinusStartingSnake() {
        assertEquals(FULL_MAX_SCORE, game.getMaxScore());
    }

    @Test
    @DisplayName("Points from coins add up")
    void addPointsAccumulates() {
        game.addPoints(5);
        game.addPoints(10);
        assertEquals(15, game.getScorePoints());
    }

    @ParameterizedTest(name = "difficulty {0}: speed {1}, wrap-around {2}")
    @CsvSource({"E, 8.5, true", "N, 8.5, false", "H, 13, false"})
    void difficultySetsSpeedAndBorders(char difficulty, double speed, boolean noBorder) {
        Game g = new Game(WIDTH, HEIGHT, true, difficulty);
        assertEquals(speed, g.getSpeed());
        assertEquals(noBorder, g.isNoBorder());
    }

    // ----- Edge cases -----

    @Test
    @DisplayName("Not won one coin short; won at exactly maxScore")
    void gameWonOnlyAtExactlyMaxScore() {
        Game small = new Game(3, 3, true, 'N');   // 9 cells - 2 = 7 to win
        for (int i = 0; i < 6; i++) {
            small.incScore();
        }
        assertFalse(small.gameWon());
        small.incScore();
        assertTrue(small.gameWon());
    }

    @Test
    @DisplayName("Multiplier is 20 up to 50 rows and 10 above")
    void multiplierBoundaryAt50Rows() {
        assertEquals(20.0, new Game(20, 50, true, 'N').getMultiplier());
        assertEquals(10.0, new Game(20, 51, true, 'N').getMultiplier());
    }

    // ----- Regression tests for B1 (silver coin penalty) -----

    @Test
    @DisplayName("B1: decMaxScore removes exactly the obstacles added")
    void decMaxScoreSubtractsExactCount() {
        game.decMaxScore(10);
        assertEquals(FULL_MAX_SCORE - 10, game.getMaxScore());   // 388; was 389 before the fix
    }

    @Test
    @DisplayName("B1: penalties from two silver coins add up")
    void decMaxScoreTwiceAddsUp() {
        game.decMaxScore(10);
        game.decMaxScore(5);
        assertEquals(FULL_MAX_SCORE - 15, game.getMaxScore());
    }

    @Test
    @DisplayName("B1: after a penalty the game is won at the lower target")
    void gameWonAtReducedTarget() {
        Game small = new Game(3, 3, true, 'N');   // 7 to win
        small.decMaxScore(2);                     // 2 obstacles -> 5 to win
        for (int i = 0; i < 5; i++) {
            small.incScore();
        }
        assertTrue(small.gameWon());
    }

    @Test
    @DisplayName("B1: a TAB restart clears points and undoes old penalties")
    void resetScoreRestoresMaxScore() {
        game.addPoints(50);
        game.decMaxScore(10);

        game.resetScore();

        assertAll(
                () -> assertEquals(FULL_MAX_SCORE, game.getMaxScore()),
                () -> assertEquals(0, game.getScorePoints()));
    }

    // ----- Error cases -----

    @Test
    @Disabled("Fails today: an unknown difficulty leaves speed at 0. Enable in R6 (Difficulty enum).")
    @DisplayName("An unknown difficulty is rejected")
    void unknownDifficultyIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Game(WIDTH, HEIGHT, true, 'X'));
    }
}