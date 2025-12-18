package ptl;

import engine.Application;
import engine.SpriteSheet;
import engine.support.Vec2d;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ptl Application with seed-based map loading and save/load functionality
 */
public class App extends Application {

  // Screen name constants
  public static final String START_SCREEN = "start";
  public static final String GAME_SCREEN = "game";

  public static final String INSTRUCTION_SCREEN = "instruction";
  public static final String END_SCREEN = "end";

  // Sprite sheets for elements
  private Map<ElementType, SpriteSheet> elementSprites;

  // Sound manager
  private SoundManager soundManager;

  public App(String title) {
    super(title);
  }

  public App(String title, Vec2d windowSize, boolean debugMode, boolean fullscreen) {
    super(title, windowSize, debugMode, fullscreen);
  }

  @Override
  protected void onStartup() {
    // Initialize sound manager
    soundManager = new SoundManager();

    // Register sound effects
    soundManager.registerSound("portal", "resource/audio/portal.wav");
    soundManager.registerSound("teleport", "resource/audio/teleport.wav");

    // Start background music
    soundManager.playBackgroundMusic("resource/audio/background.wav");

    // Load all sprite sheets
    loadSprites();

    // Create screens
    StartScreen startScreen = new StartScreen(this);
    addScreen(START_SCREEN, startScreen);

    InstructionScreen instructionScreen = new InstructionScreen(this);
    addScreen(INSTRUCTION_SCREEN, instructionScreen);

    EndScreen endScreen = new EndScreen(this);
    addScreen(END_SCREEN, endScreen);

    // Start with the start screen
    setCurrentScreen(START_SCREEN);
  }

  private void loadSprites() {
    elementSprites = new HashMap<>();

    // Load sprite sheet for each element type
    for (ElementType elementType : ElementType.values()) {
      try {
        if (elementType.getImagePath() != null) {
          SpriteSheet sheet = new SpriteSheet(
              elementType.getImagePath(),
              elementType.getSpriteSheetCols(),
              elementType.getSpriteSheetRows()
          );
          elementSprites.put(elementType, sheet);
          System.out.println("Loaded sprite sheet: " + elementType.getImagePath());
        }
      } catch (Exception e) {
        System.out.println("Could not load sprite sheet for " + elementType.getDisplayName() +
            " - will use colored rectangle");
      }
    }

    System.out.println("Sprite loading complete: " + elementSprites.size() + " loaded");
  }

  public int[][] loadMap(int seed) {
    String filename = "resource/ptlMap/seed" + seed + ".txt";
    List<int[]> rows = new ArrayList<>();
    int lineNumber = 0;

    try {
      InputStream is = getClass().getClassLoader().getResourceAsStream(filename);
      if (is == null) {
        System.err.println("Map file not found: " + filename);
        return null;
      }

      BufferedReader reader = new BufferedReader(new InputStreamReader(is));
      String line;

      while ((line = reader.readLine()) != null) {
        lineNumber++;
        line = line.trim();
        if (line.isEmpty()) continue;

        try {
          // Use Scanner with StringReader to parse each line
          java.util.Scanner scanner = new java.util.Scanner(new java.io.StringReader(line));
          List<Integer> rowValues = new ArrayList<>();

          while (scanner.hasNextInt()) {
            rowValues.add(scanner.nextInt());
          }

          scanner.close();

          // Convert to int array
          int[] row = new int[rowValues.size()];
          for (int i = 0; i < rowValues.size(); i++) {
            row[i] = rowValues.get(i);
          }
          rows.add(row);

        } catch (Exception e) {
          System.err.println("Error parsing line " + lineNumber + " in " + filename);
          System.err.println("  Line content: \"" + line + "\"");
          System.err.println("  Error: " + e.getMessage());
          reader.close();
          return null;
        }
      }

      reader.close();

      // Convert List to 2D array
      int[][] map = new int[rows.size()][];
      for (int i = 0; i < rows.size(); i++) {
        map[i] = rows.get(i);
      }

      System.out.println("Loaded map from " + filename + " (" + map.length + "x" +
          (map.length > 0 ? map[0].length : 0) + ")");
      return map;

    } catch (Exception e) {
      System.err.println("Error loading map from " + filename + " at line " + lineNumber);
      return null;
    }
  }

  /**
   * Start a new game with the specified seed
   */
  public void startNewGame(int seed) {
    // Load the map
    int[][] map = loadMap(seed);

    if (map == null) {
      System.err.println("Failed to load map for seed " + seed);
      return;
    }

    // Create game screen with the map
    GameScreen gameScreen = new GameScreen(this, elementSprites, map, seed);
    addScreen(GAME_SCREEN, gameScreen);

    // Switch to game screen
    setCurrentScreen(GAME_SCREEN);
    // setCurrentScreen(END_SCREEN);
  }

  /**
   * Load a game from XML save file
   */
  public void loadGameFromSave(String filepath) {
    XMLDeserializer deserializer = new XMLDeserializer(elementSprites);
    XMLDeserializer.GameStateData data = deserializer.loadGameState(filepath);

    if (data == null) {
      System.err.println("Failed to load save file: " + filepath);
      System.err.println("Starting new game instead...");
      startNewGame(1);
      return;
    }

    // Create game screen from loaded data
    GameScreen gameScreen = new GameScreen(this, elementSprites, data);
    addScreen(GAME_SCREEN, gameScreen);

    // Switch to game screen
    setCurrentScreen(GAME_SCREEN);
  }

  public Map<ElementType, SpriteSheet> getElementSprites() {
    return elementSprites;
  }

  public SoundManager getSoundManager() {
    return soundManager;
  }

  @Override
  protected void onShutdown() {
    super.onShutdown();
    if (soundManager != null) {
      soundManager.cleanup();
    }
  }
}