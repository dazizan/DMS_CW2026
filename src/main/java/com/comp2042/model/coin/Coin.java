package com.comp2042.model.coin;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.GameContext;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import java.util.Random;

public class Coin {
    private Point pos;

    public Coin(int x, int y, Snake snake, Obstacle obstacle, Random random) {
        Point head = snake.getHead();
        List<Point> body = snake.getBody();
        List<Point> blocked = obstacle.getObstacles();
        List<Point> free = new ArrayList<>();
        for (int i = 0; i < x; i++) {
            for (int j=0; j < y; j++){
                Point p = new Point(i, j);
                if (!p.equals(head) && !body.contains(p) && !blocked.contains(p)){
                    free.add(p);
                }
            }
            }
        if (free.isEmpty()) {
            throw new IllegalStateException("No free cell left for a coin");
        }
        pos = free.get(random.nextInt(free.size()));
        }


    public Point getPos() {
        return new Point(pos);
    }

    public int getPoints() {
        int points = 5;
        return points;
    }

    /**
     * Applies what eating this coin does. A plain coin only scores its points.
     * Power-up coins override this to add their own effect
     *
     * @param ctx the game state the coin may change
     */
    public void applyEffect(GameContext ctx) {
        ctx.game().addPoints(getPoints());
    }

    /**
     * Names the sprite the view should draw for this coin.
     *
     * @return file name of the sprite in the res folder
     */
    public String getSpriteName() {
        return "redcoin.png";
    }
}