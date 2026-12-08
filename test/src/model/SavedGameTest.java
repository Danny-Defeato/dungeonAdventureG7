package src.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.Random;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link SavedGame} and for the save and restore methods of
 * {@link GameModel}.
 *
 * @author Group 7 (John Nguyen)
 */
class SavedGameTest {

    /** The hero's name. */
    private static final String HERO_NAME = "Conan";

    /** The room the hero starts in. */
    private Room myStart;

    /** The room next to the start, with no monster. */
    private Room myMiddle;

    /** The last room. It has a monster that cannot win a fight. */
    private Room myEnd;

    /** The game under test. */
    private GameModel myModel;

    /** A file used by the save and load tests. */
    private File myFile;

    @BeforeEach
    void setUp() throws IOException {
        myStart = new Room(0, 0);
        myMiddle = new Room(0, 1);
        myEnd = new Room(0, 2);
        myEnd.setMonster(new Ogre("Ogre", new MonsterStats(60, 8, 14, 2, 0.8, 0.2, 5, 10)));
        final Room[][] grid = {{myStart, myMiddle, myEnd}};
        myStart.addDoor(Direction.EAST);
        myMiddle.addDoor(Direction.WEST);
        myMiddle.addDoor(Direction.EAST);
        myEnd.addDoor(Direction.WEST);
        myModel = new GameModel(new Warrior(HERO_NAME), new Dungeon(grid, myStart, myEnd),
                new Random(42));
        myFile = File.createTempFile("savedgame", ".sav");
    }

    @AfterEach
    void cleanUp() {
        myFile.delete();
    }

    /** Checks that a null hero or dungeon is rejected. */
    @Test
    void nullHeroOrDungeonIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new SavedGame(null, myModel.getDungeon()));
        assertThrows(IllegalArgumentException.class,
                () -> new SavedGame(myModel.getHero(), null));
    }

    /** Checks that a null saved game is rejected. */
    @Test
    void restoringNullIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> myModel.restore(null));
    }

    /** Checks that a snapshot does not change when the game does. */
    @Test
    void snapshotIsACopy() {
        final int before = myModel.getHero().getHitPoints();
        final SavedGame savedGame = myModel.createSavedGame();
        myModel.getHero().setHitPoints(1);
        myModel.restore(savedGame);
        assertEquals(before, myModel.getHero().getHitPoints());
    }

    /** Checks that restoring brings back the hero's position. */
    @Test
    void restoreBringsBackThePosition() {
        myModel.move(Direction.EAST);
        final SavedGame savedGame = myModel.createSavedGame();
        myModel.move(Direction.WEST);
        assertEquals(0, myModel.getDungeon().getHeroCol());
        myModel.restore(savedGame);
        assertEquals(1, myModel.getDungeon().getHeroCol());
    }

    /** Checks that restoring puts in a copy, not the objects it had before. */
    @Test
    void restorePutsInNewObjects() {
        final Hero before = myModel.getHero();
        myModel.restore(myModel.createSavedGame());
        assertNotSame(before, myModel.getHero());
        assertEquals(HERO_NAME, myModel.getHero().getName());
    }

    /** Checks that one saved game can be restored more than once. */
    @Test
    void restoreWorksMoreThanOnce() {
        final SavedGame savedGame = myModel.createSavedGame();
        myModel.getHero().setHitPoints(1);
        myModel.restore(savedGame);
        final int first = myModel.getHero().getHitPoints();
        myModel.getHero().setHitPoints(1);
        myModel.restore(savedGame);
        assertEquals(first, myModel.getHero().getHitPoints());
        assertTrue(first > 1);
    }

    /** Checks that restoring tells the listeners about the hero's room once. */
    @Test
    void restoreFiresTheRoomEventOnce() {
        final int[] count = {0};
        final Object[] value = {null};
        myModel.addPropertyChangeListener(event -> {
            if (GameModel.ROOM_PROPERTY.equals(event.getPropertyName())) {
                count[0]++;
                value[0] = event.getNewValue();
            }
        });
        myModel.restore(myModel.createSavedGame());
        assertEquals(1, count[0]);
        assertSame(myModel.getDungeon().getHeroRoom(), value[0]);
    }

    /** Checks that a game saved in a monster room goes back to the battle. */
    @Test
    void restoreStartsTheBattleAgain() {
        myModel.move(Direction.EAST);
        myModel.move(Direction.EAST);
        assertTrue(myModel.isInBattle());
        final SavedGame savedGame = myModel.createSavedGame();
        final GameModel other = new GameModel(new Warrior("Other"), myModel.getDungeon(),
                new Random(1));
        other.restore(savedGame);
        assertTrue(other.isInBattle());
        assertEquals(HERO_NAME, other.getHero().getName());
    }

    /** Checks that a game saved with no monster nearby is not in a battle. */
    @Test
    void restoreOutsideABattleHasNoBattle() {
        myModel.restore(myModel.createSavedGame());
        assertFalse(myModel.isInBattle());
    }

    /** Checks that restoring after a game over lets the player move again. */
    @Test
    void restoreEndsTheGameOver() {
        myEnd.setMonster(new Ogre("Killer", new MonsterStats(5000, 400, 400, 1, 1.0, 0.0, 0, 0)));
        final SavedGame savedGame = myModel.createSavedGame();
        myModel.move(Direction.EAST);
        myModel.move(Direction.EAST);
        for (int round = 0; myModel.isInBattle() && round < 100; round++) {
            myModel.heroAttack();
        }
        assertTrue(myModel.isGameOver());
        myModel.restore(savedGame);
        assertFalse(myModel.isGameOver());
        assertFalse(myModel.isGameWon());
        assertEquals(0, myModel.getDungeon().getHeroCol());
        myModel.move(Direction.EAST);
        assertEquals(1, myModel.getDungeon().getHeroCol());
    }

    /** Checks that a finished game cannot be saved. */
    @Test
    void finishedGameCannotBeSaved() {
        myEnd.setMonster(new Ogre("Killer", new MonsterStats(5000, 400, 400, 1, 1.0, 0.0, 0, 0)));
        myModel.move(Direction.EAST);
        myModel.move(Direction.EAST);
        for (int round = 0; myModel.isInBattle() && round < 100; round++) {
            myModel.heroAttack();
        }
        assertTrue(myModel.isGameOver());
        assertThrows(IllegalStateException.class,
                () -> myModel.createSavedGame());
    }

    /** Checks that a saved game can be read back from a file and restored. */
    @Test
    void saveAndLoadRoundTrip() throws IOException {
        myModel.move(Direction.EAST);
        myModel.getHero().setHitPoints(50);
        myModel.createSavedGame().save(myFile);
        myModel.getHero().setHitPoints(1);
        myModel.move(Direction.WEST);
        myModel.restore(SavedGame.load(myFile));
        assertEquals(50, myModel.getHero().getHitPoints());
        assertEquals(1, myModel.getDungeon().getHeroCol());
        assertEquals(HERO_NAME, myModel.getHero().getName());
    }

    /** Checks that a file that is not a saved game is rejected. */
    @Test
    void loadRejectsAFileThatIsNotASave() throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(myFile))) {
            out.writeObject("just some text");
        }
        final IOException problem = assertThrows(IOException.class,
                () -> SavedGame.load(myFile));
        assertEquals("This file is not a saved game.", problem.getMessage());
    }

    /** Checks that a null file is rejected when saving and when loading. */
    @Test
    void nullFileIsRejected() {
        final SavedGame savedGame = myModel.createSavedGame();
        assertThrows(IllegalArgumentException.class,
                () -> savedGame.save(null));
        assertThrows(IllegalArgumentException.class,
                () -> SavedGame.load(null));
    }
}