package com.comp2042.view;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.PowerUpTimer;
import com.comp2042.model.Skin;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.Coin;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;
import java.awt.*;
import java.util.List;
import com.comp2042.model.Direction;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Button;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Draws the game: the board on a canvas, the score and level label,
 * and the pause, level, game-over and win panel.
 * It reads the model but never changes it.
 * The controller tells it when to redraw and which panel to show.
 */
public class GameView {

    private static final Color BACKGROUND = Color.web("feffe4");
    private static final Color OBSTACLE_COLOR = Color.BLACK;

    // The chosen skin's sprites, picked once when the game opens
    private final Image headSprite;
    private final Image bodySprite;
    private final Image turnSprite;
    private final Image tailSprite;

    private Canvas gridCanvas;
    private GraphicsContext gc;

    private Label scoreLabel;
    private Label countdownLabel;

    // Pause, level, game-over and win panel, drawn over the board
    private final Label overlayTitle = new Label();
    private final Label overlayInfo = new Label();
    private final Button resumeButton = overlayButton("Resume");
    private final Button restartButton = overlayButton("Restart");
    private final Button menuButton = overlayButton("Menu");
    private final VBox overlay = new VBox(10, overlayTitle, overlayInfo, resumeButton, restartButton, menuButton);

    private final Game game;
    private double initX;
    private double initY;
    private double fullScale = 1;
    private boolean fullsize = false;
    private int[][] turnArray;

    /**
     * Creates the view for one game, drawing the snake in the given skin.
     *
     * @param game supplies the board size and the cell size
     * @param skin the snake's colours; it stays the same through Restart
     */
    public GameView(Game game, Skin skin) {
        this.game = game;
        this.turnArray = new int[game.getWidth()][game.getHeight()];
        headSprite = Assets.sprite(skin.getHeadSprite());
        bodySprite = Assets.sprite(skin.getBodySprite());
        turnSprite = Assets.sprite(skin.getTurnSprite());
        tailSprite = Assets.sprite(skin.getTailSprite());
    }

    /**
     * Forgets every corner drawn so far; called when the game restarts.
     */
    public void resetTurns() {
        turnArray = new int[game.getWidth()][game.getHeight()];
    }

    /**
     * Creates the canvas at the scene's size, draws the first frame, and sets
     * up the score label and the overlay panel.
     *
     * @param scene    the game scene; its size sets the canvas size
     * @param snake    the snake to draw
     * @param coin     the coin to draw
     * @param obstacle the obstacles to draw
     */
    public void makeScene(Scene scene, Snake snake, Coin coin, Obstacle obstacle) {
        Scene gameScene = scene;
        gridCanvas = new Canvas(gameScene.getWidth(), gameScene.getHeight());
        initX = scene.getWidth();
        initY = scene.getHeight();
        gc = gridCanvas.getGraphicsContext2D();
        drawGrid(coin, snake, obstacle);

        String css = "com/comp2042/views/styling.css";

        overlayTitle.setId("overlayTitle");
        overlayInfo.setId("overlayInfo");
        overlay.setId("overlay");
        overlay.getStylesheets().add(css);
        overlay.setAlignment(Pos.CENTER);
        overlay.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        overlay.setVisible(false);

        scoreLabel = new Label(hudText());
        scoreLabel.setId("scoreLabel");
        scoreLabel.getStylesheets().add(css);
        scoreLabel.setFont(new Font("Arial", 20));
        scoreLabel.setVisible(true);

        countdownLabel = new Label();
        countdownLabel.setId("countdownLabel");
        countdownLabel.getStylesheets().add(css);
        countdownLabel.setVisible(false);
    }

    /**
     * Puts the canvas, the score label and the overlay panel into the game
     * window's pane. The overlay goes last so it is drawn on top.
     *
     * @param pane the pane at the root of the game scene
     */
    public void addTo(StackPane pane) {        pane.getChildren().addAll(gridCanvas, scoreLabel, countdownLabel, overlay);
        pane.setPadding(new Insets(20));
        StackPane.setAlignment(scoreLabel, Pos.BOTTOM_CENTER);
        StackPane.setAlignment(countdownLabel, Pos.TOP_CENTER);
    }

    /**
     * Enters or leaves fullscreen and resizes the board to match. In
     * fullscreen the canvas and every sprite grow to fit the screen; leaving
     * it restores the original size.
     *
     * @param fullScreen   true to enter fullscreen, false to leave it
     * @param primaryStage the game window
     * @param obstacle     the obstacles to redraw
     * @param snake        the snake to redraw
     * @param coin         the coin to redraw
     */
    public void scaleToFullscreen(boolean fullScreen, Stage primaryStage, Obstacle obstacle, Snake snake, Coin coin) {
        primaryStage.setFullScreen(fullScreen);

        double heightScale =
                Screen.getPrimary().getVisualBounds().getHeight() / initY;
        double widthScale =
                Screen.getPrimary().getVisualBounds().getWidth() / initX;

        if (fullScreen && !fullsize) {
            fullScale = Math.min(heightScale, widthScale);
            gridCanvas.setWidth(initX * fullScale);
            gridCanvas.setHeight(initY * fullScale);
            fullsize = true;
        } else if (!fullScreen) {
            fullScale = 1;
            gridCanvas.setWidth(initX);
            gridCanvas.setHeight(initY);
            fullsize = false;
        }

        if (fullScreen) {
            setLabelSizes(50, 30, 35);
        } else {
            setLabelSizes(30, 18, 20);
        }
        drawGrid(coin, snake, obstacle);
    }

    private void setLabelSizes(int titleSize, int infoSize, int scoreSize) {
        overlayTitle.setStyle("-fx-font-size: " + titleSize + ";");
        overlayInfo.setStyle("-fx-font-size: " + infoSize + ";");
        scoreLabel.setStyle("-fx-font-size: " + scoreSize + ";");
        countdownLabel.setStyle("-fx-font-size: " + scoreSize + ";");
    }

    /**
     * Redraws the whole board: background, coin, snake and obstacles.
     *
     * @param coin     the coin to draw
     * @param snake    the snake to draw
     * @param obstacle the obstacles to draw
     */
    public void drawGrid(Coin coin, Snake snake, Obstacle obstacle) {
        gc.setFill(BACKGROUND);
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        gc.drawImage(Assets.sprite(coin.getSpriteName()), (coin.getPos().x * game.getMultiplier()) * fullScale, (coin.getPos().y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale - 3 * fullScale, game.getMultiplier() * fullScale - 3 * fullScale);

        List<Point> body = snake.getBody();
        forgetOldTurns(body, snake.getHead());
        for (int i = 0; i < body.size(); i++) {
            drawBody(snake, body, i);
        }

        drawHead(snake);

        gc.setFill(OBSTACLE_COLOR);
        for (Point point : obstacle.getObstacles()) {
            gc.fillRect(point.x * game.getMultiplier() * fullScale, point.y * game.getMultiplier() * fullScale, game.getMultiplier() * fullScale, game.getMultiplier() * fullScale);
        }
    }

    // Clears corners on cells the snake no longer covers. A poison coin cuts
    // several tail cells at once, and their corners would otherwise be drawn
    // again when the snake next passes over those cells
    private void forgetOldTurns(List<Point> body, Point head) {
        for (int x = 0; x < turnArray.length; x++) {
            for (int y = 0; y < turnArray[x].length; y++) {
                Point cell = new Point(x, y);
                if (turnArray[x][y] != 0 && !cell.equals(head) && !body.contains(cell)) {
                    turnArray[x][y] = 0;
                }
            }
        }
    }

    private void drawHead(Snake snake) {
        drawSprite(headSprite, snake.getDirection().getAngle(), snake.getHead());
    }

    private void drawBody(Snake snake, List<Point> body, int index) {
        Point point = body.get(index);
        Image sprite;
        double angle;
        if (index == 0) {
            // In front of the tail is the next body cell, or the head when the body is a single cell
            Point next = body.size() > 1 ? body.get(1) : snake.getHead();
            sprite = tailSprite;
            angle = tailAngle(point, next);
        } else if (turnArray[point.x][point.y] != 0) {
            sprite = turnSprite;
            angle = 90 * turnArray[point.x][point.y];
        } else {
            sprite = bodySprite;
            angle = snake.getBodyDir(index);
        }

        Point tail = body.get(0);
        turnArray[tail.x][tail.y] = 0;

        drawSprite(sprite, angle, point);
    }

    // The tail sprite points away from the segment in front of it. Across a
    // wrapped edge that segment is on the far side of the board, so a gap of
    // more than one cell means it is really one step the other way
    private static int tailAngle(Point tail, Point next) {
        int dx = Integer.signum(next.x - tail.x);
        int dy = Integer.signum(next.y - tail.y);
        if (Math.abs(next.x - tail.x) > 1) {
            dx = -dx;
        }
        if (Math.abs(next.y - tail.y) > 1) {
            dy = -dy;
        }
        if (dy == -1) {
            return 0;
        } else if (dy == 1) {
            return 180;
        } else if (dx == -1) {
            return 270;
        }
        return 90;
    }

    /**
     * Draws a sprite into one grid cell, turned clockwise around the cell's
     * centre. Rotating the canvas replaces the old ImageView.snapshot() call,
     * which built a new image for every segment on every tick.
     */
    private void drawSprite(Image sprite, double angle, Point cell) {
        double size = game.getMultiplier() * fullScale;
        gc.save();
        gc.translate(cell.x * size + size / 2, cell.y * size + size / 2);
        gc.rotate(angle);
        gc.drawImage(sprite, -size / 2, -size / 2, size, size);
        gc.restore();
    }

    /**
     * Records a corner at the snake's head, so that cell is drawn with the
     * turn sprite rotated for this turn.
     *
     * @param snake the snake whose head is turning
     * @param from  the direction before the turn
     * @param to    the direction after the turn
     */
    public void turnDir(Snake snake, Direction from, Direction to) {
        int turn;
        if ((from == Direction.LEFT && to == Direction.UP) || (from == Direction.DOWN && to == Direction.RIGHT)) {
            turn = 2;
        } else if ((from == Direction.LEFT && to == Direction.DOWN) || (from == Direction.UP && to == Direction.RIGHT)) {
            turn = 3;
        } else if ((from == Direction.RIGHT && to == Direction.UP) || (from == Direction.DOWN && to == Direction.LEFT)) {
            turn = 1;
        } else if ((from == Direction.UP && to == Direction.LEFT) || (from == Direction.RIGHT && to == Direction.DOWN)) {
            turn = 4;
        } else {
            turn = 0;
        }
        Point head = snake.getHead();
        turnArray[head.x][head.y] = turn;
    }

    /**
     * Connects the overlay buttons to the controller. The view only shows
     * the buttons; the controller decides what each one does.
     *
     * @param onResume  run by the Resume button
     * @param onRestart run by the Restart button
     * @param onMenu    run by the Menu button
     */
    public void setOverlayActions(Runnable onResume, Runnable onRestart, Runnable onMenu) {
        resumeButton.setOnAction(event -> onResume.run());
        restartButton.setOnAction(event -> onRestart.run());
        menuButton.setOnAction(event -> onMenu.run());
    }

    /**
     * Shows the pause panel with Resume, Restart and Menu.
     */

    /**
     * Shows the pause panel with Resume, Restart and Menu.
     */
    public void showPaused() {
        resumeButton.setText("Resume");
        showOverlay("PAUSED", "", true);
    }

    /**
     * Shows the panel that opens a new level, with Play, Restart and Menu.
     *
     * @param level the level's number, starting at 1
     * @param name  the level's name, shown under the number
     */
    public void showLevelStart(int level, String name) {
        resumeButton.setText("Play");
        showOverlay("LEVEL " + level, name, true);
    }

    /**
     * Shows the game-over panel with the best score, Restart and Menu.
     *
     * @param best    the best score for this difficulty, including this game
     * @param newBest true if this game set it
     */
    public void showGameOver(int best, boolean newBest) {
        showOverlay("GAME OVER", bestText(best, newBest), false);
    }

    /**
     * Shows the win panel with the best score, Restart and Menu.
     *
     * @param best    the best score for this difficulty, including this game
     * @param newBest true if this game set it
     */
    public void showGameWon(int best, boolean newBest) {
        showOverlay("YOU WON!", bestText(best, newBest), false);
    }

    private static String bestText(int best, boolean newBest) {
        return newBest ? "New best: " + best : "Best: " + best;
    }

    /**
     * Hides whichever panel is showing.
     */
    public void hideOverlay() {
        overlay.setVisible(false);
    }

    // An empty info string hides the line under the title and its space
    private void showOverlay(String title, String info, boolean canResume) {
        overlayTitle.setText(title);
        overlayInfo.setText(info);
        overlayInfo.setVisible(!info.isEmpty());
        overlayInfo.setManaged(!info.isEmpty());
        resumeButton.setVisible(canResume);
        resumeButton.setManaged(canResume);
        overlay.setVisible(true);
    }

    // The buttons never take keyboard focus, so the arrow keys keep steering the snake
    private static Button overlayButton(String text) {
        Button button = new Button(text);
        button.setPrefSize(115, 40);
        button.setFocusTraversable(false);
        return button;
    }

    /**
     * Shows the current points, the level and the coins eaten towards its target in the score label.
     */
    public void updateScoreLabel() {
        scoreLabel.setText(hudText());
    }


    /**
     * Shows the running power-up and its seconds left at the top of the
     * board, for example "Speed 4s", or hides the label when none is running.
     *
     * @param powerUps the power-up timer to show
     */
    public void updateCountdown(PowerUpTimer powerUps) {
        countdownLabel.setVisible(powerUps.isRunning());
        countdownLabel.setText(powerUps.getName() + " " + powerUps.getSecondsLeft() + "s");
    }

    // For example "Score: 35   Level 2 (4/10)"
    private String hudText() {
        return "Score: " + game.getScorePoints()
                + "   Level " + game.getLevelNumber()
                + " (" + game.getCoinsEaten() + "/" + game.getLevelTarget() + ")";
    }
}