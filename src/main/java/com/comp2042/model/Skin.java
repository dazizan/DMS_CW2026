package com.comp2042.model;

/**
 * The snake's colours. Green is free.
 * Each other skin unlocks once the best score on its difficulty, or on a harder one, reaches its target.
 * Each skin needs a higher score, a harder difficulty or both, so Gold is the hardest
 * to earn.
 */
public enum Skin {
    /** The starting skin, always unlocked. */
    GREEN("Green", "", Difficulty.EASY, 0),
    /** Unlocked by a best of 100 on Normal or Hard. */
    BLUE("Blue", "_blue", Difficulty.NORMAL, 100),
    /** Unlocked by a best of 150 on Normal or Hard. */
    PURPLE("Purple", "_purple", Difficulty.NORMAL, 150),
    /** Unlocked by a best of 150 on Hard. */
    RED("Red", "_red", Difficulty.HARD, 150),
    /** Unlocked by a best of 200 on Hard. */
    BLACK("Black", "_black", Difficulty.HARD, 200),
    /** Unlocked by a best of 250 on Hard. */
    GOLD("Gold", "_gold", Difficulty.HARD, 250);

    private final String label;
    private final String spriteSuffix;
    private final Difficulty difficulty;
    private final int score;

    Skin(String label, String spriteSuffix, Difficulty difficulty, int score) {
        this.label = label;
        this.spriteSuffix = spriteSuffix;
        this.difficulty = difficulty;
        this.score = score;
    }

    /**
     * {@return the name shown on the Skins screen, e.g. "Gold"}
     */
    public String getLabel() {
        return label;
    }

    /**
     * {@return the easiest difficulty whose best score counts towards this skin}
     */
    public Difficulty getDifficulty() {
        return difficulty;
    }

    /**
     * {@return the best score needed to unlock this skin; 0 for green}
     */
    public int getScore() {
        return score;
    }

    /**
     * Finds the best score that counts towards this skin: the highest best on its difficulty or any harder one.
     * Difficulty lists its levels easiest first
     *
     * @param scores the saved best scores
     * @return the highest best that counts, or 0 if there is none
     */
    public int bestTowards(HighScoreStore scores) {
        int best = 0;
        for (Difficulty played : Difficulty.values()) {
            if (played.compareTo(difficulty) >= 0) {
                best = Math.max(best, scores.getBest(played));
            }
        }
        return best;
    }

    /**
     * {@return true if the player may choose this skin} Always true for green.
     *
     * @param scores the saved best scores
     */
    public boolean isUnlocked(HighScoreStore scores) {
        return bestTowards(scores) >= score;
    }

    /**
     * {@return what unlocks this skin, e.g. "Score 125 on Normal or harder"}
     */
    public String getRequirement() {
        if (score == 0) {
            return "Unlocked from the start";
        }
        Difficulty[] all = Difficulty.values();
        String orHarder = difficulty == all[all.length - 1] ? "" : " or harder";
        return "Score " + score + " on " + difficulty.getLabel() + orHarder;
    }

    /**
     * Steps to the next skin, as the Skins screen's right arrow does.
     *
     * @return the next skin; Gold goes back to Green
     */
    public Skin next() {
        Skin[] all = values();
        return all[(ordinal() + 1) % all.length];
    }

    /**
     * Steps to the previous skin, as the Skins screen's left arrow does.
     *
     * @return the previous skin; Green goes round to Gold
     */
    public Skin previous() {
        Skin[] all = values();
        return all[(ordinal() + all.length - 1) % all.length];
    }

    /**
     * {@return file name of this skin's head sprite, e.g. "snakehead_gold.png"}
     */
    public String getHeadSprite() {
        return sprite("snakehead");
    }

    /**
     * {@return file name of this skin's straight body sprite}
     */
    public String getBodySprite() {
        return sprite("snakebody");
    }

    /**
     * {@return file name of this skin's corner sprite}
     */
    public String getTurnSprite() {
        return sprite("snaketurnleft");
    }

    /**
     * {@return file name of this skin's tail sprite}
     */
    public String getTailSprite() {
        return sprite("snaketail");
    }

    // Green keeps the original file names, so its sprites need no renaming
    private String sprite(String part) {
        return part + spriteSuffix + ".png";
    }
}