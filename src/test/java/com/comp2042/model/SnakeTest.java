package com.comp2042.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.awt.Point;
import java.util.List;
import static com.comp2042.model.Direction.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Snake}: moving, growing, wrapping and every way to die
 */
class SnakeTest {

    // On a 5 x 5 board the snake starts with its head at (2, 2) and its tail at (3, 2)
    private static final int SIZE = 5;

    private Obstacle obstacle;

    @BeforeEach
    void setUp() {
        obstacle = new Obstacle(SIZE, SIZE);
    }

    private Snake newSnake(boolean wrapAround) {
        return new Snake(SIZE, SIZE, wrapAround, obstacle);
    }

    // Without ateCoin the tail is never trimmed, so the snake grows on every
    // move. That is a quick way to make a long snake for the collision tests.
    private static void moveAll(Snake snake, Direction... moves) {
        for (Direction dir : moves) {
            snake.move(dir);
        }
    }

    // ----- Normal cases -----

    @ParameterizedTest(name = "{0} moves the head to ({1}, {2})")
    @CsvSource({"UP, 2, 1", "DOWN, 2, 3", "LEFT, 1, 2", "RIGHT, 3, 2"})
    void movesOneCellPerTick(Direction dir, int x, int y) {
        Snake snake = newSnake(false);
        snake.move(dir);
        assertEquals(new Point(x, y), snake.getHead());
        assertFalse(snake.getDead());
    }

    @Test
    @DisplayName("Grows by one on a coin and keeps its length otherwise")
    void growsOnlyOnCoin() {
        Snake snake = newSnake(false);
        snake.move(LEFT);                                   // head (1, 2)
        assertFalse(snake.ateCoin(new Point(4, 4)));        // missed: tail trimmed
        assertEquals(1, snake.getBody().size());

        snake.move(LEFT);                                   // head (0, 2)
        assertTrue(snake.ateCoin(new Point(0, 2)));         // eaten: tail kept
        assertEquals(2, snake.getBody().size());
    }

    // ----- Edge cases -----

    @ParameterizedTest(name = "wrapping {0} ends at ({1}, {2})")
    @CsvSource({"UP, 2, 4", "DOWN, 2, 0", "LEFT, 4, 2", "RIGHT, 0, 2"})
    void wrapsAtEveryEdge(Direction dir, int x, int y) {
        Snake snake = newSnake(true);
        moveAll(snake, dir, dir, dir);
        assertEquals(new Point(x, y), snake.getHead());
        assertFalse(snake.getDead());
    }

    @Test
    @DisplayName("May move into the cell its tail is leaving")
    void mayEnterOwnTailCell() {
        Snake snake = newSnake(false);
        moveAll(snake, LEFT, UP, RIGHT, RIGHT, DOWN);
        assertEquals(new Point(3, 2), snake.getHead());
        assertFalse(snake.getDead());
    }

    // ----- Error cases -----

    @Test
    @DisplayName("Dies at a wall when wrapping is off, and stays inside the grid")
    void diesAtWall() {
        Snake snake = newSnake(false);
        moveAll(snake, LEFT, LEFT, LEFT);
        assertTrue(snake.getDead());
        assertEquals(new Point(0, 2), snake.getHead());
    }

    @Test
    @DisplayName("Dies on an obstacle")
    void diesOnObstacle() {
        obstacle.add(new Point(1, 2));
        Snake snake = newSnake(false);
        snake.move(LEFT);
        assertTrue(snake.getDead());
        assertEquals(new Point(2, 2), snake.getHead());
    }

    @Test
    @DisplayName("B3: dies on an obstacle on the far side of a wrap")
    void diesOnObstacleAfterWrap() {
        obstacle.add(new Point(4, 2));
        Snake snake = newSnake(true);
        moveAll(snake, LEFT, LEFT, LEFT);
        assertTrue(snake.getDead());
        assertEquals(new Point(0, 2), snake.getHead());     // not left inside the obstacle
    }

    @Test
    @DisplayName("Dies when the head runs into its own body")
    void diesHittingItself() {
        Snake snake = newSnake(false);
        moveAll(snake, LEFT, LEFT, UP, RIGHT, DOWN);
        assertTrue(snake.getDead());
    }

    @Test
    @DisplayName("A wall crash leaves no body cell under the head")
    void wallCrashLeavesBody() {
        Snake snake = newSnake(false);
        moveAll(snake, LEFT, LEFT);                         // head (0, 2), against the wall
        List<Point> before = snake.getBody();
        snake.move(LEFT);
        assertTrue(snake.getDead());
        assertEquals(before, snake.getBody());
        assertFalse(snake.hitSelf());
    }

    @Test
    @DisplayName("An obstacle crash leaves no body cell under the head")
    void obstacleCrashLeavesBody() {
        obstacle.add(new Point(1, 2));
        Snake snake = newSnake(false);
        List<Point> before = snake.getBody();               // just the tail, (3, 2)
        snake.move(LEFT);
        assertTrue(snake.getDead());
        assertEquals(before, snake.getBody());
        assertFalse(snake.hitSelf());
    }

    @Test
    @DisplayName("Turning into an obstacle leaves the head facing the old way")
    void turnIntoObstacleKeepsDirection() {
        obstacle.add(new Point(1, 3));
        Snake snake = newSnake(false);
        snake.move(DOWN);                                   // head (2, 3), facing down
        snake.move(LEFT);                                   // into the obstacle
        assertTrue(snake.getDead());
        assertEquals(DOWN, snake.getDirection());
    }
}