package engine.system;

import engine.GameObject;
import engine.collision.Ray;
import engine.collision.RaycastHit;
import engine.component.*;
import engine.support.Vec2d;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Handles instant hitscan shooting using raycasting with mouse aiming.
 * Applies damage and knockback to hit targets.
 */
public class ShootingSystem extends System {

  private CollisionSystem collisionSystem;
  private List<BulletTracer> tracers;

  public ShootingSystem(CollisionSystem collisionSystem) {
    super();
    this.collisionSystem = collisionSystem;
    this.tracers = new ArrayList<>();
  }

  @Override
  public void addGameObject(GameObject gameObject) {
    if (gameObject.hasComponent(ComponentTag.WEAPON)) {
      super.addGameObject(gameObject);
    }
  }

  @Override
  public void tick(long deltaTime) {
    updateTracers(deltaTime / 1_000_000_000.0f);

    for (GameObject shooter : getGameObjects()) {
      WeaponComponent weapon = (WeaponComponent) shooter.getComponent(ComponentTag.WEAPON);
      if (weapon == null || !weapon.canShoot()) continue;

      PhysicsControlComponent control = (PhysicsControlComponent) shooter.getComponent(ComponentTag.PHYSICSCONTROL);
      if (control != null && control.isPressingShoot()) {
        shoot(shooter, weapon, control);
        weapon.shoot();
      }
    }
  }

  private void shoot(GameObject shooter, WeaponComponent weapon, PhysicsControlComponent control) {
    // Shoot from center of player
    Vec2d shootOrigin = control.getShootOrigin();
    Vec2d aimDirection = control.getAimDirection();

    Ray ray = new Ray(shootOrigin, aimDirection.normalize());

    // Ignore the shooter's collision box
    RaycastHit hit = collisionSystem.raycastIgnore(ray, shooter);

    Vec2d endpoint = hit.didHit() ? hit.getPoint() : ray.getPointAt(weapon.getRange());
    tracers.add(new BulletTracer(shootOrigin, endpoint, 0.1f));

    if (hit.didHit()) {
      GameObject target = hit.getObject();

      // Apply damage
      applyDamage(target, weapon.getDamage());

      // Apply knockback impulse
      applyKnockback(target, aimDirection, 500); // 500 is knockback force
    }
  }

  private void applyDamage(GameObject target, int damage) {
    HealthComponent health = (HealthComponent) target.getComponent(ComponentTag.HEALTH);
    if (health != null) {
      health.takeDamage(damage);
    }
  }

  private void applyKnockback(GameObject target, Vec2d direction, double force) {
    PhysicsComponent physics = (PhysicsComponent) target.getComponent(ComponentTag.PHYSICS);

    // Only apply knockback if target has physics and is not static
    if (physics != null && !physics.isStatic()) {
      Vec2d impulse = direction.normalize().smult(force);
      physics.applyImpulse(impulse);
    }
  }

  private void updateTracers(float deltaTime) {
    Iterator<BulletTracer> it = tracers.iterator();
    while (it.hasNext()) {
      BulletTracer tracer = it.next();
      tracer.lifetime -= deltaTime;
      if (tracer.lifetime <= 0) {
        it.remove();
      }
    }
  }

  @Override
  public void draw(GraphicsContext g) {
    for (BulletTracer tracer : tracers) {
      double alpha = Math.min(1.0, tracer.lifetime / 0.1f);
      g.setStroke(Color.color(1, 0.9, 0, alpha));
      g.setLineWidth(2);
      g.strokeLine(tracer.start.x, tracer.start.y, tracer.end.x, tracer.end.y);
    }
  }

  private static class BulletTracer {
    Vec2d start;
    Vec2d end;
    float lifetime;

    BulletTracer(Vec2d start, Vec2d end, float duration) {
      this.start = start;
      this.end = end;
      this.lifetime = duration;
    }
  }
}