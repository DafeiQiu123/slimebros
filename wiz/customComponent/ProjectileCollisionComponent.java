package wiz.customComponent;

import engine.collision.CollisionInfo;
import engine.collision.Shape;
import engine.component.CollisionComponent;
import engine.component.ComponentTag;
import engine.component.HealthComponent;
import engine.component.ProjectileComponent;
import engine.system.ProjectileSystem;

/**
 * Custom collision component for projectiles.
 * Destroys projectile when it hits walls or other objects.
 * Deals damage to entities with HealthComponent.
 */
public class ProjectileCollisionComponent extends CollisionComponent {

  private ProjectileSystem projectileSystem;
  private int damage; // Damage dealt on hit

  public ProjectileCollisionComponent(Shape shape, int layer, ProjectileSystem projectileSystem, int damage) {
    super(shape, layer, false); // Projectiles are never static
    this.projectileSystem = projectileSystem;
    this.damage = damage;
  }

  @Override
  public void onCollision(CollisionInfo info) {
    // Don't apply MTV - projectiles pass through
    // But mark for destruction on hit

    ProjectileComponent pc = (ProjectileComponent) gameObject.getComponent(ComponentTag.PROJECTILE);
    if (pc == null) return;

    String owner = pc.getOwner();

    // Don't collide with the shooter
    if (info.getOther().hasTag(owner)) {
      return; // Ignore collision with self
    }

    // Check what we hit
    if (info.getOther().hasTag("Rock")) {
      // Hit a wall - destroy projectile
      pc.markForDestruction();
      java.lang.System.out.println("Projectile hit wall and was destroyed!");

    } else if (info.getOther().hasTag("Enemy")) {
      // Hit an enemy
      if ("Player".equals(owner)) {
        // Player's projectile hit enemy - deal damage and destroy projectile
        pc.markForDestruction();

        // Deal damage to enemy
        HealthComponent enemyHealth = (HealthComponent) info.getOther().getComponent(ComponentTag.HEALTH);
        if (enemyHealth != null && enemyHealth.isAlive()) {
          boolean died = enemyHealth.takeDamage(damage);
          if (died) {
            java.lang.System.out.println("Player projectile killed enemy!");
          } else {
            java.lang.System.out.println("Player projectile hit enemy for " + damage + " damage!");
          }
        }
      }

    } else if (info.getOther().hasTag("Player")) {
      // Hit the player
      if ("Enemy".equals(owner)) {
        // Enemy's projectile hit player - deal damage and destroy projectile
        pc.markForDestruction();

        // Deal damage to player
        HealthComponent playerHealth = (HealthComponent) info.getOther().getComponent(ComponentTag.HEALTH);
        if (playerHealth != null && playerHealth.isAlive()) {
          boolean died = playerHealth.takeDamage(damage);
          if (died) {
            java.lang.System.out.println("Enemy projectile killed player!");
          } else {
            java.lang.System.out.println("Enemy projectile hit player for " + damage + " damage!");
          }
        }
      }
    }
  }
}