package src.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import src.model.GameRecord;

/**
 * The high score table (extra credit). It lists the best finished games with
 * their hero, class, difficulty, result, pillars, monsters, rooms, score and
 * date, and shows how many games were played and won. It only shows the
 * records it is given; the controller loads them from the database.
 *
 * @author Group 7 (Alex Douk)
 * @version 0.1
 */
public class HighScoresDialog extends JDialog {

    /** How many games the table shows. */
    public static final int TABLE_SIZE = 10;

    /** The column headings of the table. */
    static final String[] COLUMNS = {"#", "Hero", "Class", "Difficulty", "Result",
        "Pillars", "Monsters", "Rooms", "Score", "Date"};

    /** The text shown when no game has finished yet. */
    static final String EMPTY_TEXT = "No games finished yet. Play one!";

    /** The space around the content in pixels. */
    private static final int PADDING = 10;

    /** The size of the table area in pixels. */
    private static final Dimension TABLE_AREA = new Dimension(720, 220);

    /** Converts a fraction to a percentage. */
    private static final int PERCENT = 100;

    /**
     * Creates the high score window.
     *
     * @param theOwner the window it is centered on, may be null
     * @param theRecords the best games, highest score first, not null
     * @param theGames the number of games played, not negative
     * @param theWins the number of games won, not negative
     * @throws IllegalArgumentException if the records are null or a count is
     *         negative
     */
    public HighScoresDialog(final Frame theOwner, final List<GameRecord> theRecords,
                            final int theGames, final int theWins) {
        super(theOwner, "High Scores", true);
        final Object[][] rows = buildRows(theRecords);
        final String summary = buildSummary(theGames, theWins);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        final JPanel content = new JPanel(new BorderLayout(PADDING, PADDING));
        content.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING,
                PADDING, PADDING));
        content.add(new JLabel(summary), BorderLayout.NORTH);
        if (rows.length == 0) {
            content.add(new JLabel(EMPTY_TEXT), BorderLayout.CENTER);
        } else {
            final JTable table = new JTable(new DefaultTableModel(rows, COLUMNS) {
                @Override
                public boolean isCellEditable(final int theRow, final int theCol) {
                    return false;
                }
            });
            table.setFillsViewportHeight(true);
            table.getTableHeader().setReorderingAllowed(false);
            final JScrollPane scroll = new JScrollPane(table);
            scroll.setPreferredSize(TABLE_AREA);
            content.add(scroll, BorderLayout.CENTER);
        }
        final JButton close = new JButton("Close");
        close.addActionListener(e -> dispose());
        final JPanel buttons = new JPanel();
        buttons.add(close);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);
        getRootPane().setDefaultButton(close);

        pack();
        setLocationRelativeTo(theOwner);
    }

    /**
     * Builds one table row per record, numbered from 1.
     *
     * @param theRecords the records in the order to show, not null
     * @return the rows, one cell per column of {@link #COLUMNS}
     * @throws IllegalArgumentException if the list is null
     */
    static Object[][] buildRows(final List<GameRecord> theRecords) {
        if (theRecords == null) {
            throw new IllegalArgumentException("records must not be null");
        }
        final Object[][] rows = new Object[theRecords.size()][];
        for (int i = 0; i < rows.length; i++) {
            final GameRecord record = theRecords.get(i);
            rows[i] = new Object[] {i + 1, record.getHeroName(), record.getHeroClass(),
                record.getDifficulty().getDisplayName(), record.isWon() ? "Won" : "Lost",
                record.getPillars(), record.getMonstersDefeated(),
                record.getRoomsExplored(), record.getScore(), record.getDate()};
        }
        return rows;
    }

    /**
     * Describes how many games were played and won.
     *
     * @param theGames the number of games played, not negative
     * @param theWins the number of games won, 0 to theGames
     * @return a line such as "Games played: 4   Won: 1 (25%)"
     * @throws IllegalArgumentException if the counts are out of range
     */
    static String buildSummary(final int theGames, final int theWins) {
        if (theGames < 0 || theWins < 0 || theWins > theGames) {
            throw new IllegalArgumentException("counts are out of range");
        }
        final long percent = theGames == 0 ? 0 : Math.round((double) theWins * PERCENT / theGames);
        return "Games played: " + theGames + "   Won: " + theWins + " (" + percent + "%)";
    }
}
