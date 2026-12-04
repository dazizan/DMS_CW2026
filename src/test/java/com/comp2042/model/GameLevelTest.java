package com.comp2042.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the levels in {@link Game}: finishing a level, moving on,
 * winning on the last one, and restarting from level 1.
 */
class GameLevelTest {

    private static final int SIZE = 20;
    private static final Level OPEN = new Level("Open", 2, List.of());
    private static final Level BOX = new Level("Box", 3,
            List.of(new Point(0, 0), new Point(1, 0), new Point(2, 0)));

    private Game game;

    @BeforeEach
    void setUp() {
        game = new Game(SIZE, SIZE, true, Difficulty.NORMAL, List.of(OPEN, BOX));
    }

    private void eat(int coins) {
        for (int i = 0; i < coins; i++) {
            game.incScore();
        }
    }

    // ----- Normal cases -----

    @Test
    @DisplayName("A new game starts on level 1")
    void startsOnLevelOne() {
        assertAll(
                () -> assertEquals(1, game.getLevelNumber()),
                () -> assertEquals("Open", game.getLevelName()),
                () -> assertEquals(2, game.getLevelTarget()),
                () -> assertTrue(game.getWalls().isEmpty()));
    }

    @Test
    @DisplayName("A level is finished at its target, which is not a win if more levels follow")
    void levelCompleteAtTarget() {
        eat(1);
        assertFalse(game.isLevelComplete());
        eat(1);
        assertTrue(game.isLevelComplete());
        assertFalse(game.gameWon());
    }

    @Test
    @DisplayName("The next level keeps the points and starts the coin count again")
    void nextLevelKeepsPoints() {
        game.addPoints(10);
        eat(2);

        game.nextLevel();

        assertAll(
                () -> assertEquals(2, game.getLevelNumber()),
                () -> assertEquals(0, game.getCoinsEaten()),
                () -> assertEquals(10, game.getScorePoints()),
                () -> assertEquals(3, game.getWalls().size()));
    }

    // ----- Edge cases -----

    @Test
    @DisplayName("Reaching the last level's target wins the game")
    void lastLevelTargetWins() {
        game.nextLevel();
        eat(2);
        assertFalse(game.gameWon());
        eat(1);
        assertTrue(game.gameWon());
    }

    @Test
    @DisplayName("Walls are left out of the board-full target")
    void maxScoreLeavesOutWalls() {
        game.nextLevel();
        assertEquals(SIZE * SIZE - 2 - 3, game.getMaxScore());
    }

    @Test
    @DisplayName("A restart goes back to level 1 with no points")
    void resetGoesBackToLevelOne() {
        game.nextLevel();
        game.addPoints(20);

        game.resetScore();

        assertAll(
                () -> assertEquals(1, game.getLevelNumber()),
                () -> assertEquals(0, game.getScorePoints()),
                () -> assertEquals(SIZE * SIZE - 2, game.getMaxScore()));
    }

    // ----- Error cases -----

    @Test
    @DisplayName("There is no level after the last one")
    void nextLevelOnLastLevelThrows() {
        game.nextLevel();
        assertThrows(IllegalStateException.class, game::nextLevel);
    }

    @Test
    @DisplayName("Without levels a game is never level-complete and is won by filling the board")
    void noLevelsKeepsTheOldRule() {
        Game classic = new Game(3, 3, true, Difficulty.NORMAL);   // 7 coins fill the board
        for (int i = 0; i < 6; i++) {
            classic.incScore();
        }
        assertFalse(classic.isLevelComplete());
        assertFalse(classic.gameWon());
        classic.incScore();
        assertTrue(classic.gameWon());
    }
}