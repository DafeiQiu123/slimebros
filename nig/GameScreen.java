package nig;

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

public class GameScreen extends Screen {

  private NigGameWorld nigGameWorld;
  private UIViewport viewport;

  private Map<ElementType, SpriteSheet> spriteSheets;
  private int[][] map;
  private int seed;
  private int currentLevel;
  private int tileSize = 60;

  // Constructor for new game
  public GameScreen(App app, Map<ElementType, SpriteSheet> spriteSheets, int[][] map, int seed) {
    super(app);
    this.spriteSheets = spriteSheets;
    this.map = map;
    this.seed = seed;
    this.currentLevel = 1;

    initializeGameWorld();
    initializeUI();
  }

  // Constructor for loading from save
  public GameScreen(App app, Map<ElementType, SpriteSheet> spriteSheets, XMLDeserializer.GameStateData data) {
    super(app);
    this.spriteSheets = spriteSheets;
    this.map = data.map;
    this.seed = data.seed;
    this.tileSize = data.tileSize;
    this.currentLevel = data.currentLevel;

    initializeGameWorldFromSave(data);
    initializeUI();
  }

  private void initializeGameWorld() {
    nigGameWorld = new NigGameWorld(map, tileSize, spriteSheets);
    nigGameWorld.setCurrentLevel(currentLevel);
    nigGameWorld.setSeed(seed);
    nigGameWorld.setOnPlayerDeath(() -> returnToStartScreen());
    nigGameWorld.setOnLevelComplete(() -> advanceToNextLevel());
  }

  private void initializeGameWorldFromSave(XMLDeserializer.GameStateData data) {
    nigGameWorld = new NigGameWorld(data, spriteSheets);
    nigGameWorld.setOnPlayerDeath(() -> returnToStartScreen());
    nigGameWorld.setOnLevelComplete(() -> advanceToNextLevel());
  }

  private void initializeUI() {
    viewport = new UIViewport(new Vec2d(0, 0), screenSize, nigGameWorld);
  }

  @Override
  public void onEnter() {
    viewport.setWorldCenter(new Vec2d(0, 0));
    viewport.setZoom(1.0);
  }

  @Override
  public void onTick(long nanosSincePreviousTick) {
    nigGameWorld.tick(nanosSincePreviousTick);
    nigGameWorld.lateTick();

    // Center viewport on player
    TransformComponent playerTransform = nigGameWorld.getPlayer().getTransform();
    if (playerTransform != null) {
      Vec2d playerPos = playerTransform.getPosition();
      Vec2d playerSize = playerTransform.getSize();
      Vec2d playerCenter = playerPos.plus(playerSize.smult(0.5));
      viewport.setWorldCenter(playerCenter);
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
  }

  @Override
  public void onMousePressed(MouseEvent e) {
    Vec2d screenPos = new Vec2d(e.getX(), e.getY());
    Vec2d worldPos = viewport.screenToWorld(screenPos);

    // Pass world coordinates to control system
    nigGameWorld.getControlSystem().onMousePressed(worldPos);

    viewport.onMousePressed(e);
  }

  @Override
  public void onMouseMoved(MouseEvent e) {
    Vec2d screenPos = new Vec2d(e.getX(), e.getY());
    Vec2d worldPos = viewport.screenToWorld(screenPos);
    nigGameWorld.getControlSystem().onMouseMoved(worldPos);
  }

  @Override
  public void onMouseDragged(MouseEvent e) {
    Vec2d screenPos = new Vec2d(e.getX(), e.getY());
    Vec2d worldPos = viewport.screenToWorld(screenPos);

    // Update aiming
    nigGameWorld.getControlSystem().onMouseMoved(worldPos);

    if (viewport.contains(screenPos)) {
      viewport.onMouseDragged(e);
    }
  }

  @Override
  public void onMouseReleased(MouseEvent e) {
    Vec2d screenPos = new Vec2d(e.getX(), e.getY());
    Vec2d worldPos = viewport.screenToWorld(screenPos);

    nigGameWorld.getControlSystem().onMouseReleased(worldPos);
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
    nigGameWorld.getControlSystem().onKeyPressed(e);

    switch (e.getCode()) {
      case ESCAPE:
        // Auto-save before returning to start screen
        saveGame();
        System.out.println("Auto-saved game state!");
        switchToScreen(App.START_SCREEN);
        break;
      case R:
        resetGame();
        break;
      case S:
        // Manual save with S key
        saveGame();
        break;
      case C:
        CollisionComponent.toggleDebugDraw();
        System.out.println("Collision debug: " +
            (CollisionComponent.isDebugDrawEnabled() ? "ON" : "OFF"));
        nigGameWorld.getCollisionSystem().printCollisions();
        break;
      case G:
        nigGameWorld.getGraphicsSystem().printLayerMap();
        break;
    }
  }

  @Override
  public void onKeyReleased(KeyEvent e) {
    nigGameWorld.getControlSystem().onKeyReleased(e);
  }

  @Override
  public void onResize(Vec2d newSize) {
    super.onResize(newSize);
    viewport.setPosition(new Vec2d(0, 0));
    viewport.setSize(newSize);
  }

  private void resetGame() {
    initializeGameWorld();
    initializeUI();
    System.out.println("Game reset!");
  }

  private void saveGame() {
    XMLSerializer.saveGameState("savegame.xml", nigGameWorld, seed, currentLevel);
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
      initializeGameWorld();
      initializeUI();
      System.out.println("Advanced to Level " + currentLevel);
    } else {
      System.out.println("Congratulations! You've completed all levels!");
      returnToStartScreen();
    }
  }

  public void returnToStartScreen() {
    System.out.println("Returning to start screen...");
    switchToScreen(App.START_SCREEN);
  }
}