package src.model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The model of the game in progress. Holds the hero and the dungeon, handles
 * moving and battling, and notifies listeners such as the view of changes.
 *
 * <p>When the hero enters a room with a monster, a {@link Battle} starts. The
 * hero cannot move until the battle is over. A hero that wins enough battles
 * evolves into a stronger class. The game ends when the hero faints, or when
 * the hero is in the exit room with all four pillars and no monster left to
 * fight.
 *
 * @author Group 7 (John Nguyen)
 * @version 0.5
 */
public class GameModel {

    /** Message when the hero faints. */
    private static final String FAINTED_FORMAT = "%s has fainted. Game over.";

    /** Last line of the battle log when the hero evolves. */
    private static final String EVOLVED_FORMAT = "%s evolved into the %s! Fully healed.";

    /**
     * The property fired when the hero moves into a room. The new value is
     * the room.
     */
    public static final String ROOM_PROPERTY = "room";

    /**
     * The property fired once for each message about the room's items, such as
     * finding a potion or falling into a pit. The new value is the message
     * text.
     */
    public static final String MESSAGE_PROPERTY = "message";

    /**
     * The property fired once when the game ends. The new value is true if the
     * hero won and false if the hero lost.
     */
    public static final String GAME_OVER_PROPERTY = "gameOver";

    /** The hero the player controls. */
    private Hero myHero;

    /** The dungeon the hero is exploring. */
    private Dungeon myDungeon;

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

    /** True if the game ended because the hero won. */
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
                List<String> messages = new ArrayList<>();
                if (room.getMonster() != null) {
                    startBattle(room.getMonster());
                } else {
                    messages = applyRoomItems(room);
                    checkForWin(room);
                }
                mySupport.firePropertyChange(ROOM_PROPERTY, null, room);
                fireMessages(messages);
                fireGameOverIfNeeded();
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
     * wins, the monster is removed from the room and the hero evolves if it has
     * won enough battles. The hero then wins the game if this is the exit room
     * and it has all the pillars. If the hero faints, the game is over.
     *
     * @param theAction what the player chose for the hero, not null
     * @return the battle log for the round, one event per line. If the hero
     *         evolves, the last line says so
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
        String log = myBattle.playRound(theAction);
        List<String> messages = new ArrayList<>();
        if (myBattle.isOver()) {
            myInBattle = false;
            myBattle = null;
            if (myHero.isAlive()) {
                final Room room = myDungeon.getHeroRoom();
                room.setMonster(null);
                myCurrentMonster = null;
                myHero.recordVictory();
                if (myHero.canEvolve()) {
                    log = log + evolveHero();
                }
                messages.addAll(applyRoomItems(room));
                checkForWin(room);
            } else {
                myGameOver = true;
            }
        }
        fireMessages(messages);
        fireGameOverIfNeeded();
        return log;
    }

    /**
     * Applies every item in a room to the hero, in the order they were placed.
     * A collectible item (a potion or a pillar) is removed from the room
     * afterward. A pit is not collectible, so it stays and hurts the hero again
     * on every visit. If the hero faints, the remaining items are skipped and
     * the game is over.
     *
     * @param theRoom the room the hero is in, not null
     * @return the messages to show the player, in order; never null
     */
    private List<String> applyRoomItems(final Room theRoom) {
        final List<String> messages = new ArrayList<>();
        for (final RoomItem item : theRoom.getItems()) {
            if (myHero.isAlive()) {
                final String message = item.applyTo(myHero, myRng);
                if (item.isCollectible()) {
                    theRoom.removeItem(item);
                }
                if (!message.isEmpty()) {
                    messages.add(message);
                }
            }
        }
        if (!myHero.isAlive()) {
            myGameOver = true;
            messages.add(String.format(FAINTED_FORMAT, myHero.getName()));
        }
        return messages;
    }

    /**
     * Tells the listeners each message, in order.
     *
     * @param theMessages the messages to send, not null
     */
    private void fireMessages(final List<String> theMessages) {
        for (final String message : theMessages) {
            mySupport.firePropertyChange(MESSAGE_PROPERTY, null, message);
        }
    }

    /**
     * Ends the game with a win if the hero is in the exit room with all four
     * pillars. The room must have no monster left to fight.
     *
     * @param theRoom the room the hero is in
     */
    private void checkForWin(final Room theRoom) {
        if (!myGameOver && theRoom.hasExit() && myHero.hasAllPillars()) {
            myGameOver = true;
            myGameWon = true;
        }
    }

    /**
     * Tells the listeners, once, that the game is over and how it ended, if
     * it has ended.
     */
    private void fireGameOverIfNeeded() {
        if (myGameOver) {
            mySupport.firePropertyChange(GAME_OVER_PROPERTY, null, myGameWon);
        }
    }

    /**
     * Replaces the hero with the stronger hero it evolves into.
     *
     * @return the line for the end of the battle log
     */
    private String evolveHero() {
        myHero = myHero.evolve();
        return String.format(EVOLVED_FORMAT, myHero.getName(),
                myHero.getClass().getSimpleName());
    }

    /**
     * Starts a battle between the hero and a monster.
     *
     * @param theMonster the monster in the hero's room, not null
     */
    private void startBattle(final Monster theMonster) {
        myCurrentMonster = theMonster;
        myBattle = new Battle(myHero, theMonster, myRng);
        myInBattle = true;
    }

    /**
     * Takes a snapshot of the hero and the dungeon as they are now. The
     * snapshot is a copy, so it does not change as the game goes on.
     *
     * @return a saved game with copies of the hero and dungeon
     * @throws IllegalStateException if the game is over
     */
    public SavedGame createSavedGame() {
        if (myGameOver) {
            throw new IllegalStateException("a finished game cannot be saved");
        }
        return new SavedGame(myHero, myDungeon);
    }

    /**
     * Puts the game back the way it was in a saved game. Afterward, it tells
     * the listeners about the hero's room, and starts the battle again if a
     * monster is in that room. The saved game is copied, so it can be
     * restored more than once.
     *
     * @param theSavedGame the saved game to go back to, not null
     * @throws IllegalArgumentException if the saved game is null
     */
    public void restore(final SavedGame theSavedGame) {
        if (theSavedGame == null) {
            throw new IllegalArgumentException("saved game must not be null");
        }
        final SavedGame copy = new SavedGame(theSavedGame.getHero(), theSavedGame.getDungeon());
        myHero = copy.getHero();
        myDungeon = copy.getDungeon();
        myCurrentMonster = null;
        myBattle = null;
        myInBattle = false;
        myGameOver = false;
        myGameWon = false;
        final Room room = myDungeon.getHeroRoom();
        if (room.getMonster() != null) {
            startBattle(room.getMonster());
        }
        mySupport.firePropertyChange(ROOM_PROPERTY, null, room);
    }
}