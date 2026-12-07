package src.controller;

import java.util.Random;
import javax.swing.SwingUtilities;
import src.model.Dungeon;
import src.model.DungeonBuilder;
import src.model.GameModel;
import src.model.Hero;
import src.model.HeroFactory;
import src.model.MonsterFactory;
import src.model.SQLiteDatabase;
import src.view.GameView;
import src.view.NewGameDialog;
import src.model.MusicPlayer;

/**
 * Starts Dungeon Adventure: asks for the hero's name and class in the
 * new-game dialog, builds the model, the window and the controller and
 * connects them.
 *
 * <p><b>Hidden dungeon view (for testing and grading):</b> press
 * <b>Ctrl+Shift+D</b> anywhere in the game window to open a window that shows
 * the entire dungeon, including every room's items, every monster and the
 * hero's position. It does not change the game and is not listed in any menu
 * (SRS FR-MNU-2). See {@link GameView#HIDDEN_VIEW_SHORTCUT}.</p>
 *
 * @author Group 7 (Liiban Isse)
 * @version 0.3
 */
public final class DungeonAdventure {

    /** The background music file, relative to the project folder. */
    private static final String MUSIC_FILE = "first_beat.wav";

    /** The one music player, shared by every game window. */
    private static final MusicPlayer MUSIC = new MusicPlayer(MUSIC_FILE);

    /** Prevents creating DungeonAdventure objects; only static methods are used. */
    private DungeonAdventure() {
    }

    /**
     * Starts the game.
     *
     * @param theArgs not used
     */
    public static void main(final String[] theArgs) {
        MUSIC.play();
        SwingUtilities.invokeLater(DungeonAdventure::startNewGame);
    }

    /**
     * Starts a new game: asks for the hero's name and class, builds the
     * model, the window and the controller and connects them. Used when the
     * program starts and by File > New Game (SRS FR-END-4).
     *
     * @return true if a new game started, false if the player closed the dialog
     */
    public static boolean startNewGame() {
        // New game: the player names the hero and picks a class (SRS 3.1).
        final NewGameDialog newGame = new NewGameDialog(null);
        final boolean started = newGame.showDialog();
        if (started) {
            final Hero hero = new HeroFactory().create(newGame.getHeroType(),
                    newGame.getHeroName());

            // Model: database -> monster factory -> dungeon builder -> dungeon,
            // then GameModel holds the hero and dungeon and runs the rules.
            final SQLiteDatabase db = new SQLiteDatabase(SQLiteDatabase.DEFAULT_URL);
            final MonsterFactory factory = new MonsterFactory(db);
            final Dungeon dungeon = new DungeonBuilder(factory, new Random())
                    .setDifficulty(newGame.getDifficulty()).build();
            final GameModel model = new GameModel(hero, dungeon, new Random());

            // View and controller.
            final GameView view = new GameView();
            new GameController(view, model);
            view.setVolumeAction(MUSIC::setVolume);
            view.setVisible(true);
        }
        return started;
    }
}