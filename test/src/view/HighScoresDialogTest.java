package src.view;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import src.model.Difficulty;
import src.model.GameRecord;

/**
 * Tests for the rows and summary of {@link HighScoresDialog}. The window
 * itself is not opened, so these tests also run without a screen.
 *
 * @author Group 7 (Alex Douk)
 */
class HighScoresDialogTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 6);

    @Test
    void rowsAreNumberedAndMatchTheColumns() {
        final List<GameRecord> records = List.of(
                new GameRecord("Gristle", "Champion", Difficulty.HARD, true, 4, 6, 30,
                        80, DAY, 2500),
                new GameRecord("Zed", "Thief", Difficulty.EASY, false, 1, 0, 5, 0, DAY, 150));
        final Object[][] rows = HighScoresDialog.buildRows(records);
        assertEquals(2, rows.length);
        assertArrayEquals(new Object[] {1, "Gristle", "Champion", "Hard", "Won", 4, 6, 30,
            2500, DAY}, rows[0]);
        assertEquals(2, rows[1][0]);
        assertEquals("Lost", rows[1][4]);
        for (final Object[] row : rows) {
            assertEquals(HighScoresDialog.COLUMNS.length, row.length);
        }
    }

    @Test
    void noRecordsGivesNoRows() {
        assertEquals(0, HighScoresDialog.buildRows(List.of()).length);
    }

    @Test
    void summaryShowsGamesWinsAndPercent() {
        assertEquals("Games played: 4   Won: 1 (25%)", HighScoresDialog.buildSummary(4, 1));
        assertEquals("Games played: 0   Won: 0 (0%)", HighScoresDialog.buildSummary(0, 0));
        assertEquals("Games played: 3   Won: 2 (67%)", HighScoresDialog.buildSummary(3, 2));
    }

    @Test
    void badArgumentsRejected() {
        assertThrows(IllegalArgumentException.class, () -> HighScoresDialog.buildRows(null));
        assertThrows(IllegalArgumentException.class, () -> HighScoresDialog.buildSummary(1, 2));
        assertThrows(IllegalArgumentException.class, () -> HighScoresDialog.buildSummary(-1, 0));
    }
}
