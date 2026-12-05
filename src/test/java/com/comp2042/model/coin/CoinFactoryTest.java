package com.comp2042.model.coin;

import com.comp2042.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.awt.Point;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link CoinFactory} (which coin comes next) and for where
 * {@link Coin} places itself.
 */
class CoinFactoryTest {

    private static final int SIZE = 20;

    private Obstacle obstacle;
    private Snake snake;

    @BeforeEach
    void setUp() {
        obstacle = new Obstacle(SIZE, SIZE);
        snake = new Snake(SIZE, SIZE, false, obstacle);
    }

    // A Random that always "rolls" the same number, so the test decides
    // which coin the factory picks
    private static Random fixedRoll(int value) {
        return new Random() {
            @Override
            public int nextInt(int bound) {
                return value % bound;
            }
        };
    }

    private Coin createWithRoll(int roll, boolean powerUps) {
        Game game = new Game(SIZE, SIZE, powerUps, Difficulty.NORMAL);
        return new CoinFactory(fixedRoll(roll)).create(game, snake, obstacle);
    }

    // ----- Normal cases -----

    @ParameterizedTest(name = "roll {0} gives a {1}")
    @CsvSource({"0, Coin", "1, GoldCoin", "2, RainbowCoin", "3, BlueCoin",
            "4, SilverCoin", "5, PoisonCoin", "11, Coin"})
    void rollPicksCoinType(int roll, String expectedClass) {
        assertEquals(expectedClass, createWithRoll(roll, true).getClass().getSimpleName());
    }

    @Test
    @DisplayName("Never placed on the snake or an obstacle")
    void placedOnlyOnFreeCell() {
        Obstacle strip = new Obstacle(4, 1);              // cells (0,0) to (3,0)
        Snake stripSnake = new Snake(4, 1, false, strip); // head (2,0), tail (3,0)
        strip.add(new Point(0, 0));                       // only (1,0) is left
        for (int i = 0; i < 20; i++) {
            Coin coin = new Coin(4, 1, stripSnake, strip, new Random());
            assertEquals(new Point(1, 0), coin.getPos());
        }
    }

    // ----- Edge cases -----

    @Test
    @DisplayName("No silver coin while obstacles are on the board")
    void noSilverWhileObstaclesExist() {
        obstacle.add(new Point(0, 0));
        assertEquals(Coin.class, createWithRoll(4, true).getClass());
    }

    @Test
    @DisplayName("A2: silver coins still appear on a level with walls")
    void silverOnWalledLevel() {
        obstacle.setWalls(List.of(new Point(0, 0)));
        assertEquals(SilverCoin.class, createWithRoll(4, true).getClass());
    }

    @ParameterizedTest(name = "power-ups off, roll {0}: red coin")
    @ValueSource(ints = {1, 2, 3, 4, 5})
    void powerUpsOffGivesOnlyRedCoins(int roll) {
        assertEquals(Coin.class, createWithRoll(roll, false).getClass());
    }

    // ----- Error cases -----

    @Test
    @Timeout(value = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    @DisplayName("A full board throws instead of looping forever")
    void fullBoardThrows() {
        Obstacle strip = new Obstacle(3, 1);
        Snake stripSnake = new Snake(3, 1, false, strip); // head (1,0), tail (2,0)
        strip.add(new Point(0, 0));                       // no free cell left
        assertThrows(IllegalStateException.class,
                () -> new Coin(3, 1, stripSnake, strip, new Random()));
    }
}