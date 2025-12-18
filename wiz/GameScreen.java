package wiz;

import engine.component.*;
import engine.support.Vec2d;
import engine.Screen;
import engine.SpriteSheet;
import engine.ui.UIHealthBar;
import engine.ui.UIMinimap;
import engine.ui.UIViewport;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.paint.Color;
import java.util.Map;

public class GameScreen extends Screen {

  private WizGameWorld wizGameWorld;
  private UIViewport viewport;
  private UIHealthBar healthBar;
  private UIHealthBar healthBar2;
  private UIMinimap minimap;

  private Map<ElementType, SpriteSheet> spriteSheets;
  private int[][] map;
  private int seed;
  private int tileSize = 60;

  public GameScreen(App app, Map<ElementType, SpriteSheet> spriteSheets, int[][] map, int seed) {
    super(app);
    this.spriteSheets = spriteSheets;
    this.map = map;
    this.seed = seed;

    initializeGameWorld();
    initializeUI();
  }

  private void initializeGameWorld() {
    wizGameWorld = new WizGameWorld(map, tileSize, spriteSheets);

    // Set player death callback for BOTH players
    wizGameWorld.setOnPlayerDeath(() -> returnToStartScreen());
  }

  private void initializeUI() {
    // Viewport
    viewport = new UIViewport(new Vec2d(0, 0), screenSize, wizGameWorld);

    // Health bar for Player 1
    HealthComponent playerHealth =
        (HealthComponent) wizGameWorld.getPlayer().getComponent(ComponentTag.HEALTH);
    if (playerHealth != null) {
      healthBar = new UIHealthBar(
          new Vec2d(20, 20),
          new Vec2d(200, 30),
          playerHealth,
          Color.GREEN
      );
    }

    // Health bar for Player 2 (FIXED: was using playerHealth instead of playerHealth2)
    HealthComponent playerHealth2 =
        (HealthComponent) wizGameWorld.getPlayer2().getComponent(ComponentTag.HEALTH);
    if (playerHealth2 != null) {
      healthBar2 = new UIHealthBar(
          new Vec2d(screenSize.x-220, 20),
          new Vec2d(200, 30),
          playerHealth2,
          Color.RED
      );
    }

    // Minimap
    minimap = new UIMinimap(
        new Vec2d(20, screenSize.y - 140),
        new Vec2d(150, 120),
        map,
        tileSize
    );
    minimap.setPlayer(wizGameWorld.getPlayer());
    minimap.setPlayer2(wizGameWorld.getPlayer2());
  }

  @Override
  public void onEnter() {
    viewport.setWorldCenter(new Vec2d(0, 0));
    viewport.setZoom(1.0);
  }

  @Override
  public void onTick(long nanosSincePreviousTick) {
    wizGameWorld.tick(nanosSincePreviousTick);
    wizGameWorld.lateTick();

    // Center viewport on player
    TransformComponent playerTransform = wizGameWorld.getPlayer().getTransform();
    if (playerTransform != null) {
      Vec2d playerPos = playerTransform.getPosition();
      Vec2d playerSize = playerTransform.getSize();
      Vec2d playerCenter = playerPos.plus(playerSize.smult(0.5));
      viewport.setWorldCenter(playerCenter);
    }
  }

  @Override
  public void onDraw(GraphicsContext g) {
    // Clear screen
    g.setFill(Color.BLACK);
    g.fillRect(0, 0, screenSize.x, screenSize.y);

    // Draw game world
    viewport.draw(g);

    // Draw UI elements
    if (minimap != null) {
      minimap.draw(g);
    }

    if (healthBar != null) {
      healthBar.draw(g);
    }

    if (healthBar2 != null){
      healthBar2.draw(g);
    }
  }

  @Override
  public void onMousePressed(MouseEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());

    if (viewport.contains(mousePos)) {
      if (e.isPrimaryButtonDown()) {
        Vec2d worldPos = viewport.screenToWorld(mousePos);
        wizGameWorld.shootProjectile(worldPos);
      }
    }
  }

  @Override
  public void onMouseDragged(MouseEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());
    if (viewport.contains(mousePos)) {
      viewport.onMouseDragged(e);
    }
  }

  @Override
  public void onMouseReleased(MouseEvent e) {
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
    wizGameWorld.getControlSystem().onKeyPressed(e);

    switch (e.getCode()) {
      case ESCAPE:
        switchToScreen(App.START_SCREEN);
        break;
      case R:
        resetGame();
        break;
      case C:
        CollisionComponent.toggleDebugDraw();
        System.out.println("Collision debug: " +
            (CollisionComponent.isDebugDrawEnabled() ? "ON" : "OFF"));
        wizGameWorld.getCollisionSystem().printCollisions();
        break;
      case P:
        wizGameWorld.togglePathfindingDebug();
        break;
      case G:
        wizGameWorld.getGraphicsSystem().printLayerMap();
        break;
    }
  }

  @Override
  public void onKeyReleased(KeyEvent e) {
    wizGameWorld.getControlSystem().onKeyReleased(e);
  }

  @Override
  public void onResize(Vec2d newSize) {
    super.onResize(newSize);
    viewport.setPosition(new Vec2d(0, 0));
    viewport.setSize(newSize);

    if (minimap != null) {
      minimap.setPosition(new Vec2d(20, newSize.y - 140));
    }
  }

  private void resetGame() {
    initializeGameWorld();
    initializeUI();
    System.out.println("Game reset!");
  }

  public void returnToStartScreen() {
    System.out.println("Returning to start screen...");
    switchToScreen(App.START_SCREEN);
  }
}