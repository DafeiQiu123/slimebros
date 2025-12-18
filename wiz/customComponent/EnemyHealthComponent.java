package wiz.customComponent;

import engine.component.HealthComponent;
import engine.system.GraphicsSystem;
import engine.system.CollisionSystem;
import engine.system.ProjectileSystem;

/**
 * Custom health component for enemies with cleanup on death.
 */
public class EnemyHealthComponent extends HealthComponent {

  private GraphicsSystem graphicsSystem;
  private CollisionSystem collisionSystem;
  private ProjectileSystem projectileSystem;

  public EnemyHealthComponent(int maxHealth, GraphicsSystem graphicsSystem,
      CollisionSystem collisionSystem, ProjectileSystem projectileSystem) {
    super(maxHealth);
    this.graphicsSystem = graphicsSystem;
    this.collisionSystem = collisionSystem;
    this.projectileSystem = projectileSystem;
  }

  @Override
  protected void onDeath() {
    super.onDeath(); // Print death message

    // Remove enemy from all systems when it dies
    if (gameObject != null) {
      java.lang.System.out.println("Enemy destroyed: " + gameObject.getName());

      if (graphicsSystem != null) {
        graphicsSystem.removeGameObject(gameObject);
      }
      if (collisionSystem != null) {
        collisionSystem.removeGameObject(gameObject);
      }
    }
  }

  @Override
  protected void onDamaged(int amount) {
    // Custom damage feedback for enemies
    if (gameObject != null) {
      int current = getCurrentHealth();
      int max = getMaxHealth();

      java.lang.System.out.println(gameObject.getName() + " hit! -" + amount +
          " HP [" + current + "/" + max + "]");

    }
  }
}