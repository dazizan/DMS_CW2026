package com.comp2042.model.coin;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.GameContext;

import java.util.Random;

public class BlueCoin extends Coin {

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
