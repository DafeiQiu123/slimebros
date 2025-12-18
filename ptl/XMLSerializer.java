package ptl;

import engine.GameObject;
import engine.component.*;
import engine.collision.AAB;
import engine.collision.Circle;
import engine.collision.Polygon;
import engine.collision.Shape;
import engine.support.Vec2d;
import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;

/**
 * Comprehensive serializer that saves ALL GameObjects with ALL their components
 */
public class XMLSerializer {

  public static void saveGameState(String filepath, PtlGameWorld gameWorld, int seed, int currentLevel) {
    try {
      DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
      DocumentBuilder docBuilder = factory.newDocumentBuilder();
      Document doc = docBuilder.newDocument();

      // Root element
      Element root = doc.createElement("GameState");
      root.setAttribute("Seed", String.valueOf(seed));
      root.setAttribute("TileSize", String.valueOf(gameWorld.getTileSize()));
      root.setAttribute("CurrentLevel", String.valueOf(currentLevel));
      doc.appendChild(root);

      // Save map
      Element mapElement = createMapElement(doc, gameWorld.getMap());
      root.appendChild(mapElement);

      // Save ALL GameObjects
      Element gameObjectsElement = doc.createElement("GameObjects");

      // Add player 1
      if (gameWorld.getPlayer() != null) {
        Element playerElement = createGameObjectElement(doc, gameWorld.getPlayer());
        gameObjectsElement.appendChild(playerElement);
      }

      // Add player 2
      if (gameWorld.getPlayer2() != null) {
        Element player2Element = createGameObjectElement(doc, gameWorld.getPlayer2());
        gameObjectsElement.appendChild(player2Element);
      }

      // Add all tiles
      for (GameObject tile : gameWorld.getTiles()) {
        Element tileElement = createGameObjectElement(doc, tile);
        gameObjectsElement.appendChild(tileElement);
      }

      root.appendChild(gameObjectsElement);

      // Write to file
      TransformerFactory transformerFactory = TransformerFactory.newInstance();
      Transformer transformer = transformerFactory.newTransformer();
      transformer.setOutputProperty(OutputKeys.INDENT, "yes");
      transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

      DOMSource source = new DOMSource(doc);
      StreamResult result = new StreamResult(new File(filepath));
      transformer.transform(source, result);

      System.out.println("Game saved to " + filepath);
    } catch (Exception e) {
      System.err.println("Error saving game: " + e.getMessage());
      e.printStackTrace();
    }
  }

  private static Element createMapElement(Document doc, int[][] map) {
    Element mapElement = doc.createElement("Map");
    mapElement.setAttribute("Rows", String.valueOf(map.length));
    mapElement.setAttribute("Cols", String.valueOf(map[0].length));

    StringBuilder mapData = new StringBuilder();
    for (int row = 0; row < map.length; row++) {
      for (int col = 0; col < map[row].length; col++) {
        mapData.append(map[row][col]);
        if (col < map[row].length - 1) {
          mapData.append(" ");
        }
      }
      if (row < map.length - 1) {
        mapData.append("\n");
      }
    }
    mapElement.setTextContent(mapData.toString());
    return mapElement;
  }

  private static Element createGameObjectElement(Document doc, GameObject obj) {
    Element objElement = doc.createElement("GameObject");
    objElement.setAttribute("Name", obj.getName());
    objElement.setAttribute("DrawLayer", String.valueOf(obj.getDrawLayer()));

    // Save tags
    if (!obj.getTags().isEmpty()) {
      Element tagsElement = doc.createElement("Tags");
      for (String tag : obj.getTags()) {
        Element tagElement = doc.createElement("Tag");
        tagElement.setTextContent(tag);
        tagsElement.appendChild(tagElement);
      }
      objElement.appendChild(tagsElement);
    }

    // Create a Components container
    Element componentsElement = doc.createElement("Components");

    // Save ALL components dynamically
    for (Component component : obj.getComponents()) {
      Element componentElement = null;

      switch (component.getTag()) {
        case TRANSFORM:
          componentElement = createTransformElement(doc, (TransformComponent) component);
          break;
        case COLLISION:
          componentElement = createCollisionElement(doc, (CollisionComponent) component);
          break;
        case PHYSICS:
          componentElement = createPhysicsElement(doc, (PhysicsComponent) component);
          break;
        case PHYSICSCONTROL:
          componentElement = createPhysicsControlElement(doc, (PhysicsControlComponent) component);
          break;
        case CONTROL:
          componentElement = createControlElement(doc, (ControlComponent) component);
          break;
        case HEALTH:
          componentElement = createHealthElement(doc, (HealthComponent) component);
          break;
        case WEAPON:
          componentElement = createWeaponElement(doc, (WeaponComponent) component);
          break;
        case SPRITE:
          componentElement = createSpriteElement(doc, (SpriteComponent) component);
          break;
        case ANIMATION:
          componentElement = createAnimationElement(doc, (AnimationComponent) component);
          break;
        case DRAGGABLE:
          componentElement = createDraggableElement(doc, (DraggableComponent) component);
          break;
        case PROJECTILE:
          componentElement = createProjectileElement(doc, (ProjectileComponent) component);
          break;
        case PATHFINDING:
          componentElement = createPathfindingElement(doc, (PathfindingComponent) component);
          break;
        default:
          System.out.println("Warning: Unknown component type: " + component.getTag());
          break;
      }

      if (componentElement != null) {
        componentsElement.appendChild(componentElement);
      }
    }

    objElement.appendChild(componentsElement);
    return objElement;
  }

  // ==================== COMPONENT SERIALIZERS ====================

  private static Element createTransformElement(Document doc, TransformComponent transform) {
    Element element = doc.createElement("TransformComponent");
    element.setAttribute("PosX", String.valueOf(transform.getPosition().x));
    element.setAttribute("PosY", String.valueOf(transform.getPosition().y));
    element.setAttribute("SizeX", String.valueOf(transform.getSize().x));
    element.setAttribute("SizeY", String.valueOf(transform.getSize().y));
    element.setAttribute("Rotation", String.valueOf(transform.getRotation()));
    element.setAttribute("ScaleX", String.valueOf(transform.getScale().x));
    element.setAttribute("ScaleY", String.valueOf(transform.getScale().y));
    return element;
  }

  private static Element createCollisionElement(Document doc, CollisionComponent collision) {
    Element element = doc.createElement("CollisionComponent");
    element.setAttribute("Layer", String.valueOf(collision.getLayer()));
    element.setAttribute("IsStatic", String.valueOf(collision.isStatic()));

    StringBuilder layersStr = new StringBuilder();
    for (int layer : collision.getCollidesWithLayers()) {
      if (layersStr.length() > 0) layersStr.append(",");
      layersStr.append(layer);
    }
    element.setAttribute("CollidesWithLayers", layersStr.toString());

    Shape shape = collision.getShape();
    Element shapeElement = doc.createElement("Shape");

    if (shape.getShapeTag().equals("Circle")) {
      Circle circle = (Circle) shape;
      shapeElement.setAttribute("Type", "Circle");
      shapeElement.setAttribute("CenterX", String.valueOf(circle.getCenter().x));
      shapeElement.setAttribute("CenterY", String.valueOf(circle.getCenter().y));
      shapeElement.setAttribute("Radius", String.valueOf(circle.getRadius()));
    } else if (shape.getShapeTag().equals("AAB")) {
      AAB aab = (AAB) shape;
      shapeElement.setAttribute("Type", "AAB");
      shapeElement.setAttribute("TopLeftX", String.valueOf(aab.getTopLeft().x));
      shapeElement.setAttribute("TopLeftY", String.valueOf(aab.getTopLeft().y));
      shapeElement.setAttribute("Width", String.valueOf(aab.getSize().x));
      shapeElement.setAttribute("Height", String.valueOf(aab.getSize().y));
    } else if (shape.getShapeTag().equals("Polygon")) {
      Polygon polygon = (Polygon) shape;
      shapeElement.setAttribute("Type", "Polygon");
      Vec2d[] vertices = polygon.getVertices();
      StringBuilder vertexData = new StringBuilder();
      for (int i = 0; i < vertices.length; i++) {
        vertexData.append(vertices[i].x).append(",").append(vertices[i].y);
        if (i < vertices.length - 1) {
          vertexData.append(";");
        }
      }
      shapeElement.setTextContent(vertexData.toString());
    }

    element.appendChild(shapeElement);
    return element;
  }

  private static Element createPhysicsElement(Document doc, PhysicsComponent physics) {
    Element element = doc.createElement("PhysicsComponent");
    element.setAttribute("Mass", String.valueOf(physics.getMass()));
    element.setAttribute("Restitution", String.valueOf(physics.getRestitution()));
    element.setAttribute("HasGravity", String.valueOf(physics.hasGravity()));
    element.setAttribute("VelocityX", String.valueOf(physics.getVelocity().x));
    element.setAttribute("VelocityY", String.valueOf(physics.getVelocity().y));
    element.setAttribute("IsStatic", String.valueOf(physics.isStatic()));
    element.setAttribute("ForceX", String.valueOf(physics.getForce().x));
    element.setAttribute("ForceY", String.valueOf(physics.getForce().y));
    element.setAttribute("ImpulseX", String.valueOf(physics.getImpulse().x));
    element.setAttribute("ImpulseY", String.valueOf(physics.getImpulse().y));
    return element;
  }

  private static Element createPhysicsControlElement(Document doc, PhysicsControlComponent control) {
    Element element = doc.createElement("PhysicsControlComponent");
    // FIX: Save actual value instead of hardcoded false
    element.setAttribute("UseArrowKeys", String.valueOf(control.isUsingArrowKeys()));
    element.setAttribute("OnGround", String.valueOf(control.isOnGround()));
    element.setAttribute("HasDoubleJump", String.valueOf(control.hasDoubleJump()));
    element.setAttribute("AimAngle", String.valueOf(control.getAimAngle()));
    return element;
  }

  private static Element createControlElement(Document doc, ControlComponent control) {
    Element element = doc.createElement("ControlComponent");
    return element;
  }

  private static Element createHealthElement(Document doc, HealthComponent health) {
    Element element = doc.createElement("HealthComponent");
    element.setAttribute("MaxHealth", String.valueOf(health.getMaxHealth()));
    element.setAttribute("CurrentHealth", String.valueOf(health.getCurrentHealth()));
    element.setAttribute("IsAlive", String.valueOf(health.isAlive()));
    return element;
  }

  private static Element createWeaponElement(Document doc, WeaponComponent weapon) {
    Element element = doc.createElement("WeaponComponent");
    element.setAttribute("Damage", String.valueOf(weapon.getDamage()));
    element.setAttribute("Range", String.valueOf(weapon.getRange()));
    element.setAttribute("Owner", weapon.getOwner());
    // FIX: Save portal type
    if (weapon.getPortalType() != null) {
      element.setAttribute("PortalType", weapon.getPortalType().name());
    }
    return element;
  }

  private static Element createSpriteElement(Document doc, SpriteComponent sprite) {
    Element element = doc.createElement("SpriteComponent");
    element.setAttribute("DrawLayer", String.valueOf(sprite.getDrawLayer()));
    element.setAttribute("UseImage", String.valueOf(sprite.isUsingImage()));
    if (sprite.isUsingImage()) {
      element.setAttribute("SpriteCol", String.valueOf(sprite.getSpriteCol()));
      element.setAttribute("SpriteRow", String.valueOf(sprite.getSpriteRow()));
    } else {
      element.setAttribute("ColorR", String.valueOf(sprite.getColor().getRed()));
      element.setAttribute("ColorG", String.valueOf(sprite.getColor().getGreen()));
      element.setAttribute("ColorB", String.valueOf(sprite.getColor().getBlue()));
    }
    return element;
  }

  private static Element createAnimationElement(Document doc, AnimationComponent animation) {
    Element element = doc.createElement("AnimationComponent");
    element.setAttribute("DrawLayer", String.valueOf(animation.getDrawLayer()));
    element.setAttribute("FrameDuration", String.valueOf(animation.getFrameDuration()));
    element.setAttribute("CurrentFrame", String.valueOf(animation.getCurrentFrameIndex()));
    element.setAttribute("SpriteCol", String.valueOf(animation.getSpriteCol()));
    element.setAttribute("SpriteRow", String.valueOf(animation.getSpriteRow()));
    return element;
  }

  private static Element createDraggableElement(Document doc, DraggableComponent draggable) {
    Element element = doc.createElement("DraggableComponent");
    element.setAttribute("IsDragging", String.valueOf(draggable.isDragging()));
    return element;
  }

  private static Element createProjectileElement(Document doc, ProjectileComponent projectile) {
    Element element = doc.createElement("ProjectileComponent");
    element.setAttribute("Speed", String.valueOf(projectile.getSpeed()));
    element.setAttribute("DirectionX", String.valueOf(projectile.getDirection().x));
    element.setAttribute("DirectionY", String.valueOf(projectile.getDirection().y));
    element.setAttribute("TimeAlive", String.valueOf(projectile.getTimeAlive()));
    element.setAttribute("ShouldDestroy", String.valueOf(projectile.shouldDestroy()));
    element.setAttribute("Owner", projectile.getOwner());
    return element;
  }

  private static Element createPathfindingElement(Document doc, PathfindingComponent pathfinding) {
    Element element = doc.createElement("PathfindingComponent");
    element.setAttribute("IsFollowingPath", String.valueOf(pathfinding.isFollowingPath()));
    element.setAttribute("MoveSpeed", String.valueOf(pathfinding.getMoveSpeed()));
    element.setAttribute("AllowDiagonal", String.valueOf(pathfinding.isAllowDiagonal()));
    element.setAttribute("DebugDraw", String.valueOf(pathfinding.isDebugDraw()));
    return element;
  }
}