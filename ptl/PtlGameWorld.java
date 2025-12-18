package ptl;

import engine.GameObject;
import engine.GameWorld;
import engine.SpriteSheet;
import engine.component.*;
import engine.pathfinding.PathfindingGrid;
import engine.support.Vec2d;
import engine.system.*;
import ptl.customComponent.PlayerCollisionComponent;
import ptl.customSystem.PtlShootingSystem;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * PtlGameWorld with portal creation support using ElementFactory.
 */
public class PtlGameWorld extends GameWorld {

  // Systems
  private GraphicsSystem graphicsSystem;
  private CollisionSystem collisionSystem;
  private ControlSystem controlSystem;
  private PtlShootingSystem shootingSystem;
  private TickSystem tickSystem;

  // Game data
  private int[][] map;
  private int tileSize;
  private Map<ElementType, SpriteSheet> spriteSheets;
  private int currentLevel;
  private int seed;

  // Game objects
  private GameObject player;
  private GameObject player2;
  private List<GameObject> tiles;

  private Vec2d player1SpawnPosition;
  private Vec2d player2SpawnPosition;

  // Pathfinding
  private PathfindingGrid pathfindingGrid;
  private ElementFactory elementFactory;

  // Portal system
  private PortalManager portalManager;

  // Callbacks
  private Runnable onPlayerDeath;
  private Runnable onLevelComplete;

  private Runnable onLevelReset;

  // Sound manager
  private SoundManager soundManager;
  private GameObject greenDoor;
  private GameObject redDoor;

  // Constructor for new game
  public PtlGameWorld(int[][] map, int tileSize, Map<ElementType, SpriteSheet> spriteSheets, SoundManager soundManager) {
    super();
    this.map = map;
    this.tileSize = tileSize;
    this.spriteSheets = spriteSheets;
    this.tiles = new ArrayList<>();
    this.currentLevel = 1;
    this.seed = 1;
    this.soundManager = soundManager;

    initializeSystems();
    initializePathfinding();
    initializeFactory();
    initializePortalManager();
    loadMap();
    loadPlayer();
    loadPlayer2();
  }

  // Constructor for loading from save
  public PtlGameWorld(XMLDeserializer.GameStateData data, Map<ElementType, SpriteSheet> spriteSheets, SoundManager soundManager) {
    super();
    this.map = data.map;
    this.tileSize = data.tileSize;
    this.spriteSheets = spriteSheets;
    this.tiles = new ArrayList<>();
    this.currentLevel = data.currentLevel;
    this.seed = data.seed;
    this.soundManager = soundManager;

    initializeSystems();
    initializePathfinding();
    initializeFactory();
    initializePortalManager();

    loadFromSave(data);
  }

  private void initializeSystems() {
    graphicsSystem = new GraphicsSystem();
    collisionSystem = new CollisionSystem();
    controlSystem = new ControlSystem();
    shootingSystem = new PtlShootingSystem(collisionSystem);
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

  private void initializePortalManager() {
    portalManager = new PortalManager(
        graphicsSystem,
        collisionSystem,
        tickSystem,
        elementFactory
    );

    portalManager.setMapData(map, tileSize);
    shootingSystem.setPortalManager(portalManager);
    portalManager.setSoundManager(soundManager);
  }

  /**
   * Load all map tiles from the 2D map array (for new game)
   */
  private void loadMap() {
    player1SpawnPosition = new Vec2d(2 * tileSize, 2 * tileSize);
    player2SpawnPosition = new Vec2d(4 * tileSize, 2 * tileSize);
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
          case 2: // Sand + Movable
            tile = elementFactory.createTileElement(ElementType.SAND, position, size);
            tile.addTag("Sand");
            movable = elementFactory.createMovableElement(ElementType.MOVABLE, position, size, 20, 1);
            movable.addTag("Movable");
            break;
          case 3: // Green Door (for Player1)
            tile = elementFactory.createTileElement(ElementType.DOOR, position, size);
            tile.addTag("Door");
            greenDoor = tile;
            break;
          case 4: // Red Door (for Player2)
            tile = elementFactory.createTileElement(ElementType.DOORRED, position, size);
            tile.addTag("DoorRed");
            redDoor = tile;
            break;
          case 5:
            tile = elementFactory.createTileElement(ElementType.SAND, position, size);
            tile.addTag("Sand");
            player1SpawnPosition = position;
            break;
          case 6:
            tile = elementFactory.createTileElement(ElementType.SAND, position, size);
            tile.addTag("Sand");
            player2SpawnPosition = position;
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
    player = elementFactory.createPlayerElement(
        ElementType.PLAYER,
        player1SpawnPosition,  // 使用地图中的出生位置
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

    updatePlayerCallbacks(player);
  }

  private void loadPlayer2() {
    player2 = elementFactory.createPlayer2Element(
        ElementType.PLAYER2,
        player2SpawnPosition,  // 使用地图中的出生位置
        new Vec2d(tileSize, tileSize),
        true
    );
    player2.addTag("Player");
    player2.addTag("Player2");

    graphicsSystem.addGameObject(player2);
    collisionSystem.addGameObject(player2);
    controlSystem.addGameObject(player2);
    shootingSystem.addGameObject(player2);
    tickSystem.addGameObject(player2);

    updatePlayerCallbacks(player2);
  }

  /**
   * Load game state from saved data
   */
  private void loadFromSave(XMLDeserializer.GameStateData data) {
    // Load player 1
    player = data.player;
    if (player != null) {
      graphicsSystem.addGameObject(player);
      collisionSystem.addGameObject(player);
      controlSystem.addGameObject(player);
      shootingSystem.addGameObject(player);
      tickSystem.addGameObject(player);
      updatePlayerCallbacks(player);
    }

    // Load player 2
    player2 = data.player2;
    if (player2 != null) {
      graphicsSystem.addGameObject(player2);
      collisionSystem.addGameObject(player2);
      controlSystem.addGameObject(player2);
      shootingSystem.addGameObject(player2);
      tickSystem.addGameObject(player2);
      updatePlayerCallbacks(player2);
    }

    // Load tiles
    for (GameObject tile : data.tiles) {
      tiles.add(tile);
      graphicsSystem.addGameObject(tile);

      // Store door references
      if (tile.hasTag("Door")) {
        greenDoor = tile;
      } else if (tile.hasTag("DoorRed")) {
        redDoor = tile;
      }

      if (tile.hasComponent(ComponentTag.COLLISION)) {
        collisionSystem.addGameObject(tile);
        tickSystem.addGameObject(tile);
      }
    }
  }

  @Override
  public void lateTick() {
    super.lateTick();
    checkPlayersInBounds();
    updateDoorSprites();
    // Check if both players are on their respective doors
    checkCooperativeDoors();
    resetPlayerDoorStates();
  }

  /**
   * Check if both players are on their respective doors simultaneously
   */
  private void checkCooperativeDoors() {
    if (player == null || player2 == null) return;

    PlayerCollisionComponent player1Collision =
        (PlayerCollisionComponent) player.getComponent(ComponentTag.COLLISION);
    PlayerCollisionComponent player2Collision =
        (PlayerCollisionComponent) player2.getComponent(ComponentTag.COLLISION);

    if (player1Collision == null || player2Collision == null) return;

    boolean player1OnDoor = player1Collision.isOnDoor();
    boolean player2OnDoor = player2Collision.isOnDoor();
    if (player1OnDoor && player2OnDoor) {
      java.lang.System.out.println("Both players on doors! Level complete!");
      if (onLevelComplete != null) {
        onLevelComplete.run();
      }
    }

  }

  private void resetPlayerDoorStates() {
    if (player != null) {
      PlayerCollisionComponent p1c = (PlayerCollisionComponent) player.getComponent(ComponentTag.COLLISION);
      if (p1c != null) {
        p1c.resetDoorState();
      }
    }
    if (player2 != null) {
      PlayerCollisionComponent p2c = (PlayerCollisionComponent) player2.getComponent(ComponentTag.COLLISION);
      if (p2c != null) {
        p2c.resetDoorState();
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
    if (player2 != null) {
      updatePlayerCallbacks(player2);
    }
  }

  /**
   * Set the level complete callback - called when both players touch their doors
   */
  public void setOnLevelComplete(Runnable callback) {
    this.onLevelComplete = callback;
  }

  private void updateDoorSprites() {
    if (player == null || player2 == null) return;

    PlayerCollisionComponent player1Collision =
        (PlayerCollisionComponent) player.getComponent(ComponentTag.COLLISION);
    PlayerCollisionComponent player2Collision =
        (PlayerCollisionComponent) player2.getComponent(ComponentTag.COLLISION);

    // Update green door sprite
    if (greenDoor != null && player1Collision != null) {
      SpriteComponent greenDoorSprite = (SpriteComponent) greenDoor.getComponent(ComponentTag.SPRITE);
      if (greenDoorSprite != null) {
        if (player1Collision.isOnDoor()) {
          greenDoorSprite.setSprite(1, 0);  // Frame 1: activated
        } else {
          greenDoorSprite.setSprite(0, 0);  // Frame 0: inactive
        }
      }
    }

    // Update red door sprite
    if (redDoor != null && player2Collision != null) {
      SpriteComponent redDoorSprite = (SpriteComponent) redDoor.getComponent(ComponentTag.SPRITE);
      if (redDoorSprite != null) {
        if (player2Collision.isOnDoor()) {
          redDoorSprite.setSprite(1, 0);  // Frame 1: activated
        } else {
          redDoorSprite.setSprite(0, 0);  // Frame 0: inactive
        }
      }
    }
  }
  /**
   * Update player callbacks for death and door collision
   */
  private void updatePlayerCallbacks(GameObject playerObj) {
    if (!playerObj.hasTag("Player")) {
      return;
    }

    CollisionComponent collision = (CollisionComponent) playerObj.getComponent(ComponentTag.COLLISION);
    if (collision != null) {
      PlayerCollisionComponent playerCollision = (PlayerCollisionComponent) collision;

      if (onPlayerDeath != null) {
        playerCollision.setOnPlayerDeath(onPlayerDeath);
      }

      // Connect portal manager for teleportation
      playerCollision.setPortalManager(portalManager);

      // Connect sound manager
      playerCollision.setSoundManager(soundManager);
    }

    HealthComponent health = (HealthComponent) playerObj.getComponent(ComponentTag.HEALTH);
    if (health != null) {
      ptl.customComponent.PlayerHealthComponent playerHealth =
          (ptl.customComponent.PlayerHealthComponent) health;

      if (onPlayerDeath != null) {
        playerHealth.setOnPlayerDeath(onPlayerDeath);
      }
    }
  }

  /**
   * Set the level reset callback player out of bounds
   */
  public void setOnLevelReset(Runnable callback) {
    this.onLevelReset = callback;
  }

  private boolean isOutOfBounds(GameObject player) {
    if (player == null) return false;

    TransformComponent transform = player.getTransform();
    if (transform == null) return false;

    Vec2d pos = transform.getPosition();
    Vec2d size = transform.getSize();

    // Calculate map bounds
    double mapWidth = map[0].length * tileSize;
    double mapHeight = map.length * tileSize;

    // Check if player center is way outside the map (with some margin)
    double margin = tileSize * 2; // Allow 2 tiles outside before reset

    double centerX = pos.x + size.x / 2;
    double centerY = pos.y + size.y / 2;

    if (centerX < -margin || centerX > mapWidth + margin ||
        centerY < -margin || centerY > mapHeight + margin) {
      return true;
    }

    return false;
  }

  /**
   * Check all players for out of bounds and trigger reset if needed
   */
  private void checkPlayersInBounds() {
    boolean player1OutOfBounds = isOutOfBounds(player);
    boolean player2OutOfBounds = isOutOfBounds(player2);

    if (player1OutOfBounds) {
      java.lang.System.out.println("Player 1 fell out of bounds! Resetting level...");
      triggerLevelReset();
    } else if (player2OutOfBounds) {
      java.lang.System.out.println("Player 2 fell out of bounds! Resetting level...");
      triggerLevelReset();
    }
  }

  /**
   * Trigger a level reset
   */
  private void triggerLevelReset() {
    if (onLevelReset != null) {
      onLevelReset.run();
    }
  }

  // Getters
  public GameObject getPlayer() { return player; }
  public GameObject getPlayer2() { return player2; }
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
  public PtlShootingSystem getShootingSystem() { return shootingSystem; }
  public PortalManager getPortalManager() { return portalManager; }
}