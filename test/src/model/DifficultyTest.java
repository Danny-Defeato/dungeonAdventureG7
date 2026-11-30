package src.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests for {@link Difficulty} and {@link DungeonBuilder#setDifficulty}.
 *
 * @author Group 7 (Alex Douk)
 */
class DifficultyTest {

    /** How many dungeons are built when comparing levels. */
    private static final int SEEDS = 100;

    /** Index of the ordinary room count in a tally. */
    private static final int ROOMS = 0;

    /** Index of the monster count in a tally. */
    private static final int MONSTERS = 1;

    /** Index of the potion count in a tally. */
    private static final int POTIONS = 2;

    /** Index of the pit count in a tally. */
    private static final int PITS = 3;

    @TempDir
    Path tempDir;

    private SQLiteDatabase db;
    private MonsterFactory factory;

    @BeforeEach
    void setUp() {
        db = new SQLiteDatabase("jdbc:sqlite:" + tempDir.resolve("test.db"));
        factory = new MonsterFactory(db);
    }

    @AfterEach
    void tearDown() {
        db.close();
    }

    private Dungeon build(final long seed, final Difficulty level) {
        return new DungeonBuilder(factory, new Random(seed)).setDifficulty(level).build();
    }

    private static boolean isOrdinary(final Room room) {
        return !room.hasEntrance() && !room.hasExit() && !room.hasPillar();
    }

    /** Counts ordinary rooms, monsters, potions and pits over many dungeons. */
    private int[] tally(final Difficulty level) {
        final int[] totals = new int[PITS + 1];
        for (long seed = 0; seed < SEEDS; seed++) {
            final Dungeon d = build(seed, level);
            for (int r = 0; r < d.getRows(); r++) {
                for (int c = 0; c < d.getCols(); c++) {
                    final Room room = d.getRoom(r, c);
                    if (!isOrdinary(room)) {
                        continue;
                    }
                    totals[ROOMS]++;
                    if (room.getMonster() != null) {
                        totals[MONSTERS]++;
                    }
                    for (final RoomItem item : room.getItems()) {
                        totals[item instanceof Pit ? PITS : POTIONS]++;
                    }
                }
            }
        }
        return totals;
    }

    private static double share(final int[] theTally, final int theKind) {
        return (double) theTally[theKind] / theTally[ROOMS];
    }

    @Test
    void mediumUsesTheStandardSrsValues() {
        assertEquals(DungeonBuilder.DEFAULT_SIZE, Difficulty.MEDIUM.getSize());
        assertEquals(DungeonBuilder.MONSTER_CHANCE, Difficulty.MEDIUM.getMonsterChance());
        assertEquals(DungeonBuilder.ITEM_CHANCE, Difficulty.MEDIUM.getPotionChance());
        assertEquals(DungeonBuilder.ITEM_CHANCE, Difficulty.MEDIUM.getPitChance());
        assertEquals(Pit.DEFAULT_MAX_DAMAGE, Difficulty.MEDIUM.getPitMaxDamage());
    }

    @Test
    void mediumBuildsTheSameDungeonAsNoDifficulty() {
        final Dungeon plain = new DungeonBuilder(factory, new Random(42)).build();
        assertEquals(plain.toString(), build(42, Difficulty.MEDIUM).toString());
    }

    @Test
    void everyLevelBuildsATraversableDungeonOfItsSize() {
        for (final Difficulty level : Difficulty.values()) {
            assertTrue(level.getSize() >= DungeonBuilder.MIN_SIZE, level.name());
            for (long seed = 0; seed < 20; seed++) {
                final Dungeon d = build(seed, level);
                assertEquals(level.getSize(), d.getRows());
                assertEquals(level.getSize(), d.getCols());
                assertTrue(d.isTraversable(), level + " seed " + seed);
            }
        }
    }

    @Test
    void harderLevelsAreLarger() {
        assertTrue(Difficulty.EASY.getSize() < Difficulty.MEDIUM.getSize());
        assertTrue(Difficulty.MEDIUM.getSize() < Difficulty.HARD.getSize());
    }

    @Test
    void harderLevelsHaveMoreMonstersAndPitsAndFewerPotions() {
        final int[] easy = tally(Difficulty.EASY);
        final int[] medium = tally(Difficulty.MEDIUM);
        final int[] hard = tally(Difficulty.HARD);
        for (final int kind : new int[] {MONSTERS, PITS}) {
            assertTrue(share(easy, kind) < share(medium, kind), "kind " + kind);
            assertTrue(share(medium, kind) < share(hard, kind), "kind " + kind);
        }
        assertTrue(share(easy, POTIONS) > share(medium, POTIONS));
        assertTrue(share(medium, POTIONS) > share(hard, POTIONS));
    }

    @Test
    void pitsUseTheLevelsMaximumDamage() {
        for (final Difficulty level : Difficulty.values()) {
            final Random rng = new Random(5);
            int most = 0;
            for (long seed = 0; seed < 20; seed++) {
                final Dungeon d = build(seed, level);
                for (int r = 0; r < d.getRows(); r++) {
                    for (int c = 0; c < d.getCols(); c++) {
                        for (final RoomItem item : d.getRoom(r, c).getItems()) {
                            if (item instanceof Pit) {
                                for (int i = 0; i < 50; i++) {
                                    final Hero hero = new Warrior("Hero");
                                    item.applyTo(hero, rng);
                                    most = Math.max(most,
                                            hero.getMaxHitPoints() - hero.getHitPoints());
                                }
                            }
                        }
                    }
                }
            }
            assertEquals(level.getPitMaxDamage(), most, level.name());
        }
    }

    @Test
    void setSizeAfterDifficultyChangesOnlyTheSize() {
        final Dungeon d = new DungeonBuilder(factory, new Random(3))
                .setDifficulty(Difficulty.HARD).setSize(4, 6).build();
        assertEquals(4, d.getRows());
        assertEquals(6, d.getCols());
    }

    @Test
    void nullDifficultyRejected() {
        final DungeonBuilder b = new DungeonBuilder(factory, new Random(1));
        assertThrows(IllegalArgumentException.class, () -> b.setDifficulty(null));
    }

    @Test
    void displayNamesAreShownToThePlayer() {
        assertEquals("Easy", Difficulty.EASY.toString());
        assertEquals("Medium", Difficulty.MEDIUM.toString());
        assertEquals("Hard", Difficulty.HARD.toString());
    }
}
