package com.comp2042.model.coin;

import com.comp2042.model.Game;
import com.comp2042.model.GameContext;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import java.util.Random;

public class SilverCoin extends Coin {

    public SilverCoin(int x, int y, Snake snake, Obstacle obstacle, Random random)
    {
        super(x, y, snake, obstacle, random);
    }

    /**
     * Scores 5 points, adds 3 or more obstacles, and lowers the win target by the number actually added
     */
    @Override
    public void applyEffect(GameContext ctx) {
        super.applyEffect(ctx);
        Game game = ctx.game();
        int amount = ctx.random().nextInt(game.getWidth() * game.getHeight() / 20) + 3;
        int added = ctx.obstacle().newObstacles(ctx.snake(), this, amount);
        game.decMaxScore(added);
    }

    @Override
    public String getSpriteName() {
        return "silvercoin.png";
    }

    public int getPoints() {
        int points = 5;
        return points;
    }
}
