package com.comp2042.model;

import com.comp2042.model.coin.BlueCoin;
import com.comp2042.model.coin.Coin;
import com.comp2042.model.coin.RainbowCoin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link PowerUpTimer}
 * Power-ups that last a set time, the countdown, and one power-up replacing another
 */
class PowerUpTimerTest {

    // On a 5 x 5 board the snake starts with its head at (2, 2), facing left
    private static final int SIZE = 5;

    private Game game;
    private Obstacle obstacle;
    private Snake snake;
    private GameContext ctx;
    private PowerUpTimer timer;

    @BeforeEach
    void setUp() {
        game = new Game(SIZE, SIZE, true, Difficulty.NORMAL);
        obstacle = new Obstacle(SIZE, SIZE);
        snake = new Snake(SIZE, SIZE, false, obstacle);
        ctx = new GameContext(game, snake, obstacle, new Random(1));
        timer = new PowerUpTimer();
    }

    // Eats a coin the way GameController does
    // Starts the timer, then apply the effect
    private void eat(Coin coin) {
        timer.start(coin, ctx);
        coin.applyEffect(ctx);
    }

    private Coin rainbow() {
        return new RainbowCoin(SIZE, SIZE, snake, obstacle, new Random());
    }

    private Coin blue() {
        return new BlueCoin(SIZE, SIZE, snake, obstacle, new Random());
    }

    // ----- Normal cases -----

    @Test
    @DisplayName("A rainbow coin's speed lasts 5 seconds, then ends by itself")
    void rainbowEndsAfterFiveSeconds() {
        eat(rainbow());

        assertFalse(timer.tick(4.9, ctx));
        assertEquals(game.getSpeed() + 5, game.getCurrentSpeed());

        assertTrue(timer.tick(0.1, ctx));
        assertEquals(game.getSpeed(), game.getCurrentSpeed());
        assertFalse(timer.isRunning());
    }

    @Test
    @DisplayName("The countdown shows the name and the seconds left, rounded up")
    void countdownRoundsUp() {
        eat(rainbow());
        assertEquals("Speed", timer.getName());
        assertEquals(5, timer.getSecondsLeft());

        timer.tick(0.5, ctx);
        assertEquals(5, timer.getSecondsLeft());                   // 4.5 s left shows as 5

        timer.tick(4.0, ctx);
        assertEquals(1, timer.getSecondsLeft());                   // 0.5 s left shows as 1
    }

    // ----- Edge cases -----

    @Test
    @DisplayName("A new power-up ends the old one and starts a full countdown")
    void newPowerUpReplacesOld() {
        eat(rainbow());
        timer.tick(3, ctx);

        eat(blue());

        assertAll(
                () -> assertEquals(game.getSpeed(), game.getCurrentSpeed()),   // rainbow's speed is gone
                () -> assertEquals("Wrap", timer.getName()),
                () -> assertEquals(5, timer.getSecondsLeft()));
    }

    @Test
    @DisplayName("When the blue coin's time runs out, the snake dies at the edge again")
    void blueEndsAndEdgesKillAgain() {
        eat(blue());
        timer.tick(5, ctx);

        snake.move(Direction.LEFT);                                 // (1, 2)
        snake.move(Direction.LEFT);                                 // (0, 2)
        snake.move(Direction.LEFT);                                 // the edge
        assertTrue(snake.getDead());
    }

    @Test
    @DisplayName("Coins with no lasting effect have no duration or name")
    void plainCoinsAreNotTimed() {
        Coin red = new Coin(SIZE, SIZE, snake, obstacle, new Random());
        assertEquals(0.0, red.getDuration());
        assertEquals("", red.getEffectName());
    }

    // ----- Error cases -----

    @Test
    @DisplayName("Ticking or stopping with no power-up running does nothing")
    void idleTimerDoesNothing() {
        assertFalse(timer.tick(1, ctx));
        assertDoesNotThrow(() -> timer.stop(ctx));
        assertAll(
                () -> assertFalse(timer.isRunning()),
                () -> assertEquals("", timer.getName()),
                () -> assertEquals(0, timer.getSecondsLeft()));
    }
}