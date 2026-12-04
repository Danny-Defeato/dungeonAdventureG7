package src.model;

import java.io.File;
import java.io.IOException;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 *Loops music
 *
 * @author Group 7, Nathan Chiu
 * @version 0.1
 */
public class MusicPlayer {

    /** The quietest volume, which is silence. */
    public static final int MIN_VOLUME = 0;

    /** The loudest volume, which is the full volume of the file. */
    public static final int MAX_VOLUME = 100;

    /** The volume used until {@link #setVolume(int)} is called. */
    public static final int DEFAULT_VOLUME = 5;

    /** Turns a volume ratio into decibels: dB = 20 * log10(ratio). */
    private static final double DECIBEL_FACTOR = 20.0;

    /** Bits per sample of the sound the clip is given. */
    private static final int PCM_BITS = 16;

    /** Bytes per sample of the sound the clip is given. */
    private static final int PCM_BYTES = PCM_BITS / 8;

    /** The music clip, or null if the music could not be loaded. */
    private Clip myClip;

    /** The clip's volume control, or null if the clip has none. */
    private FloatControl myGain;

    /** The current volume, from {@link #MIN_VOLUME} to {@link #MAX_VOLUME}. */
    private int myVolume;

    /**
     * Loads the music file. Nothing plays until {@link #play()} is called.
     *
     * @param theFile the path of the music file, such as {@code music/theme.wav}
     * @throws IllegalArgumentException if the path is null
     */
    public MusicPlayer(final String theFile) {
        if (theFile == null) {
            throw new IllegalArgumentException("file must not be null");
        }
        myVolume = DEFAULT_VOLUME;
        load(new File(theFile));
        applyVolume();
    }

    /**
     * Tells whether the music was loaded and can be played.
     *
     * @return true if the music is ready
     */
    public boolean isAvailable() {
        return myClip != null;
    }

    /**
     * Starts the music, repeating it until {@link #stop()} is called. Does
     * nothing if the music is not available.
     */
    public void play() {
        if (myClip != null) {
            myClip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    /**
     * Stops the music. Does nothing if the music is not available.
     */
    public void stop() {
        if (myClip != null) {
            myClip.stop();
        }
    }

    /**
     * Frees the sound device. Call this when the game ends.
     */
    public void close() {
        if (myClip != null) {
            myClip.close();
            myClip = null;
            myGain = null;
        }
    }

    /**
     * Returns the current volume.
     *
     * @return the volume, from 0 (silent) to 100 (full)
     */
    public int getVolume() {
        return myVolume;
    }

    /**
     * Sets the volume. A value below 0 is treated as 0 and a value above 100
     * as 100. It can be called before or while the music plays.
     *
     * @param theVolume the new volume, from 0 (silent) to 100 (full)
     */
    public void setVolume(final int theVolume) {
        myVolume = Math.max(MIN_VOLUME, Math.min(theVolume, MAX_VOLUME));
        applyVolume();
    }

    /**
     * Converts a volume from 0 to 100 into the decibel value the sound
     * system expects. 100 is the file's own loudness (0 dB), 50 is about
     * 6 dB quieter, and 0 is the quietest the sound device allows.
     *
     * @param theVolume the volume, from 0 to 100
     * @param theMinimum the lowest decibel value the device accepts
     * @param theMaximum the highest decibel value the device accepts
     * @return the decibel value to give the device
     */
    public static float volumeToDecibels(final int theVolume, final float theMinimum,
                                         final float theMaximum) {
        final float result;
        if (theVolume <= MIN_VOLUME) {
            result = theMinimum;
        } else {
            final double decibels =
                    DECIBEL_FACTOR * Math.log10((double) theVolume / MAX_VOLUME);
            result = (float) Math.max(theMinimum, Math.min(decibels, theMaximum));
        }
        return result;
    }

    /**
     * Makes sure a sound is plain 16-bit PCM, which is what a clip plays. A
     * WAV file is usually PCM already and is returned unchanged. Other
     * encodings, such as MP3 when an MP3 decoder is installed, are decoded.
     *
     * @param theStream the sound as read from the file, not null
     * @return the same sound as PCM, which may be the stream that was given
     * @throws IllegalArgumentException if the sound cannot be converted
     */
    static AudioInputStream toPcm(final AudioInputStream theStream) {
        final AudioFormat base = theStream.getFormat();
        AudioInputStream result = theStream;
        if (!AudioFormat.Encoding.PCM_SIGNED.equals(base.getEncoding())) {
            final AudioFormat pcm = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED,
                    base.getSampleRate(), PCM_BITS, base.getChannels(),
                    base.getChannels() * PCM_BYTES, base.getSampleRate(), false);
            result = AudioSystem.getAudioInputStream(pcm, theStream);
        }
        return result;
    }

    /**
     * Opens the file as a clip and finds its volume control. If anything goes
     * wrong the music is simply left unavailable.
     *
     * @param theFile the music file
     */
    private void load(final File theFile) {
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(theFile);
             AudioInputStream pcm = toPcm(stream)) {
            final Clip clip = AudioSystem.getClip();
            clip.open(pcm);
            myClip = clip;
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                myGain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            }
        } catch (final UnsupportedAudioFileException | IOException
                       | LineUnavailableException | IllegalArgumentException
                       | SecurityException e) {
            myClip = null;
            myGain = null;
        }
    }

    /**
     * Gives the sound device the current volume, if the clip has a volume control.
     */
    private void applyVolume() {
        if (myGain != null) {
            myGain.setValue(volumeToDecibels(myVolume, myGain.getMinimum(),
                    myGain.getMaximum()));
        }
    }
}
