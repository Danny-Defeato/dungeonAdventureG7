package src.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.filechooser.FileNameExtensionFilter;
import src.model.Direction;
import src.model.Dungeon;
import src.model.GameRecord;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JSlider;

/**
 * The main window of Dungeon Adventure. It holds the menu bar, the dungeon
 * map on the left and the hero, room and battle panels on the right.
 *
 * @author Group 7 (Liiban Isse)
 * @version 0.6
 */
public class GameView extends JFrame {

    /**
     * The secret shortcut that opens the hidden dungeon view (FR-MNU-2):
     * Ctrl+Shift+D. It is not shown in any menu.
     */
    public static final KeyStroke HIDDEN_VIEW_SHORTCUT = KeyStroke.getKeyStroke(
            KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK);

    /** The name of the hidden view action in the window's action map. */
    private static final String HIDDEN_VIEW_ACTION = "showHiddenDungeonView";

    /** Start of the names of the movement actions in the window's action map. */
    private static final String MOVE_ACTION_PREFIX = "move";

    /** The width of the window in pixels. */
    private static final int WINDOW_WIDTH = 1100;

    /** The height of the window in pixels. */
    private static final int WINDOW_HEIGHT = 750;

    /** The width of the side panel area in pixels. */
    private static final int SIDE_PANEL_WIDTH = 400;

    /** The text shown in Help > About. */
    private static final String ABOUT_TEXT = "Dungeon Adventure v1.0\n"
            + "Group 7: Alex Douk, John Nguyen, Nathan Chiu, Liiban Isse\n"
            + "TCSS 360, Autumn 2026";

    /** The text shown in Help > Game Play Instructions. */
    private static final String INSTRUCTIONS_TEXT =
            "Find the four Pillars of OO (A, E, I, P) and reach the exit.\n"
                    + "Move with the direction buttons, the arrow keys or W, A, S, D.\n"
                    + "Avoid pits, collect potions, and defeat monsters.\n"
                    + "Bomb potions (B) deal massive damage to a monster in a battle.";

    /** Explains the map symbols. */
    private static final String MAP_LEGEND =
            "  @ hero   i entrance   O exit   A E I P pillars   "
                    + "H healing   V vision   B bomb   X pit   M multiple";

    /** Title of the end-of-game dialog. */
    private static final String GAME_OVER_TITLE = "Game Over";

    /** Text shown when the hero wins. */
    private static final String WIN_TEXT =
            "You Win! You found all four Pillars of OO and escaped the dungeon!";

    /** Text shown when the hero loses. */
    private static final String LOSE_TEXT = "Your hero has fainted. Game over.";

    /** File extension for saved games (SRS 3.15). */
    private static final String SAVE_EXTENSION = "dsav";

    /** Description of saved game files in the file chooser. */
    private static final String SAVE_DESCRIPTION = "Dungeon Adventure saves (*.dsav)";

    /** Shows the hero's information. */
    private final HeroPanel myHeroPanel = new HeroPanel();

    /** Shows the current room and the direction buttons. */
    private final RoomPanel myRoomPanel = new RoomPanel();

    /** Shows the dungeon map. */
    private final MapPanel myMapPanel = new MapPanel();

    /** Shows the battle, only while one is in progress. */
    private final BattlePanel myBattlePanel = new BattlePanel();

    /** File > New Game. */
    private final JMenuItem myNewGameItem = new JMenuItem("New Game");

    /** File > Save Game. */
    private final JMenuItem mySaveItem = new JMenuItem("Save Game");

    /** File > Load Game. */
    private final JMenuItem myLoadItem = new JMenuItem("Load Game");

    /** File > High Scores (extra credit). */
    private final JMenuItem myHighScoresItem = new JMenuItem("High Scores");

    /** The music volume the slider starts at, from 0 to 100. */
    private static final int DEFAULT_VOLUME = 5;

    /** Controls the music volume. */
    private final JSlider myVolumeSlider = new JSlider(0, 100, DEFAULT_VOLUME);

    /**
     * Creates the main window with its menu bar and its two areas: the map
     * in the center and the side panels on the right. The panels start empty;
     * the controller fills them with game data.
     */
    public GameView() {
        super("Dungeon Adventure");
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setJMenuBar(createMenuBar());
        setLayout(new BorderLayout());

        // Map column: the map in the center and the legend underneath.
        final JPanel mapColumn = new JPanel(new BorderLayout());
        mapColumn.add(myMapPanel, BorderLayout.CENTER);
        final JPanel bottom = new JPanel(new GridLayout(2, 1));
        bottom.add(new JLabel(MAP_LEGEND));
        final JPanel volume = new JPanel(new FlowLayout(FlowLayout.LEFT));
        volume.add(new JLabel("Music volume"));
        myVolumeSlider.setFocusable(false);
        volume.add(myVolumeSlider);
        bottom.add(volume);
        mapColumn.add(bottom, BorderLayout.SOUTH);
        add(mapColumn, BorderLayout.CENTER);

        // Side area: a fixed-width column on the right for the other panels.
        final JPanel sideArea = new JPanel(new BorderLayout());
        sideArea.setBorder(BorderFactory.createTitledBorder("Hero / Room / Battle"));
        sideArea.setPreferredSize(new Dimension(SIDE_PANEL_WIDTH, 0));
        sideArea.add(myHeroPanel, BorderLayout.NORTH);
        sideArea.add(myRoomPanel, BorderLayout.CENTER);
        sideArea.add(myBattlePanel, BorderLayout.SOUTH);
        myBattlePanel.setVisible(false);
        add(sideArea, BorderLayout.EAST);
    }

    /**
     * Sets what happens when the player presses the secret hidden view
     * shortcut ({@link #HIDDEN_VIEW_SHORTCUT}). The shortcut works anywhere in
     * the window and is not listed in any menu (FR-MNU-2).
     *
     * @param theAction the code to run when the shortcut is pressed, not null
     * @throws IllegalArgumentException if theAction is null
     */
    public void setHiddenViewAction(final Runnable theAction) {
        if (theAction == null) {
            throw new IllegalArgumentException("action must not be null");
        }
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(HIDDEN_VIEW_SHORTCUT, HIDDEN_VIEW_ACTION);
        getRootPane().getActionMap().put(HIDDEN_VIEW_ACTION, new AbstractAction() {
            @Override
            public void actionPerformed(final ActionEvent theEvent) {
                theAction.run();
            }
        });
    }

    /**
     * Lets the arrow keys and W, A, S, D move the hero (SRS 3.3).
     *
     * @param theAction receives the direction of the key that was pressed
     * @throws IllegalArgumentException if theAction is null
     */
    public void setKeyMoveAction(final Consumer<Direction> theAction) {
        if (theAction == null) {
            throw new IllegalArgumentException("action must not be null");
        }
        bindMoveKey(KeyEvent.VK_UP, Direction.NORTH, theAction);
        bindMoveKey(KeyEvent.VK_W, Direction.NORTH, theAction);
        bindMoveKey(KeyEvent.VK_DOWN, Direction.SOUTH, theAction);
        bindMoveKey(KeyEvent.VK_S, Direction.SOUTH, theAction);
        bindMoveKey(KeyEvent.VK_RIGHT, Direction.EAST, theAction);
        bindMoveKey(KeyEvent.VK_D, Direction.EAST, theAction);
        bindMoveKey(KeyEvent.VK_LEFT, Direction.WEST, theAction);
        bindMoveKey(KeyEvent.VK_A, Direction.WEST, theAction);
    }

    /**
     * Connects one key to moving in one direction.
     *
     * @param theKeyCode the key, such as KeyEvent.VK_UP
     * @param theDirection the direction that key moves
     * @param theAction receives the direction when the key is pressed
     */
    private void bindMoveKey(final int theKeyCode, final Direction theDirection,
                             final Consumer<Direction> theAction) {
        final String name = MOVE_ACTION_PREFIX + theDirection.name();
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(theKeyCode, 0), name);
        getRootPane().getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(final ActionEvent theEvent) {
                theAction.accept(theDirection);
            }
        });
    }

    /**
     * Sets what happens when the player moves the volume slider. The action
     * is also run once at once with the slider's starting value, so the music
     * starts at the volume the slider shows.
     *
     * @param theAction receives the new volume, from 0 to 100
     * @throws IllegalArgumentException if theAction is null
     */
    public void setVolumeAction(final Consumer<Integer> theAction) {
        if (theAction == null) {
            throw new IllegalArgumentException("action must not be null");
        }
        myVolumeSlider.addChangeListener(e -> theAction.accept(myVolumeSlider.getValue()));
        theAction.accept(myVolumeSlider.getValue());
    }

    /**
     * Opens the hidden testing view that shows the entire dungeon, including
     * items, monsters and the hero (SRS 3.11). The game is not changed.
     *
     * @param theDungeon the dungeon to show, not null
     */
    public void showHiddenDungeon(final Dungeon theDungeon) {
        new HiddenDungeonView(this, theDungeon).setVisible(true);
    }

    /**
     * Returns the hero panel so the controller can update it.
     *
     * @return the hero panel
     */
    public HeroPanel getHeroPanel() {
        return myHeroPanel;
    }

    /**
     * Returns the room panel so the controller can update it.
     *
     * @return the room panel
     */
    public RoomPanel getRoomPanel() {
        return myRoomPanel;
    }

    /**
     * Returns the map panel so the controller can update it.
     *
     * @return the map panel
     */
    public MapPanel getMapPanel() {
        return myMapPanel;
    }

    /**
     * Returns the battle panel so the controller can update it.
     *
     * @return the battle panel
     */
    public BattlePanel getBattlePanel() {
        return myBattlePanel;
    }

    /**
     * Shows or hides the battle panel. It is shown only during a battle.
     *
     * @param theVisible whether the battle panel is shown
     */
    public void setBattleVisible(final boolean theVisible) {
        myBattlePanel.setVisible(theVisible);
        revalidate();
        repaint();
    }

    /**
     * Shows the end-of-game dialog (SRS 3.9).
     *
     * @param theWon true if the hero won, false if the hero lost
     */
    public void showGameOver(final boolean theWon) {
        final String text = theWon ? WIN_TEXT : LOSE_TEXT;
        JOptionPane.showMessageDialog(this, text, GAME_OVER_TITLE,
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Sets what happens when File > Save Game and File > Load Game are chosen.
     *
     * @param theSave runs when Save Game is chosen
     * @param theLoad runs when Load Game is chosen
     * @throws IllegalArgumentException if either action is null
     */
    public void setSaveLoadActions(final Runnable theSave, final Runnable theLoad) {
        if (theSave == null || theLoad == null) {
            throw new IllegalArgumentException("save and load actions must not be null");
        }
        mySaveItem.addActionListener(e -> theSave.run());
        myLoadItem.addActionListener(e -> theLoad.run());
    }

    /**
     * Sets what happens when File > New Game is chosen.
     *
     * @param theAction runs when New Game is chosen
     * @throws IllegalArgumentException if theAction is null
     */
    public void setNewGameAction(final Runnable theAction) {
        if (theAction == null) {
            throw new IllegalArgumentException("action must not be null");
        }
        myNewGameItem.addActionListener(e -> theAction.run());
    }

    /**
     * Sets what happens when File > High Scores is chosen.
     *
     * @param theAction runs when High Scores is chosen
     * @throws IllegalArgumentException if theAction is null
     */
    public void setHighScoresAction(final Runnable theAction) {
        if (theAction == null) {
            throw new IllegalArgumentException("action must not be null");
        }
        myHighScoresItem.addActionListener(e -> theAction.run());
    }

    /**
     * Shows the high score table and waits until the player closes it.
     *
     * @param theRecords the best games, highest score first
     * @param theGames the number of games played
     * @param theWins the number of games won
     */
    public void showHighScores(final List<GameRecord> theRecords, final int theGames,
                               final int theWins) {
        new HighScoresDialog(this, theRecords, theGames, theWins).setVisible(true);
    }

    /**
     * Asks the player a yes/no question.
     *
     * @param theQuestion the question to ask
     * @return true if the player answered Yes
     */
    public boolean confirm(final String theQuestion) {
        return JOptionPane.showConfirmDialog(this, theQuestion, "Please confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /**
     * Asks the player where to save the game.
     *
     * @return the chosen file, ending in .dsav, or null if the player cancelled
     */
    public File chooseSaveFile() {
        final JFileChooser chooser = createSaveChooser();
        File file = null;
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            file = chooser.getSelectedFile();
            if (!file.getName().endsWith("." + SAVE_EXTENSION)) {
                file = new File(file.getParentFile(), file.getName() + "." + SAVE_EXTENSION);
            }
        }
        return file;
    }

    /**
     * Asks the player which saved game to load.
     *
     * @return the chosen file, or null if the player cancelled
     */
    public File chooseLoadFile() {
        final JFileChooser chooser = createSaveChooser();
        File file = null;
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            file = chooser.getSelectedFile();
        }
        return file;
    }

    /**
     * Shows an error message in plain language (SRS FR-SAV-4).
     *
     * @param theMessage the message to show
     */
    public void showError(final String theMessage) {
        JOptionPane.showMessageDialog(this, theMessage, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Builds a file chooser that shows only saved game files.
     *
     * @return the file chooser
     */
    private JFileChooser createSaveChooser() {
        final JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter(SAVE_DESCRIPTION, SAVE_EXTENSION));
        return chooser;
    }

    /**
     * Builds the File and Help menus. New Game, Save Game, Load Game and High
     * Scores are connected by the controller; About, Game Play Instructions and Exit are
     * handled here.
     *
     * @return the finished menu bar
     */
    private JMenuBar createMenuBar() {
        final JMenu fileMenu = new JMenu("File");
        fileMenu.add(myNewGameItem);
        fileMenu.add(mySaveItem);
        fileMenu.add(myLoadItem);
        fileMenu.add(myHighScoresItem);
        fileMenu.addSeparator();

        // Exit closes the program.
        final JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        final JMenu helpMenu = new JMenu("Help");

        // About and Instructions each open a popup with their text.
        final JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this, ABOUT_TEXT));
        helpMenu.add(aboutItem);

        final JMenuItem instructionsItem = new JMenuItem("Game Play Instructions");
        instructionsItem.addActionListener(
                e -> JOptionPane.showMessageDialog(this, INSTRUCTIONS_TEXT));
        helpMenu.add(instructionsItem);

        final JMenuBar bar = new JMenuBar();
        bar.add(fileMenu);
        bar.add(helpMenu);
        return bar;
    }
}