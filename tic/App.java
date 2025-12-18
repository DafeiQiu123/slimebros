package tic;

import engine.Application;
import engine.support.Vec2d;

/**
 * Tic-Tac-Toe Application containing two screen (start and game).
 */
public class App extends Application {

  // Screen name constants
  public static final String START_SCREEN = "start";
  public static final String GAME_SCREEN = "game";

  public App(String title) {
    super(title);
  }

  public App(String title, Vec2d windowSize, boolean debugMode, boolean fullscreen) {
    super(title, windowSize, debugMode, fullscreen);
  }

  @Override
  protected void onStartup() {
    StartScreen startScreen = new StartScreen(this);
    GameScreen gameScreen = new GameScreen(this);

    addScreen(START_SCREEN, startScreen);
    addScreen(GAME_SCREEN, gameScreen);

    setCurrentScreen(START_SCREEN);

    System.out.println("Tic-Tac-Toe initialized with screens: " +
        String.join(", ", getScreenNames()));
  }

  public void startNewGame() {
    // Reset the game before switching
    GameScreen gameScreen = (GameScreen) getScreen(GAME_SCREEN);
    if (gameScreen != null) {
      gameScreen.resetGame();
    }
    setCurrentScreen(GAME_SCREEN);
  }
}

