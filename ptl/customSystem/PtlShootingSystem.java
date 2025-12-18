package ptl.customSystem;

import engine.GameObject;
import engine.collision.Ray;
import engine.collision.RaycastHit;
import engine.component.*;
import engine.support.Vec2d;
import engine.system.CollisionSystem;
import engine.system.ShootingSystem;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import ptl.ElementType;
import ptl.PortalManager;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Custom shooting system that creates portals when shooting RockTiles.
 * Includes bullet tracer visuals.
 */
public class PtlShootingSystem extends ShootingSystem {

  private PortalManager portalManager;
  private CollisionSystem collisionSystem;
  private List<BulletTracer> tracers;

  public PtlShootingSystem(CollisionSystem collisionSystem) {
    super(collisionSystem);
    this.collisionSystem = collisionSystem;
    this.tracers = new ArrayList<>();
  }

  @Override
  public void tick(long deltaTime) {
    // Update portal manager
    if (portalManager != null) {
      portalManager.tick(deltaTime);
    }

    // Update existing tracers
    updateTracers(deltaTime / 1_000_000_000.0);

    // Custom shooting logic for portal creation
    for (GameObject shooter : getGameObjects()) {
      WeaponComponent weapon = (WeaponComponent) shooter.getComponent(ComponentTag.WEAPON);
      if (weapon == null || !weapon.canShoot()) continue;

      PhysicsControlComponent control = (PhysicsControlComponent) shooter.getComponent(ComponentTag.PHYSICSCONTROL);
      if (control != null && control.isPressingShoot()) {
        // Perform raycast
        Vec2d shootOrigin = control.getShootOrigin();
        Vec2d aimDirection = control.getAimDirection();

        Ray ray = new Ray(shootOrigin, aimDirection.normalize());
        RaycastHit hit = collisionSystem.raycastIgnore(ray, shooter);

        // Calculate tracer endpoint
        Vec2d endpoint = hit.didHit() ? hit.getPoint() : ray.getPointAt(weapon.getRange());

        // Get tracer color based on portal type
        ElementType portalType = weapon.getPortalType();
        Color tracerColor = getTracerColor(portalType);

        // Add tracer
        tracers.add(new BulletTracer(shootOrigin, endpoint, 0.15f, tracerColor));

        // Let PortalManager handle portal creation with specific portal type
        if (portalManager != null && portalType != null) {
          portalManager.handleShot(hit, portalType);
        }

        // Mark weapon as fired
        weapon.shoot();
      }
    }

    // Don't call super.tick() to avoid duplicate shooting logic
  }

  private Color getTracerColor(ElementType portalType) {
    if (portalType == ElementType.PORTALGREEN) {
      return Color.LIMEGREEN;
    } else if (portalType == ElementType.PORTALRED) {
      return Color.RED;
    }
    return Color.YELLOW; // Default
  }

  private void updateTracers(double deltaTime) {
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
      double alpha = Math.min(1.0, tracer.lifetime / 0.15);
      Color baseColor = tracer.color;
      Color fadedColor = Color.color(
          baseColor.getRed(),
          baseColor.getGreen(),
          baseColor.getBlue(),
          alpha
      );

      g.setStroke(fadedColor);
      g.setLineWidth(3);
      g.strokeLine(tracer.start.x, tracer.start.y, tracer.end.x, tracer.end.y);
    }
  }

  public void setPortalManager(PortalManager portalManager) {
    this.portalManager = portalManager;
  }

  public PortalManager getPortalManager() {
    return portalManager;
  }

  /**
   * Bullet tracer with color support
   */
  private static class BulletTracer {
    Vec2d start;
    Vec2d end;
    double lifetime;
    Color color;

    BulletTracer(Vec2d start, Vec2d end, float duration, Color color) {
      this.start = start;
      this.end = end;
      this.lifetime = duration;
      this.color = color;
    }
  }
}