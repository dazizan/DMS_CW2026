package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.Game;
import com.comp2042.model.HighScoreStore;
import com.comp2042.model.LevelLoader;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.Coin;
import com.comp2042.view.GameView;
import com.comp2042.view.ViewManager;
import com.comp2042.model.Difficulty;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import java.util.Random;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Controller for the main menu and its settings panel. Start builds a new
 * game with the chosen difficulty and power-up setting, Settings opens the
 * panel that changes them, and Quit closes the program.
 */
public class MainMenuController {

    private static final int X_VALUE = 20;
    private static final int Y_VALUE = 20;
    @FXML
    private VBox settingsPane;
    @FXML
    private Button difficultyButton;
    @FXML
    private Button powerUpsButton;
    @FXML
    private Label bestLabel;

    // The menu window is reused after every game, so these last until the program closes
    private Difficulty difficulty = Difficulty.NORMAL;
    private boolean powerUps = true;
    private final HighScoreStore highScores = HighScoreStore.inHomeFolder();

    private Scene gameScene;

    private ViewManager viewManager = Main.getViewManager();

    /**
     * Called by FXMLLoader once the buttons and labels are injected. Shows
     * the saved best score for the starting difficulty.
     */
    @FXML
    private void initialize() {
        showBestScore();
    }

    /**
     * Shows the best score for the chosen difficulty, for example
     * "Best (Normal): 120". The view manager calls it when a game returns
     * to the menu, so a new best shows straight away.
     */
    public void showBestScore() {
        bestLabel.setText("Best (" + difficulty.getLabel() + "): " + highScores.getBest(difficulty));
    }

    /**
     * Called by the Start button. Opens a new game window, builds a game in
     * it, and hides the main menu. The game opens zoomed in if the menu was.
     */
    public void handleStart() {
        // Read it before hideMainMenu(), which zooms the menu out
        boolean zoomedIn = viewManager.isMenuZoomedIn();
        viewManager.initGameStage();

        Stage gameStage = viewManager.getGameStage();
        GameController controller = launchSnake(gameStage);
        gameStage.setScene(gameScene);
        if (zoomedIn) {
            controller.setZoomedIn(true);
        }
        viewManager.hideMainMenu();
        gameStage.show();
    }

    // Builds one game in the game window and returns its controller.
    // The walls go in before the snake and coin, so the coin never lands on one
    private GameController launchSnake(Stage gameStage) {
        Game game = new Game(X_VALUE, Y_VALUE, powerUps, difficulty, LevelLoader.loadAll(X_VALUE, Y_VALUE));
        Obstacle obstacle = new Obstacle(game.getWidth(), game.getHeight());
        obstacle.setWalls(game.getWalls());
        Snake snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        Coin coin = new Coin(game.getWidth(), game.getHeight(), snake, obstacle, new Random());

        GameView gameView = new GameView(game);
        GameController controller = new GameController(snake, coin, game, gameView, obstacle, gameStage, highScores);

        StackPane gamePane = new StackPane();
        gameScene = new Scene(gamePane, game.getWidth() * game.getMultiplier(), game.getHeight() * game.getMultiplier());

        gameScene.setOnKeyPressed(controller::handle);

        gameView.makeScene(gameScene, snake, coin, obstacle);
        gameView.addTo(gamePane);

        return controller;
    }


    /**
     * Called by the Settings button. Shows the settings panel over the menu.
     */
    @FXML
    private void showSettings() {
        settingsPane.setVisible(true);
    }

    /**
     * Called by the Back button. Hides the settings panel; the choices are kept.
     */
    @FXML
    private void hideSettings() {
        settingsPane.setVisible(false);
    }

    /**
     * Called by the difficulty button. Steps to the next difficulty and shows its name.
     */
    @FXML
    private void cycleDifficulty() {
        difficulty = difficulty.next();
        difficultyButton.setText(difficulty.getLabel());
        showBestScore();
    }



    /**
     * Called by the power-ups button. Turns the power-up coins on or off.
     */
    @FXML
    private void togglePowerUps() {
        powerUps = !powerUps;
        powerUpsButton.setText(powerUps ? "On" : "Off");
    }

    /**
     * Called by the Quit button. Closes every window and ends the program.
     */
    @FXML
    private void handleQuit() {
        Platform.exit();
    }

}
