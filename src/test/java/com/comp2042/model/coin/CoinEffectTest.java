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

import java.awt.Point;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for each coin's {@code applyEffect}: what eating it changes.
 */
class CoinEffectTest {

    private static final int SIZE = 20;

    private Game game;
    private Obstacle obstacle;
    private Snake snake;
    private GameContext ctx;

    @BeforeEach
    void setUp() {
        game = new Game(SIZE, SIZE, true, Difficulty.NORMAL);
        obstacle = new Obstacle(SIZE, SIZE);
        snake = new Snake(SIZE, SIZE, false, obstacle);
        ctx = new GameContext(game, snake, obstacle, new Random(42));
    }

    @Test
    @DisplayName("Red coin: 5 points and nothing else")
    void redCoinOnlyScores() {
        new Coin(SIZE, SIZE, snake, obstacle, new Random()).applyEffect(ctx);
        assertEquals(5, game.getScorePoints());
        assertEquals(game.getSpeed(), game.getCurrentSpeed());
        assertTrue(obstacle.getObstacles().isEmpty());
    }

    @Test
    @DisplayName("Gold coin: 15 points")
    void goldCoinScoresFifteen() {
        new GoldCoin(SIZE, SIZE, snake, obstacle, new Random()).applyEffect(ctx);
        assertEquals(15, game.getScorePoints());
    }

    @Test
    @DisplayName("Rainbow coin: 5 extra moves per second")
    void rainbowCoinSpeedsUp() {
        new RainbowCoin(SIZE, SIZE, snake, obstacle, new Random()).applyEffect(ctx);
        assertEquals(game.getSpeed() + 5, game.getCurrentSpeed());
        assertEquals(5, game.getScorePoints());
    }

    @Test
    @DisplayName("Blue coin: the snake passes through walls")
    void blueCoinLetsSnakeWrap() {
        Obstacle small = new Obstacle(5, 5);
        Snake smallSnake = new Snake(5, 5, false, small);   // wrapping off
        new BlueCoin(5, 5, smallSnake, small, new Random())
                .applyEffect(new GameContext(game, smallSnake, small, new Random()));

        for (int i = 0; i < 3; i++) {
            smallSnake.move(Direction.LEFT);                // (1,2), (0,2), then wraps to (4,2)
        }
        assertFalse(smallSnake.getDead());
        assertEquals(new Point(4, 2), smallSnake.getHead());
    }

    @Test
    @DisplayName("B1: silver coin lowers the win target by exactly the obstacles it adds")
    void silverCoinLowersTargetByObstaclesAdded() {
        int before = game.getMaxScore();
        new SilverCoin(SIZE, SIZE, snake, obstacle, new Random()).applyEffect(ctx);

        int added = obstacle.getObstacles().size();
        assertTrue(added >= 3, "added " + added);
        assertEquals(before - added, game.getMaxScore());
    }
}