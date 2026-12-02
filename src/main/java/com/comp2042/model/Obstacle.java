package com.comp2042.model;

import com.comp2042.model.coin.Coin;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

public class Obstacle {
    private ArrayList<Point> obstacles = new ArrayList<>();
    private int x;
    private int y;

    public Obstacle(int x, int y) {
       this.x = x;
       this.y = y;
    }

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

    public ArrayList<Point> getObstacles() {
        return obstacles;
    }

    public void reset() {
        obstacles.clear();
    }
}
