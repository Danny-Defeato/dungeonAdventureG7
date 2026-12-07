package src.model;

/**
 * The difficulty levels a player can choose for a new game (SRS 3.12, extra
 * credit). Each level holds the settings {@link DungeonBuilder} uses to build
 * the dungeon: its size, how often rooms hold monsters, potions and pits, and
 * how much damage a pit can deal. {@link #MEDIUM} uses the standard values
 * from the SRS (FR-GEN-1 to FR-GEN-5, FR-ROOM-3). Each level also has a score
 * multiplier, so a game won on Hard scores more than the same game on Easy
 * (see {@link GameRecord}).
 *
 * @author Group 7 (Alex Douk)
 * @version 0.2
 */
public enum Difficulty {

    /** A small dungeon with few monsters and pits and more potions. */
    EASY("Easy", 4, 0.10, 0.15, 0.05, 10, 1.0),

    /** The standard dungeon described in the SRS. */
    MEDIUM("Medium", DungeonBuilder.DEFAULT_SIZE, DungeonBuilder.MONSTER_CHANCE,
            DungeonBuilder.ITEM_CHANCE, DungeonBuilder.ITEM_CHANCE,
            Pit.DEFAULT_MAX_DAMAGE, 1.5),

    /** A large dungeon with more monsters, more and deeper pits and fewer potions. */
    HARD("Hard", 7, 0.25, 0.05, 0.15, 30, 2.0);

    /** The name shown to the player. */
    private final String myDisplayName;

    /** The number of rows and of columns of the dungeon. */
    private final int mySize;

    /** The chance that an ordinary room holds a monster. */
    private final double myMonsterChance;

    /** The chance that an ordinary room holds each kind of potion. */
    private final double myPotionChance;

    /** The chance that an ordinary room holds a pit. */
    private final double myPitChance;

    /** The most damage one pit can deal. */
    private final int myPitMaxDamage;

    /** The number a game's score is multiplied by on this level. */
    private final double myScoreMultiplier;

    Difficulty(final String theDisplayName, final int theSize,
               final double theMonsterChance, final double thePotionChance,
               final double thePitChance, final int thePitMaxDamage,
               final double theScoreMultiplier) {
        myDisplayName = theDisplayName;
        mySize = theSize;
        myMonsterChance = theMonsterChance;
        myPotionChance = thePotionChance;
        myPitChance = thePitChance;
        myPitMaxDamage = thePitMaxDamage;
        myScoreMultiplier = theScoreMultiplier;
    }

    /** @return the name shown to the player, such as "Easy" */
    public String getDisplayName() {
        return myDisplayName;
    }

    /** @return the number of rows and of columns of the dungeon */
    public int getSize() {
        return mySize;
    }

    /** @return the chance that an ordinary room holds a monster */
    public double getMonsterChance() {
        return myMonsterChance;
    }

    /** @return the chance that an ordinary room holds each kind of potion */
    public double getPotionChance() {
        return myPotionChance;
    }

    /** @return the chance that an ordinary room holds a pit */
    public double getPitChance() {
        return myPitChance;
    }

    /** @return the most damage one pit can deal */
    public int getPitMaxDamage() {
        return myPitMaxDamage;
    }

    /** @return the number a game's score is multiplied by on this level */
    public double getScoreMultiplier() {
        return myScoreMultiplier;
    }

    /** @return the name shown to the player */
    @Override
    public String toString() {
        return myDisplayName;
    }
}
