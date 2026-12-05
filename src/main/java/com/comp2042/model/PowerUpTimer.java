package com.comp2042.model;

import com.comp2042.model.coin.Coin;

/**
 * Times the one power-up the snake can have at once, such as a rainbow coin's speed.
 * Starting a new power-up ends the one before it,
 * and a power-up ends by itself when its time runs out.
 * The clock only moves when the game ticks, so it stops while the game is paused.
 */
public class PowerUpTimer {

    private Coin active;
    private double secondsLeft;

    /**
     * Creates a timer with no power-up running.
     */
    public PowerUpTimer() {
    }

    /**
     * Starts timing a coin's lasting effect, first ending any power-up that is still running.
     * Call it before the coin applies its effect.
     *
     * @param coin the coin just eaten; its duration sets the time
     * @param ctx  the game state, passed to the old power-up so it can undo itself
     */
    public void start(Coin coin, GameContext ctx) {
        stop(ctx);
        active = coin;
        secondsLeft = coin.getDuration();
    }

    /**
     * Counts down by the time one move took. When the time runs out, the
     * power-up's effect ends.
     *
     * @param seconds time since the last tick
     * @param ctx     the game state, passed to the power-up so it can undo itself
     * @return true if the power-up ended on this tick
     */
    public boolean tick(double seconds, GameContext ctx) {
        if (active == null) {
            return false;
        }
        secondsLeft -= seconds;
        if (secondsLeft > 0) {
            return false;
        }
        stop(ctx);
        return true;
    }

    /**
     * Ends the running power-up now, if there is one. Used when a game
     * ends, restarts or moves on to a new level.
     *
     * @param ctx the game state, passed to the power-up so it can undo itself
     */
    public void stop(GameContext ctx) {
        if (active != null) {
            active.endEffect(ctx);
            active = null;
            secondsLeft = 0;
        }
    }

    /**
     * {@return true while a power-up is running}
     */
    public boolean isRunning() {
        return active != null;
    }

    /**
     * {@return the running power-up's name, e.g. "Speed", or an empty string when none is running}
     */
    public String getName() {
        return active == null ? "" : active.getEffectName();
    }

    /**
     * {@return whole seconds left, rounded up so the countdown shows 1 until the end; 0 when none is running}
     */
    public int getSecondsLeft() {
        return (int) Math.ceil(secondsLeft);
    }
}