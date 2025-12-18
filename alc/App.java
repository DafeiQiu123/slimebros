package alc;

import engine.Application;
import engine.SpriteSheet;
import engine.support.Vec2d;
import java.util.HashMap;
import java.util.Map;

/**
 * Little Alchemy Application with start screen and game screen
 */
public class App extends Application {

  // Screen name constants
  public static final String START_SCREEN = "start";
  public static final String GAME_SCREEN = "game";

  // Sprite sheets for elements (loaded once)
  private Map<ElementType, SpriteSheet> elementSprites;

  public App(String title) {
    super(title);
  }

  public App(String title, Vec2d windowSize, boolean debugMode, boolean fullscreen) {
    super(title, windowSize, debugMode, fullscreen);
  }

  @Override
  protected void onStartup() {
    // Load all sprite sheets
    loadSprites();

    // Create screens and pass sprite sheets to game screen
    StartScreen startScreen = new StartScreen(this);
    GameScreen gameScreen = new GameScreen(this, elementSprites);

    addScreen(START_SCREEN, startScreen);
    addScreen(GAME_SCREEN, gameScreen);

    setCurrentScreen(START_SCREEN);

    System.out.println("Little Alchemy initialized with screens: " +
        String.join(", ", getScreenNames()));
  }

  private void loadSprites() {
    elementSprites = new HashMap<>();

    // Load sprite sheet for each element with its specific grid dimensions
    for (ElementType elementType : ElementType.values()) {
      try {
        // Use the element's own grid dimensions
        SpriteSheet sheet = new SpriteSheet(
            elementType.getImagePath(),
            elementType.getSpriteSheetCols(),
            elementType.getSpriteSheetRows()
        );
        elementSprites.put(elementType, sheet);
        System.out.println("Loaded sprite sheet: " + elementType.getImagePath() +
            " (" + elementType.getSpriteSheetCols() + "x" +
            elementType.getSpriteSheetRows() + ")");
      } catch (Exception e) {
        System.out.println("Could not load sprite sheet for " + elementType.getDisplayName() +
            " - will use colored rectangle");
        // Don't add to map - createElement will use fallback color
      }
    }

    System.out.println("Sprite loading complete: " + elementSprites.size() + " loaded");
  }

  public void startNewGame() {
    // Simply switch to the game screen
    setCurrentScreen(GAME_SCREEN);
  }

  public SpriteSheet getSpriteSheet(ElementType elementType) {
    return elementSprites.get(elementType);
  }
}