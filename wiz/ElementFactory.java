package wiz;

import engine.GameObject;
import engine.SpriteSheet;
import engine.collision.AAB;
import engine.collision.Circle;
import engine.collision.Polygon;
import engine.collision.Shape;
import engine.component.*;
import engine.support.Vec2d;
import engine.system.CollisionSystem;
import engine.system.GraphicsSystem;
import engine.system.ProjectileSystem;
import java.util.Map;
import wiz.customComponent.EnemyHealthComponent;
import wiz.customComponent.PlayerCollisionComponent;
import wiz.customComponent.PlayerHealthComponent;
import wiz.customComponent.ProjectileCollisionComponent;

/**
 * Factory class for creating GameObjects from ElementType configuration.
 */
public class ElementFactory {

  private Map<ElementType, SpriteSheet> spriteSheets;
  private GraphicsSystem graphicsSystem;
  private CollisionSystem collisionSystem;
  private ProjectileSystem projectileSystem;

  // Callback for when player dies (instead of GameScreen reference)
  private Runnable onPlayerDeath;

  public ElementFactory(Map<ElementType, SpriteSheet> spriteSheets,
      GraphicsSystem graphicsSystem,
      CollisionSystem collisionSystem,
      ProjectileSystem projectileSystem) {
    this.spriteSheets = spriteSheets;
    this.graphicsSystem = graphicsSystem;
    this.collisionSystem = collisionSystem;
    this.projectileSystem = projectileSystem;
    this.onPlayerDeath = null;
  }

  /**
   * Set callback to be called when player dies
   */
  public void setOnPlayerDeath(Runnable callback) {
    this.onPlayerDeath = callback;
  }

  /**
   * Generic factory method to create any GameObject using ElementType configuration
   */
  public GameObject createElement(ElementType type, Vec2d position, Vec2d size) {
    GameObject obj = new GameObject(type.getDisplayName());

    obj.setDrawLayer(type.getLayer());
    obj.getTransform().setPosition(position);
    obj.getTransform().setSize(size);

    addSpriteComponent(obj, type);
    addCollisionComponentFixed(obj, type, position, size);

    return obj;
  }

  /**
   * Create an enemy GameObject
   */
  public GameObject createEnemyElement(ElementType type, Vec2d position, Vec2d size) {
    GameObject obj = new GameObject(type.getDisplayName());

    obj.setDrawLayer(type.getLayer());
    obj.getTransform().setPosition(position);
    obj.getTransform().setSize(size);

    addSpriteComponent(obj, type);

    if (type.hasCollisionComponent()) {
      Shape collisionShape;
      Vec2d center = position.plus(size.smult(0.5));
      double radius = Math.min(size.x, size.y) / 2 * 1.1;
      collisionShape = new Circle(center, radius);
      obj.addComponent(new CollisionComponent(
          collisionShape,
          type.getLayer(),
          type.isStatic()
      ));
    }

    if (type.hasHealthComponent()) {
      EnemyHealthComponent enemyHealth = new EnemyHealthComponent(
          type.getMaxHealth(),
          graphicsSystem,
          collisionSystem,
          projectileSystem
      );
      obj.addComponent(enemyHealth);
    }

    return obj;
  }

  /**
   * Create the player GameObject
   */
  public GameObject createPlayerElement(ElementType type, Vec2d position, Vec2d size, boolean useArrow) {
    GameObject obj = new GameObject(type.getDisplayName());

    obj.setDrawLayer(type.getLayer());
    obj.getTransform().setPosition(position);
    obj.getTransform().setSize(size);

    addSpriteComponent(obj, type);

    // Add CUSTOM Collision Component for player
    if (type.hasCollisionComponent()) {
      Shape collisionShape;
      Vec2d center = position.plus(size.smult(0.5));
      double radius = Math.min(size.x, size.y) / 2;
      collisionShape = new Circle(center, radius);
//      Vec2d p1 = new Vec2d(0, 0);
//      Vec2d p2 = new Vec2d(60, 0);
//      Vec2d p3 = new Vec2d(40, 60);
//      Vec2d p4 = new Vec2d(20, 60);
//      collisionShape = new Polygon(
//          position.plus(p1),
//          position.plus(p2),
//          position.plus(p3),
//          position.plus(p4)// Top-left
//      );
      PlayerCollisionComponent playerCollision = new PlayerCollisionComponent(
          collisionShape,
          type.getLayer(),
          type.isStatic()
      );

      // Set death callback
      if (onPlayerDeath != null) {
        playerCollision.setOnPlayerDeath(onPlayerDeath);
      }

      obj.addComponent(playerCollision);
    }

    // Add CUSTOM Health Component for player
    if (type.hasHealthComponent()) {
      PlayerHealthComponent playerHealth = new PlayerHealthComponent(
          type.getMaxHealth()
      );

      // Set death callback
      if (onPlayerDeath != null) {
        playerHealth.setOnPlayerDeath(onPlayerDeath);
      }

      obj.addComponent(playerHealth);
    }

    if (type.hasControlComponent()) {
      obj.addComponent(new ControlComponent(type.getMovingSpeed(),useArrow));
    }

    return obj;
  }

  /**
   * Create a projectile GameObject
   */
  public GameObject createProjectileElement(ElementType type, Vec2d position,
      Vec2d direction, String owner, int damage) {
    GameObject obj = new GameObject(type.getDisplayName());

    Vec2d size = new Vec2d(10, 10);
    obj.setDrawLayer(type.getLayer());
    obj.getTransform().setPosition(position.minus(size.smult(0.5)));
    obj.getTransform().setSize(size);

    if (type.hasSpriteComponent()) {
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

    double speed = type.getMovingSpeed();
    double lifetime = 5.0;
    ProjectileComponent pc = new ProjectileComponent(direction, speed, lifetime, owner);
    obj.addComponent(pc);

    if (type.hasCollisionComponent()) {
      Shape collisionShape;

      if (type.isCircle()) {
        Vec2d center = position;
        double radius = Math.min(size.x, size.y) / 2;
        collisionShape = new Circle(center, radius);
      } else {
        collisionShape = new AAB(position.minus(size.smult(0.5)), size);
      }

      ProjectileCollisionComponent pcc = new ProjectileCollisionComponent(
          collisionShape,
          type.getLayer(),
          projectileSystem,
          damage
      );
      obj.addComponent(pcc);
    }

    obj.addTag("Projectile");
    obj.addTag(owner + "Projectile");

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

  private void addCollisionComponentFixed(GameObject obj, ElementType type,
      Vec2d position, Vec2d size) {
    if (type.hasCollisionComponent()) {
      Shape collisionShape;

      if (type.isCircle()) {
        Vec2d center = position.plus(size.smult(0.5));
        double radius = Math.min(size.x, size.y) / 2;
        double expandedRadius = radius * 1.1;
        collisionShape = new Circle(center, expandedRadius);
      } else {
        double margin = type.isStatic() ? 0 : 3;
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