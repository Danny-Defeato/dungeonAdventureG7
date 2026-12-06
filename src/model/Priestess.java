package src.model;

import java.util.Random;

/**
 * A Priestess hero. Priestesses have fewer hit points than a Warrior but
 * can heal themselves with their special skill.
 *
 * @author Group 7 (John Nguyen)
 * @version 0.2
 */
public class Priestess extends Hero {

    /** Log line for the Heal skill. */
    private static final String HEAL_FORMAT = "%s heals for %d hit points.";

    /** The Priestess's starting and maximum hit points. */
    private static final int HIT_POINTS = 75;

    /** The Priestess's lowest normal attack damage. */
    private static final int MIN_DAMAGE = 25;

    /** The Priestess's highest normal attack damage. */
    private static final int MAX_DAMAGE = 45;

    /** The Priestess's attack speed. */
    private static final int ATTACK_SPEED = 5;

    /** The chance the Priestess's normal attack hits. */
    private static final double CHANCE_TO_HIT = 0.7;

    /** The chance the Priestess blocks an attack. */
    private static final double CHANCE_TO_BLOCK = 0.3;

    /** The fewest hit points the Heal skill restores. */
    private static final int MIN_HEAL = 25;

    /** The most hit points the Heal skill restores. */
    private static final int MAX_HEAL = 50;

    /** The fewest hit points this Priestess's Heal skill restores. */
    private final int myMinHeal;

    /** The most hit points this Priestess's Heal skill restores. */
    private final int myMaxHeal;

    /**
     * Creates a Priestess with the class's starting statistics.
     *
     * @param theName the Priestess's name, not null or blank
     * @throws IllegalArgumentException if the name is blank
     */
    public Priestess(final String theName) {
        this(theName, HIT_POINTS, MIN_DAMAGE, MAX_DAMAGE, ATTACK_SPEED,
                CHANCE_TO_HIT, CHANCE_TO_BLOCK, MIN_HEAL, MAX_HEAL);
    }

    /**
     * Creates a Priestess with the given statistics. An evolved Priestess
     * class uses this to give itself stronger statistics.
     *
     * @param theName the Priestess's name, not null or blank
     * @param theHitPoints the starting and maximum hit points, above 0
     * @param theMinDamage the lowest attack damage, 0 or more
     * @param theMaxDamage the highest attack damage, at least minDamage
     * @param theAttackSpeed how fast the Priestess acts, 1 or more
     * @param theChanceToHit the chance an attack hits, from 0.0 to 1.0
     * @param theChanceToBlock the chance to block an attack, from 0.0 to 1.0
     * @param theMinHeal the fewest hit points Heal restores, 0 or more
     * @param theMaxHeal the most hit points Heal restores, at least minHeal
     * @throws IllegalArgumentException if any value is out of range
     */
    protected Priestess(final String theName, final int theHitPoints,
                        final int theMinDamage, final int theMaxDamage,
                        final int theAttackSpeed, final double theChanceToHit,
                        final double theChanceToBlock, final int theMinHeal,
                        final int theMaxHeal) {
        super(theName, theHitPoints, theMinDamage, theMaxDamage, theAttackSpeed,
                theChanceToHit, theChanceToBlock);
        if (theMinHeal < 0 || theMaxHeal < theMinHeal) {
            throw new IllegalArgumentException("heal range is not valid");
        }
        myMinHeal = theMinHeal;
        myMaxHeal = theMaxHeal;
    }

    /**
     * Uses Heal. The Priestess restores some of her own hit points, up to
     * her maximum hit points. The target is not affected.
     *
     * @param theTarget the monster in the battle, which this skill ignores
     * @param theRng the shared source of randomness
     * @return a sentence describing the result, for the battle log
     */
    @Override
    public String specialSkill(final Monster theTarget, final Random theRng) {
        if (theRng == null) {
            throw new IllegalArgumentException("rng must not be null");
        }
        final int before = getHitPoints();
        heal(myMinHeal + theRng.nextInt(myMaxHeal - myMinHeal + 1));
        final int restored = getHitPoints() - before;
        return String.format(HEAL_FORMAT, getName(), restored);
    }

    /**
     * Creates the Archpriestess this Priestess evolves into.
     *
     * @return an Archpriestess with this Priestess's name, potions and pillars
     * @throws IllegalStateException if the Priestess cannot evolve yet
     */
    @Override
    public Hero evolve() {
        if (!canEvolve()) {
            throw new IllegalStateException("the hero cannot evolve");
        }
        return new Archpriestess(this);
    }
}