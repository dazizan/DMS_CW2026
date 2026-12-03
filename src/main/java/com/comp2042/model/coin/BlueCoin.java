package com.comp2042.model.coin;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.GameContext;

import java.util.Random;

/**
 * Blue coin: worth 5 points, and lets the snake pass through walls until it eats the next coin
 */
public class BlueCoin extends Coin {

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
     * Scores 5 points and lets the snake pass through walls until the next coin
     */
    @Override
    public void applyEffect(GameContext ctx) {
        super.applyEffect(ctx);
        ctx.snake().ignoreBorders(true);
    }

    @Override
    public String getSpriteName() {
        return "bluecoin.png";
    }
}
