package src.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests for {@link GameRecord}, the high score methods of
 * {@link SQLiteDatabase}, and the difficulty a {@link Dungeon} remembers.
 *
 * @author Group 7 (Alex Douk)
 */
class GameRecordTest {

    /** The day used for every record in these tests. */
    private static final LocalDate DAY = LocalDate.of(2026, 12, 6);

    @TempDir
    Path tempDir;

    private SQLiteDatabase db;

    @BeforeEach
    void setUp() {
        db = new SQLiteDatabase("jdbc:sqlite:" + tempDir.resolve("test.db"));
    }

    @AfterEach
    void tearDown() {
        db.close();
    }

    /** A record with the given name, result and score; the rest is fixed. */
    private static GameRecord record(final String theName, final boolean theWon,
                                     final int theScore) {
        return new GameRecord(theName, "Warrior", Difficulty.HARD, theWon, 2, 3, 9, 40,
                DAY, theScore);
    }

    private Dungeon buildDungeon(final Difficulty theLevel) {
        return new DungeonBuilder(new MonsterFactory(db), new Random(1))
                .setDifficulty(theLevel).build();
    }

    // ---- score ----

    @Test
    void lossScoresPillarsMonstersAndRoomsTimesTheMultiplier() {
        // (2 * 100 + 3 * 50 + 9 * 10) * 1.0 on Easy
        assertEquals(440, GameRecord.computeScore(Difficulty.EASY, false, 2, 3, 9, 40));
    }

    @Test
    void winAddsTheBonusAndTheHitPointsLeft() {
        final int lost = GameRecord.computeScore(Difficulty.EASY, false, 4, 3, 9, 40);
        final int won = GameRecord.computeScore(Difficulty.EASY, true, 4, 3, 9, 40);
        assertEquals(GameRecord.WIN_BONUS + 40, won - lost);
    }

    @Test
    void harderLevelsScoreMoreForTheSameGame() {
        final int easy = GameRecord.computeScore(Difficulty.EASY, true, 4, 3, 9, 40);
        final int medium = GameRecord.computeScore(Difficulty.MEDIUM, true, 4, 3, 9, 40);
        final int hard = GameRecord.computeScore(Difficulty.HARD, true, 4, 3, 9, 40);
        assertTrue(easy < medium && medium < hard, easy + " " + medium + " " + hard);
        assertEquals(Math.round(easy * Difficulty.HARD.getScoreMultiplier()), hard);
    }

    @Test
    void emptyGameScoresZero() {
        assertEquals(0, GameRecord.computeScore(Difficulty.HARD, false, 0, 0, 0, 0));
    }

    // ---- building a record from a game ----

    @Test
    void recordOfAGameReadsTheHeroAndDungeon() {
        final Dungeon dungeon = buildDungeon(Difficulty.HARD);
        final Hero hero = new Thief("Zed");
        hero.addPillar(new Pillar(Pillar.NAMES.get(0)));
        hero.recordVictory();
        final GameRecord result = GameRecord.of(hero, dungeon, false, DAY);
        assertEquals("Zed", result.getHeroName());
        assertEquals("Thief", result.getHeroClass());
        assertEquals(Difficulty.HARD, result.getDifficulty());
        assertFalse(result.isWon());
        assertEquals(1, result.getPillars());
        assertEquals(1, result.getMonstersDefeated());
        assertEquals(1, result.getRoomsExplored());
        assertEquals(hero.getHitPoints(), result.getHitPointsLeft());
        assertEquals(DAY, result.getDate());
        assertEquals(GameRecord.computeScore(Difficulty.HARD, false, 1, 1, 1,
                hero.getHitPoints()), result.getScore());
    }

    @Test
    void roomsExploredCountsEveryVisitedRoom() {
        final Dungeon dungeon = buildDungeon(Difficulty.MEDIUM);
        final Direction door = dungeon.getHeroRoom().getDoors().iterator().next();
        dungeon.moveHero(door);
        assertEquals(2, dungeon.countVisitedRooms());
        dungeon.moveHero(door.opposite());
        assertEquals(2, dungeon.countVisitedRooms());
    }

    @Test
    void faintedHeroHasNoHitPointsLeft() {
        final Hero hero = new Warrior("Hero");
        hero.takeDamage(hero.getHitPoints() + 50);
        final GameRecord result = GameRecord.of(hero, buildDungeon(Difficulty.EASY),
                false, DAY);
        assertEquals(0, result.getHitPointsLeft());
    }

    @Test
    void badRecordsRejected() {
        assertThrows(IllegalArgumentException.class, () -> GameRecord.of(null,
                buildDungeon(Difficulty.EASY), true, DAY));
        assertThrows(IllegalArgumentException.class, () -> new GameRecord(" ", "Thief",
                Difficulty.EASY, true, 0, 0, 0, 0, DAY, 0));
        assertThrows(IllegalArgumentException.class, () -> new GameRecord("A", "Thief",
                Difficulty.EASY, true, Pillar.TOTAL + 1, 0, 0, 0, DAY, 0));
        assertThrows(IllegalArgumentException.class, () -> new GameRecord("A", "Thief",
                Difficulty.EASY, true, 0, 0, 0, 0, DAY, -1));
        assertThrows(IllegalArgumentException.class, () -> new GameRecord("A", "Thief",
                null, true, 0, 0, 0, 0, DAY, 0));
    }

    // ---- difficulty remembered by the dungeon ----

    @Test
    void dungeonRemembersItsDifficulty() {
        for (final Difficulty level : Difficulty.values()) {
            assertEquals(level, buildDungeon(level).getDifficulty());
        }
        assertEquals(Difficulty.MEDIUM,
                new DungeonBuilder(new MonsterFactory(db), new Random(1)).build()
                        .getDifficulty());
    }

    @Test
    void difficultySurvivesSaveAndLoad() {
        final GameModel model = new GameModel(new Warrior("Hero"),
                buildDungeon(Difficulty.HARD), new Random(1));
        final SavedGame savedGame = model.createSavedGame();
        assertEquals(Difficulty.HARD, savedGame.getDungeon().getDifficulty());
    }

    // ---- database ----

    @Test
    void savedRecordComesBackTheSame() {
        final GameRecord saved = new GameRecord("Gristle", "Champion", Difficulty.MEDIUM,
                true, 4, 6, 18, 77, DAY, 1234);
        db.saveGameRecord(saved);
        final List<GameRecord> loaded = db.loadHighScores(10);
        assertEquals(1, loaded.size());
        final GameRecord back = loaded.get(0);
        assertEquals(saved.toString(), back.toString());
        assertEquals(saved.getPillars(), back.getPillars());
        assertEquals(saved.getMonstersDefeated(), back.getMonstersDefeated());
        assertEquals(saved.getRoomsExplored(), back.getRoomsExplored());
        assertEquals(saved.getHitPointsLeft(), back.getHitPointsLeft());
        assertEquals(saved.getDate(), back.getDate());
    }

    @Test
    void highScoresAreBestFirstAndLimited() {
        db.saveGameRecord(record("Low", false, 100));
        db.saveGameRecord(record("High", true, 900));
        db.saveGameRecord(record("Middle", false, 500));
        db.saveGameRecord(record("AlsoMiddle", false, 500));
        final List<GameRecord> top = db.loadHighScores(3);
        assertEquals(3, top.size());
        assertEquals("High", top.get(0).getHeroName());
        assertEquals("Middle", top.get(1).getHeroName());
        assertEquals("AlsoMiddle", top.get(2).getHeroName());
    }

    @Test
    void countsGamesAndWins() {
        assertEquals(0, db.countGames());
        assertEquals(0, db.countWins());
        db.saveGameRecord(record("A", true, 10));
        db.saveGameRecord(record("B", false, 20));
        db.saveGameRecord(record("C", true, 30));
        assertEquals(3, db.countGames());
        assertEquals(2, db.countWins());
    }

    @Test
    void recordsStayAfterReopening() {
        final String url = db.getUrl();
        db.saveGameRecord(record("Kept", true, 50));
        db.close();
        db = new SQLiteDatabase(url);
        assertEquals("Kept", db.loadHighScores(1).get(0).getHeroName());
    }

    @Test
    void badDatabaseArgumentsRejected() {
        assertThrows(IllegalArgumentException.class, () -> db.saveGameRecord(null));
        assertThrows(IllegalArgumentException.class, () -> db.loadHighScores(0));
    }
}