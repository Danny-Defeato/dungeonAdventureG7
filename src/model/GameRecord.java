package src.model;

import java.time.LocalDate;

/**
 * The result of one finished game, kept in the high score table (extra
 * credit). A record is immutable. {@link #of(Hero, Dungeon, boolean, LocalDate)}
 * builds one from the game when it ends and works out its score.
 *
 * <p>The score is the sum of
 * <ul>
 *   <li>{@link #PILLAR_POINTS} for each pillar found,</li>
 *   <li>{@link #MONSTER_POINTS} for each monster defeated,</li>
 *   <li>{@link #ROOM_POINTS} for each room explored, and</li>
 *   <li>if the hero won, {@link #WIN_BONUS} plus the hit points left,</li>
 * </ul>
 * multiplied by the difficulty's score multiplier and rounded.</p>
 *
 * @author Group 7 (Alex Douk)
 * @version 0.1
 */
public final class GameRecord {

    /** Points for each pillar the hero found. */
    public static final int PILLAR_POINTS = 100;

    /** Points for each monster the hero defeated. */
    public static final int MONSTER_POINTS = 50;

    /** Points for each room the hero explored. */
    public static final int ROOM_POINTS = 10;

    /** Bonus points for winning the game. */
    public static final int WIN_BONUS = 500;

    /** The hero's name. */
    private final String myHeroName;

    /** The hero's class when the game ended, such as "Warrior" or "Champion". */
    private final String myHeroClass;

    /** The difficulty the game was played on. */
    private final Difficulty myDifficulty;

    /** True if the hero won. */
    private final boolean myWon;

    /** The number of pillars the hero found. */
    private final int myPillars;

    /** The number of monsters the hero defeated. */
    private final int myMonstersDefeated;

    /** The number of rooms the hero explored. */
    private final int myRoomsExplored;

    /** The hero's hit points when the game ended. */
    private final int myHitPointsLeft;

    /** The day the game ended. */
    private final LocalDate myDate;

    /** The score of the game. */
    private final int myScore;

    /**
     * Creates a record. The score is not worked out here, so a record read
     * back from the database keeps the score it was saved with.
     *
     * @param theHeroName the hero's name, not null or blank
     * @param theHeroClass the hero's class, not null or blank
     * @param theDifficulty the difficulty, not null
     * @param theWon true if the hero won
     * @param thePillars the number of pillars found, 0 to {@link Pillar#TOTAL}
     * @param theMonstersDefeated the number of monsters defeated, not negative
     * @param theRoomsExplored the number of rooms explored, not negative
     * @param theHitPointsLeft the hit points left, not negative
     * @param theDate the day the game ended, not null
     * @param theScore the score, not negative
     * @throws IllegalArgumentException if any argument is out of range
     */
    public GameRecord(final String theHeroName, final String theHeroClass,
                      final Difficulty theDifficulty, final boolean theWon,
                      final int thePillars, final int theMonstersDefeated,
                      final int theRoomsExplored, final int theHitPointsLeft,
                      final LocalDate theDate, final int theScore) {
        if (theHeroName == null || theHeroName.isBlank()
                || theHeroClass == null || theHeroClass.isBlank()) {
            throw new IllegalArgumentException("hero name and class must not be blank");
        }
        if (theDifficulty == null || theDate == null) {
            throw new IllegalArgumentException("difficulty and date must not be null");
        }
        if (thePillars < 0 || thePillars > Pillar.TOTAL) {
            throw new IllegalArgumentException("pillars must be 0 to " + Pillar.TOTAL);
        }
        if (theMonstersDefeated < 0 || theRoomsExplored < 0
                || theHitPointsLeft < 0 || theScore < 0) {
            throw new IllegalArgumentException("counts and score must not be negative");
        }
        myHeroName = theHeroName;
        myHeroClass = theHeroClass;
        myDifficulty = theDifficulty;
        myWon = theWon;
        myPillars = thePillars;
        myMonstersDefeated = theMonstersDefeated;
        myRoomsExplored = theRoomsExplored;
        myHitPointsLeft = theHitPointsLeft;
        myDate = theDate;
        myScore = theScore;
    }

    /**
     * Builds the record of a game that just ended and works out its score.
     *
     * @param theHero the hero at the end of the game, not null
     * @param theDungeon the dungeon the game was played in, not null
     * @param theWon true if the hero won
     * @param theDate the day the game ended, not null
     * @return the record of the game
     * @throws IllegalArgumentException if any argument is null
     */
    public static GameRecord of(final Hero theHero, final Dungeon theDungeon,
                                final boolean theWon, final LocalDate theDate) {
        if (theHero == null || theDungeon == null || theDate == null) {
            throw new IllegalArgumentException("hero, dungeon and date must not be null");
        }
        final Difficulty difficulty = theDungeon.getDifficulty();
        final int pillars = theHero.getPillars().size();
        final int monsters = theHero.getVictories();
        final int rooms = theDungeon.countVisitedRooms();
        final int hitPoints = Math.max(0, theHero.getHitPoints());
        return new GameRecord(theHero.getName(), theHero.getClass().getSimpleName(),
                difficulty, theWon, pillars, monsters, rooms, hitPoints, theDate,
                computeScore(difficulty, theWon, pillars, monsters, rooms, hitPoints));
    }

    /**
     * Works out the score of a game, as described in the class comment.
     *
     * @param theDifficulty the difficulty, not null
     * @param theWon true if the hero won
     * @param thePillars the number of pillars found
     * @param theMonstersDefeated the number of monsters defeated
     * @param theRoomsExplored the number of rooms explored
     * @param theHitPointsLeft the hit points left
     * @return the score
     * @throws IllegalArgumentException if theDifficulty is null
     */
    public static int computeScore(final Difficulty theDifficulty, final boolean theWon,
                                   final int thePillars, final int theMonstersDefeated,
                                   final int theRoomsExplored, final int theHitPointsLeft) {
        if (theDifficulty == null) {
            throw new IllegalArgumentException("difficulty must not be null");
        }
        int points = thePillars * PILLAR_POINTS + theMonstersDefeated * MONSTER_POINTS
                + theRoomsExplored * ROOM_POINTS;
        if (theWon) {
            points += WIN_BONUS + theHitPointsLeft;
        }
        return (int) Math.round(points * theDifficulty.getScoreMultiplier());
    }

    /** @return the hero's name */
    public String getHeroName() {
        return myHeroName;
    }

    /** @return the hero's class when the game ended */
    public String getHeroClass() {
        return myHeroClass;
    }

    /** @return the difficulty the game was played on */
    public Difficulty getDifficulty() {
        return myDifficulty;
    }

    /** @return true if the hero won */
    public boolean isWon() {
        return myWon;
    }

    /** @return the number of pillars found */
    public int getPillars() {
        return myPillars;
    }

    /** @return the number of monsters defeated */
    public int getMonstersDefeated() {
        return myMonstersDefeated;
    }

    /** @return the number of rooms explored */
    public int getRoomsExplored() {
        return myRoomsExplored;
    }

    /** @return the hit points left when the game ended */
    public int getHitPointsLeft() {
        return myHitPointsLeft;
    }

    /** @return the day the game ended */
    public LocalDate getDate() {
        return myDate;
    }

    /** @return the score */
    public int getScore() {
        return myScore;
    }

    /** @return a one-line summary, such as "Gristle (Warrior, Hard) won: 1820" */
    @Override
    public String toString() {
        return myHeroName + " (" + myHeroClass + ", " + myDifficulty + ") "
                + (myWon ? "won" : "lost") + ": " + myScore;
    }
}
