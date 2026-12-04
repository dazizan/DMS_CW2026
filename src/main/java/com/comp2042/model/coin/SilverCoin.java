package com.comp2042.model.coin;

import com.comp2042.model.Game;
import com.comp2042.model.GameContext;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import java.util.Random;

/**
 * Silver coin: worth 5 points, and adds 3 or more obstacles, lowering the win target by the number added.
 * Only spawns while no obstacles from an earlier silver coin are on the board
 */
public class SilverCoin extends Coin {

    /**
     * Places a silver coin on a random free cell.
     *
     * @param x        grid width in cells
     * @param y        grid height in cells
     * @param snake    the coin is never placed on the snake
     * @param obstacle the coin is never placed on an obstacle
     * @param random   picks the cell
     */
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
