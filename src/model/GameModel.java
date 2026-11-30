package src.model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The rules of one game in progress: the hero, the dungeon and what happens
 * when the hero walks into a room. It never touches the GUI. Instead, it tells
 * listeners (the view) when something changes, using
 * {@link PropertyChangeSupport} (Observer).
 *
 * <p>When the hero enters a room with a monster, a {@link Battle} starts. The
 * hero cannot move until the battle is over.
 *
 * @author Group 7 (John Nguyen)
 * @version 0.2
 */
public class GameModel {

    /** The property fired when the hero moves into a room. The new value is the room. */
    public static final String ROOM_PROPERTY = "room";

    /**
     * The property fired once for each message about the room's items, such as
     * finding a potion or falling into a pit. The new value is the message text.
     */
    public static final String MESSAGE_PROPERTY = "message";

    /** The property fired when the hero faints. The new value is true. */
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

    /** True once the hero has fainted. */
    private boolean myGameOver;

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
     * Tells whether the hero has fainted.
     *
     * @return true if the game is over
     */
    public boolean isGameOver() {
        return myGameOver;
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
     * room. If the room has a monster, a battle starts. Nothing happens if the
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
                    myCurrentMonster = room.getMonster();
                    myBattle = new Battle(myHero, myCurrentMonster, myRng);
                    myInBattle = true;
                } else {
                    messages = applyRoomItems(room);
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
     * wins, the monster is removed from the room. If the hero faints, the game
     * is over.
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
        List<String> messages = new ArrayList<>();
        if (myBattle.isOver()) {
            myInBattle = false;
            myBattle = null;
            if (myHero.isAlive()) {
                final Room room = myDungeon.getHeroRoom();
                room.setMonster(null);
                myCurrentMonster = null;
                messages = applyRoomItems(room);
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
            messages.add(myHero.getName() + " has fainted. Game over.");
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
     * Tells the listeners the game is over, if the hero has fainted.
     */
    private void fireGameOverIfNeeded() {
        if (myGameOver) {
            mySupport.firePropertyChange(GAME_OVER_PROPERTY, false, true);
        }
    }

    // TODO (from the UML): createMemento(): GameMemento and restore(theMemento).
}