package com.comp2042;

/**
 * Plain entry point for the runnable jar. A class that extends JavaFX's
 * Application can't be the jar's main class when JavaFX is bundled inside
 * it, so this class simply calls {@link Main#main(String[])}.
 */
public class Launcher{

    // Only main is used, so nothing ever needs a Launcher object
    private Launcher() {
    }

    /**
     * Starts the game by calling {@link Main#main(String[])}.
     *
     * @param args command-line arguments, passed on unchanged
     */
    public static void main(String[] args) {
            Main.main(args);
        }
}
