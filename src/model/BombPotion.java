package src.model;

import java.io.Serial;
import java.util.Random;

/**
 * A bomb potion (extra credit: "additional potion types (perhaps a bomb that
 * can be used for massive damage against a monster)"). The hero picks it up
 * when entering its room and can throw it during a battle. A bomb always
 * hits and deals {@link #MIN_DAMAGE} to {@link #MAX_DAMAGE} damage, in place
 * of the hero's normal attacks for that round. It is drawn as B.
 *
 * @author Group 7 (Alex Douk)
 * @version 0.1
 */
public class BombPotion extends Potion {

    @Serial
    private static final long serialVersionUID = 1L;

    /** The least damage a bomb deals. */
    public static final int MIN_DAMAGE = 80;

    /** The most damage a bomb deals. */
    public static final int MAX_DAMAGE = 120;

    /** The symbol of a bomb potion on the map. */
    private static final char SYMBOL = 'B';

    /** Creates a bomb potion. It is drawn as B. */
    public BombPotion() {
        super(SYMBOL);
    }

    /**
     * Picks up the bomb: the hero carries one more bomb potion.
     *
     * @param theHero the hero who entered the room, not null
     * @param theRng not used, but required by {@link RoomItem}
     * @return a message saying the hero found a bomb
     * @throws IllegalArgumentException if the hero is null
     */
    @Override
    public String applyTo(final Hero theHero, final Random theRng) {
        if (theHero == null) {
            throw new IllegalArgumentException("hero must not be null");
        }
        theHero.addBombPotion();
        return "You found a Bomb Potion! Throw it at a monster during a battle.";
    }

    /**
     * Rolls the damage of one bomb.
     *
     * @param theRng the shared source of randomness, not null
     * @return a damage from {@link #MIN_DAMAGE} to {@link #MAX_DAMAGE}
     * @throws IllegalArgumentException if theRng is null
     */
    public static int rollDamage(final Random theRng) {
        if (theRng == null) {
            throw new IllegalArgumentException("rng must not be null");
        }
        return MIN_DAMAGE + theRng.nextInt(MAX_DAMAGE - MIN_DAMAGE + 1);
    }
}
