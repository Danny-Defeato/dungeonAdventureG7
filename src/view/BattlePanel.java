package src.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import src.model.Monster;

/**
 * Shown only during a battle: the monster's name and hit points, a battle
 * log, and the Attack, Special Skill, Healing Potion and Bomb buttons
 * (SRS 3.5; the bomb is extra credit).
 *
 * @author Group 7 (Liiban Isse)
 * @version 0.1
 */
public class BattlePanel extends JPanel {

    /** Number of text rows the battle log shows. */
    private static final int LOG_ROWS = 8;

    /** Number of text columns the battle log shows. */
    private static final int LOG_COLUMNS = 25;

    /** Shows the monster's name. */
    private final JLabel myMonsterLabel = new JLabel(" ");

    /** Shows the monster's hit points as a bar. */
    private final JProgressBar myMonsterHitPointBar = new JProgressBar();

    /** Shows what happened in each round. */
    private final JTextArea myLog = new JTextArea(LOG_ROWS, LOG_COLUMNS);

    /** Normal attack. */
    private final JButton myAttackButton = new JButton("Attack");

    /** The hero's special skill. */
    private final JButton mySpecialButton = new JButton("Special Skill");

    /** Uses a healing potion during the battle. */
    private final JButton myPotionButton = new JButton("Healing Potion");

    /** Throws a bomb potion at the monster (extra credit). */
    private final JButton myBombButton = new JButton("Bomb");

    /**
     * Creates the battle panel: the monster on top, the log in the middle
     * and the four action buttons at the bottom.
     */
    public BattlePanel() {
        super(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Battle"));

        final JPanel monster = new JPanel(new GridLayout(2, 1));
        myMonsterHitPointBar.setStringPainted(true);
        monster.add(myMonsterLabel);
        monster.add(myMonsterHitPointBar);

        myLog.setEditable(false);
        myLog.setLineWrap(true);
        myLog.setWrapStyleWord(true);

        final JPanel buttons = new JPanel(new GridLayout(2, 2));
        buttons.add(myAttackButton);
        buttons.add(mySpecialButton);
        buttons.add(myPotionButton);
        buttons.add(myBombButton);

        add(monster, BorderLayout.NORTH);
        add(new JScrollPane(myLog), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    /**
     * Sets what happens when each battle button is clicked.
     *
     * @param theAttack runs when Attack is clicked
     * @param theSpecial runs when Special Skill is clicked
     * @param thePotion runs when Healing Potion is clicked
     * @param theBomb runs when Bomb is clicked
     * @throws IllegalArgumentException if any action is null
     */
    public void setActions(final Runnable theAttack, final Runnable theSpecial,
                           final Runnable thePotion, final Runnable theBomb) {
        if (theAttack == null || theSpecial == null || thePotion == null
                || theBomb == null) {
            throw new IllegalArgumentException("battle actions must not be null");
        }
        myAttackButton.addActionListener(e -> theAttack.run());
        mySpecialButton.addActionListener(e -> theSpecial.run());
        myPotionButton.addActionListener(e -> thePotion.run());
        myBombButton.addActionListener(e -> theBomb.run());
    }

    /**
     * Shows the monster's name and current hit points.
     *
     * @param theMonster the monster being fought
     * @throws IllegalArgumentException if theMonster is null
     */
    public void showMonster(final Monster theMonster) {
        if (theMonster == null) {
            throw new IllegalArgumentException("monster must not be null");
        }
        myMonsterLabel.setText(theMonster.getName());
        myMonsterHitPointBar.setMaximum(theMonster.getMaxHitPoints());
        myMonsterHitPointBar.setValue(theMonster.getHitPoints());
        myMonsterHitPointBar.setString("HP " + theMonster.getHitPoints()
                + " / " + theMonster.getMaxHitPoints());
    }

    /**
     * Adds text to the end of the battle log and scrolls down to it.
     *
     * @param theText the text to add
     */
    public void appendLog(final String theText) {
        myLog.append(theText + System.lineSeparator());
        myLog.setCaretPosition(myLog.getDocument().getLength());
    }

    /**
     * Empties the battle log, ready for a new battle.
     */
    public void clearLog() {
        myLog.setText("");
    }

    /**
     * Enables or disables the Healing Potion button.
     *
     * @param theHasPotion whether the hero has a healing potion
     */
    public void setPotionEnabled(final boolean theHasPotion) {
        myPotionButton.setEnabled(theHasPotion);
    }

    /**
     * Enables or disables the Bomb button.
     *
     * @param theHasBomb whether the hero has a bomb potion
     */
    public void setBombEnabled(final boolean theHasBomb) {
        myBombButton.setEnabled(theHasBomb);
    }
    /**
     * Enables or disables all four battle buttons, for example after the
     * battle has ended.
     *
     * @param theEnabled whether the buttons can be clicked
     */
    public void setButtonsEnabled(final boolean theEnabled) {
        myAttackButton.setEnabled(theEnabled);
        mySpecialButton.setEnabled(theEnabled);
        myPotionButton.setEnabled(theEnabled);
        myBombButton.setEnabled(theEnabled);
    }
}