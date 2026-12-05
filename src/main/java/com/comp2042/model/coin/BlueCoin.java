package com.comp2042.model.coin;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.GameContext;

import java.util.Random;

/**
 * Blue coin: worth 5 points, and lets the snake pass through the edges of the board for 5 seconds
 */
public class BlueCoin extends Coin {

    private static final double DURATION = 5;

    /**
     * Places a blue coin on a random free cell.
     *
     * @param x        grid width in cells
     * @param y        grid height in cells
     * @param snake    the coin is never placed on the snake
     * @param obstacle the coin is never placed on an obstacle
     * @param random   picks the cell
     */
    public BlueCoin(int x, int y, Snake snake, Obstacle obstacle, Random random)
    {
        super(x, y, snake, obstacle, random);
    }

    public int getPoints() {
        int points = 5;
        return points;
    }

    /**
     * Scores 5 points and lets the snake pass through the edges for 5 seconds
     */
    @Override
    public void applyEffect(GameContext ctx) {
        super.applyEffect(ctx);
        ctx.snake().ignoreBorders(true);
    }

    @Override
    public double getDuration() {
        return DURATION;
    }

    @Override
    public String getEffectName() {
        return "Wrap";
    }

    /**
     * Makes the edges of the board deadly again
     */
    @Override
    public void endEffect(GameContext ctx) {
        ctx.snake().ignoreBorders(false);
    }

    @Override
    public String getSpriteName() {
        return "bluecoin.png";
    }
}