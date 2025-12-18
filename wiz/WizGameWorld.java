package wiz;

import engine.GameObject;
import engine.GameWorld;
import engine.SpriteSheet;
import engine.component.*;
import engine.pathfinding.PathfindingGrid;
import engine.support.Vec2d;
import engine.system.*;
import java.lang.System;
import wiz.customComponent.SimpleEnemyAI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * WizGameWorld - Manages all game objects, systems, and game logic for the Wiz game.
 */
public class WizGameWorld extends GameWorld {

  // Systems
  private GraphicsSystem graphicsSystem;
  private CollisionSystem collisionSystem;
  private ControlSystem controlSystem;
  private ProjectileSystem projectileSystem;

  // Game data
  private int[][] map;
  private int tileSize;
  private Map<ElementType, SpriteSheet> spriteSheets;

  // Game objects
  private GameObject player;
  private GameObject player2;
  private List<GameObject> enemies;
  private List<GameObject> tiles;

  // Pathfinding
  private PathfindingGrid pathfindingGrid;
  private ElementFactory elementFactory;

  public WizGameWorld(int[][] map, int tileSize, Map<ElementType, SpriteSheet> spriteSheets) {
    super();
    this.map = map;
    this.tileSize = tileSize;
    this.spriteSheets = spriteSheets;
    this.enemies = new ArrayList<>();
    this.tiles = new ArrayList<>();

    initializeSystems();
    initializePathfinding();
    initializeFactory();
    loadMap();
    loadPlayer();
    addAIToEnemies();
  }

  private void initializeSystems() {
    graphicsSystem = new GraphicsSystem();
    collisionSystem = new CollisionSystem();
    controlSystem = new ControlSystem();
    projectileSystem = new ProjectileSystem();

    projectileSystem.setSystems(graphicsSystem, collisionSystem);

    addSystem(graphicsSystem);
    addSystem(collisionSystem);
    addSystem(controlSystem);
    addSystem(projectileSystem);
  }

  private void initializePathfinding() {
    pathfindingGrid = new PathfindingGrid(map, tileSize);
  }

  private void initializeFactory() {
    elementFactory = new ElementFactory(
        spriteSheets,
        graphicsSystem,
        collisionSystem,
        projectileSystem
    );
  }

  /**
   * Load all map tiles and enemies from the 2D map array
   */
  private void loadMap() {
    for (int row = 0; row < map.length; row++) {
      for (int col = 0; col < map[row].length; col++) {
        int tileType = map[row][col];
        Vec2d position = new Vec2d(col * tileSize, row * tileSize);
        Vec2d size = new Vec2d(tileSize, tileSize);

        GameObject tile = null;
        GameObject enemy = null;

        switch (tileType) {
          case 0: // Rock
            tile = elementFactory.createElement(ElementType.ROCK, position, size);
            tile.addTag("Rock");
            break;
          case 1: // Sand
            tile = elementFactory.createElement(ElementType.SAND, position, size);
            tile.addTag("Sand");
            break;
          case 2: // Water
            tile = elementFactory.createElement(ElementType.WATER, position, size);
            tile.addTag("Water");
            break;
          case 3: // Sand + Enemy
            tile = elementFactory.createElement(ElementType.SAND, position, size);
            tile.addTag("Sand");
            enemy = elementFactory.createEnemyElement(ElementType.ENEMY, position, size);
            enemy.addTag("Enemy");
            enemies.add(enemy);
            break;
          case 4: // Grass
            tile = elementFactory.createElement(ElementType.GRASS, position, size);
            tile.addTag("Grass");
            break;
        }

        if (tile != null) {
          tiles.add(tile);
          graphicsSystem.addGameObject(tile);
          if (tile.hasComponent(ComponentTag.COLLISION)) {
            collisionSystem.addGameObject(tile);
          }
        }

        if (enemy != null) {
          graphicsSystem.addGameObject(enemy);
          collisionSystem.addGameObject(enemy);
        }
      }
    }
  }

  /**
   * Load the player at starting position
   */
  private void loadPlayer() {
    Vec2d playerPos = new Vec2d(2 * tileSize, 2 * tileSize);
    player = elementFactory.createPlayerElement(
        ElementType.PLAYER,
        playerPos,
        new Vec2d(tileSize, tileSize),
        false
    );
    player.addTag("Player");
    player.addTag("Player1");

    graphicsSystem.addGameObject(player);
    collisionSystem.addGameObject(player);
    controlSystem.addGameObject(player);

    playerPos = new Vec2d(2 * tileSize, 3 * tileSize);
    player2 = elementFactory.createPlayerElement(
        ElementType.PLAYER2,
        playerPos,
        new Vec2d(tileSize, tileSize),
        true
    );
    player2.addTag("Player");
    player2.addTag("Player2");

    graphicsSystem.addGameObject(player2);
    collisionSystem.addGameObject(player2);
    controlSystem.addGameObject(player2);
  }

  /**
   * Add pathfinding AI to all enemies
   */
  private void addAIToEnemies() {
    for (GameObject enemy : enemies) {
      if (enemy.hasComponent(ComponentTag.CONTROL)) {
        enemy.removeComponent(ComponentTag.CONTROL);
      }

      SimpleEnemyAI ai = new SimpleEnemyAI(enemy, player, pathfindingGrid, tileSize);
      ai.setDebugDraw(false);
      enemy.addComponent(ai);
    }

    java.lang.System.out.println("WizGameWorld: Loaded " + enemies.size() + " enemies with AI");
  }

  /**
   * Shoot a projectile from the player toward a target position
   */
  public void shootProjectile(Vec2d targetWorldPos) {
    if (player == null) return;

    TransformComponent playerTransform = player.getTransform();
    if (playerTransform == null) return;

    Vec2d playerPos = playerTransform.getPosition();
    Vec2d playerSize = playerTransform.getSize();
    Vec2d playerCenter = playerPos.plus(playerSize.smult(0.5));
    Vec2d direction = targetWorldPos.minus(playerCenter);

    if (direction.isZero()) return;

    GameObject projectile = elementFactory.createProjectileElement(
        ElementType.BULLET,
        playerCenter,
        direction,
        "Player",
        1
    );

    graphicsSystem.addGameObject(projectile);
    collisionSystem.addGameObject(projectile);
    projectileSystem.addGameObject(projectile);
  }

  /**
   * Toggle pathfinding debug visualization for all enemies
   */
  public void togglePathfindingDebug() {
    for (GameObject enemy : enemies) {
      for (Component comp : enemy.getComponents()) {
        if (comp.getTag().equals(ComponentTag.PATHFINDING) ){
          PathfindingComponent pathfinding = (PathfindingComponent) comp;
          pathfinding.setDebugDraw(!pathfinding.isDebugDraw());
        }
      }
    }
    java.lang.System.out.println("Pathfinding debug toggled");
  }

  /**
   * Set the death callback - called when ANY player dies
   * This updates the callback for both existing players
   */
  public void setOnPlayerDeath(Runnable callback) {
    if (elementFactory != null) {
      elementFactory.setOnPlayerDeath(callback);
    }

    // Update callback for existing players
    if (player != null) {
      updatePlayerDeathCallback(player, callback);
    }
    if (player2 != null) {
      updatePlayerDeathCallback(player2, callback);
    }
  }

  /**
   * Helper method to update death callback on an existing player
   */
  private void updatePlayerDeathCallback(GameObject player, Runnable callback) {
    // Only update callbacks for player-tagged objects
    if (!player.hasTag("Player")) {
      return;
    }

    // Update collision component callback (safe cast - we know it's PlayerCollisionComponent)
    CollisionComponent collision =
        (CollisionComponent) player.getComponent(ComponentTag.COLLISION);
    if (collision != null) {
      ((wiz.customComponent.PlayerCollisionComponent) collision).setOnPlayerDeath(callback);
    }

    // Update health component callback (safe cast - we know it's PlayerHealthComponent)
    HealthComponent health =
        (HealthComponent) player.getComponent(ComponentTag.HEALTH);
    if (health != null) {
      ((wiz.customComponent.PlayerHealthComponent) health).setOnPlayerDeath(callback);
    }
  }

  // Getters
  public GameObject getPlayer() { return player; }
  public GameObject getPlayer2() { return player2; }
  public List<GameObject> getEnemies() { return new ArrayList<>(enemies); }
  public List<GameObject> getTiles() { return new ArrayList<>(tiles); }
  public int[][] getMap() { return map; }
  public int getTileSize() { return tileSize; }
  public PathfindingGrid getPathfindingGrid() { return pathfindingGrid; }
  public GraphicsSystem getGraphicsSystem() { return graphicsSystem; }
  public CollisionSystem getCollisionSystem() { return collisionSystem; }
  public ControlSystem getControlSystem() { return controlSystem; }
}