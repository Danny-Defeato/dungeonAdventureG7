package src.model;

import java.util.Random;

/**
 * A Thief that has evolved, with more hit points, faster attacks and a
 * Shadow Strike in place of the Surprise Attack. It is never caught.
 *
 * @author Group 7 (John Nguyen)
 * @version 0.1
 */
public class Assassin extends Thief {

    /** Log line that starts a Shadow Strike. */
    private static final String STRIKE_FORMAT = "%s strikes from the shadows! %s";

    /** Joins the attacks of one turn in the log. */
    private static final String ATTACK_SEPARATOR = " ";

    /** The Assassin's starting and maximum hit points. */
    private static final int HIT_POINTS = 100;

    /** The Assassin's lowest normal attack damage. */
    private static final int MIN_DAMAGE = 30;

    /** The Assassin's highest normal attack damage. */
    private static final int MAX_DAMAGE = 55;

    /** The Assassin's attack speed. */
    private static final int ATTACK_SPEED = 7;

    /** The chance the Assassin's normal attack hits. */
    private static final double CHANCE_TO_HIT = 0.85;

    /** The chance the Assassin blocks an attack. */
    private static final double CHANCE_TO_BLOCK = 0.45;

    /** The chance the Shadow Strike earns a third attack. */
    private static final double THIRD_STRIKE_CHANCE = 0.35;

    /** Whether the first monster attack of this battle can still be dodged. */
    private boolean myDodgeReady;

    /**
     * Creates an Assassin from a Thief that has won enough battles. The
     * Assassin has full hit points and keeps the Thief's name, potions,
     * pillars and victories.
     *
     * @param theThief the Thief that evolves, not null
     */
    Assassin(final Thief theThief) {
        super(theThief.getName(), HIT_POINTS, MIN_DAMAGE, MAX_DAMAGE, ATTACK_SPEED,
                CHANCE_TO_HIT, CHANCE_TO_BLOCK, 0.0, 0.0);
        carryOverFrom(theThief);
        myDodgeReady = true;
    }

    /** Makes the dodge ready again for the new battle. */
    @Override
    public void onBattleStart() {
        myDodgeReady = true;
    }

    /**
     * Dodges the first monster attack of each battle. Other attacks are
     * blocked by chance.
     *
     * @param theRng the shared source of randomness, not null
     * @return true if the Assassin avoids the attack
     */
    @Override
    public boolean block(final Random theRng) {
        boolean avoided = false;
        if (myDodgeReady) {
            myDodgeReady = false;
            avoided = true;
        } else {
            avoided = super.block(theRng);
        }
        return avoided;
    }

    /**
     * Uses Shadow Strike. The Assassin always attacks twice, and sometimes
     * a third time. An attack is skipped if the target was already defeated.
     *
     * @param theTarget the monster to attack, not null
     * @param theRng the source of randomness, not null
     * @return a description of what happened
     * @throws IllegalArgumentException if either argument is null
     */
    @Override
    public String specialSkill(final Monster theTarget, final Random theRng) {
        if (theTarget == null || theRng == null) {
            throw new IllegalArgumentException("target and rng must not be null");
        }
        String result = String.format(STRIKE_FORMAT, getName(),
                attack(theTarget, theRng));
        if (theTarget.isAlive()) {
            result = result + ATTACK_SEPARATOR + attack(theTarget, theRng);
        }
        if (theTarget.isAlive() && theRng.nextDouble() < THIRD_STRIKE_CHANCE) {
            result = result + ATTACK_SEPARATOR + attack(theTarget, theRng);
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