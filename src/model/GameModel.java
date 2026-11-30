package src.model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Random;

/**
 * /**
 * The model of the game in progress. Holds the hero and the dungeon, handles
 * moving and battling, and notifies listeners such as the view of changes.
 *
 * <p>When the hero enters a room with a monster, a {@link Battle} starts. The
 * hero cannot move until the battle is over. The game ends when the hero
 * faints, or when the hero is in the exit room with all four pillars and no
 * monster left to fight.
 *
 * @author Group 7 (John Nguyen)
 * @version 0.3
 */
public class GameModel {

    /** The property fired when the hero moves into a room. The new value is the room. */
    public static final String ROOM_PROPERTY = "room";

    /**
     * The property fired once when the game ends. The new value is true if the
     * hero won and false if the hero lost.
     */
    public static final String GAME_OVER_PROPERTY = "gameOver";

    /** The hero the player controls. */
    private final Hero myHero;

    /** The dungeon the hero is exploring. */
    private final Dungeon myDungeon;

    /** The shared source of randomness. */
    private final Random myRng;

    /** Tells the listeners when the game changes. */
    private final PropertyChangeSupport mySupport;

    /** The monster in the room the hero is in, or null. */
    private Monster myCurrentMonster;

    /** The battle in progress, or null. */
    private Battle myBattle;

    /** True while the hero is in a battle. */
    private boolean myInBattle;

    /** True once the game has ended, because the hero fainted or won. */
    private boolean myGameOver;

    /** True if the game ended because the hero reached the exit with all the pillars. */
    private boolean myGameWon;

    /**
     * Creates a game with the hero standing in the dungeon's entrance.
     *
     * @param theHero the player's hero, not null
     * @param theDungeon the dungeon to explore, not null
     * @param theRng the shared source of randomness, not null
     * @throws IllegalArgumentException if any argument is null
     */
    public GameModel(final Hero theHero, final Dungeon theDungeon, final Random theRng) {
        if (theHero == null || theDungeon == null || theRng == null) {
            throw new IllegalArgumentException("hero, dungeon and rng must not be null");
        }
        myHero = theHero;
        myDungeon = theDungeon;
        myRng = theRng;
        mySupport = new PropertyChangeSupport(this);
        myCurrentMonster = null;
        myBattle = null;
        myInBattle = false;
        myGameOver = false;
        myGameWon = false;
    }

    /**
     * Returns the hero.
     *
     * @return the player's hero
     */
    public Hero getHero() {
        return myHero;
    }

    /**
     * Returns the dungeon.
     *
     * @return the dungeon being explored
     */
    public Dungeon getDungeon() {
        return myDungeon;
    }

    /**
     * Tells whether the hero is fighting a monster.
     *
     * @return true if a battle is in progress
     */
    public boolean isInBattle() {
        return myInBattle;
    }

    /**
     * Tells whether the game has ended, because the hero fainted or won.
     *
     * @return true if the game is over
     */
    public boolean isGameOver() {
        return myGameOver;
    }

    /**
     * Tells whether the hero won the game.
     *
     * @return true if the hero reached the exit with all the pillars
     */
    public boolean isGameWon() {
        return myGameWon;
    }

    /**
     * Adds a listener that is told when the game changes.
     *
     * @param theListener the listener, not null
     * @throws IllegalArgumentException if the listener is null
     */
    public void addPropertyChangeListener(final PropertyChangeListener theListener) {
        if (theListener == null) {
            throw new IllegalArgumentException("listener must not be null");
        }
        mySupport.addPropertyChangeListener(theListener);
    }

    /**
     * Moves the hero through a door and tells the listeners about the new
     * room. If the room has a monster, a battle starts. If the room is the exit
     * and the hero has all the pillars, the game is won. Nothing happens if the
     * room has no door that way, if a battle is in progress, or if the game
     * is over.
     *
     * @param theDirection the way to move, not null
     * @throws IllegalArgumentException if the direction is null
     */
    public void move(final Direction theDirection) {
        if (theDirection == null) {
            throw new IllegalArgumentException("direction must not be null");
        }
        if (!myInBattle && !myGameOver) {
            final Room room = myDungeon.moveHero(theDirection);
            if (room != null) {
                if (room.getMonster() != null) {
                    myCurrentMonster = room.getMonster();
                    myBattle = new Battle(myHero, myCurrentMonster, myRng);
                    myInBattle = true;
                }
                // TODO (room items): if !myInBattle, use the room's items here
                // (potions, pillars, pits), before the "room" event so the
                // view shows the new hero stats, and before checkForWin so
                // a pillar in the exit room counts. If a room has a
                // monster, its items wait until the hero wins (see
                // battleRound). A pit that makes the hero faint should
                // call endGame(false). Tell the view what happened, for
                // example with a "message" event.
                mySupport.firePropertyChange(ROOM_PROPERTY, null, room);
                if (!myInBattle) {
                    checkForWin(room);
                }
            }
        }
    }

    /**
     * Plays one battle round in which the hero attacks. This is the same as
     * calling {@link #battleRound(Battle.Action)} with ATTACK.
     *
     * @return the battle log for the round, one event per line
     * @throws IllegalStateException if there is no battle in progress
     */
    public String heroAttack() {
        return battleRound(Battle.Action.ATTACK);
    }

    /**
     * Plays one battle round with the action the player chose. If the hero
     * wins, the monster is removed from the room, and the hero wins the game
     * if this is the exit room and the hero has all the pillars. If the hero
     * faints, the game is over.
     *
     * @param theAction what the player chose for the hero, not null
     * @return the battle log for the round, one event per line
     * @throws IllegalArgumentException if the action is null
     * @throws IllegalStateException if there is no battle in progress
     */
    public String battleRound(final Battle.Action theAction) {
        if (theAction == null) {
            throw new IllegalArgumentException("action must not be null");
        }
        if (!myInBattle) {
            throw new IllegalStateException("there is no battle in progress");
        }
        final String log = myBattle.playRound(theAction);
        if (myBattle.isOver()) {
            myInBattle = false;
            myBattle = null;
            if (myHero.isAlive()) {
                final Room room = myDungeon.getHeroRoom();
                room.setMonster(null);
                myCurrentMonster = null;
                // TODO (room items): use the room's items here, before
                // checkForWin, and add what they did to the log.
                checkForWin(room);
            } else {
                endGame(false);
            }
        }
        return log;
    }

    /**
     * Ends the game with a win if the hero is in the exit room with all four
     * pillars. The room must have no monster left to fight.
     *
     * @param theRoom the room the hero is in
     */
    private void checkForWin(final Room theRoom) {
        if (!myGameOver && theRoom.hasExit() && myHero.hasAllPillars()) {
            endGame(true);
        }
    }

    /**
     * Ends the game and tells the listeners, once, how it ended.
     *
     * @param theWon true if the hero won, false if the hero lost
     */
    private void endGame(final boolean theWon) {
        myGameOver = true;
        myGameWon = theWon;
        mySupport.firePropertyChange(GAME_OVER_PROPERTY, null, theWon);
    }

    // TODO (from the UML): createMemento(): GameMemento and restore(theMemento).
}