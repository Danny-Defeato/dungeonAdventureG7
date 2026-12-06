package src.model;

import java.util.Random;

/**
 * A Warrior that has evolved, with more hit points, harder hits and an
 * Executioner's Blow in place of the Crushing Blow.
 *
 * @author Group 7 (John Nguyen)
 * @version 0.1
 */
public class Champion extends Warrior {

    /** Log line for the Last Stand perk. */
    private static final String LAST_STAND_FORMAT =
            "%s makes a Last Stand and recovers %d hit points.";

    /** Log line when Executioner's Blow finishes the target. */
    private static final String FINISH_FORMAT = "%s finishes off %s!";

    /** Log line for an Executioner's Blow that does not finish the target. */
    private static final String BLOW_FORMAT = "%s lands an Executioner's Blow on %s for %d damage!";

    /** The Champion's starting and maximum hit points. */
    private static final int HIT_POINTS = 160;

    /** The Champion's lowest normal attack damage. */
    private static final int MIN_DAMAGE = 45;

    /** The Champion's highest normal attack damage. */
    private static final int MAX_DAMAGE = 75;

    /** The Champion's attack speed. */
    private static final int ATTACK_SPEED = 5;

    /** The chance the Champion's normal attack hits. */
    private static final double CHANCE_TO_HIT = 0.85;

    /** The chance the Champion blocks an attack. */
    private static final double CHANCE_TO_BLOCK = 0.25;

    /** The lowest damage of the Executioner's Blow. */
    private static final int MIN_BLOW = 70;

    /** The highest damage of the Executioner's Blow. */
    private static final int MAX_BLOW = 130;

    /** The share of its maximum hit points that triggers Last Stand. */
    private static final double LAST_STAND_SHARE = 0.25;

    /** The share of its maximum hit points that Last Stand restores. */
    private static final double LAST_STAND_HEAL_SHARE = 0.25;

    /** Whether Last Stand is still unused in the current battle. */
    private boolean myLastStandReady;

    /**
     * The share of its hit points a target must be at or below for the
     * Executioner's Blow to finish it.
     */
    private static final double FINISH_SHARE = 0.3;

    /**
     * Creates a Champion from a Warrior that has won enough battles. The
     * Champion has full hit points and keeps the Warrior's name, potions,
     * pillars and victories.
     *
     * @param theWarrior the Warrior that evolves, not null
     */
    Champion(final Warrior theWarrior) {
        super(theWarrior.getName(), HIT_POINTS, MIN_DAMAGE, MAX_DAMAGE, ATTACK_SPEED,
                CHANCE_TO_HIT, CHANCE_TO_BLOCK, 0.0, 0, 0);
        carryOverFrom(theWarrior);
        myLastStandReady = true;
    }

    /** Makes Last Stand ready again for the new battle. */
    @Override
    public void onBattleStart() {
        myLastStandReady = true;
    }

    /**
     * Uses Last Stand, once per battle. When the Champion is low on hit
     * points, it restores part of its hit points.
     *
     * @return a message for the battle log, or an empty string
     */
    @Override
    public String onRoundEnd() {
        String result = "";
        if (myLastStandReady && getHitPoints() <= getMaxHitPoints() * LAST_STAND_SHARE) {
            myLastStandReady = false;
            final int before = getHitPoints();
            heal((int) (getMaxHitPoints() * LAST_STAND_HEAL_SHARE));
            result = String.format(LAST_STAND_FORMAT, getName(),
                    getHitPoints() - before);
        }
        return result;
    }

    /**
     * Uses Executioner's Blow, which never misses. It finishes a target that
     * is low on hit points. Otherwise, it deals heavy damage.
     *
     * @param theTarget the monster to hit, not null
     * @param theRng the source of randomness, not null
     * @return a description of what happened
     * @throws IllegalArgumentException if either argument is null
     */
    @Override
    public String specialSkill(final Monster theTarget, final Random theRng) {
        if (theTarget == null || theRng == null) {
            throw new IllegalArgumentException("target and rng must not be null");
        }
        final String result;
        if (theTarget.getHitPoints() <= theTarget.getMaxHitPoints() * FINISH_SHARE) {
            theTarget.takeDamage(theTarget.getHitPoints());
            result = String.format(FINISH_FORMAT, getName(), theTarget.getName());
        } else {
            final int damage = MIN_BLOW + theRng.nextInt(MAX_BLOW - MIN_BLOW + 1);
            theTarget.takeDamage(damage);
            result = String.format(BLOW_FORMAT, getName(), theTarget.getName(), damage);
        }
        return result;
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