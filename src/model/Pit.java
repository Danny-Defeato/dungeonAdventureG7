package src.model;

import java.io.Serial;
import java.util.Random;

/**
 * A pit in a room. Every time the hero enters the room the pit deals a random
 * amount of damage from 1 up to the pit's maximum damage (SRS FR-ROOM-3; the
 * dungeon builder uses {@link #DEFAULT_MAX_DAMAGE}, which is 20). A pit is never
 * picked up, so it stays in the room. If the damage reduces the hero to 0 hit
 * points, the game model ends the game (FR-ROOM-4).
 *
 * @author Group 7 (Alex Douk)
 * @version 0.2
 */
public class Pit extends RoomItem {

    @Serial
    private static final long serialVersionUID = 1L;

    /** The least damage a pit can deal. */
    public static final int MIN_DAMAGE = 1;

    /** The most damage a standard pit deals (SRS FR-ROOM-3). */
    public static final int DEFAULT_MAX_DAMAGE = 20;

    /** The symbol that marks a pit on the map (SRS FR-GEN-8). */
    private static final char SYMBOL = 'X';

    /** The most damage this pit can deal. */
    private final int myMaxDamage;

    /**
     * Creates a pit that deals from {@link #MIN_DAMAGE} to the given maximum
     * damage. It is drawn as X.
     *
     * @param theMaxDamage the most damage this pit can deal, at least
     *                     {@link #MIN_DAMAGE}
     * @throws IllegalArgumentException if the maximum damage is below
     *                                  {@link #MIN_DAMAGE}
     */
    public Pit(final int theMaxDamage) {
        super(SYMBOL);
        if (theMaxDamage < MIN_DAMAGE) {
            throw new IllegalArgumentException(
                    "maxDamage must be at least " + MIN_DAMAGE);
        }
        myMaxDamage = theMaxDamage;
    }

    /**
     * Damages the hero by a random amount from {@link #MIN_DAMAGE} to this
     * pit's maximum damage.
     *
     * @param theHero the hero who entered the room, not null
     * @param theRng the shared source of randomness, not null
     * @return a message saying how much damage the hero took
     * @throws IllegalArgumentException if the hero or the random source is null
     */
    @Override
    public String applyTo(final Hero theHero, final Random theRng) {
        if (theHero == null || theRng == null) {
            throw new IllegalArgumentException("hero and rng must not be null");
        }
        final int damage = MIN_DAMAGE + theRng.nextInt(myMaxDamage - MIN_DAMAGE + 1);
        theHero.takeDamage(damage);
        return "You fell into a pit and lost " + damage + " hit points!";
    }

    /** @return false, because a pit stays in the room */
    @Override
    public boolean isCollectible() {
        return false;
    }
}
