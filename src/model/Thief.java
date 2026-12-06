package src.model;

import java.util.Random;

/**
 * A Thief hero. Thieves are fast and good at blocking, and they fight with
 * a Surprise Attack that can earn an extra attack or fail completely.
 *
 * @author Group 7 (John Nguyen)
 * @version 0.2
 */
public class Thief extends Hero {

    /** Log line for a Surprise Attack that works. */
    private static final String SURPRISE_FORMAT = "%s surprises %s! %s";

    /** Log line for a Surprise Attack that fails. */
    private static final String CAUGHT_FORMAT = "%s is caught by %s and makes no attack.";

    /** Joins the attacks of one turn in the log. */
    private static final String ATTACK_SEPARATOR = " ";

    /** The Thief's starting and maximum hit points. */
    private static final int HIT_POINTS = 75;

    /** The Thief's lowest normal attack damage. */
    private static final int MIN_DAMAGE = 20;

    /** The Thief's highest normal attack damage. */
    private static final int MAX_DAMAGE = 40;

    /** The Thief's attack speed. */
    private static final int ATTACK_SPEED = 6;

    /** The chance the Thief's normal attack hits. */
    private static final double CHANCE_TO_HIT = 0.8;

    /** The chance the Thief blocks an attack. */
    private static final double CHANCE_TO_BLOCK = 0.4;

    /** The chance the Surprise Attack succeeds and earns an extra attack. */
    private static final double SURPRISE_CHANCE = 0.4;

    /** The chance the Thief is caught and makes no attack. */
    private static final double CAUGHT_CHANCE = 0.2;

    /** The chance this Thief's Surprise Attack succeeds. */
    private final double mySurpriseChance;

    /** The chance this Thief is caught and makes no attack. */
    private final double myCaughtChance;

    /**
     * Creates a Thief with the class's starting statistics.
     *
     * @param theName the Thief's name, not null or blank
     * @throws IllegalArgumentException if the name is blank
     */
    public Thief(final String theName) {
        this(theName, HIT_POINTS, MIN_DAMAGE, MAX_DAMAGE, ATTACK_SPEED,
                CHANCE_TO_HIT, CHANCE_TO_BLOCK, SURPRISE_CHANCE, CAUGHT_CHANCE);
    }

    /**
     * Creates a Thief with the given statistics. An evolved Thief class uses
     * this to give itself stronger statistics.
     *
     * @param theName the Thief's name, not null or blank
     * @param theHitPoints the starting and maximum hit points, above 0
     * @param theMinDamage the lowest attack damage, 0 or more
     * @param theMaxDamage the highest attack damage, at least minDamage
     * @param theAttackSpeed how fast the Thief acts, 1 or more
     * @param theChanceToHit the chance an attack hits, from 0.0 to 1.0
     * @param theChanceToBlock the chance to block an attack, from 0.0 to 1.0
     * @param theSurpriseChance the chance Surprise Attack succeeds, 0.0 to 1.0
     * @param theCaughtChance the chance the Thief is caught, 0.0 to 1.0
     * @throws IllegalArgumentException if any value is out of range, or if the
     *         two chances add up to more than 1.0
     */
    protected Thief(final String theName, final int theHitPoints,
                    final int theMinDamage, final int theMaxDamage,
                    final int theAttackSpeed, final double theChanceToHit,
                    final double theChanceToBlock, final double theSurpriseChance,
                    final double theCaughtChance) {
        super(theName, theHitPoints, theMinDamage, theMaxDamage, theAttackSpeed,
                theChanceToHit, theChanceToBlock);
        if (theSurpriseChance < MIN_CHANCE || theCaughtChance < MIN_CHANCE
                || theSurpriseChance + theCaughtChance > MAX_CHANCE) {
            throw new IllegalArgumentException("surprise and caught chances are not valid");
        }
        mySurpriseChance = theSurpriseChance;
        myCaughtChance = theCaughtChance;
    }

    /**
     * Uses Surprise Attack. It can succeed, and the Thief makes two attacks.
     * The Thief can also be caught and make no attack. Otherwise, the Thief
     * makes one normal attack. The second attack of a success is skipped if
     * the first one defeated the target.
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
        final double roll = theRng.nextDouble();
        String result;
        if (roll < mySurpriseChance) {
            result = String.format(SURPRISE_FORMAT, getName(), theTarget.getName(),
                    attack(theTarget, theRng));
            if (theTarget.isAlive()) {
                result = result + ATTACK_SEPARATOR + attack(theTarget, theRng);
            }
        } else if (roll < mySurpriseChance + myCaughtChance) {
            result = String.format(CAUGHT_FORMAT, getName(), theTarget.getName());
        } else {
            result = attack(theTarget, theRng);
        }
        return result;
    }

    /**
     * Creates the Assassin this Thief evolves into.
     *
     * @return an Assassin with this Thief's name, potions and pillars
     * @throws IllegalStateException if the Thief cannot evolve yet
     */
    @Override
    public Hero evolve() {
        if (!canEvolve()) {
            throw new IllegalStateException("the hero cannot evolve");
        }
        return new Assassin(this);
    }
}