package ptl;

import engine.component.*;
import engine.support.Vec2d;
import engine.Screen;
import engine.SpriteSheet;
import engine.ui.UIViewport;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.paint.Color;
import java.util.Map;
import engine.ui.UIButton;

public class GameScreen extends Screen {

  private PtlGameWorld ptlGameWorld;
  private UIViewport viewport;

  private Map<ElementType, SpriteSheet> spriteSheets;
  private int[][] map;
  private int seed;
  private int currentLevel;
  private int tileSize = 60;
  private UIButton escButton;

  // Constructor for new game
  public GameScreen(App app, Map<ElementType, SpriteSheet> spriteSheets, int[][] map, int seed) {
    super(app);
    this.spriteSheets = spriteSheets;
    this.map = map;
    this.seed = seed;
    this.currentLevel = 1;

    initializeGameWorld(app.getSoundManager());
    initializeUI();
    initializeButtons();
  }

  // Constructor for loading from save
  public GameScreen(App app, Map<ElementType, SpriteSheet> spriteSheets, XMLDeserializer.GameStateData data) {
    super(app);
    this.spriteSheets = spriteSheets;
    this.map = data.map;
    this.seed = data.seed;
    this.tileSize = data.tileSize;
    this.currentLevel = data.currentLevel;

    initializeGameWorldFromSave(data, app.getSoundManager());
    initializeUI();
    initializeButtons();
  }

  private void initializeGameWorld(SoundManager soundManager) {
    ptlGameWorld = new PtlGameWorld(map, tileSize, spriteSheets, soundManager);
    ptlGameWorld.setCurrentLevel(currentLevel);
    ptlGameWorld.setSeed(seed);
    ptlGameWorld.setOnPlayerDeath(() -> returnToStartScreen());
    ptlGameWorld.setOnLevelComplete(() -> advanceToNextLevel());
    ptlGameWorld.setOnLevelReset(() -> resetCurrentLevel());
  }

  private void initializeGameWorldFromSave(XMLDeserializer.GameStateData data, SoundManager soundManager) {
    ptlGameWorld = new PtlGameWorld(data, spriteSheets, soundManager);
    ptlGameWorld.setOnPlayerDeath(() -> returnToStartScreen());
    ptlGameWorld.setOnLevelComplete(() -> advanceToNextLevel());
    ptlGameWorld.setOnLevelReset(() -> resetCurrentLevel());
  }

  private void initializeUI() {
    viewport = new UIViewport(new Vec2d(0, 0), screenSize, ptlGameWorld);
    viewport.setWorldCenter(new Vec2d(960, 540));
    viewport.setZoom(1.0);
  }

  private void initializeButtons() {
    // ESC with Autosave button - top right corner
    escButton = new UIButton("ESC with Autosave", 0, 0, 180, 40);
    escButton.setNormalColor(new Color(0.4, 0.2, 0.2, 0.8));
    escButton.setHoverColor(new Color(0.5, 0.3, 0.3, 0.9));
    escButton.setPressedColor(new Color(0.3, 0.1, 0.1, 1.0));
    escButton.setTextColor(Color.WHITE);
    escButton.setStrokeColor(Color.WHITE);
    escButton.setStrokeWidth(2);
    escButton.setOnClick(() -> {
      escapeWithAutosave();
    });

    updateButtonPositions();
  }

  private void updateButtonPositions() {
    // Position ESC button in top-right corner with some padding
    double padding = 10;
    double buttonWidth = 180;
    double buttonHeight = 40;
    escButton.setPosition(screenSize.x - buttonWidth - padding, padding);
  }
  @Override
  public void onEnter() {
    viewport.setWorldCenter(new Vec2d(960, 540));
    viewport.setZoom(1.0);
  }

  @Override
  public void onTick(long nanosSincePreviousTick) {
    ptlGameWorld.tick(nanosSincePreviousTick);
    ptlGameWorld.lateTick();

    // Center viewport on player
    TransformComponent playerTransform = ptlGameWorld.getPlayer().getTransform();
    if (playerTransform != null) {
      Vec2d playerPos = playerTransform.getPosition();
      Vec2d playerSize = playerTransform.getSize();
      Vec2d playerCenter = playerPos.plus(playerSize.smult(0.5));
    }
  }

  @Override
  public void onDraw(GraphicsContext g) {
    g.setFill(Color.BLACK);
    g.fillRect(0, 0, screenSize.x, screenSize.y);
    viewport.draw(g);

    // Draw level indicator
    g.setFill(Color.WHITE);
    g.setFont(new javafx.scene.text.Font("Arial", 24));
    g.fillText("Level: " + currentLevel, 20, 30);
    escButton.draw(g);
  }

  @Override
  public void onMousePressed(MouseEvent e) {
    Vec2d screenPos = new Vec2d(e.getX(), e.getY());
    Vec2d worldPos = viewport.screenToWorld(screenPos);

    // Pass world coordinates to control system
    ptlGameWorld.getControlSystem().onMousePressed(worldPos);

    viewport.onMousePressed(e);
  }

  @Override
  public void onMouseMoved(MouseEvent e) {
    Vec2d screenPos = new Vec2d(e.getX(), e.getY());
    Vec2d worldPos = viewport.screenToWorld(screenPos);
    ptlGameWorld.getControlSystem().onMouseMoved(worldPos);

    // Update button hover state  <-- ADD THIS
    if (escButton.contains(screenPos)) {
      escButton.onMouseEnter(e);
    } else {
      escButton.onMouseExit(e);
    }
  }
  @Override
  public void onMouseClicked(MouseEvent e) {
    Vec2d screenPos = new Vec2d(e.getX(), e.getY());

    // Check if clicking on ESC button
    if (escButton.contains(screenPos)) {
      escButton.onMouseClick(e);
    }
  }
  @Override
  public void onMouseDragged(MouseEvent e) {
    Vec2d screenPos = new Vec2d(e.getX(), e.getY());
    Vec2d worldPos = viewport.screenToWorld(screenPos);

    // Update aiming
    ptlGameWorld.getControlSystem().onMouseMoved(worldPos);

    if (viewport.contains(screenPos)) {
      viewport.onMouseDragged(e);
    }
  }

  @Override
  public void onMouseReleased(MouseEvent e) {
    Vec2d screenPos = new Vec2d(e.getX(), e.getY());
    Vec2d worldPos = viewport.screenToWorld(screenPos);

    ptlGameWorld.getControlSystem().onMouseReleased(worldPos);
    viewport.onMouseReleased(e);
  }

  @Override
  public void onMouseWheelMoved(ScrollEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());
    if (viewport.contains(mousePos)) {
      viewport.onScroll(e);
    }
  }

  @Override
  public void onKeyPressed(KeyEvent e) {
    ptlGameWorld.getControlSystem().onKeyPressed(e);

    switch (e.getCode()) {
      case ESCAPE:
        // Auto-save before returning to start screen
        saveGame();
        System.out.println("Auto-saved game state!");
        switchToScreen(App.START_SCREEN);
        break;
      case R:
        resetCurrentLevel();
        break;
      case S:
        saveGame();
        break;
      case C:
        CollisionComponent.toggleDebugDraw();
        System.out.println("Collision debug: " +
            (CollisionComponent.isDebugDrawEnabled() ? "ON" : "OFF"));
        ptlGameWorld.getCollisionSystem().printCollisions();
        break;
      case G:
        ptlGameWorld.getGraphicsSystem().printLayerMap();
        break;
    }
  }

  @Override
  public void onKeyReleased(KeyEvent e) {
    ptlGameWorld.getControlSystem().onKeyReleased(e);
  }

  @Override
  public void onResize(Vec2d newSize) {
    super.onResize(newSize);
    viewport.setPosition(new Vec2d(0, 0));
    viewport.setSize(newSize);
    updateButtonPositions();
  }


  private void saveGame() {
    XMLSerializer.saveGameState("savegame.xml", ptlGameWorld, seed, currentLevel);
    System.out.println("Game saved to savegame.xml!");
  }

  private void advanceToNextLevel() {
    System.out.println("Level " + currentLevel + " complete!");
    currentLevel++;

    // Try to load next level map
    App app = (App) this.app;
    int[][] nextMap = app.loadMap(seed + currentLevel - 1);

    if (nextMap != null) {
      this.map = nextMap;
      initializeGameWorld(app.getSoundManager());
      initializeUI();
      System.out.println("Advanced to Level " + currentLevel);
    } else {
      System.out.println("Congratulations! You've completed all levels!");
      switchToScreen(App.END_SCREEN);
    }
  }

  /**
   * Reset the current level (keeps the same level number)
   */
  private void resetCurrentLevel() {
    System.out.println("Resetting level " + currentLevel + "...");

    App app = (App) this.app;

    // Reload the current level map
    int[][] currentMap = app.loadMap(seed + currentLevel - 1);

    if (currentMap != null) {
      this.map = currentMap;
      initializeGameWorld(app.getSoundManager());
      initializeUI();
      System.out.println("Level " + currentLevel + " reset!");
    } else {
      // Fallback to using the existing map
      initializeGameWorld(app.getSoundManager());
      initializeUI();
      System.out.println("Level " + currentLevel + " reset (using cached map)!");
    }
  }

  /**
   * Full game reset (goes back to level 1)
   */
  private void resetGame() {
    App app = (App) this.app;
    currentLevel = 1;

    int[][] newMap = app.loadMap(seed);
    if (newMap != null) {
      this.map = newMap;
    }

    initializeGameWorld(app.getSoundManager());
    initializeUI();
    System.out.println("Game fully reset to level 1!");
  }

  public void returnToStartScreen() {
    System.out.println("Returning to start screen...");
    switchToScreen(App.START_SCREEN);
  }

  private void escapeWithAutosave() {
    saveGame();
    System.out.println("Auto-saved game state!");
    switchToScreen(App.START_SCREEN);
  }

}