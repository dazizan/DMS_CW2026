package com.comp2042.model;

import com.comp2042.model.coin.Coin;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * The blocked cells on the board. Silver coins add them in batches; new
 * obstacles never land on the snake, the coin, an existing obstacle, or
 * within two cells of the snake's head.
 */
public class Obstacle {
    private final List<Point> obstacles = new ArrayList<>();
    private final int x;
    private final int y;

    /**
     * Creates an empty set of obstacles for a grid of the given size.
     *
     * @param x grid width in cells
     * @param y grid height in cells
     */
    public Obstacle(int x, int y) {
       this.x = x;
       this.y = y;
    }

    /**
     * Adds up to {@code amount} obstacles on random free cells. A cell is
     * free if it holds no obstacle, snake or coin and is at least 3 cells
     * from the head, so new obstacles never overlap or trap the snake (bug
     * B2). Adds nothing once there are more than 50.
     *
     * @param snake  the snake to keep clear of
     * @param coin   the coin to keep clear of
     * @param amount how many obstacles to try to add
     * @return the number actually added, which may be fewer (PR #3)
     */
    public int newObstacles(Snake snake, Coin coin, int amount) {
        if (obstacles.size() > 50) {
            return 0;
        }
        List<Point> body = snake.getBody();
        List<Point> free = new ArrayList<>();
        for (int i = 0; i < x; i++) {
            for (int j = 0; j < y; j++) {
                Point p = new Point(i, j);
                boolean taken = obstacles.contains(p)
                || coin.getPos().equals(p)
                        || body.contains(p)
                        || snake.getHead().equals(p);
                boolean nearHead = p.distance(snake.getHead()) < 3;
                if (!taken && !nearHead) {
                    free.add(p);
                }
            }
        }
        Collections.shuffle(free);
        int added = Math.min(amount, free.size());
        obstacles.addAll(free.subList(0, added));
        return added;
    }

    /**
     * Places one obstacle on a chosen cell. Tests use it now; level layouts can use it later.
     *
     * @param cell the grid cell to block
     */
    public void add(Point cell) {
        if (!obstacles.contains(cell)) {
            obstacles.add(new Point(cell));
        }
    }

/**
 *  Returns the obstacles as read-only view
 *  Callers can look but not change the list i.e. use {@link #add}, {@link #newObstacles} or {@link #reset}
 *
 * @return read-only list of blocked cells
 */
public List<Point> getObstacles() {
    return Collections.unmodifiableList(obstacles);
}

    /**
     * Removes every obstacle, used when a new round starts.
     */
    public void reset() {
        obstacles.clear();
    }
}
