package src.model;

import java.util.Random;

/**
 * A Warrior hero. Warriors have the most hit points and fight with a
 * Crushing Blow, a rare but very strong attack.
 *
 * @author Group 7 (John Nguyen)
 * @version 0.2
 */
public class Warrior extends Hero {

    /** Log line for a Crushing Blow that lands. */
    private static final String CRUSH_HIT_FORMAT = "%s lands a Crushing Blow on %s for %d damage!";

    /** Log line for a Crushing Blow that misses. */
    private static final String CRUSH_MISS_FORMAT = "%s's Crushing Blow misses %s.";

    /** The Warrior's starting and maximum hit points. */
    private static final int HIT_POINTS = 125;

    /** The Warrior's lowest normal attack damage. */
    private static final int MIN_DAMAGE = 35;

    /** The Warrior's highest normal attack damage. */
    private static final int MAX_DAMAGE = 60;

    /** The Warrior's attack speed. */
    private static final int ATTACK_SPEED = 4;

    /** The chance the Warrior's normal attack hits. */
    private static final double CHANCE_TO_HIT = 0.8;

    /** The chance the Warrior blocks an attack. */
    private static final double CHANCE_TO_BLOCK = 0.2;

    /** The chance the Crushing Blow succeeds. */
    private static final double CRUSH_CHANCE = 0.4;

    /** The lowest damage of a successful Crushing Blow. */
    private static final int MIN_CRUSH = 75;

    /** The highest damage of a successful Crushing Blow. */
    private static final int MAX_CRUSH = 175;

    /** The chance this Warrior's Crushing Blow succeeds. */
    private final double myCrushChance;

    /** The lowest damage of this Warrior's successful Crushing Blow. */
    private final int myMinCrush;

    /** The highest damage of this Warrior's successful Crushing Blow. */
    private final int myMaxCrush;

    /**
     * Creates a Warrior with the class's starting statistics.
     *
     * @param theName the Warrior's name, not null or blank
     * @throws IllegalArgumentException if the name is blank
     */
    public Warrior(final String theName) {
        this(theName, HIT_POINTS, MIN_DAMAGE, MAX_DAMAGE, ATTACK_SPEED,
                CHANCE_TO_HIT, CHANCE_TO_BLOCK, CRUSH_CHANCE, MIN_CRUSH, MAX_CRUSH);
    }

    /**
     * Creates a Warrior with the given statistics. An evolved Warrior class
     * uses this to give itself stronger statistics.
     *
     * @param theName the Warrior's name, not null or blank
     * @param theHitPoints the starting and maximum hit points, above 0
     * @param theMinDamage the lowest attack damage, 0 or more
     * @param theMaxDamage the highest attack damage, at least minDamage
     * @param theAttackSpeed how fast the Warrior acts, 1 or more
     * @param theChanceToHit the chance an attack hits, from 0.0 to 1.0
     * @param theChanceToBlock the chance to block an attack, from 0.0 to 1.0
     * @param theCrushChance the chance the Crushing Blow succeeds, 0.0 to 1.0
     * @param theMinCrush the lowest Crushing Blow damage, 0 or more
     * @param theMaxCrush the highest Crushing Blow damage, at least minCrush
     * @throws IllegalArgumentException if any value is out of range
     */
    protected Warrior(final String theName, final int theHitPoints,
                      final int theMinDamage, final int theMaxDamage,
                      final int theAttackSpeed, final double theChanceToHit,
                      final double theChanceToBlock, final double theCrushChance,
                      final int theMinCrush, final int theMaxCrush) {
        super(theName, theHitPoints, theMinDamage, theMaxDamage, theAttackSpeed,
                theChanceToHit, theChanceToBlock);
        if (theCrushChance < MIN_CHANCE || theCrushChance > MAX_CHANCE) {
            throw new IllegalArgumentException("crushChance must be 0.0 to 1.0");
        }
        if (theMinCrush < 0 || theMaxCrush < theMinCrush) {
            throw new IllegalArgumentException("crush damage range is not valid");
        }
        myCrushChance = theCrushChance;
        myMinCrush = theMinCrush;
        myMaxCrush = theMaxCrush;
    }

    /**
     * Uses Crushing Blow, which has a chance to deal a lot of damage. If it
     * fails, it deals no damage.
     *
     * @param theTarget the monster the skill is used on
     * @param theRng the shared source of randomness
     * @return a sentence describing the result, for the battle log
     */
    @Override
    public String specialSkill(final Monster theTarget, final Random theRng) {
        if (theTarget == null || theRng == null) {
            throw new IllegalArgumentException("target and rng must not be null");
        }
        final String result;
        if (theRng.nextDouble() < myCrushChance) {
            final int damage = myMinCrush + theRng.nextInt(myMaxCrush - myMinCrush + 1);
            theTarget.takeDamage(damage);
            result = String.format(CRUSH_HIT_FORMAT, getName(), theTarget.getName(),
                    damage);
        } else {
            result = String.format(CRUSH_MISS_FORMAT, getName(), theTarget.getName());
        }
        return result;
    }

    /**
     * Creates the Champion this Warrior evolves into.
     *
     * @return a Champion with this Warrior's name, potions and pillars
     * @throws IllegalStateException if the Warrior cannot evolve yet
     */
    @Override
    public Hero evolve() {
        if (!canEvolve()) {
            throw new IllegalStateException("the hero cannot evolve");
        }
        return new Champion(this);
    }
}