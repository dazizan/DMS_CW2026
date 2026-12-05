package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.*;
import com.comp2042.model.coin.*;
import com.comp2042.view.GameView;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.media.AudioClip;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.Random;

import com.comp2042.model.coin.CoinFactory;

/**
 * Runs one game. A timeline moves the snake on every tick, handles coins,
 * level-ups, wins and crashes, and asks {@link GameView} to redraw.
 * Key presses steer, pause and switch fullscreen.
 * The overlay buttons resume, restart or go back to the menu.
 */
public class GameController {
    private Snake snake;
    private Coin coin;
    private GameView gameView;
    private Game game;
    private Stage stage;
    private final AudioClip coinSound = new AudioClip(
            getClass().getResource("/com/comp2042/views/res/coinSound.wav").toExternalForm());

    private Obstacle obstacle;
    private final HighScoreStore highScores;
    private final Random random = new Random();
    private final CoinFactory coinFactory = new CoinFactory(random);
    private final PowerUpTimer powerUps = new PowerUpTimer();

    private Direction direction = Direction.LEFT;
    private Direction lastDirection = Direction.LEFT;
    private boolean keyPressed = false;
    private boolean paused = false;

    /**
     * Wires one game together and connects the overlay buttons. The snake
     * stays still until the first arrow key.
     *
     * @param snake      the player's snake
     * @param coin       the first coin on the board
     * @param game       score, win target and speed
     * @param gameView   draws the board and the overlay panels
     * @param obstacle   the obstacles on the board
     * @param stage      the game window, used to enter and leave fullscreen
     * @param highScores where a finished game's score is saved if it is a new best
     */

    public GameController(Snake snake, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage, HighScoreStore highScores) {
        this.snake = snake;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;
        this.highScores = highScores;

        this.obstacle = obstacle;
        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(game.getSpeed());
        gameView.setOverlayActions(this::resume, this::reset, this::backToMenu);
    }

    private final Timeline animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
        if (snake.getDead()) {
            return;
        } else {

            // One tick lasts 1 / speed seconds
            // Reads it before a coin changes the speed
            double elapsed = 1 / game.getCurrentSpeed();

            snake.move(direction);

            if (!snake.getDead() && snake.ateCoin(coin.getPos())) {
                powerCoin();
                if (coin.countsTowardTarget()) {
                    game.incScore();
                }
                if (game.gameWon()) {
                    gameView.drawGrid(coin, snake, obstacle);
                    gameView.updateScoreLabel();
                    endGame(true);
                    return;
                }
                if (game.isLevelComplete()) {
                    startNextLevel();
                    return;
                }
                coin = coinFactory.create(game, snake, obstacle);
            } else if (!snake.getDead()) {
                // A poison coin left alone long enough turns into a red coin
                coin.age(elapsed);
                if (coin.isExpired()) {
                    coin = coinFactory.createRedCoin(game, snake, obstacle);
                }
            }
            tickPowerUp(elapsed);
            keyPressed = false;

            if (!snake.getDead() || snake.hitSelf()) {
                gameView.drawGrid(coin, snake, obstacle);
            }
            gameView.updateScoreLabel();

            if (snake.getDead()) {
                endGame(false);
            }
        }
    }));

        /**
         * Handles a key pressed in the game window. Arrow keys start and steer
         * the snake, P or ESC pauses and resumes, and + and - enter and leave
         * fullscreen.
         *
         * @param event the key press from the game scene
         */
        public void handle(KeyEvent event) {
            KeyCode code = event.getCode();

            if (code == KeyCode.PLUS || code == KeyCode.EQUALS || code == KeyCode.ADD) {
                setZoomedIn(true);
            }
            if (code == KeyCode.MINUS || code == KeyCode.SUBTRACT) {
                setZoomedIn(false);
            }

            if (code == KeyCode.P || code == KeyCode.ESCAPE) {
                togglePause();
                return;
            }
            if (paused || snake.getDead() || game.gameWon()) {
                return;   // only the panel's buttons work now
            }

            if (code.isArrowKey()) {
                animation.play();
            }

            Direction pressed = toDirection(code);
            if (pressed != null && !pressed.isOpposite(direction) && !keyPressed) {
                lastDirection = direction;
                direction = pressed;
                keyPressed = true;
                gameView.turnDir(snake, lastDirection, direction);
            }
    }


    /**
     * Zooms the game in or out, as the + and - keys do. Zoomed in, the
     * window is fullscreen and the board grows to fit the screen.
     *
     * @param zoomedIn true to zoom in, false to zoom out
     */
    public void setZoomedIn(boolean zoomedIn) {
        gameView.scaleToFullscreen(zoomedIn, stage, obstacle, snake, coin);
    }

    /**
     * Maps an arrow key to a direction.
     *
     * @param code the key that was pressed
     * @return the matching direction, or null for any key that isn't an arrow
     */
    private static Direction toDirection(KeyCode code) {
        return switch (code) {
            case UP -> Direction.UP;
            case DOWN -> Direction.DOWN;
            case LEFT -> Direction.LEFT;
            case RIGHT -> Direction.RIGHT;
            default -> null;
        };
    }

            // Restart: back to level 1 with no points
            private void reset() {
                game.resetScore();
                newBoard();

                paused = false;
                gameView.hideOverlay();
                gameView.updateScoreLabel();

                gameView.drawGrid(coin, snake, obstacle);
            }

            // Called by the tick that finished a level. The new board waits behind
            // the level panel, then for an arrow key, as at the start of a game
            private void startNextLevel() {
                game.nextLevel();
                newBoard();

                paused = true;
                gameView.updateScoreLabel();
                gameView.drawGrid(coin, snake, obstacle);
                gameView.showLevelStart(game.getLevelNumber(), game.getLevelName());
            }

            // Stops the timeline and lays out the current level: its walls, a new
            // two-cell snake facing left and a red coin
            private void newBoard() {
                animation.jumpTo(Duration.ZERO);
                animation.stop();
                powerUps.stop(context());
                gameView.updateCountdown(powerUps);

                obstacle.reset();
                obstacle.setWalls(game.getWalls());
                snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
                coin = coinFactory.createRedCoin(game, snake, obstacle);

                animation.setRate(game.getSpeed());
                direction = Direction.LEFT;
                lastDirection = Direction.LEFT;
                keyPressed = false;
                gameView.resetTurns();
            }


    private void togglePause() {
        if (snake.getDead() || game.gameWon()) {
            return;   // the game-over or win panel is already showing
        }
        if (paused) {
            resume();
        } else {
            animation.pause();
            paused = true;
            gameView.showPaused();
        }
    }

    // Stops the game, saves the score if it beats the best for this
    // difficulty, and shows the win or game-over panel with the best score
    private void endGame(boolean won) {
        animation.stop();
        powerUps.stop(context());
        gameView.updateCountdown(powerUps);
        Difficulty difficulty = game.getDifficulty();
        boolean newBest = highScores.submit(difficulty, game.getScorePoints());
        int best = highScores.getBest(difficulty);
        if (won) {
            gameView.showGameWon(best, newBest);
        } else {
            gameView.showGameOver(best, newBest);
        }
    }

    // A game paused before its first move stays still until an arrow key, as at the start
    private void resume() {
        paused = false;
        gameView.hideOverlay();
        if (animation.getStatus() == Animation.Status.PAUSED) {
            animation.play();
        }
    }

    private void backToMenu() {
        animation.stop();
        // Read it before leaving fullscreen, so the menu can open the same way
        boolean zoomedIn = stage.isFullScreen();
        stage.setFullScreen(false);
        stage.close();
        Main.getViewManager().showMainMenu(zoomedIn);
    }

    // A coin with a lasting effect (rainbow, blue) replaces any power-up
    // still running and starts its countdown; a red coin leaves it running
    private void powerCoin() {
        GameContext ctx = context();
        if (coin.getDuration() > 0) {
            powerUps.start(coin, ctx);
        }
        coin.applyEffect(ctx);
        animation.setRate(game.getCurrentSpeed());
        coinSound.play();
    }

    // Counts the power-up down by one tick. When it runs out its effect
    // ends, so the timeline's speed is set again in case it was a rainbow coin
    private void tickPowerUp(double elapsed) {
        if (powerUps.tick(elapsed, context())) {
            animation.setRate(game.getCurrentSpeed());
        }
        gameView.updateCountdown(powerUps);
    }

    private GameContext context() {
        return new GameContext(game, snake, obstacle, random);
    }

}
