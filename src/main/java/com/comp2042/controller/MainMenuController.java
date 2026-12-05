package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.Game;
import com.comp2042.model.HighScoreStore;
import com.comp2042.model.LevelLoader;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Skin;
import com.comp2042.model.SkinChoice;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.Coin;
import com.comp2042.view.GameView;
import com.comp2042.view.SkinPreview;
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
 * Controller for the main menu and its settings and skins panels.
 * Start builds a new game with the chosen difficulty, power-up setting and skin,
 * Settings opens the panel that changes them, Skins opens the screen that picks a skin,
 * and Quit closes the program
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
    @FXML
    private VBox skinsPane;
    @FXML
    private SkinPreview skinPreview;
    @FXML
    private Label skinNameLabel;
    @FXML
    private Label skinInfoLabel;
    @FXML
    private Button selectSkinButton;

    // The menu window is reused after every game, so these last until the program closes
    private Difficulty difficulty = Difficulty.NORMAL;
    private boolean powerUps = true;
    private final HighScoreStore highScores = HighScoreStore.inHomeFolder();
    private final SkinChoice skinChoice = SkinChoice.inHomeFolder(highScores);
    // The skin the Skins screen is showing, which may be locked
    private Skin shownSkin = Skin.GREEN;

    private Scene gameScene;

    private ViewManager viewManager = Main.getViewManager();

    /**
     * Creates the controller. FXMLLoader calls this itself when it loads MainMenu.fxml.
     */
    public MainMenuController() {
    }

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

        GameView gameView = new GameView(game, skinChoice.get());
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
     * Called by the Skins button. Opens the Skins screen on the skin in use.
     */
    @FXML
    private void showSkins() {
        shownSkin = skinChoice.get();
        showSkin();
        skinsPane.setVisible(true);
    }

    /**
     * Called by the Back button on the Skins screen.
     */
    @FXML
    private void hideSkins() {
        skinsPane.setVisible(false);
    }

    /**
     * Called by the left arrow. Shows the previous skin, wrapping round to Gold.
     */
    @FXML
    private void previousSkin() {
        shownSkin = shownSkin.previous();
        showSkin();
    }

    /**
     * Called by the right arrow. Shows the next skin, wrapping round to Green.
     */
    @FXML
    private void nextSkin() {
        shownSkin = shownSkin.next();
        showSkin();
    }

    /**
     * Called by the Select button. The skin on screen is used from the next game on.
     * The button is disabled for a locked skin, and SkinChoice refuses one anyway.
     */
    @FXML
    private void selectSkin() {
        skinChoice.select(shownSkin);
        showSkin();
    }

    // Fills the Skins screen for shownSkin: the preview, its name and place in
    // the list, what unlocks it, and whether it can be selected
    private void showSkin() {
        boolean unlocked = shownSkin.isUnlocked(highScores);
        boolean inUse = shownSkin == skinChoice.get();
        skinPreview.show(shownSkin, unlocked);
        skinNameLabel.setText(shownSkin.getLabel() + "  " + (shownSkin.ordinal() + 1) + "/" + Skin.values().length);
        String info = shownSkin.getRequirement();
        if (!unlocked) {
            info += " - your best " + shownSkin.bestTowards(highScores);
        }
        skinInfoLabel.setText(info);
        selectSkinButton.setText(inUse ? "Selected" : unlocked ? "Select" : "Locked");
        selectSkinButton.setDisable(inUse || !unlocked);
    }

    /**
     * Called by the Quit button. Closes every window and ends the program.
     */
    @FXML
    private void handleQuit() {
        Platform.exit();
    }

}
