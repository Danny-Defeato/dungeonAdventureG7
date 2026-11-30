package src.controller;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Random;
import src.model.Direction;
import src.model.Dungeon;
import src.model.GameModel;
import src.model.Hero;
import src.view.GameView;

/**
 * Connects the game model to the window (the Controller in MVC). It sends
 * the player's actions to the model, and listens to the model (Observer)
 * so it can update the window whenever the game changes.
 *
 * @author Group 7 (Liiban Isse)
 * @version 0.3
 */
public class GameController implements PropertyChangeListener {

    /** How many rooms around the hero a vision potion reveals. */
    private static final int VISION_RANGE = 1;

    /** The game window. */
    private final GameView myView;

    /** The game: the hero, the dungeon and the rules. */
    private final GameModel myModel;

    /** Source of randomness for healing amounts. */
    private final Random myRandom = new Random();

    /**
     * Creates the controller, connects the buttons, starts listening to the
     * model and shows the starting state in the window.
     *
     * @param theView the game window
     * @param theModel the game model
     * @throws IllegalArgumentException if either argument is null
     */
    public GameController(final GameView theView, final GameModel theModel) {
        if (theView == null || theModel == null) {
            throw new IllegalArgumentException("view and model must not be null");
        }
        myView = theView;
        myModel = theModel;
        myModel.addPropertyChangeListener(this);
        myView.getRoomPanel().setMoveAction(this::move);
        myView.setKeyMoveAction(this::move);
        myView.getRoomPanel().setPotionActions(this::useHealingPotion,
                this::useVisionPotion);
        myView.setHiddenViewAction(() -> myView.showHiddenDungeon(myModel.getDungeon()));
        myView.getRoomPanel().showMessage("You are at the entrance. Find the four pillars!");
        refreshView();
    }

    /**
     * Asks the model to move the hero. The window updates when the model
     * announces the new room (see propertyChange).
     *
     * @param theDirection the direction to move
     */
    public void move(final Direction theDirection) {
        myModel.move(theDirection);
    }

    /**
     * Called by the model when the game changes (Observer pattern).
     *
     * @param theEvent describes what changed
     */
    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {
        if (GameModel.ROOM_PROPERTY.equals(theEvent.getPropertyName())) {
            myView.getRoomPanel().showMessage("You entered a new room.");
            refreshView();
        }
    }

    /**
     * Uses one healing potion, if the hero has one, and updates the window.
     */
    public void useHealingPotion() {
        final Hero hero = myModel.getHero();
        final int before = hero.getHitPoints();
        if (hero.useHealingPotion(myRandom)) {
            final int healed = hero.getHitPoints() - before;
            myView.getRoomPanel().showMessage("You drank a healing potion and recovered "
                    + healed + " HP.");
            refreshView();
        }
    }

    /**
     * Uses one vision potion, if the hero has one, reveals the nearby rooms
     * and updates the window.
     */
    public void useVisionPotion() {
        if (myModel.getHero().useVisionPotion()) {
            revealNearbyRooms();
            myView.getRoomPanel().showMessage("The vision potion reveals the rooms around you.");
            refreshView();
        }
    }

    /**
     * Reveals the hero's room and the rooms around it (up to 8), staying
     * inside the dungeon. TODO: move into GameModel.
     */
    private void revealNearbyRooms() {
        final Dungeon dungeon = myModel.getDungeon();
        final int heroRow = dungeon.getHeroRow();
        final int heroCol = dungeon.getHeroCol();
        for (int row = heroRow - VISION_RANGE; row <= heroRow + VISION_RANGE; row++) {
            for (int col = heroCol - VISION_RANGE; col <= heroCol + VISION_RANGE; col++) {
                if (row >= 0 && row < dungeon.getRows()
                        && col >= 0 && col < dungeon.getCols()) {
                    dungeon.getRoom(row, col).setRevealed(true);
                }
            }
        }
    }

    /**
     * Shows the current hero, room, map and potion buttons in the window.
     */
    private void refreshView() {
        final Hero hero = myModel.getHero();
        final Dungeon dungeon = myModel.getDungeon();
        myView.getHeroPanel().showHero(hero);
        myView.getRoomPanel().showRoom(dungeon.getHeroRoom());
        myView.getMapPanel().showDungeon(dungeon);
        myView.getRoomPanel().setPotionsEnabled(hero.getHealingPotions() > 0,
                hero.getVisionPotions() > 0);
    }
}