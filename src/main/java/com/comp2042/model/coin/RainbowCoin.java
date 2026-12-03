package com.comp2042.model.coin;

import com.comp2042.model.GameContext;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import java.util.Random;

public class RainbowCoin extends Coin {

    private static final double SPEED_BONUS = 5;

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
    public String getSpriteName() {
        return "rainbowcoin.png";
    }
}