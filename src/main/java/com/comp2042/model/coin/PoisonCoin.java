package com.comp2042.model.coin;

import com.comp2042.model.Game;
import com.comp2042.model.GameContext;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import java.util.Random;

/**
 * Poison coin: costs 10 points and leaves the snake 2 cells shorter.
 * It doesn't count towards the level's target,
 * and if it isn't eaten within 5 seconds it is replaced by a red coin, so the player can steer around it.
 */
public class PoisonCoin extends Coin {

    private static final int PENALTY = 10;
    // The snake grows one cell by eating, so cutting 3 leaves it 2 shorter than before
    private static final int CELLS_CUT = 3;
    private static final double LIFETIME = 5;

    private double secondsOnBoard;

    /**
     * Places a poison coin on a random free cell.
     *
     * @param x        grid width in cells
     * @param y        grid height in cells
     * @param snake    the coin is never placed on the snake
     * @param obstacle the coin is never placed on an obstacle
     * @param random   picks the cell
     */
    public PoisonCoin(int x, int y, Snake snake, Obstacle obstacle, Random random) {
        super(x, y, snake, obstacle, random);
    }

    /**
     * {@return -10: eating it costs points}
     */
    @Override
    public int getPoints() {
        return -PENALTY;
    }

    /**
     * Takes away 10 points, never going below 0, and cuts 3 cells off the
     * tail. The snake always keeps at least one body cell.
     */
    @Override
    public void applyEffect(GameContext ctx) {
        Game game = ctx.game();
        game.addPoints(Math.max(getPoints(), -game.getScorePoints()));
        ctx.snake().shrink(CELLS_CUT);
    }

    @Override
    public boolean countsTowardTarget() {
        return false;
    }

    @Override
    public void age(double seconds) {
        secondsOnBoard += seconds;
    }

    @Override
    public boolean isExpired() {
        return secondsOnBoard >= LIFETIME;
    }

    @Override
    public String getSpriteName() {
        return "poisoncoin.png";
    }
}