package ptl;

import engine.GameObject;
import engine.SpriteSheet;
import engine.collision.AAB;
import engine.collision.Circle;
import engine.collision.Polygon;
import engine.collision.Shape;
import engine.component.*;
import engine.support.Vec2d;
import engine.system.*;

import java.util.Map;
import ptl.customComponent.PlayerHealthComponent;
import ptl.customComponent.PlayerCollisionComponent;

/**
 * Factory class for creating GameObjects from ElementType configuration.
 */
public class ElementFactory {

  private Map<ElementType, SpriteSheet> spriteSheets;
  private GraphicsSystem graphicsSystem;
  private CollisionSystem collisionSystem;
  private ShootingSystem shootingSystem;
  private TickSystem tickSystem;

  private Runnable onPlayerDeath;

  public ElementFactory(Map<ElementType, SpriteSheet> spriteSheets,
      GraphicsSystem graphicsSystem,
      CollisionSystem collisionSystem,
      ShootingSystem shootingSystem,
      TickSystem tickSystem) {
    this.spriteSheets = spriteSheets;
    this.graphicsSystem = graphicsSystem;
    this.collisionSystem = collisionSystem;
    this.shootingSystem = shootingSystem;
    this.tickSystem = tickSystem;
    this.onPlayerDeath = null;
  }

  public void setOnPlayerDeath(Runnable callback) {
    this.onPlayerDeath = callback;
  }

  public GameObject createTileElement(ElementType type, Vec2d position, Vec2d size) {
    GameObject obj = new GameObject(type.getDisplayName());

    obj.setDrawLayer(type.getLayer());
    obj.getTransform().setPosition(position);
    obj.getTransform().setSize(size);

    addSpriteComponent(obj, type);
    addCollisionComponent(obj, type, position, size);
    obj.addComponent(new PhysicsComponent(-1, 0.2, false));
    return obj;
  }


  public GameObject createMovableElement(ElementType type, Vec2d position, Vec2d size,
      double mass, double restitution) {
    GameObject obj = new GameObject(type.getDisplayName());

    obj.setDrawLayer(type.getLayer());
    obj.getTransform().setPosition(position);
    obj.getTransform().setSize(size);

    addSpriteComponent(obj, type);
    addCollisionComponent(obj, type, position, size);
    obj.addComponent(new PhysicsComponent(mass, restitution, true));
    return obj;
  }

  public GameObject createPlayerElement(ElementType type, Vec2d position, Vec2d size,
      boolean useArrow) {
    GameObject obj = new GameObject(type.getDisplayName());

    obj.setDrawLayer(type.getLayer());
    obj.getTransform().setPosition(position);
    obj.getTransform().setSize(size);

    addSpriteComponent(obj, type);

    // Collision shape (polygon)
    Vec2d p1 = new Vec2d(15, 25);
    Vec2d p2 = new Vec2d(45, 25);
    Vec2d p3 = new Vec2d(55, 50);
    Vec2d p4 = new Vec2d(45, 60);
    Vec2d p5 = new Vec2d(15, 60);
    Vec2d p6 = new Vec2d(5, 50);
    Shape collisionShape = new Polygon(
        position.plus(p1),
        position.plus(p2),
        position.plus(p3),
        position.plus(p4),
        position.plus(p5),
        position.plus(p6)
    );
    Vec2d center = new Vec2d(30,45);
    collisionShape = new Circle(
        position.plus(center),
        20
    );

    PlayerCollisionComponent playerCollision = new PlayerCollisionComponent(
        collisionShape,
        type.getLayer(),
        false
    );

    if (onPlayerDeath != null) {
      playerCollision.setOnPlayerDeath(onPlayerDeath);
    }
    obj.addComponent(playerCollision);

    // Health
    if (type.hasHealthComponent()) {
      PlayerHealthComponent playerHealth = new PlayerHealthComponent(type.getMaxHealth());
      if (onPlayerDeath != null) {
        playerHealth.setOnPlayerDeath(onPlayerDeath);
      }
      obj.addComponent(playerHealth);
    }

    // Physics
    obj.addComponent(new PhysicsComponent(50, 0, true, 200, 300));

    // Control
    obj.addComponent(new PhysicsControlComponent(200, 10000, useArrow));

    // Weapon - Add this for shooting!
    obj.addComponent(new WeaponComponent(25, 1000f, 0.2, "Player",ElementType.PORTALGREEN));

    return obj;
  }

  public GameObject createPlayer2Element(ElementType type, Vec2d position, Vec2d size,
      boolean useArrow) {
    GameObject obj = new GameObject(type.getDisplayName());

    obj.setDrawLayer(type.getLayer());
    obj.getTransform().setPosition(position);
    obj.getTransform().setSize(size);

    addSpriteComponent(obj, type);

    // Circle collision for Player2
    Vec2d center = new Vec2d(30,45);
    Shape collisionShape = new Circle(
        position.plus(center),
        20
    );

    PlayerCollisionComponent playerCollision = new PlayerCollisionComponent(
        collisionShape,
        type.getLayer(),
        false
    );

    if (onPlayerDeath != null) {
      playerCollision.setOnPlayerDeath(onPlayerDeath);
    }
    obj.addComponent(playerCollision);

    // Health
    if (type.hasHealthComponent()) {
      PlayerHealthComponent playerHealth = new PlayerHealthComponent(type.getMaxHealth());
      if (onPlayerDeath != null) {
        playerHealth.setOnPlayerDeath(onPlayerDeath);
      }
      obj.addComponent(playerHealth);
    }

    // Physics
    obj.addComponent(new PhysicsComponent(50, 0, true, 200, 300));

    // Control - useArrow = true for Player2
    obj.addComponent(new PhysicsControlComponent(200, 10000, useArrow));

    // Weapon
    obj.addComponent(new WeaponComponent(25, 1000f, 0.2, "Player2", ElementType.PORTALRED));

    return obj;
  }
  // ==================== Helper Methods ====================

  private void addSpriteComponent(GameObject obj, ElementType type) {
    if (type.hasAnimationComponent()) {
      SpriteSheet spriteSheet = spriteSheets.get(type);
      if (spriteSheet != null) {
        AnimationComponent animation = new AnimationComponent(
            spriteSheet,
            type.getFrameDuration(),
            type.getLayer()
        );
        obj.addComponent(animation);
      } else {
        obj.addComponent(new SpriteComponent(type.getColor(), type.getLayer()));
      }
    } else if (type.hasSpriteComponent()) {
      SpriteSheet spriteSheet = spriteSheets.get(type);
      if (spriteSheet != null) {
        obj.addComponent(new SpriteComponent(
            spriteSheet,
            type.getDefaultSpriteCol(),
            type.getDefaultSpriteRow(),
            type.getLayer()
        ));
      } else {
        obj.addComponent(new SpriteComponent(type.getColor(), type.getLayer()));
      }
    }
  }

  private void addCollisionComponent(GameObject obj, ElementType type,
      Vec2d position, Vec2d size) {
    if (type.hasCollisionComponent()) {
      Shape collisionShape;

      if (type.isCircle()) {
        Vec2d center = position.plus(size.smult(0.5));
        double radius = Math.min(size.x, size.y) / 2;
        double expandedRadius = radius * 1.1;
        collisionShape = new Circle(center, expandedRadius);
      } else {
        double margin = 0;
        Vec2d expandedSize = size.plus(new Vec2d(margin * 2, margin * 2));
        Vec2d expandedPos = position.minus(new Vec2d(margin, margin));
        collisionShape = new AAB(expandedPos, expandedSize);
      }

      obj.addComponent(new CollisionComponent(
          collisionShape,
          type.getLayer(),
          type.isStatic()
      ));
    }
  }
}