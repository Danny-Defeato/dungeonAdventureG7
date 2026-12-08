package src.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for hero evolution: the victory count on {@link Hero}, the evolved
 * classes, and the way {@link GameModel} evolves the hero after a battle.
 *
 * @author Group 7 (John Nguyen)
 */
class EvolutionTest {

    /** The hero's name. */
    private static final String NAME = "Conan";

    /** The heroes that can evolve, one of each class. */
    private Hero[] myHeroes;

    /** The names of the classes the heroes evolve into, in the same order. */
    private String[] myEvolvedNames;

    @BeforeEach
    void setUp() {
        myHeroes = new Hero[] {new Warrior(NAME), new Priestess(NAME), new Thief(NAME)};
        myEvolvedNames = new String[] {"Champion", "Archpriestess", "Assassin"};
    }

    /** Gives a hero enough victories to evolve. */
    private static void winEnoughBattles(final Hero theHero) {
        for (int i = 0; i < Hero.VICTORIES_TO_EVOLVE; i++) {
            theHero.recordVictory();
        }
    }

    /** Checks that a new hero has no victories and cannot evolve. */
    @Test
    void newHeroHasNoVictoriesAndCannotEvolve() {
        for (final Hero hero : myHeroes) {
            assertEquals(0, hero.getVictories());
            assertFalse(hero.canEvolve());
            assertFalse(hero.isEvolved());
        }
    }

    /** Checks that each recorded victory is counted. */
    @Test
    void recordVictoryCountsBattles() {
        final Hero hero = myHeroes[0];
        hero.recordVictory();
        hero.recordVictory();
        assertEquals(2, hero.getVictories());
    }

    /** Checks that a hero can evolve only after enough victories. */
    @Test
    void heroCanEvolveAfterEnoughVictories() {
        final Hero hero = myHeroes[0];
        for (int i = 1; i < Hero.VICTORIES_TO_EVOLVE; i++) {
            hero.recordVictory();
            assertFalse(hero.canEvolve());
        }
        hero.recordVictory();
        assertTrue(hero.canEvolve());
    }

    /** Checks that evolving too early is rejected. */
    @Test
    void evolvingTooEarlyIsRejected() {
        for (final Hero hero : myHeroes) {
            assertThrows(IllegalStateException.class,
                    () -> hero.evolve());
        }
    }

    /** Checks that each class evolves into its own stronger class. */
    @Test
    void eachClassEvolvesIntoItsOwnClass() {
        for (int i = 0; i < myHeroes.length; i++) {
            winEnoughBattles(myHeroes[i]);
            final Hero evolved = myHeroes[i].evolve();
            assertEquals(myEvolvedNames[i], evolved.getClass().getSimpleName());
            assertTrue(evolved.isEvolved());
        }
    }

    /** Checks that an evolved Warrior is still a Warrior. */
    @Test
    void evolvedWarriorIsStillAWarrior() {
        winEnoughBattles(myHeroes[0]);
        assertTrue(myHeroes[0].evolve() instanceof Warrior);
    }

    /** Checks that an evolved hero has more hit points and a faster attack. */
    @Test
    void evolvedHeroIsStronger() {
        for (final Hero hero : myHeroes) {
            winEnoughBattles(hero);
            final Hero evolved = hero.evolve();
            assertTrue(evolved.getMaxHitPoints() > hero.getMaxHitPoints());
            assertTrue(evolved.getAttackSpeed() > hero.getAttackSpeed());
        }
    }

    /** Checks that the evolved hero keeps the old hero's items and progress. */
    @Test
    void evolvedHeroKeepsWhatTheHeroHad() {
        final Hero hero = myHeroes[0];
        hero.addHealingPotion();
        hero.addHealingPotion();
        hero.addVisionPotion();
        hero.addPillar(new Pillar(Pillar.NAMES.get(0)));
        winEnoughBattles(hero);
        hero.recordVictory();
        final Hero evolved = hero.evolve();
        assertEquals(NAME, evolved.getName());
        assertEquals(2, evolved.getHealingPotions());
        assertEquals(1, evolved.getVisionPotions());
        assertEquals(1, evolved.getPillars().size());
        assertEquals(Hero.VICTORIES_TO_EVOLVE + 1, evolved.getVictories());
    }

    /** Checks that the evolved hero starts with full hit points. */
    @Test
    void evolvedHeroStartsWithFullHitPoints() {
        final Hero hero = myHeroes[1];
        hero.takeDamage(60);
        winEnoughBattles(hero);
        final Hero evolved = hero.evolve();
        assertEquals(evolved.getMaxHitPoints(), evolved.getHitPoints());
    }

    /** Checks that evolving does not change the old hero. */
    @Test
    void evolvingLeavesTheOldHeroAlone() {
        final Hero hero = myHeroes[2];
        winEnoughBattles(hero);
        final Hero evolved = hero.evolve();
        assertNotSame(hero, evolved);
        assertFalse(hero.isEvolved());
    }

    /** Checks that an evolved hero cannot evolve again. */
    @Test
    void evolvedHeroCannotEvolveAgain() {
        for (final Hero hero : myHeroes) {
            winEnoughBattles(hero);
            final Hero evolved = hero.evolve();
            for (int i = 0; i < 10; i++) {
                evolved.recordVictory();
            }
            assertFalse(evolved.canEvolve());
            assertThrows(IllegalStateException.class,
                    () -> evolved.evolve());
        }
    }

    // GameModel

    /** Builds a row of rooms, each after the first with a weak monster. */
    private static Dungeon weakMonsterRow(final int theRooms) {
        final Room[][] grid = new Room[1][theRooms];
        for (int i = 0; i < theRooms; i++) {
            grid[0][i] = new Room(0, i);
            if (i > 0) {
                grid[0][i - 1].addDoor(Direction.EAST);
                grid[0][i].addDoor(Direction.WEST);
                grid[0][i].setMonster(
                        new Ogre("Ogre", new MonsterStats(1, 1, 1, 1, 0.0, 0.0, 0, 0)));
            }
        }
        grid[0][theRooms - 1].addItem(new Exit());
        return new Dungeon(grid, grid[0][0], grid[0][theRooms - 1]);
    }

    /**
     * Moves the hero east and fights until the battle is over.
     *
     * @return the whole battle log
     */
    private static String enterAndWin(final GameModel theModel) {
        final StringBuilder log = new StringBuilder();
        theModel.move(Direction.EAST);
        for (int round = 0; theModel.isInBattle() && round < 100; round++) {
            log.append(theModel.heroAttack());
        }
        return log.toString();
    }

    /** Checks that the model evolves the hero after enough won battles. */
    @Test
    void modelEvolvesTheHeroAfterEnoughWins() {
        final GameModel model = new GameModel(new Warrior(NAME),
                weakMonsterRow(Hero.VICTORIES_TO_EVOLVE + 2), new Random(5));
        for (int i = 1; i < Hero.VICTORIES_TO_EVOLVE; i++) {
            assertFalse(enterAndWin(model).contains("evolved"));
            assertFalse(model.getHero().isEvolved());
        }
        final String log = enterAndWin(model);
        assertTrue(model.getHero().isEvolved());
        assertEquals("Champion", model.getHero().getClass().getSimpleName());
        assertTrue(log.endsWith("Conan evolved into the Champion! Fully healed."));
    }

    /** Checks that the model does not evolve the hero a second time. */
    @Test
    void modelEvolvesTheHeroOnlyOnce() {
        final GameModel model = new GameModel(new Thief(NAME),
                weakMonsterRow(Hero.VICTORIES_TO_EVOLVE + 5), new Random(5));
        int evolutions = 0;
        for (int i = 0; i < Hero.VICTORIES_TO_EVOLVE + 3; i++) {
            if (enterAndWin(model).contains("evolved into")) {
                evolutions++;
            }
        }
        assertEquals(1, evolutions);
        assertEquals(Hero.VICTORIES_TO_EVOLVE + 3, model.getHero().getVictories());
    }

    /** Checks that an evolved hero keeps its pillars and can win the game. */
    @Test
    void evolvedHeroCanStillWinTheGame() {
        final Hero hero = new Priestess(NAME);
        for (final String name : Pillar.NAMES) {
            hero.addPillar(new Pillar(name));
        }
        final GameModel model = new GameModel(hero,
                weakMonsterRow(Hero.VICTORIES_TO_EVOLVE + 2), new Random(5));
        for (int i = 0; i < Hero.VICTORIES_TO_EVOLVE; i++) {
            enterAndWin(model);
        }
        assertEquals("Archpriestess", model.getHero().getClass().getSimpleName());
        assertTrue(model.getHero().hasAllPillars());
        enterAndWin(model);
        assertTrue(model.isGameOver());
        assertTrue(model.isGameWon());
    }

    /** Checks that a saved game keeps the evolved hero. */
    @Test
    void savedGameKeepsTheEvolvedHero() {
        final GameModel model = new GameModel(new Warrior(NAME),
                weakMonsterRow(Hero.VICTORIES_TO_EVOLVE + 3), new Random(5));
        for (int i = 0; i < Hero.VICTORIES_TO_EVOLVE; i++) {
            enterAndWin(model);
        }
        final SavedGame savedGame = model.createSavedGame();
        model.restore(savedGame);
        assertEquals("Champion", model.getHero().getClass().getSimpleName());
        assertEquals(Hero.VICTORIES_TO_EVOLVE, model.getHero().getVictories());
    }

    /**
     * Checks that the evolution line goes into the battle log and not into
     * the room message. The room shows one message at a time, so an item
     * message sent in the same step would have replaced the evolution line.
     */
    @Test
    void evolutionLineGoesInTheBattleLogAndLeavesTheItemMessage() {
        final Dungeon dungeon = weakMonsterRow(Hero.VICTORIES_TO_EVOLVE + 2);
        final GameModel model = new GameModel(new Warrior(NAME), dungeon, new Random(5));
        for (int i = 1; i < Hero.VICTORIES_TO_EVOLVE; i++) {
            enterAndWin(model);
        }
        dungeon.getRoom(0, dungeon.getHeroRoom().getCol() + 1).addItem(new VisionPotion());
        final List<String> messages = new ArrayList<>();
        model.addPropertyChangeListener(event -> {
            if (GameModel.MESSAGE_PROPERTY.equals(event.getPropertyName())) {
                messages.add((String) event.getNewValue());
            }
        });
        final String log = enterAndWin(model);
        assertEquals(1, messages.size());
        assertTrue(messages.get(0).contains("Vision Potion"));
        assertTrue(log.contains("\nConan evolved into the Champion! Fully healed."));
    }

    // Evolved skills and perks

    /** How many times each skill is repeated when its range is measured. */
    private static final int TRIALS = 3000;

    /** A target with so many hit points that it never faints or heals. */
    private static Ogre dummy() {
        return new Ogre("Ogre", new MonsterStats(1_000_000, 1, 1, 1, 0.0, 0.0, 0, 0));
    }

    /** Makes an evolved hero out of a base hero. */
    private static Hero evolved(final Hero theHero) {
        winEnoughBattles(theHero);
        return theHero.evolve();
    }

    /** Counts how many times a piece of text appears in another. */
    private static int count(final String theText, final String thePart) {
        int found = 0;
        int at = theText.indexOf(thePart);
        while (at >= 0) {
            found++;
            at = theText.indexOf(thePart, at + 1);
        }
        return found;
    }

    /**
     * Checks that the Executioner's Blow always hits for 70 to 130, both ends
     * included. Never missing is what sets it apart from the Crushing Blow.
     */
    @Test
    void executionersBlowAlwaysHitsForItsWholeRange() {
        final Hero champion = evolved(new Warrior(NAME));
        final Ogre target = dummy();
        final Random rng = new Random(11);
        int lowest = Integer.MAX_VALUE;
        int highest = 0;
        for (int i = 0; i < TRIALS; i++) {
            final int before = target.getHitPoints();
            champion.specialSkill(target, rng);
            final int damage = before - target.getHitPoints();
            lowest = Math.min(lowest, damage);
            highest = Math.max(highest, damage);
        }
        assertEquals(70, lowest);
        assertEquals(130, highest);
    }

    /**
     * Checks that the Executioner's Blow finishes a monster at exactly 30
     * percent of its hit points. The edge value is where an off-by-one
     * mistake would hide.
     */
    @Test
    void executionersBlowFinishesAMonsterAtThirtyPercent() {
        final Hero champion = evolved(new Warrior(NAME));
        final Ogre target = new Ogre("Ogre", new MonsterStats(1000, 1, 1, 1, 0.0, 0.0, 0, 0));
        target.takeDamage(700);
        final String result = champion.specialSkill(target, new Random(11));
        assertFalse(target.isAlive());
        assertTrue(result.contains("finishes off"));
    }

    /**
     * Checks that the Executioner's Blow does not finish a monster just above
     * 30 percent and deals normal blow damage instead.
     */
    @Test
    void executionersBlowDoesNotFinishAMonsterAboveThirtyPercent() {
        final Hero champion = evolved(new Warrior(NAME));
        final Ogre target = new Ogre("Ogre", new MonsterStats(1000, 1, 1, 1, 0.0, 0.0, 0, 0));
        target.takeDamage(699);
        champion.specialSkill(target, new Random(11));
        assertTrue(target.isAlive());
        final int lost = 301 - target.getHitPoints();
        assertTrue(lost >= 70 && lost <= 130);
    }

    /**
     * Checks that the Archpriestess heals 40 to 70 and smites for 15 to 30 in
     * the same turn, both ends of each range included.
     */
    @Test
    void archpriestessHealsAndSmitesInOneTurn() {
        final Random rng = new Random(11);
        int lowestHeal = Integer.MAX_VALUE;
        int highestHeal = 0;
        int lowestSmite = Integer.MAX_VALUE;
        int highestSmite = 0;
        for (int i = 0; i < TRIALS; i++) {
            final Hero hero = evolved(new Priestess(NAME));
            final Ogre target = dummy();
            hero.takeDamage(90);
            hero.specialSkill(target, rng);
            final int healed = hero.getHitPoints() - 10;
            final int smite = 1_000_000 - target.getHitPoints();
            lowestHeal = Math.min(lowestHeal, healed);
            highestHeal = Math.max(highestHeal, healed);
            lowestSmite = Math.min(lowestSmite, smite);
            highestSmite = Math.max(highestSmite, smite);
        }
        assertEquals(40, lowestHeal);
        assertEquals(70, highestHeal);
        assertEquals(15, lowestSmite);
        assertEquals(30, highestSmite);
    }

    /**
     * Checks that the smite still happens when the Archpriestess has nothing
     * to heal, so the skill is never wasted.
     */
    @Test
    void smiteStillHitsAtFullHealth() {
        final Hero hero = evolved(new Priestess(NAME));
        final Ogre target = dummy();
        hero.specialSkill(target, new Random(11));
        assertEquals(hero.getMaxHitPoints(), hero.getHitPoints());
        assertTrue(target.getHitPoints() < 1_000_000);
    }

    /** Checks that Regeneration restores 4 hit points at the end of a round. */
    @Test
    void regenerationRestoresFourHitPointsEachRound() {
        final Hero hero = evolved(new Priestess(NAME));
        hero.takeDamage(50);
        final String message = hero.onRoundEnd();
        assertEquals(hero.getMaxHitPoints() - 46, hero.getHitPoints());
        assertTrue(message.contains("regains 4"));
    }

    /**
     * Checks that Regeneration never goes above the maximum and gives no
     * message when there is nothing to restore.
     */
    @Test
    void regenerationStopsAtTheMaximum() {
        final Hero hero = evolved(new Priestess(NAME));
        hero.takeDamage(2);
        assertTrue(hero.onRoundEnd().contains("regains 2"));
        assertEquals(hero.getMaxHitPoints(), hero.getHitPoints());
        assertEquals("", hero.onRoundEnd());
    }

    /**
     * Checks that the Assassin dodges the first attack of every battle,
     * however the dice fall. A dodge that only works by chance would not be
     * a perk.
     */
    @Test
    void assassinDodgesTheFirstAttack() {
        for (int seed = 0; seed < 200; seed++) {
            final Hero assassin = evolved(new Thief(NAME));
            assassin.onBattleStart();
            assertTrue(assassin.block(new Random(seed)));
        }
    }

    /**
     * Checks that after the dodge is used, the Assassin blocks only by its
     * normal chance of 45 percent.
     */
    @Test
    void assassinBlocksLaterAttacksByChance() {
        final Hero assassin = evolved(new Thief(NAME));
        final Random rng = new Random(11);
        assassin.block(rng);
        int blocks = 0;
        for (int i = 0; i < TRIALS; i++) {
            if (assassin.block(rng)) {
                blocks++;
            }
        }
        assertEquals(0.45, (double) blocks / TRIALS, 0.05);
    }

    /** Checks that a new battle gives the Assassin its dodge back. */
    @Test
    void newBattleRestoresTheDodge() {
        for (int seed = 0; seed < 200; seed++) {
            final Hero assassin = evolved(new Thief(NAME));
            assassin.block(new Random(seed));
            assassin.onBattleStart();
            assertTrue(assassin.block(new Random(seed)));
        }
    }

    /**
     * Checks that Shadow Strike always makes two or three attacks, makes a
     * third about 35 percent of the time, and never gets the Assassin caught.
     */
    @Test
    void shadowStrikeAttacksTwiceAndSometimesThrice() {
        final Hero assassin = evolved(new Thief(NAME));
        final Ogre target = dummy();
        final Random rng = new Random(11);
        int thirds = 0;
        for (int i = 0; i < TRIALS; i++) {
            final String result = assassin.specialSkill(target, rng);
            final int attacks = count(result, " hits ") + count(result, " misses ");
            assertTrue(attacks == 2 || attacks == 3);
            assertFalse(result.contains("caught"));
            if (attacks == 3) {
                thirds++;
            }
        }
        assertEquals(0.35, (double) thirds / TRIALS, 0.05);
    }

    /**
     * Checks that Last Stand restores a quarter of the maximum hit points
     * when the Champion is at exactly 25 percent. The edge value is where an
     * off-by-one mistake would hide.
     */
    @Test
    void lastStandHealsAQuarterAtTheLimit() {
        final Hero champion = evolved(new Warrior(NAME));
        champion.takeDamage(champion.getMaxHitPoints() * 3 / 4);
        final String message = champion.onRoundEnd();
        assertEquals(champion.getMaxHitPoints() / 2, champion.getHitPoints());
        assertTrue(message.contains("Last Stand"));
    }

    /** Checks that Last Stand waits until the Champion is at 25% or lower. */
    @Test
    void lastStandWaitsUntilTheChampionIsLow() {
        final Hero champion = evolved(new Warrior(NAME));
        champion.takeDamage(champion.getMaxHitPoints() * 3 / 4 - 1);
        final int before = champion.getHitPoints();
        assertEquals("", champion.onRoundEnd());
        assertEquals(before, champion.getHitPoints());
    }

    /**
     * Checks that Last Stand works once per battle and comes back in the next
     * battle. Without the limit it would make the Champion nearly unbeatable.
     */
    @Test
    void lastStandWorksOncePerBattle() {
        final Hero champion = evolved(new Warrior(NAME));
        final int low = champion.getMaxHitPoints() / 4;
        champion.takeDamage(champion.getHitPoints() - low);
        assertTrue(champion.onRoundEnd().contains("Last Stand"));
        champion.takeDamage(champion.getHitPoints() - low);
        assertEquals("", champion.onRoundEnd());
        assertEquals(low, champion.getHitPoints());
        champion.onBattleStart();
        assertTrue(champion.onRoundEnd().contains("Last Stand"));
    }

    // Perks inside a Battle

    /** A monster that never hits and has plenty of hit points. */
    private static Ogre harmlessMonster() {
        return new Ogre("Ogre", new MonsterStats(1000, 1, 1, 1, 0.0, 0.0, 0, 0));
    }

    /** A monster that always hits for exactly 10. */
    private static Ogre steadyMonster() {
        return new Ogre("Ogre", new MonsterStats(1000, 10, 10, 1, 1.0, 0.0, 0, 0));
    }

    /**
     * Checks that a Battle calls the end-of-round perk. A perk that works in
     * isolation but is never called would do nothing in the game.
     */
    @Test
    void battleLetsTheArchpriestessRegenerate() {
        final Hero hero = evolved(new Priestess(NAME));
        hero.takeDamage(50);
        final int before = hero.getHitPoints();
        final Battle battle = new Battle(hero, harmlessMonster(), new Random(3));
        final String log = battle.playRound(Battle.Action.ATTACK);
        assertEquals(before + 4, hero.getHitPoints());
        assertTrue(log.contains("regains 4 hit points"));
    }

    /**
     * Checks that a Battle calls the start-of-battle perk, so the Assassin's
     * dodge is ready in every new battle.
     */
    @Test
    void battleGivesTheAssassinItsDodgeAtTheStart() {
        for (int seed = 0; seed < 100; seed++) {
            final Hero assassin = evolved(new Thief(NAME));
            assassin.block(new Random(seed));
            final Battle battle = new Battle(assassin, steadyMonster(), new Random(seed));
            battle.playRound(Battle.Action.ATTACK);
            assertEquals(assassin.getMaxHitPoints(), assassin.getHitPoints());
        }
    }
}