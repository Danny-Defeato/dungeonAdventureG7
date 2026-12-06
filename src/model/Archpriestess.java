package src.model;

import java.util.Random;

/**
 * A Priestess that has evolved, with more hit points, better blocking and a
 * Heal skill that restores more and also smites the target.
 *
 * @author Group 7 (John Nguyen)
 * @version 0.1
 */
public class Archpriestess extends Priestess {

    /** Log line for the Regeneration perk. */
    private static final String REGEN_FORMAT = "%s regains %d hit points.";

    /** Log line for the hit that follows Heal. */
    private static final String SMITE_FORMAT = "%s She smites %s for %d damage!";

    /** The Archpriestess's starting and maximum hit points. */
    private static final int HIT_POINTS = 100;

    /** The Archpriestess's lowest normal attack damage. */
    private static final int MIN_DAMAGE = 30;

    /** The Archpriestess's highest normal attack damage. */
    private static final int MAX_DAMAGE = 55;

    /** The Archpriestess's attack speed. */
    private static final int ATTACK_SPEED = 6;

    /** The chance the Archpriestess's normal attack hits. */
    private static final double CHANCE_TO_HIT = 0.75;

    /** The chance the Archpriestess blocks an attack. */
    private static final double CHANCE_TO_BLOCK = 0.35;

    /** The fewest hit points the Heal skill restores. */
    private static final int MIN_HEAL = 40;

    /** The most hit points the Heal skill restores. */
    private static final int MAX_HEAL = 70;

    /** The lowest damage of the smite that comes with Heal. */
    private static final int MIN_SMITE = 15;

    /** The highest damage of the smite that comes with Heal. */
    private static final int MAX_SMITE = 30;

    /** The hit points the Archpriestess regains at the end of each round. */
    private static final int REGEN = 4;

    /**
     * Creates an Archpriestess from a Priestess that has won enough battles.
     * The Archpriestess has full hit points and keeps the Priestess's name,
     * potions, pillars and victories.
     *
     * @param thePriestess the Priestess that evolves, not null
     */
    Archpriestess(final Priestess thePriestess) {
        super(thePriestess.getName(), HIT_POINTS, MIN_DAMAGE, MAX_DAMAGE, ATTACK_SPEED,
                CHANCE_TO_HIT, CHANCE_TO_BLOCK, MIN_HEAL, MAX_HEAL);
        carryOverFrom(thePriestess);
    }

    /**
     * Regains a few hit points at the end of each round.
     *
     * @return a message for the battle log, or an empty string
     */
    @Override
    public String onRoundEnd() {
        final int before = getHitPoints();
        heal(REGEN);
        final int gained = getHitPoints() - before;
        String result = "";
        if (gained > 0) {
            result = String.format(REGEN_FORMAT, getName(), gained);
        }
        return result;
    }

    /**
     * Uses Heal and hits (smites) the target in the same turn.
     *
     * @param theTarget the monster to smite, not null
     * @param theRng the source of randomness, not null
     * @return a description of what happened
     * @throws IllegalArgumentException if either argument is null
     */
    @Override
    public String specialSkill(final Monster theTarget, final Random theRng) {
        if (theTarget == null || theRng == null) {
            throw new IllegalArgumentException("target and rng must not be null");
        }
        final String healed = super.specialSkill(theTarget, theRng);
        final int damage = MIN_SMITE + theRng.nextInt(MAX_SMITE - MIN_SMITE + 1);
        theTarget.takeDamage(damage);
        return String.format(SMITE_FORMAT, healed, theTarget.getName(), damage);
    }

    /**
     * Tells that this hero has already evolved.
     *
     * @return true
     */
    @Override
    public boolean isEvolved() {
        return true;
    }
}