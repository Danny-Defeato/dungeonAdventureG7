package src.model;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;

/**
 * A copy of the hero and the dungeon at one moment, used to save and restore a
 * game. It uses Java serialization, so it can be copied in memory and also
 * written to a file and read back.
 *
 * <p>Changing the game after wards does not change the copy. Make one with
 * {@link GameModel#createSavedGame()} and go back to it with
 * {@link GameModel#restore(SavedGame)}.
 *
 * @author Group 7 (John Nguyen)
 * @version 0.2
 */
public class SavedGame implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** The error message for a file that is not a saved game. */
    private static final String NOT_A_SAVE_TEXT = "This file is not a saved game.";

    /** The copy of the hero. */
    private final Hero myHero;

    /** The copy of the dungeon, including the hero's position. */
    private final Dungeon myDungeon;

    /**
     * Creates a snapshot by copying the hero and the dungeon, so the snapshot
     * does not change when the game does.
     * Package-private so only GameModel can build a snapshot, which keeps
     * its contents hidden from the view and controller.
     *
     * @param theHero the hero to copy, not null
     * @param theDungeon the dungeon to copy, not null
     * @throws IllegalArgumentException if either argument is null
     * @throws IllegalStateException if the copy could not be made
     */
    SavedGame(final Hero theHero, final Dungeon theDungeon) {
        if (theHero == null || theDungeon == null) {
            throw new IllegalArgumentException("hero and dungeon must not be null");
        }
        final Hero heroCopy;
        final Dungeon dungeonCopy;
        try {
            final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
                out.writeObject(theHero);
                out.writeObject(theDungeon);
            }
            try (ObjectInputStream in = new ObjectInputStream(
                    new ByteArrayInputStream(bytes.toByteArray()))) {
                heroCopy = (Hero) in.readObject();
                dungeonCopy = (Dungeon) in.readObject();
            }
        } catch (final IOException | ClassNotFoundException theException) {
            throw new IllegalStateException("the game could not be copied", theException);
        }
        myHero = heroCopy;
        myDungeon = dungeonCopy;
    }

    /**
     * Returns the hero in this snapshot.
     * Access modifier is empty for the same reasoning as the constructor.
     *
     * @return the copy of the hero
     */
    Hero getHero() {
        return myHero;
    }

    /**
     * Returns the dungeon in this snapshot, including the hero's position.
     * Access modifier is empty for the same reasoning as the constructor.
     *
     * @return the copy of the dungeon
     */
    Dungeon getDungeon() {
        return myDungeon;
    }

    /**
     * Writes this snapshot to a file.
     *
     * @param theFile the file to write, not null
     * @throws IllegalArgumentException if the file is null
     * @throws IOException if the file could not be written
     */
    public void save(final File theFile) throws IOException {
        if (theFile == null) {
            throw new IllegalArgumentException("file must not be null");
        }
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(theFile))) {
            out.writeObject(this);
        }
    }

    /**
     * Reads a snapshot from a file written by {@link #save(File)}.
     *
     * @param theFile the file to read, not null
     * @return the snapshot in the file
     * @throws IllegalArgumentException if the file is null
     * @throws IOException if the file could not be read or is not a saved game
     */
    public static SavedGame load(final File theFile) throws IOException {
        if (theFile == null) {
            throw new IllegalArgumentException("file must not be null");
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(theFile))) {
            final Object saved = in.readObject();
            if (!(saved instanceof SavedGame)) {
                throw new IOException(NOT_A_SAVE_TEXT);
            }
            return (SavedGame) saved;
        } catch (final ClassNotFoundException theException) {
            throw new IOException(NOT_A_SAVE_TEXT, theException);
        }
    }
}