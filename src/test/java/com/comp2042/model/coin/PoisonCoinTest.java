package com.comp2042.model.coin;

import com.comp2042.model.Difficulty;
import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.GameContext;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link PoisonCoin}
 * The points and length it costs, that it doesn't count towards the level, and that it expires
 */
class PoisonCoinTest {

    // The snake starts with its head at (10, 10) and one body cell
    private static final int SIZE = 20;

    private Game game;
    private Obstacle obstacle;
    private Snake snake;
    private GameContext ctx;
    private PoisonCoin poison;

    @BeforeEach
    void setUp() {
        game = new Game(SIZE, SIZE, true, Difficulty.NORMAL);
        obstacle = new Obstacle(SIZE, SIZE);
        snake = new Snake(SIZE, SIZE, false, obstacle);
        ctx = new GameContext(game, snake, obstacle, new Random(1));
        poison = new PoisonCoin(SIZE, SIZE, snake, obstacle, new Random());
    }

    // Without ateCoin the tail is never trimmed, so each move adds a body cell
    private void grow(int cells) {
        for (int i = 0; i < cells; i++) {
            snake.move(Direction.UP);
        }
    }

    // ----- Normal cases -----

    @Test
    @DisplayName("Leaves the snake 2 cells shorter than before it ate")
    void leavesSnakeTwoShorter() {
        grow(5);
        int before = snake.getBody().size();

        snake.move(Direction.UP);                // the move that eats it keeps the tail
        poison.applyEffect(ctx);

        assertEquals(before - 2, snake.getBody().size());
    }

    @Test
    @DisplayName("Costs 10 points")
    void costsTenPoints() {
        game.addPoints(25);
        poison.applyEffect(ctx);
        assertEquals(15, game.getScorePoints());
    }

    @Test
    @DisplayName("Doesn't count towards the level's target, unlike a red coin")
    void doesNotCountTowardTarget() {
        assertFalse(poison.countsTowardTarget());
        assertTrue(new Coin(SIZE, SIZE, snake, obstacle, new Random()).countsTowardTarget());
    }

    // ----- Edge cases -----

    @Test
    @DisplayName("Never takes the score below 0")
    void scoreNeverBelowZero() {
        game.addPoints(4);
        poison.applyEffect(ctx);
        assertEquals(0, game.getScorePoints());
    }

    @Test
    @DisplayName("A two-cell snake keeps its head and one body cell")
    void shortSnakeKeepsOneBodyCell() {
        poison.applyEffect(ctx);
        assertEquals(1, snake.getBody().size());
    }

    @Test
    @DisplayName("Expires after 5 seconds on the board, not before")
    void expiresAfterFiveSeconds() {
        poison.age(4.9);
        assertFalse(poison.isExpired());
        poison.age(0.1);
        assertTrue(poison.isExpired());
    }

    // ----- Error cases -----

    @Test
    @DisplayName("A red coin never expires, however long it stays")
    void redCoinNeverExpires() {
        Coin red = new Coin(SIZE, SIZE, snake, obstacle, new Random());
        red.age(1000);
        assertFalse(red.isExpired());
    }

    @Test
    @DisplayName("Asked to cut more cells than it has, the snake cuts only what it can")
    void shrinkCutsOnlyWhatItCan() {
        grow(2);                                 // 3 body cells
        assertEquals(2, snake.shrink(10));
        assertEquals(1, snake.getBody().size());
    }
}