package com.comp2042.model;

import com.comp2042.model.coin.Coin;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * The blocked cells on the board, the level's walls, stay for the whole level.
 * The obstacles silver coins add in batches.
 * New obstacles never land on a wall, the snake, the coin, an existing obstacle, or within two cells of the snake's head.
 */
public class Obstacle {
    private final List<Point> walls = new ArrayList<>();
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
                boolean taken = walls.contains(p)
                        || obstacles.contains(p)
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
     * Places on obstacle on a chosen cell, as a silver coin would.
     * Tests use it
     *
     * @param cell the grid cell to block
     */
    public void add(Point cell) {
        if (!obstacles.contains(cell)) {
            obstacles.add(new Point(cell));
        }
    }

    /**
     * Replaces the walls with a level's walls.
     *
     * @param cells the level's wall cells; they are copied
     */
    public void setWalls(List<Point> cells) {
        walls.clear();
        for (Point cell : cells) {
            walls.add(new Point(cell));
        }
    }

    /**
     * {@return true if silver coins have added obstacles since the last reset; walls don't count}
     */
    public boolean hasAddedObstacles() {
        return !obstacles.isEmpty();
    }

    /**
     * Returns every blocked cell, walls first, as a read-only list.
     * Callers can look but not change it.
     * i.e. use {@link #setWalls}, {@link #add}, {@link #newObstacles} or {@link #reset}
     *
     * @return read-only list of the walls and the obstacles
     */
    public List<Point> getObstacles() {
        List<Point> all = new ArrayList<>(walls);
        all.addAll(obstacles);
        return Collections.unmodifiableList(all);
    }

    /**
     * Removes the obstacles silver coins added; the walls stay.
     * Used when a new round or level starts
     */
    public void reset() {
        obstacles.clear();
    }
}