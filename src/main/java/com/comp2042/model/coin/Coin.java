package com.comp2042.model.coin;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.GameContext;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import java.util.Random;

/**
 * A plain red coin worth 5 points, and the base class of every power-up
 * coin. It is placed on a random cell clear of the snake and the obstacles;
 * subclasses change the points, the effect and the sprite
 */
public class Coin {
    private Point pos;

    /**
     * Places the coin on a random free cell
     *
     * @param x        grid width in cells
     * @param y        grid height in cells
     * @param snake    the coin is never placed on the snake
     * @param obstacle the coin is never placed on an obstacle
     * @param random   picks the cell; tests pass a seeded one
     * @throws IllegalStateException if no free cell is left
     */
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

    /**
     * {@return a copy of the coin's cell}
     */
    public Point getPos() {
        return new Point(pos);
    }

    /**
     * {@return points scored for eating this coin}
     */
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
     * Returns how long this coin's effect lasts.
     * A plain coin's effect is over once it is eaten, so it returns 0
     *
     * @return seconds the effect lasts, or 0 for no lasting effect
     */
    public double getDuration() {
        return 0;
    }

    /**
     * {@return the name shown in the countdown, e.g. "Speed"; empty for a coin with no lasting effect}
     */
    public String getEffectName() {
        return "";
    }

    /**
     * Undoes this coin's lasting effect when its time runs out or another power-up replaces it.
     * A plain coin has nothing to undo.
     *
     * @param ctx the game state the effect changed
     */
    public void endEffect(GameContext ctx) {
    }


    /**
     * {@return true if eating this coin counts towards the level's target}
     * Only the poison coin doesn't.
     */
    public boolean countsTowardTarget() {
        return true;
    }

    /**
     * Adds to the time this coin has been on the board.
     * Only coins that disappear by themselves, like the poison coin, keep track of it
     *
     * @param seconds time since the last tick
     */
    public void age(double seconds) {
    }

    /**
     * {@return true once this coin has been on the board too long and should be replaced}
     * Never for a plain coin.
     */
    public boolean isExpired() {
        return false;
    }

    /**
     * Names the sprite the view should draw for this coin
     *
     * @return file name of the sprite in the res folder
     */
    public String getSpriteName() {
        return "redcoin.png";
    }
}