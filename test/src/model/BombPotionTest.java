package src.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link BombPotion}, the hero's bomb potions and the
 * {@link Battle.Action#BOMB} battle action.
 *
 * @author Group 7 (Alex Douk)
 */
class BombPotionTest {

    /** Statistics for a monster with plenty of hit points that never heals. */
    private static final MonsterStats TOUGH = new MonsterStats(1000, 1, 2, 1, 0.5, 0.0, 1, 2);

    /** Statistics for a monster a single bomb always defeats. */
    private static final MonsterStats WEAK = new MonsterStats(
            BombPotion.MIN_DAMAGE, 1, 2, 1, 0.5, 0.0, 1, 2);

    @Test
    void isDrawnAsBAndIsCollectible() {
        final BombPotion bomb = new BombPotion();
        assertEquals('B', bomb.getSymbol());
        assertTrue(bomb.isCollectible());
    }

    @Test
    void pickingUpGivesTheHeroABomb() {
        final Hero hero = new Warrior("Hero");
        final String message = new BombPotion().applyTo(hero, new Random(1));
        assertEquals(1, hero.getBombPotions());
        assertTrue(message.contains("Bomb"), message);
    }

    @Test
    void damageIsInRangeAndCoversIt() {
        final Random rng = new Random(4);
        int min = Integer.MAX_VALUE;
        int max = 0;
        for (int i = 0; i < 2000; i++) {
            final int damage = BombPotion.rollDamage(rng);
            min = Math.min(min, damage);
            max = Math.max(max, damage);
        }
        assertEquals(BombPotion.MIN_DAMAGE, min);
        assertEquals(BombPotion.MAX_DAMAGE, max);
    }

    @Test
    void throwingABombDamagesTheMonsterAndUsesIt() {
        final Hero hero = new Thief("Hero");
        hero.addBombPotion();
        hero.addBombPotion();
        final Monster ogre = new Ogre("Ogre", TOUGH);
        final int damage = hero.useBombPotion(ogre, new Random(2));
        assertTrue(damage >= BombPotion.MIN_DAMAGE && damage <= BombPotion.MAX_DAMAGE);
        assertEquals(TOUGH.getHitPoints() - damage, ogre.getHitPoints());
        assertEquals(1, hero.getBombPotions());
    }

    @Test
    void throwingWithNoBombDoesNothing() {
        final Hero hero = new Thief("Hero");
        final Monster ogre = new Ogre("Ogre", TOUGH);
        assertEquals(0, hero.useBombPotion(ogre, new Random(2)));
        assertEquals(TOUGH.getHitPoints(), ogre.getHitPoints());
    }

    @Test
    void bombReplacesTheAttacksForTheRound() {
        final Hero hero = new Warrior("Hero");
        hero.addBombPotion();
        final Monster ogre = new Ogre("Ogre", TOUGH);
        final Battle battle = new Battle(hero, ogre, new Random(3));
        final String log = battle.playRound(Battle.Action.BOMB);
        assertTrue(log.contains("throws a bomb at Ogre"), log);
        assertEquals(1, battle.getRounds());
        assertEquals(0, hero.getBombPotions());
        final int lost = TOUGH.getHitPoints() - ogre.getHitPoints();
        assertTrue(lost >= BombPotion.MIN_DAMAGE && lost <= BombPotion.MAX_DAMAGE, log);
    }

    @Test
    void bombCanWinTheBattle() {
        final Hero hero = new Priestess("Hero");
        hero.addBombPotion();
        final Monster gremlin = new Gremlin("Gremlin", WEAK);
        final Battle battle = new Battle(hero, gremlin, new Random(5));
        final String log = battle.playRound(Battle.Action.BOMB);
        assertTrue(battle.isOver(), log);
        assertFalse(gremlin.isAlive());
        assertEquals(hero, battle.getWinner());
    }

    @Test
    void choosingABombWithNoneDoesNotUseTheRound() {
        final Hero hero = new Warrior("Hero");
        final Battle battle = new Battle(hero, new Ogre("Ogre", TOUGH), new Random(3));
        final String log = battle.playRound(Battle.Action.BOMB);
        assertTrue(log.contains("no bomb potions"), log);
        assertEquals(0, battle.getRounds());
    }

    @Test
    void evolvedHeroKeepsItsBombs() {
        final Hero hero = new Warrior("Hero");
        hero.addBombPotion();
        for (int i = 0; i < Hero.VICTORIES_TO_EVOLVE; i++) {
            hero.recordVictory();
        }
        assertEquals(1, hero.evolve().getBombPotions());
    }

    @Test
    void nullArgumentsRejected() {
        final Hero hero = new Warrior("Hero");
        assertThrows(IllegalArgumentException.class, () -> BombPotion.rollDamage(null));
        assertThrows(IllegalArgumentException.class,
                () -> new BombPotion().applyTo(null, new Random(1)));
        assertThrows(IllegalArgumentException.class,
                () -> hero.useBombPotion(null, new Random(1)));
        assertThrows(IllegalArgumentException.class,
                () -> hero.useBombPotion(new Ogre("Ogre", TOUGH), null));
    }
}
