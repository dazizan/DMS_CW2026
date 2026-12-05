package com.comp2042.model.coin;

import com.comp2042.model.GameContext;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import java.util.Random;

/**
 * Rainbow coin: worth 5 points, and makes the snake 5 moves a second faster until it eats the next coin
 */
public class RainbowCoin extends Coin {

    private static final double SPEED_BONUS = 5;
    private static final double DURATION = 5;

    /**
     * Places a rainbow coin on a random free cell.
     *
     * @param x        grid width in cells
     * @param y        grid height in cells
     * @param snake    the coin is never placed on the snake
     * @param obstacle the coin is never placed on an obstacle
     * @param random   picks the cell
     */
    public RainbowCoin(int x, int y, Snake snake, Obstacle obstacle, Random random)
    {
        super(x, y, snake, obstacle, random);
    }

    public int getPoints() {
        int points = 5;
        return points;
    }

    /**
     * Scores 5 points and speeds the snake up until the next coin
     */
    @Override
    public void applyEffect(GameContext ctx) {
        super.applyEffect(ctx);
        ctx.game().setSpeedBonus(SPEED_BONUS);
    }

    @Override
    public double getDuration() {
        return DURATION;
    }

    @Override
    public String getEffectName() {
        return "Speed";
    }

    /**
     * Takes the extra speed away again
     */
    @Override
    public void endEffect(GameContext ctx) {
        ctx.game().setSpeedBonus(0);
    }

    @Override
    public String getSpriteName() {
        return "rainbowcoin.png";
    }
}