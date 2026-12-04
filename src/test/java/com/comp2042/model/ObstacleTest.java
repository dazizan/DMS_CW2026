package com.comp2042.model;

import com.comp2042.model.coin.Coin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Obstacle#newObstacles}: the count it returns
 * (PR #3) and where obstacles may go (regression tests for bug B2).
 */
class ObstacleTest {

    private static final int SIZE = 20;

    private Obstacle obstacle;
    private Snake snake;
    private Coin coin;

    @BeforeEach
    void setUp() {
        obstacle = new Obstacle(SIZE, SIZE);
        snake = new Snake(SIZE, SIZE, false, obstacle);
        coin = new Coin(SIZE, SIZE, snake, obstacle, new Random());
    }

    // ----- Normal cases -----

    @Test
    @DisplayName("PR #3: returns how many obstacles it added")
    void returnsNumberAdded() {
        assertEquals(10, obstacle.newObstacles(snake, coin, 10));
        assertEquals(10, obstacle.getObstacles().size());
    }

    @Test
    @DisplayName("Every obstacle is inside the grid")
    void allInsideGrid() {
        obstacle.newObstacles(snake, coin, 30);
        for (Point p : obstacle.getObstacles()) {
            assertTrue(p.x >= 0 && p.x < SIZE && p.y >= 0 && p.y < SIZE, "outside the grid: " + p);
        }
    }

    // ----- Edge cases (B2) -----

    @Test
    @DisplayName("B2: no duplicates, even across two silver coins")
    void noDuplicates() {
        obstacle.newObstacles(snake, coin, 25);
        obstacle.newObstacles(snake, coin, 25);
        List<Point> all = obstacle.getObstacles();
        assertEquals(50, all.size());
        assertEquals(all.size(), new HashSet<>(all).size());
    }

    @Test
    @DisplayName("B2: never on the snake, the coin, or within 2 cells of the head")
    void avoidsSnakeCoinAndSafeZone() {
        obstacle.newObstacles(snake, coin, 50);
        for (Point p : obstacle.getObstacles()) {
            assertFalse(snake.getBody().contains(p), "on the body: " + p);
            assertNotEquals(coin.getPos(), p);
            assertTrue(p.distance(snake.getHead()) >= 3, "too close to the head: " + p);
        }
    }

    @Test
    @DisplayName("Adds nothing once there are more than 50 obstacles")
    void stopsAfterFifty() {
        obstacle.newObstacles(snake, coin, 51);
        assertEquals(0, obstacle.newObstacles(snake, coin, 5));
        assertEquals(51, obstacle.getObstacles().size());
    }

    @Test
    @DisplayName("The obstacle list can't be changed from outside")
    void obstacleListIsReadOnly() {
        assertThrows(UnsupportedOperationException.class,
                () -> obstacle.getObstacles().add(new Point(0, 0)));
    }

    // ----- Walls (A2) -----

    @Test
    @DisplayName("A2: walls are blocked cells and stay after a reset")
    void wallsStayAfterReset() {
        List<Point> walls = List.of(new Point(0, 0), new Point(1, 0));
        obstacle.setWalls(walls);
        obstacle.newObstacles(snake, coin, 5);

        obstacle.reset();

        assertEquals(walls, obstacle.getObstacles());
    }

    @Test
    @DisplayName("A2: silver coin obstacles avoid walls, and walls don't count towards the 50 limit")
    void newObstaclesAvoidWalls() {
        List<Point> border = new ArrayList<>();
        for (int i = 0; i < SIZE; i++) {
            border.add(new Point(i, 0));
            border.add(new Point(i, SIZE - 1));
        }
        for (int j = 1; j < SIZE - 1; j++) {
            border.add(new Point(0, j));
            border.add(new Point(SIZE - 1, j));
        }
        obstacle.setWalls(border);                                   // 76 walls

        assertEquals(10, obstacle.newObstacles(snake, coin, 10));
        List<Point> all = obstacle.getObstacles();
        assertEquals(86, all.size());
        assertEquals(86, new HashSet<>(all).size());                 // none on a wall
    }

    @Test
    @DisplayName("A2: only obstacles from a silver coin count as added, not walls")
    void wallsAreNotAddedObstacles() {
        obstacle.setWalls(List.of(new Point(0, 0)));
        assertFalse(obstacle.hasAddedObstacles());
        obstacle.newObstacles(snake, coin, 1);
        assertTrue(obstacle.hasAddedObstacles());
    }

    // ----- Error cases -----

    @Test
    @Timeout(value = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    @DisplayName("Asked for more than fit: adds what fits, returns that number, doesn't hang")
    void nearlyFullBoardReturnsFewer() {
        Obstacle small = new Obstacle(7, 7);
        Snake smallSnake = new Snake(7, 7, false, small);
        Coin smallCoin = new Coin(7, 7, smallSnake, small, new Random());

        int added = small.newObstacles(smallSnake, smallCoin, 100);

        assertTrue(added > 0 && added < 100, "added " + added);
        assertEquals(added, small.getObstacles().size());
    }
}