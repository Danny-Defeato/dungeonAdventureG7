package src.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests that the random parts of combat follow the numbers in the rules: how
 * often attacks hit and are blocked, and how much damage and healing can
 * happen. It does not test the random number generator itself. One roll
 * cannot show this, so each test repeats the action many times with a fixed
 * seed and checks the totals.
 *
 * @author Group 7 (John Nguyen)
 */
class RNGTest {

    /** How many times each action is repeated. */
    private static final int TRIALS = 3000;

    /**
     * How far a measured rate may be from the real chance. With 3000 trials
     * a correct game stays far inside this, and a wrong chance falls outside.
     */
    private static final double TOLERANCE = 0.05;

    /** The shared source of randomness. */
    private Random myRng;

    /** A target with so many hit points that it never faints or heals. */
    private Ogre myDummy;

    @BeforeEach
    void setUp() {
        myRng = new Random(7);
        myDummy = new Ogre("Ogre", new MonsterStats(1_000_000, 1, 1, 1, 0.0, 0.0, 0, 0));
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

    /** Checks a measured rate against the chance it should have. */
    private static void assertRate(final double theChance, final int theCount) {
        assertEquals(theChance, (double) theCount / TRIALS, TOLERANCE);
    }

    /**
     * Checks that a hero blocks about as often as its chance to block.
     * Blocking decides how much damage the hero takes, so a reversed or
     * missing chance would change every fight.
     */
    @Test
    void heroBlocksAboutAsOftenAsItsChance() {
        final Warrior warrior = new Warrior("Conan");
        int blocks = 0;
        for (int i = 0; i < TRIALS; i++) {
            if (warrior.block(myRng)) {
                blocks++;
            }
        }
        assertRate(0.2, blocks);
    }

    /**
     * Checks that an attack hits about as often as the chance to hit.
     * A hit chance that is wrong makes every character too weak or too
     * strong.
     */
    @Test
    void attackHitsAboutAsOftenAsItsChance() {
        final Warrior warrior = new Warrior("Conan");
        int hits = 0;
        for (int i = 0; i < TRIALS; i++) {
            if (warrior.attack(myDummy, myRng).contains("Conan hits")) {
                hits++;
            }
        }
        assertRate(0.8, hits);
    }

    /**
     * Checks that attack damage reaches both ends of its range and never
     * leaves it. A range that is off by one would still look fine on a
     * single roll.
     */
    @Test
    void attackDamageCoversTheWholeRange() {
        final Warrior warrior = new Warrior("Conan");
        int lowest = Integer.MAX_VALUE;
        int highest = 0;
        for (int i = 0; i < TRIALS; i++) {
            final int before = myDummy.getHitPoints();
            warrior.attack(myDummy, myRng);
            final int damage = before - myDummy.getHitPoints();
            if (damage > 0) {
                lowest = Math.min(lowest, damage);
                highest = Math.max(highest, damage);
            }
        }
        assertEquals(35, lowest);
        assertEquals(60, highest);
    }

    /**
     * Checks that the Crushing Blow succeeds about 40 percent of the time.
     * It is the Warrior's reason to use a special skill.
     */
    @Test
    void crushingBlowSucceedsAboutAsOftenAsItsChance() {
        final Warrior warrior = new Warrior("Conan");
        int successes = 0;
        for (int i = 0; i < TRIALS; i++) {
            final int before = myDummy.getHitPoints();
            warrior.specialSkill(myDummy, myRng);
            if (myDummy.getHitPoints() < before) {
                successes++;
            }
        }
        assertRate(0.4, successes);
    }

    /**
     * Checks that a Crushing Blow deals 75 to 175 damage, both ends
     * included. These numbers come from the rules.
     */
    @Test
    void crushingBlowDamageCoversTheWholeRange() {
        final Warrior warrior = new Warrior("Conan");
        int lowest = Integer.MAX_VALUE;
        int highest = 0;
        for (int i = 0; i < TRIALS; i++) {
            final int before = myDummy.getHitPoints();
            warrior.specialSkill(myDummy, myRng);
            final int damage = before - myDummy.getHitPoints();
            if (damage > 0) {
                lowest = Math.min(lowest, damage);
                highest = Math.max(highest, damage);
            }
        }
        assertEquals(75, lowest);
        assertEquals(175, highest);
    }

    /**
     * Checks that the Priestess's Heal restores 25 to 50 hit points, both
     * ends included. The hero starts low each time so the maximum hit points
     * never cut the heal short.
     */
    @Test
    void priestessHealCoversTheWholeRange() {
        int lowest = Integer.MAX_VALUE;
        int highest = 0;
        for (int i = 0; i < TRIALS; i++) {
            final Priestess priestess = new Priestess("Mira");
            priestess.takeDamage(70);
            priestess.specialSkill(myDummy, myRng);
            final int healed = priestess.getHitPoints() - 5;
            lowest = Math.min(lowest, healed);
            highest = Math.max(highest, healed);
        }
        assertEquals(25, lowest);
        assertEquals(50, highest);
    }

    /**
     * Checks that a healing potion restores 25 to 50 hit points, both ends
     * included. Potions are the player's main way to recover, so their size
     * matters for the whole game.
     */
    @Test
    void healingPotionCoversTheWholeRange() {
        int lowest = Integer.MAX_VALUE;
        int highest = 0;
        for (int i = 0; i < TRIALS; i++) {
            final Warrior warrior = new Warrior("Conan");
            warrior.takeDamage(100);
            warrior.addHealingPotion();
            warrior.useHealingPotion(myRng);
            final int healed = warrior.getHitPoints() - 25;
            lowest = Math.min(lowest, healed);
            highest = Math.max(highest, healed);
        }
        assertEquals(25, lowest);
        assertEquals(50, highest);
    }

    /**
     * Checks that a Surprise Attack succeeds about 40 percent of the time and
     * the Thief is caught about 20 percent of the time. Being caught is the
     * Thief's risk, so it has to happen.
     */
    @Test
    void surpriseAttackOutcomesMatchTheirChances() {
        final Thief thief = new Thief("Shade");
        int surprised = 0;
        int caught = 0;
        for (int i = 0; i < TRIALS; i++) {
            final String result = thief.specialSkill(myDummy, myRng);
            if (result.contains("surprises")) {
                surprised++;
            } else if (result.contains("is caught")) {
                caught++;
            }
        }
        assertRate(0.4, surprised);
        assertRate(0.2, caught);
    }

    /**
     * Checks that a successful Surprise Attack makes two attacks, a caught
     * Thief makes none, and anything else makes one.
     */
    @Test
    void surpriseAttackMakesTheRightNumberOfAttacks() {
        final Thief thief = new Thief("Shade");
        for (int i = 0; i < TRIALS; i++) {
            final String result = thief.specialSkill(myDummy, myRng);
            final int attacks = count(result, " hits ") + count(result, " misses ");
            if (result.contains("surprises")) {
                assertEquals(2, attacks);
            } else if (result.contains("is caught")) {
                assertEquals(0, attacks);
            } else {
                assertEquals(1, attacks);
            }
        }
    }

    /**
     * Checks that a monster heals about as often as its chance to heal.
     * This is what makes long fights harder.
     */
    @Test
    void monsterHealsAboutAsOftenAsItsChance() {
        int heals = 0;
        for (int i = 0; i < TRIALS; i++) {
            final Ogre healer = new Ogre("Ogre",
                    new MonsterStats(1000, 1, 1, 1, 0.0, 0.3, 10, 10));
            healer.takeDamage(500);
            if (healer.tryHeal(myRng) > 0) {
                heals++;
            }
        }
        assertRate(0.3, heals);
    }
}