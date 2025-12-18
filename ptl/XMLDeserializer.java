package ptl;

import engine.GameObject;
import engine.SpriteSheet;
import engine.collision.AAB;
import engine.collision.Circle;
import engine.collision.Polygon;
import engine.collision.Shape;
import engine.component.*;
import engine.support.Vec2d;
import javafx.scene.paint.Color;
import ptl.customComponent.PlayerCollisionComponent;
import ptl.customComponent.PlayerHealthComponent;
import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Comprehensive deserializer that loads ALL GameObjects with ALL their components
 */
public class XMLDeserializer {

  private Map<ElementType, SpriteSheet> spriteSheets;

  public XMLDeserializer(Map<ElementType, SpriteSheet> spriteSheets) {
    this.spriteSheets = spriteSheets;
  }

  public GameStateData loadGameState(String filepath) {
    try {
      DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
      DocumentBuilder docBuilder = factory.newDocumentBuilder();
      Document doc = docBuilder.parse(new File(filepath));
      doc.getDocumentElement().normalize();

      GameStateData data = new GameStateData();

      // Load basic info
      Element root = doc.getDocumentElement();
      data.seed = Integer.parseInt(root.getAttribute("Seed"));
      data.tileSize = Integer.parseInt(root.getAttribute("TileSize"));

      if (root.hasAttribute("CurrentLevel")) {
        data.currentLevel = Integer.parseInt(root.getAttribute("CurrentLevel"));
      } else {
        data.currentLevel = 1;
      }

      // Load map
      NodeList mapNodes = doc.getElementsByTagName("Map");
      if (mapNodes.getLength() > 0) {
        data.map = loadMap((Element) mapNodes.item(0));
      }

      // Load ALL GameObjects
      data.allGameObjects = new ArrayList<>();
      NodeList gameObjectsNodes = doc.getElementsByTagName("GameObjects");
      if (gameObjectsNodes.getLength() > 0) {
        Element gameObjectsElement = (Element) gameObjectsNodes.item(0);
        NodeList objNodes = gameObjectsElement.getElementsByTagName("GameObject");

        for (int i = 0; i < objNodes.getLength(); i++) {
          Element objElement = (Element) objNodes.item(i);
          GameObject obj = loadGameObject(objElement);
          data.allGameObjects.add(obj);

          // FIX: Use else if chain properly
          if (obj.hasTag("Player1")) {
            data.player = obj;
          } else if (obj.hasTag("Player2")) {
            data.player2 = obj;
          } else {
            data.tiles.add(obj);
          }
        }
      }

      System.out.println("Game loaded from " + filepath);
      System.out.println("Loaded " + data.allGameObjects.size() + " GameObjects");
      System.out.println("Player1: " + (data.player != null ? "loaded" : "NOT FOUND"));
      System.out.println("Player2: " + (data.player2 != null ? "loaded" : "NOT FOUND"));
      System.out.println("Current Level: " + data.currentLevel);
      return data;

    } catch (Exception e) {
      System.err.println("Error loading game: " + e.getMessage());
      e.printStackTrace();
      return null;
    }
  }

  private int[][] loadMap(Element mapElement) {
    int rows = Integer.parseInt(mapElement.getAttribute("Rows"));
    int cols = Integer.parseInt(mapElement.getAttribute("Cols"));

    String mapData = mapElement.getTextContent().trim();
    String[] lines = mapData.split("\n");

    int[][] map = new int[rows][cols];
    for (int row = 0; row < rows; row++) {
      String[] values = lines[row].trim().split("\\s+");
      for (int col = 0; col < cols; col++) {
        map[row][col] = Integer.parseInt(values[col]);
      }
    }

    return map;
  }

  private GameObject loadGameObject(Element objElement) {
    String name = objElement.getAttribute("Name");
    int drawLayer = Integer.parseInt(objElement.getAttribute("DrawLayer"));

    GameObject obj = new GameObject(name);
    obj.setDrawLayer(drawLayer);

    // Load tags
    NodeList tagsNodes = objElement.getElementsByTagName("Tags");
    if (tagsNodes.getLength() > 0) {
      Element tagsElement = (Element) tagsNodes.item(0);
      NodeList tagNodes = tagsElement.getElementsByTagName("Tag");
      for (int i = 0; i < tagNodes.getLength(); i++) {
        String tag = tagNodes.item(i).getTextContent();
        obj.addTag(tag);
      }
    }

    boolean isPlayer = obj.hasTag("Player");
    boolean isPlayer2 = obj.hasTag("Player2");

    // Load ALL components
    NodeList componentsNodes = objElement.getElementsByTagName("Components");
    if (componentsNodes.getLength() > 0) {
      Element componentsElement = (Element) componentsNodes.item(0);

      // Load Transform
      NodeList transformNodes = componentsElement.getElementsByTagName("TransformComponent");
      if (transformNodes.getLength() > 0) {
        loadTransformComponent(obj, (Element) transformNodes.item(0));
      }

      // Load Collision
      NodeList collisionNodes = componentsElement.getElementsByTagName("CollisionComponent");
      if (collisionNodes.getLength() > 0) {
        loadCollisionComponent(obj, (Element) collisionNodes.item(0), isPlayer);
      }

      // Load Physics
      NodeList physicsNodes = componentsElement.getElementsByTagName("PhysicsComponent");
      if (physicsNodes.getLength() > 0) {
        loadPhysicsComponent(obj, (Element) physicsNodes.item(0));
      }

      // Load PhysicsControl
      NodeList physicsControlNodes = componentsElement.getElementsByTagName("PhysicsControlComponent");
      if (physicsControlNodes.getLength() > 0) {
        loadPhysicsControlComponent(obj, (Element) physicsControlNodes.item(0));
      }

      // Load Control
      NodeList controlNodes = componentsElement.getElementsByTagName("ControlComponent");
      if (controlNodes.getLength() > 0) {
        loadControlComponent(obj, (Element) controlNodes.item(0));
      }

      // Load Health
      NodeList healthNodes = componentsElement.getElementsByTagName("HealthComponent");
      if (healthNodes.getLength() > 0) {
        loadHealthComponent(obj, (Element) healthNodes.item(0), isPlayer);
      }

      // Load Weapon
      NodeList weaponNodes = componentsElement.getElementsByTagName("WeaponComponent");
      if (weaponNodes.getLength() > 0) {
        loadWeaponComponent(obj, (Element) weaponNodes.item(0), isPlayer2);
      }

      // Load Sprite
      NodeList spriteNodes = componentsElement.getElementsByTagName("SpriteComponent");
      if (spriteNodes.getLength() > 0) {
        loadSpriteComponent(obj, (Element) spriteNodes.item(0));
      }

      // Load Animation
      NodeList animationNodes = componentsElement.getElementsByTagName("AnimationComponent");
      if (animationNodes.getLength() > 0) {
        loadAnimationComponent(obj, (Element) animationNodes.item(0));
      }

      // Load Draggable
      NodeList draggableNodes = componentsElement.getElementsByTagName("DraggableComponent");
      if (draggableNodes.getLength() > 0) {
        loadDraggableComponent(obj, (Element) draggableNodes.item(0));
      }

      // Load Projectile
      NodeList projectileNodes = componentsElement.getElementsByTagName("ProjectileComponent");
      if (projectileNodes.getLength() > 0) {
        loadProjectileComponent(obj, (Element) projectileNodes.item(0));
      }

      // Load Pathfinding
      NodeList pathfindingNodes = componentsElement.getElementsByTagName("PathfindingComponent");
      if (pathfindingNodes.getLength() > 0) {
        loadPathfindingComponent(obj, (Element) pathfindingNodes.item(0));
      }
    }

    return obj;
  }

  // ==================== COMPONENT LOADERS ====================

  private void loadTransformComponent(GameObject obj, Element element) {
    TransformComponent transform = obj.getTransform();
    double posX = Double.parseDouble(element.getAttribute("PosX"));
    double posY = Double.parseDouble(element.getAttribute("PosY"));
    double sizeX = Double.parseDouble(element.getAttribute("SizeX"));
    double sizeY = Double.parseDouble(element.getAttribute("SizeY"));
    double rotation = Double.parseDouble(element.getAttribute("Rotation"));

    transform.setPosition(new Vec2d(posX, posY));
    transform.setSize(new Vec2d(sizeX, sizeY));
    transform.setRotation(rotation);

    if (element.hasAttribute("ScaleX") && element.hasAttribute("ScaleY")) {
      double scaleX = Double.parseDouble(element.getAttribute("ScaleX"));
      double scaleY = Double.parseDouble(element.getAttribute("ScaleY"));
      transform.setScale(new Vec2d(scaleX, scaleY));
    }
  }

  private void loadCollisionComponent(GameObject obj, Element element, boolean isPlayer) {
    int layer = Integer.parseInt(element.getAttribute("Layer"));
    boolean isStatic = Boolean.parseBoolean(element.getAttribute("IsStatic"));

    Set<Integer> collidesWithLayers = new HashSet<>();
    if (element.hasAttribute("CollidesWithLayers")) {
      String layersStr = element.getAttribute("CollidesWithLayers");
      if (!layersStr.isEmpty()) {
        for (String layerStr : layersStr.split(",")) {
          collidesWithLayers.add(Integer.parseInt(layerStr.trim()));
        }
      }
    }

    NodeList shapeNodes = element.getElementsByTagName("Shape");
    if (shapeNodes.getLength() > 0) {
      Element shapeElement = (Element) shapeNodes.item(0);
      Shape shape = loadShape(shapeElement);

      CollisionComponent collision;
      if (isPlayer) {
        collision = new PlayerCollisionComponent(shape, layer, isStatic);
      } else {
        collision = new CollisionComponent(shape, layer, isStatic);
      }

      if (!collidesWithLayers.isEmpty()) {
        collision.setCollisionLayers(collidesWithLayers);
      }

      obj.addComponent(collision);
    }
  }

  private Shape loadShape(Element shapeElement) {
    String type = shapeElement.getAttribute("Type");

    switch (type) {
      case "Circle":
        double centerX = Double.parseDouble(shapeElement.getAttribute("CenterX"));
        double centerY = Double.parseDouble(shapeElement.getAttribute("CenterY"));
        double radius = Double.parseDouble(shapeElement.getAttribute("Radius"));
        return new Circle(centerX, centerY, radius);

      case "AAB":
        double topLeftX = Double.parseDouble(shapeElement.getAttribute("TopLeftX"));
        double topLeftY = Double.parseDouble(shapeElement.getAttribute("TopLeftY"));
        double width = Double.parseDouble(shapeElement.getAttribute("Width"));
        double height = Double.parseDouble(shapeElement.getAttribute("Height"));
        return new AAB(topLeftX, topLeftY, width, height);

      case "Polygon":
        String vertexData = shapeElement.getTextContent().trim();
        String[] vertexPairs = vertexData.split(";");
        Vec2d[] vertices = new Vec2d[vertexPairs.length];
        for (int i = 0; i < vertexPairs.length; i++) {
          String[] coords = vertexPairs[i].split(",");
          double x = Double.parseDouble(coords[0]);
          double y = Double.parseDouble(coords[1]);
          vertices[i] = new Vec2d(x, y);
        }
        return new Polygon(vertices);

      default:
        throw new IllegalArgumentException("Unknown shape type: " + type);
    }
  }

  private void loadPhysicsComponent(GameObject obj, Element element) {
    double mass = Double.parseDouble(element.getAttribute("Mass"));
    double restitution = Double.parseDouble(element.getAttribute("Restitution"));
    boolean hasGravity = Boolean.parseBoolean(element.getAttribute("HasGravity"));
    double velocityX = Double.parseDouble(element.getAttribute("VelocityX"));
    double velocityY = Double.parseDouble(element.getAttribute("VelocityY"));

    PhysicsComponent physics = new PhysicsComponent(mass, restitution, hasGravity);
    physics.setVelocity(new Vec2d(velocityX, velocityY));

    obj.addComponent(physics);
  }

  private void loadPhysicsControlComponent(GameObject obj, Element element) {
    boolean useArrowKeys = Boolean.parseBoolean(element.getAttribute("UseArrowKeys"));
    PhysicsControlComponent control = new PhysicsControlComponent(200, 10000, useArrowKeys);

    if (element.hasAttribute("OnGround")) {
      boolean onGround = Boolean.parseBoolean(element.getAttribute("OnGround"));
      control.setOnGround(onGround);
    }

    // Load aim angle if present
    if (element.hasAttribute("AimAngle")) {
      double aimAngle = Double.parseDouble(element.getAttribute("AimAngle"));
      control.setAimAngle(aimAngle);
    }

    obj.addComponent(control);
  }

  private void loadControlComponent(GameObject obj, Element element) {
    obj.addComponent(new ControlComponent());
  }

  private void loadHealthComponent(GameObject obj, Element element, boolean isPlayer) {
    int maxHealth = Integer.parseInt(element.getAttribute("MaxHealth"));
    int currentHealth = Integer.parseInt(element.getAttribute("CurrentHealth"));

    HealthComponent health;
    if (isPlayer) {
      health = new PlayerHealthComponent(maxHealth);
    } else {
      health = new HealthComponent(maxHealth);
    }

    int damage = maxHealth - currentHealth;
    if (damage > 0) {
      health.takeDamage(damage);
    }

    obj.addComponent(health);
  }

  private void loadWeaponComponent(GameObject obj, Element element, boolean isPlayer2) {
    int damage = Integer.parseInt(element.getAttribute("Damage"));
    float range = Float.parseFloat(element.getAttribute("Range"));
    String owner = element.getAttribute("Owner");

    // Load portal type
    ElementType portalType = null;
    if (element.hasAttribute("PortalType")) {
      String portalTypeStr = element.getAttribute("PortalType");
      if (!portalTypeStr.isEmpty()) {
        try {
          portalType = ElementType.valueOf(portalTypeStr);
        } catch (IllegalArgumentException e) {
          System.err.println("Unknown portal type: " + portalTypeStr);
        }
      }
    } else {
      // Default portal type based on player
      portalType = isPlayer2 ? ElementType.PORTALRED : ElementType.PORTALGREEN;
    }

    obj.addComponent(new WeaponComponent(damage, range, 0.2, owner, portalType));
  }

  private void loadSpriteComponent(GameObject obj, Element element) {
    int drawLayer = Integer.parseInt(element.getAttribute("DrawLayer"));
    boolean useImage = Boolean.parseBoolean(element.getAttribute("UseImage"));

    if (useImage) {
      int spriteCol = Integer.parseInt(element.getAttribute("SpriteCol"));
      int spriteRow = Integer.parseInt(element.getAttribute("SpriteRow"));

      SpriteSheet spriteSheet = findSpriteSheet(obj);
      if (spriteSheet != null) {
        obj.addComponent(new SpriteComponent(spriteSheet, spriteCol, spriteRow, drawLayer));
      } else {
        obj.addComponent(new SpriteComponent(Color.GRAY, drawLayer));
      }
    } else {
      double r = Double.parseDouble(element.getAttribute("ColorR"));
      double g = Double.parseDouble(element.getAttribute("ColorG"));
      double b = Double.parseDouble(element.getAttribute("ColorB"));
      obj.addComponent(new SpriteComponent(new Color(r, g, b, 1.0), drawLayer));
    }
  }

  private void loadAnimationComponent(GameObject obj, Element element) {
    int drawLayer = Integer.parseInt(element.getAttribute("DrawLayer"));
    long frameDuration = Long.parseLong(element.getAttribute("FrameDuration"));

    SpriteSheet spriteSheet = findSpriteSheet(obj);
    if (spriteSheet != null) {
      obj.addComponent(new AnimationComponent(spriteSheet, frameDuration, drawLayer));
    } else {
      obj.addComponent(new SpriteComponent(Color.GREEN, drawLayer));
    }
  }

  private void loadDraggableComponent(GameObject obj, Element element) {
    obj.addComponent(new DraggableComponent());
  }

  private void loadProjectileComponent(GameObject obj, Element element) {
    double speed = Double.parseDouble(element.getAttribute("Speed"));
    double dirX = Double.parseDouble(element.getAttribute("DirectionX"));
    double dirY = Double.parseDouble(element.getAttribute("DirectionY"));
    String owner = element.getAttribute("Owner");

    Vec2d direction = new Vec2d(dirX, dirY);
    obj.addComponent(new ProjectileComponent(direction, speed, 10.0, owner));
  }

  private void loadPathfindingComponent(GameObject obj, Element element) {
    System.out.println("Warning: Skipping PathfindingComponent - requires PathfindingGrid");
  }

  private SpriteSheet findSpriteSheet(GameObject obj) {
    // Check by tags first (more reliable)
    if (obj.hasTag("Player2")) {
      return spriteSheets.get(ElementType.PLAYER2);
    }
    if (obj.hasTag("Player1") || obj.hasTag("Player")) {
      return spriteSheets.get(ElementType.PLAYER);
    }
    if (obj.hasTag("DoorRed")) {
      return spriteSheets.get(ElementType.DOORRED);
    }
    if (obj.hasTag("Door")) {
      return spriteSheets.get(ElementType.DOOR);
    }
    if (obj.hasTag("Rock")) {
      return spriteSheets.get(ElementType.ROCK);
    }
    if (obj.hasTag("Sand")) {
      return spriteSheets.get(ElementType.SAND);
    }
    if (obj.hasTag("Movable")) {
      return spriteSheets.get(ElementType.MOVABLE);
    }
    if (obj.hasTag("PortalGreen")) {
      return spriteSheets.get(ElementType.PORTALGREEN);
    }
    if (obj.hasTag("PortalRed")) {
      return spriteSheets.get(ElementType.PORTALRED);
    }

    // Fallback to name-based lookup
    String name = obj.getName();
    if (name.contains("Player")) {
      return spriteSheets.get(ElementType.PLAYER);
    } else if (name.contains("Rock")) {
      return spriteSheets.get(ElementType.ROCK);
    } else if (name.contains("Sand")) {
      return spriteSheets.get(ElementType.SAND);
    } else if (name.contains("Movable")) {
      return spriteSheets.get(ElementType.MOVABLE);
    } else if (name.contains("DoorRed")) {
      return spriteSheets.get(ElementType.DOORRED);
    } else if (name.contains("Door")) {
      return spriteSheets.get(ElementType.DOOR);
    }

    return null;
  }

  /**
   * Container class for loaded game state
   */
  public static class GameStateData {
    public int seed;
    public int tileSize;
    public int currentLevel;
    public int[][] map;
    public GameObject player;
    public GameObject player2;
    public List<GameObject> tiles = new ArrayList<>();
    public List<GameObject> allGameObjects = new ArrayList<>();
  }
}