package src.controller;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import javax.swing.SwingUtilities;
import src.model.Battle;
import src.model.Direction;
import src.model.Dungeon;
import src.model.GameMemento;
import src.model.GameModel;
import src.model.GameRecord;
import src.model.Hero;
import src.model.Monster;
import src.model.SQLiteDatabase;
import src.view.HighScoresDialog;
import src.view.GameView;

/**
 * Connects the game model to the window (the Controller in MVC). It sends
 * the player's actions to the model, and listens to the model (Observer)
 * so it can update the window whenever the game changes.
 *
 * @author Group 7 (Liiban Isse)
 * @version 0.6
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
     * Creates the controller, connects the buttons, keys and menus, starts
     * listening to the model and shows the starting state in the window.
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
        myView.getBattlePanel().setActions(
                () -> playBattleRound(Battle.Action.ATTACK),
                () -> playBattleRound(Battle.Action.SPECIAL),
                () -> playBattleRound(Battle.Action.POTION),
                () -> playBattleRound(Battle.Action.BOMB));
        myView.setHiddenViewAction(() -> myView.showHiddenDungeon(myModel.getDungeon()));
        myView.setSaveLoadActions(this::saveGame, this::loadGame);
        myView.setNewGameAction(this::newGame);
        myView.setHighScoresAction(this::showHighScores);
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
        final String property = theEvent.getPropertyName();
        if (GameModel.ROOM_PROPERTY.equals(property)) {
            enterRoom();
        } else if (GameModel.MESSAGE_PROPERTY.equals(property)) {
            myView.getRoomPanel().showMessage((String) theEvent.getNewValue());
            refreshView();
        } else if (GameModel.GAME_OVER_PROPERTY.equals(property)) {
            final boolean won = (Boolean) theEvent.getNewValue();
            refreshView();
            // Show the dialog after the current click has finished updating the screen.
            SwingUtilities.invokeLater(() -> endGame(won));
        }
    }

    /**
     * Updates the window after the hero enters a room: starts showing a battle
     * if the room has a monster, otherwise hides the battle panel.
     */
    private void enterRoom() {
        if (myModel.isInBattle()) {
            final Monster monster = myModel.getDungeon().getHeroRoom().getMonster();
            myView.getBattlePanel().clearLog();
            myView.getBattlePanel().appendLog("A " + monster.getName() + " attacks!");
            myView.getBattlePanel().setButtonsEnabled(true);
            myView.setBattleVisible(true);
            myView.getRoomPanel().showMessage("A monster blocks your way. Fight!");
        } else {
            myView.setBattleVisible(false);
            myView.getRoomPanel().showMessage("You entered a new room.");
        }
        refreshView();
    }

    /**
     * Plays one battle round with the player's chosen action and shows the
     * result in the battle log.
     *
     * @param theAction attack, special skill or healing potion
     */
    private void playBattleRound(final Battle.Action theAction) {
        if (myModel.isInBattle()) {
            final Monster monster = myModel.getDungeon().getHeroRoom().getMonster();
            final String log = myModel.battleRound(theAction);
            myView.getBattlePanel().appendLog(log);
            myView.getBattlePanel().showMonster(monster);
            if (!myModel.isInBattle()) {
                myView.getBattlePanel().setButtonsEnabled(false);
            }
            refreshView();
        }
    }

    /**
     * Saves the game to a file the player chooses. Saving is not allowed
     * during a battle (SRS FR-SAV-5) or after the game has ended.
     */
    public void saveGame() {
        if (myModel.isInBattle()) {
            myView.getRoomPanel().showMessage("You can't save during a battle.");
        } else if (myModel.isGameOver()) {
            myView.getRoomPanel().showMessage("The game is over, so it can't be saved.");
        } else {
            final File file = myView.chooseSaveFile();
            if (file != null) {
                try {
                    myModel.createMemento().save(file);
                    myView.getRoomPanel().showMessage("Game saved to " + file.getName() + ".");
                } catch (final IOException theException) {
                    myView.showError("The game could not be saved. " + theException.getMessage());
                }
            }
        }
    }

    /**
     * Loads a game from a file the player chooses. The model announces the
     * restored room, so the window updates through propertyChange.
     */
    public void loadGame() {
        final File file = myView.chooseLoadFile();
        if (file != null) {
            try {
                myModel.restore(GameMemento.load(file));
                myView.getRoomPanel().showMessage("Game loaded from " + file.getName() + ".");
            } catch (final IOException | IllegalStateException theException) {
                myView.showError("That file could not be loaded. " + theException.getMessage());
            }
        }
    }

    /**
     * Starts a new game after the player confirms (SRS FR-END-4). The new
     * game opens in a new window, and this window closes only if the player
     * actually started the new game.
     */
    public void newGame() {
        if (myView.confirm("Start a new game? Unsaved progress will be lost.")
                && DungeonAdventure.startNewGame()) {
            myView.dispose();
        }
    }

    /**
     * Shows how the game ended, then the whole dungeon (SRS 3.9).
     *
     * @param theWon true if the hero won
     */
    private void endGame(final boolean theWon) {
        myView.getBattlePanel().setButtonsEnabled(false);
        final GameRecord record = GameRecord.of(myModel.getHero(), myModel.getDungeon(),
                theWon, LocalDate.now());
        saveRecord(record);
        myView.getRoomPanel().showMessage("Final score: " + record.getScore()
                + ". See File > High Scores.");
        myView.showGameOver(theWon);
        myView.showHiddenDungeon(myModel.getDungeon());
    }

    /**
     * Stores a finished game in the high score table. If the database cannot
     * be used, the player is told and the game goes on.
     *
     * @param theRecord the finished game
     */
    private void saveRecord(final GameRecord theRecord) {
        try (SQLiteDatabase db = new SQLiteDatabase(SQLiteDatabase.DEFAULT_URL)) {
            db.saveGameRecord(theRecord);
        } catch (final IllegalStateException theException) {
            myView.showError("Your score could not be saved. " + theException.getMessage());
        }
    }

    /**
     * Shows the best games and how many games were played and won
     * (File > High Scores).
     */
    public void showHighScores() {
        final List<GameRecord> records;
        final int games;
        final int wins;
        try (SQLiteDatabase db = new SQLiteDatabase(SQLiteDatabase.DEFAULT_URL)) {
            records = db.loadHighScores(HighScoresDialog.TABLE_SIZE);
            games = db.countGames();
            wins = db.countWins();
        } catch (final IllegalStateException theException) {
            myView.showError("The high scores could not be loaded. "
                    + theException.getMessage());
            return;
        }
        myView.showHighScores(records, games, wins);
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
     * Shows the current hero, room, map, potions and battle in the window.
     * Movement is disabled during a battle and after the game ends.
     */
    private void refreshView() {
        final Hero hero = myModel.getHero();
        final Dungeon dungeon = myModel.getDungeon();
        myView.getHeroPanel().showHero(hero);
        myView.getRoomPanel().showRoom(dungeon.getHeroRoom());
        myView.getMapPanel().showDungeon(dungeon);
        myView.getRoomPanel().setPotionsEnabled(hero.getHealingPotions() > 0,
                hero.getVisionPotions() > 0);
        myView.getRoomPanel().setHealingVisible(!myModel.isInBattle());
        if (myModel.isInBattle() || myModel.isGameOver()) {
            myView.getRoomPanel().disableDirections();
        }
        final Monster monster = dungeon.getHeroRoom().getMonster();
        if (myModel.isInBattle() && monster != null) {
            myView.getBattlePanel().showMonster(monster);
            myView.getBattlePanel().setPotionEnabled(hero.getHealingPotions() > 0);
            myView.getBattlePanel().setBombEnabled(hero.getBombPotions() > 0);
        }
    }
}