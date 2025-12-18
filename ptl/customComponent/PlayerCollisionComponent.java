package ptl.customComponent;

import engine.GameObject;
import engine.collision.CollisionInfo;
import engine.collision.Shape;
import engine.component.CollisionComponent;
import engine.component.ComponentTag;
import engine.component.PhysicsComponent;
import engine.component.TransformComponent;
import engine.support.Vec2d;
import ptl.PortalManager;
import ptl.SoundManager;

public class PlayerCollisionComponent extends CollisionComponent {
  private Runnable onPlayerDeath;
  private Runnable onDoorCollision;
  private PortalManager portalManager;
  private SoundManager soundManager;

  private long lastTeleportTime = 0;
  private static final long TELEPORT_COOLDOWN = 500_000_000L;

  // Pending velocity for teleportation
  private Vec2d pendingTeleportVelocity = null;

  // Door contact tracking
  private boolean onDoor = false;

  public PlayerCollisionComponent(Shape shape, int layer, boolean isStatic) {
    super(shape, layer, isStatic);
    this.onPlayerDeath = null;
    this.onDoorCollision = null;
  }

  public void setOnPlayerDeath(Runnable callback) {
    this.onPlayerDeath = callback;
  }

  public void setOnDoorCollision(Runnable callback) {
    this.onDoorCollision = callback;
  }

  public void setPortalManager(PortalManager portalManager) {
    this.portalManager = portalManager;
  }

  public void setSoundManager(SoundManager soundManager) {
    this.soundManager = soundManager;
  }

  @Override
  public void tick(long deltaTime) {
    super.tick(deltaTime);
  }

  @Override
  public void lateTick() {
    super.lateTick();

    // Apply teleport velocity after physics impulses are resolved
    if (pendingTeleportVelocity != null && gameObject != null) {
      PhysicsComponent physics = (PhysicsComponent) gameObject.getComponent(ComponentTag.PHYSICS);
      if (physics != null) {
        if (pendingTeleportVelocity.mag() > 800) {
          pendingTeleportVelocity = pendingTeleportVelocity.normalize().smult(800);
        }
        physics.setVelocity(pendingTeleportVelocity);
      }
      pendingTeleportVelocity = null;
    }
  }

  @Override
  public void onCollision(CollisionInfo info) {
    GameObject other = info.getOther();

    // Check if player collided with a portal
    if (other.hasTag("Portal")) {
      long currentTime = java.lang.System.nanoTime();

      if (currentTime - lastTeleportTime < TELEPORT_COOLDOWN) {
        return;
      }

      handlePortalTeleport(other);
      lastTeleportTime = currentTime;
      super.onCollision(info);
    }
    // Check for door collision
    else if (other.hasTag("Door") || other.hasTag("DoorRed")) {
      // Check if this is the correct door for this player
      if (gameObject.hasTag("Player1") && other.hasTag("Door")) {
        onDoor = true;
      } else if (gameObject.hasTag("Player2") && other.hasTag("DoorRed")) {
        onDoor = true;
      }
    }
    else {
      super.onCollision(info);
    }
  }

  /**
   * Check if player is currently on their door
   */
  public boolean isOnDoor() {
    return onDoor;
  }

  /**
   * Handle teleportation through portals
   */
  private void handlePortalTeleport(GameObject entryPortal) {
    if (gameObject == null || portalManager == null) return;



    GameObject exitPortal = portalManager.getExitPortal(entryPortal);
    if (exitPortal == null) {
      System.out.println("Cannot teleport - no exit portal!");
      return;
    }

    if (soundManager != null) {
      soundManager.playSound("teleport");
    }
    TransformComponent playerTransform = gameObject.getTransform();
    PhysicsComponent playerPhysics = (PhysicsComponent) gameObject.getComponent(ComponentTag.PHYSICS);

    if (playerTransform == null || playerPhysics == null) return;

    Vec2d exitNormal = getPortalNormal(exitPortal);

    Vec2d exitPortalPos = exitPortal.getTransform().getPosition();
    Vec2d exitPortalSize = exitPortal.getTransform().getSize();
    Vec2d exitCenter = exitPortalPos.plus(exitPortalSize.smult(0.5));

    Vec2d newPlayerPos = exitCenter.plus(exitNormal.smult(40));
    Vec2d playerSize = playerTransform.getSize();
    newPlayerPos = newPlayerPos.minus(playerSize.smult(0.5));

    playerTransform.setPosition(newPlayerPos);

    // Store velocity for lateTick
    Vec2d oldVelocity = playerPhysics.getVelocity();
    double speed = oldVelocity.mag();
    pendingTeleportVelocity = exitNormal.smult(speed);
  }

  /**
   * Get the outward normal direction from a portal's surface based on its tags
   */
  private Vec2d getPortalNormal(GameObject portal) {
    if (portal.hasTag("Surface_TOP")) {
      return new Vec2d(0, -1);
    } else if (portal.hasTag("Surface_BOTTOM")) {
      return new Vec2d(0, 1);
    } else if (portal.hasTag("Surface_LEFT")) {
      return new Vec2d(-1, 0);
    } else if (portal.hasTag("Surface_RIGHT")) {
      return new Vec2d(1, 0);
    }
    return new Vec2d(0, 1);
  }

  @Override
  public void onCollisionExit(CollisionInfo info) {
    // Door exit is handled by resetting onDoor in tick()
  }

  public void resetDoorState() {
    onDoor = false;
  }
}