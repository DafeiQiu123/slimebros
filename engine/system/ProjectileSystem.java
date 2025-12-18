package engine.system;

import engine.GameObject;
import engine.component.ComponentTag;
import engine.component.ProjectileComponent;
import javafx.scene.canvas.GraphicsContext;
import java.util.ArrayList;
import java.util.List;

/**
 * System that manages projectiles and self-moving entities.
 * Handles projectile updates and cleanup.
 */
public class ProjectileSystem extends System {

  private List<GameObject> toRemove; // Projectiles marked for removal
  private GraphicsSystem graphicsSystem;
  private CollisionSystem collisionSystem;

  public ProjectileSystem() {
    super();
    this.toRemove = new ArrayList<>();
  }

  /**
   * Set references to other systems for cleanup
   */
  public void setSystems(GraphicsSystem graphicsSystem, CollisionSystem collisionSystem) {
    this.graphicsSystem = graphicsSystem;
    this.collisionSystem = collisionSystem;
  }

  @Override
  public void addGameObject(GameObject gameObject) {
    // Only add if it has a ProjectileComponent
    if (gameObject.hasComponent(ComponentTag.PROJECTILE)) {
      super.addGameObject(gameObject);
    }
  }

  @Override
  public void tick(long deltaTime) {
    // Update all projectiles
    super.tick(deltaTime);

    // Check for projectiles that should be destroyed
    toRemove.clear();
    for (GameObject projectile : gameObjects) {
      ProjectileComponent pc = (ProjectileComponent) projectile.getComponent(ComponentTag.PROJECTILE);
      if (pc != null && pc.shouldDestroy()) {
        toRemove.add(projectile);
      }
    }

    // Remove destroyed projectiles from ALL systems
    for (GameObject projectile : toRemove) {
      removeGameObject(projectile);

      // Remove from other systems too
      if (graphicsSystem != null) {
        graphicsSystem.removeGameObject(projectile);
      }
      if (collisionSystem != null) {
        collisionSystem.removeGameObject(projectile);
      }
    }
  }

  /**
   * Remove a projectile from the system
   */
  public void destroyProjectile(GameObject projectile) {
    if (projectile.hasComponent(ComponentTag.PROJECTILE)) {
      ProjectileComponent pc = (ProjectileComponent) projectile.getComponent(ComponentTag.PROJECTILE);
      if (pc != null) {
        pc.markForDestruction();
      }
    }
  }


  /**
   * Debug method
   */
  public void printProjectiles() {
    java.lang.System.out.println("=== ProjectileSystem Debug ===");
    java.lang.System.out.println("Active projectiles: " + gameObjects.size());
    for (GameObject obj : gameObjects) {
      ProjectileComponent pc = (ProjectileComponent) obj.getComponent(ComponentTag.PROJECTILE);
      if (pc != null) {
        java.lang.System.out.println("  - " + obj.getName() +
            " | Speed: " + pc.getSpeed() +
            " | Direction: " + pc.getDirection() +
            " | Alive: " + String.format("%.2fs", pc.getTimeAlive()) +
            " | Owner: " + pc.getOwner());
      }
    }
    java.lang.System.out.println("==============================");
  }

}