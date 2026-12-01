package Engine;

import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.player.JavaSoundAudioDevice;
import javazoom.jl.player.advanced.AdvancedPlayer;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public final class MusicPlayer {
    private final Path musicFile;
    private volatile boolean running;
    private volatile double volume = 1.0;
    private volatile AdvancedPlayer activePlayer;
    private volatile VolumeAudioDevice activeAudioDevice;

    public MusicPlayer(Path musicFile) {
        this.musicFile = musicFile;
    }

    public synchronized void setVolume(double volume) {
        this.volume = clampVolume(volume);
        VolumeAudioDevice currentDevice = activeAudioDevice;
        if (currentDevice != null) {
            currentDevice.setVolume(this.volume);
        }
    }

    public synchronized void startLooping() {
        if (running) {
            return;
        }

        running = true;
        Thread playbackThread = new Thread(this::playLoop, "game-music");
        playbackThread.setDaemon(true);
        playbackThread.start();
    }

    public void stop() {
        running = false;
        AdvancedPlayer player = activePlayer;
        if (player != null) {
            player.close();
        }
    }

    private void playLoop() {
        while (running) {
            AdvancedPlayer player = null;
            try (InputStream input = new BufferedInputStream(Files.newInputStream(musicFile))) {
                VolumeAudioDevice audioDevice = new VolumeAudioDevice(volume);
                activeAudioDevice = audioDevice;
                player = new AdvancedPlayer(input, audioDevice);
                activePlayer = player;
                if (running) {
                    player.play();
                }
            } catch (IOException | JavaLayerException e) {
                if (running) {
                    System.err.println("Unable to play game music from " + musicFile + ": " + e.getMessage());
                    running = false;
                }
            } finally {
                if (player != null) {
                    player.close();
                    if (activePlayer == player) {
                        activePlayer = null;
                    }
                }
                if (activeAudioDevice != null) {
                    activeAudioDevice = null;
                }
            }
        }
    }

    private double clampVolume(double volume) {
        if (volume < 0.0) {
            return 0.0;
        }
        if (volume > 1.0) {
            return 1.0;
        }
        return volume;
    }

    private static final class VolumeAudioDevice extends JavaSoundAudioDevice {
        private volatile double volume = 1.0;

        private VolumeAudioDevice(double volume) {
            setVolume(volume);
        }

        private void setVolume(double volume) {
            this.volume = Math.max(0.0, Math.min(1.0, volume));
        }

        @Override
        protected void writeImpl(short[] samples, int offset, int length) throws JavaLayerException {
            if (volume >= 1.0) {
                super.writeImpl(samples, offset, length);
                return;
            }

            short[] adjusted = new short[length];
            for (int i = 0; i < length; i++) {
                int sample = samples[offset + i];
                int adjustedSample = (int) Math.round(sample * volume);
                if (adjustedSample > Short.MAX_VALUE) {
                    adjustedSample = Short.MAX_VALUE;
                } else if (adjustedSample < Short.MIN_VALUE) {
                    adjustedSample = Short.MIN_VALUE;
                }
                adjusted[i] = (short) adjustedSample;
            }
            super.writeImpl(adjusted, 0, length);
        }
    }
}
