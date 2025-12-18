package nig;

import engine.GameObject;
import engine.GameWorld;
import engine.SpriteSheet;
import engine.component.*;
import engine.pathfinding.PathfindingGrid;
import engine.support.Vec2d;
import engine.system.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * nigGameWorld - Manages all game objects, systems, and game logic for the nig game.
 */
public class NigGameWorld extends GameWorld {

  // Systems
  private GraphicsSystem graphicsSystem;
  private CollisionSystem collisionSystem;
  private ControlSystem controlSystem;
  private ShootingSystem shootingSystem;
  private TickSystem tickSystem;

  // Game data
  private int[][] map;
  private int tileSize;
  private Map<ElementType, SpriteSheet> spriteSheets;
  private int currentLevel;
  private int seed;

  // Game objects
  private GameObject player;
  private List<GameObject> tiles;

  // Pathfinding
  private PathfindingGrid pathfindingGrid;
  private ElementFactory elementFactory;

  // Callbacks
  private Runnable onPlayerDeath;
  private Runnable onLevelComplete;

  // Constructor for new game
  public NigGameWorld(int[][] map, int tileSize, Map<ElementType, SpriteSheet> spriteSheets) {
    super();
    this.map = map;
    this.tileSize = tileSize;
    this.spriteSheets = spriteSheets;
    this.tiles = new ArrayList<>();
    this.currentLevel = 1;
    this.seed = 1;

    initializeSystems();
    initializePathfinding();
    initializeFactory();
    loadMap();
    loadPlayer();
  }

  // Constructor for loading from save
  public NigGameWorld(XMLDeserializer.GameStateData data, Map<ElementType, SpriteSheet> spriteSheets) {
    super();
    this.map = data.map;
    this.tileSize = data.tileSize;
    this.spriteSheets = spriteSheets;
    this.tiles = new ArrayList<>();
    this.currentLevel = data.currentLevel;
    this.seed = data.seed;

    initializeSystems();
    initializePathfinding();
    initializeFactory();

    // Load from saved data
    loadFromSave(data);
  }

  private void initializeSystems() {
    graphicsSystem = new GraphicsSystem();
    collisionSystem = new CollisionSystem();
    controlSystem = new ControlSystem();
    shootingSystem = new ShootingSystem(collisionSystem);
    tickSystem = new TickSystem();

    addSystem(graphicsSystem);
    addSystem(collisionSystem);
    addSystem(controlSystem);
    addSystem(shootingSystem);
    addSystem(tickSystem);
  }

  private void initializePathfinding() {
    pathfindingGrid = new PathfindingGrid(map, tileSize);
  }

  private void initializeFactory() {
    elementFactory = new ElementFactory(
        spriteSheets,
        graphicsSystem,
        collisionSystem,
        shootingSystem,
        tickSystem
    );
  }

  /**
   * Load all map tiles from the 2D map array (for new game)
   */
  private void loadMap() {
    for (int row = 0; row < map.length; row++) {
      for (int col = 0; col < map[row].length; col++) {
        int tileType = map[row][col];
        Vec2d position = new Vec2d(col * tileSize, row * tileSize);
        Vec2d size = new Vec2d(tileSize, tileSize);

        GameObject tile = null;
        GameObject movable = null;

        switch (tileType) {
          case 0: // Rock
            tile = elementFactory.createTileElement(ElementType.ROCK, position, size);
            tile.addTag("Rock");
            break;
          case 1: // Sand
            tile = elementFactory.createTileElement(ElementType.SAND, position, size);
            tile.addTag("Sand");
            break;
          case 2:
            tile = elementFactory.createTileElement(ElementType.SAND, position, size);
            tile.addTag("Sand");
            movable = elementFactory.createMovableElement(ElementType.MOVABLE, position, size, 20, 1);
            movable.addTag("Movable");
            break;
          case 3:
            tile = elementFactory.createTileElement(ElementType.DOOR, position, size);
            tile.addTag("Door");
            break;
        }

        if (tile != null) {
          tiles.add(tile);
          graphicsSystem.addGameObject(tile);
          if (tile.hasComponent(ComponentTag.COLLISION)) {
            collisionSystem.addGameObject(tile);
            tickSystem.addGameObject(tile);
          }
        }

        if (movable != null) {
          tiles.add(movable);
          graphicsSystem.addGameObject(movable);
          if (movable.hasComponent(ComponentTag.COLLISION)) {
            collisionSystem.addGameObject(movable);
            tickSystem.addGameObject(movable);
          }
        }
      }
    }
  }

  /**
   * Load player at starting position (for new game)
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
    shootingSystem.addGameObject(player);
    tickSystem.addGameObject(player);

    // Set up door collision callback
    updatePlayerCallbacks(player);
  }

  /**
   * Load game state from saved data
   */
  private void loadFromSave(XMLDeserializer.GameStateData data) {
    // Load player
    player = data.player;
    graphicsSystem.addGameObject(player);
    collisionSystem.addGameObject(player);
    controlSystem.addGameObject(player);
    shootingSystem.addGameObject(player);
    tickSystem.addGameObject(player);

    // Set up callbacks
    updatePlayerCallbacks(player);

    // Load tiles
    for (GameObject tile : data.tiles) {
      tiles.add(tile);
      graphicsSystem.addGameObject(tile);
      if (tile.hasComponent(ComponentTag.COLLISION)) {
        collisionSystem.addGameObject(tile);
        tickSystem.addGameObject(tile);
      }
    }
  }

  /**
   * Set the death callback - called when ANY player dies
   */
  public void setOnPlayerDeath(Runnable callback) {
    this.onPlayerDeath = callback;
    if (elementFactory != null) {
      elementFactory.setOnPlayerDeath(callback);
    }

    if (player != null) {
      updatePlayerCallbacks(player);
    }
  }

  /**
   * Set the level complete callback - called when player touches a door
   */
  public void setOnLevelComplete(Runnable callback) {
    this.onLevelComplete = callback;
    if (player != null) {
      updatePlayerCallbacks(player);
    }
  }

  /**
   * Update player callbacks for death and door collision
   */
  private void updatePlayerCallbacks(GameObject player) {
    if (!player.hasTag("Player")) {
      return;
    }

    CollisionComponent collision = (CollisionComponent) player.getComponent(ComponentTag.COLLISION);
    if (collision != null) {
      nig.customComponent.PlayerCollisionComponent playerCollision =
          (nig.customComponent.PlayerCollisionComponent) collision;

      if (onPlayerDeath != null) {
        playerCollision.setOnPlayerDeath(onPlayerDeath);
      }

      if (onLevelComplete != null) {
        playerCollision.setOnDoorCollision(onLevelComplete);
      }
    }

    HealthComponent health = (HealthComponent) player.getComponent(ComponentTag.HEALTH);
    if (health != null) {
      nig.customComponent.PlayerHealthComponent playerHealth =
          (nig.customComponent.PlayerHealthComponent) health;

      if (onPlayerDeath != null) {
        playerHealth.setOnPlayerDeath(onPlayerDeath);
      }
    }
  }

  // Getters
  public GameObject getPlayer() { return player; }
  public List<GameObject> getTiles() { return new ArrayList<>(tiles); }
  public int[][] getMap() { return map; }
  public int getTileSize() { return tileSize; }
  public int getCurrentLevel() { return currentLevel; }
  public void setCurrentLevel(int level) { this.currentLevel = level; }
  public int getSeed() { return seed; }
  public void setSeed(int seed) { this.seed = seed; }
  public PathfindingGrid getPathfindingGrid() { return pathfindingGrid; }
  public GraphicsSystem getGraphicsSystem() { return graphicsSystem; }
  public CollisionSystem getCollisionSystem() { return collisionSystem; }
  public ControlSystem getControlSystem() { return controlSystem; }
  public ShootingSystem getShootingSystem() { return shootingSystem; }
}