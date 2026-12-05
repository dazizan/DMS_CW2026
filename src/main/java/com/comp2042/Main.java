package com.comp2042;

import com.comp2042.view.ViewManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX entry point. Creates the {@link com.comp2042.view.ViewManager} and
 * opens the main menu.
 */
public class Main extends Application {

    private static ViewManager viewManager;

    /**
     * Creates the application. JavaFX calls this itself when the game starts.
     */
    public Main() {
    }

    /**
     * Called by JavaFX at startup: creates the ViewManager and opens the main menu.
     *
     * @param primaryStage the window JavaFX provides; this game opens its own windows instead
     */
    @Override
    public void start(Stage primaryStage) {
        viewManager = new ViewManager();
        viewManager.initializeMainMenu();
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Gives the controllers access to the window manager.
     *
     * @return the single ViewManager created in {@link #start(Stage)}
     */
    public static ViewManager getViewManager() {
        return viewManager;
    }
}
