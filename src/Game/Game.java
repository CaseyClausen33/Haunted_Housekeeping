package Game;

import Engine.GameWindow;
import Engine.Config;
import Engine.MusicPlayer;
import Engine.ScreenManager;

import java.nio.file.Paths;

/*
 * The game starts here
 * This class just starts up a GameWindow and attaches the ScreenCoordinator to the ScreenManager instance in the GameWindow
 * From this point on the ScreenCoordinator class will dictate what the game does
 */
public class Game {
    private static MusicPlayer musicPlayer;

    public static void setMusicVolume(double volume) {
        if (musicPlayer != null) {
            musicPlayer.setVolume(volume);
        }
    }

    public static void main(String[] args) {
        new Game();
    }

    public Game() {
        musicPlayer = new MusicPlayer(Paths.get(Config.RESOURCES_PATH, "gamemusic.mp3"));
        GameWindow gameWindow = new GameWindow();
        ScreenManager screenManager = gameWindow.getScreenManager();
        screenManager.setCurrentScreen(new ScreenCoordinator());
        Runtime.getRuntime().addShutdownHook(new Thread(musicPlayer::stop, "stop-game-music"));
        musicPlayer.setVolume(0.55);
        musicPlayer.startLooping();
        gameWindow.startGame();
    }
}
