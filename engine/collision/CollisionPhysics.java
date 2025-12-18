package engine.collision;

import engine.GameObject;
import engine.component.ComponentTag;
import engine.component.PhysicsComponent;
import engine.support.Vec2d;

/**
 * Utility class for handling physics-based collision response.
 */
public class CollisionPhysics {

  /**
   * Handle complete collision physics response for two colliding objects.
   */
  public static void handleCollision(CollisionInfo info) {
    GameObject thisObj = info.getThisObject();
    GameObject otherObj = info.getOther();
    if (thisObj.hasTag("Portal") || otherObj.hasTag("Portal") ||
        thisObj.hasTag("Door") || otherObj.hasTag("Door") ||
      thisObj.hasTag("DoorRed") || otherObj.hasTag("DoorRed")) {
      return;
    }
    PhysicsComponent thisPhysics = (PhysicsComponent) thisObj.getComponent(ComponentTag.PHYSICS);
    PhysicsComponent otherPhysics = (PhysicsComponent) otherObj.getComponent(ComponentTag.PHYSICS);

    // Only handle physics if both objects have physics components
    if (thisPhysics == null || otherPhysics == null) {
      return;
    }

    Vec2d mtv = info.getMTV();
    if (mtv == null || mtv.isZero()) {
      return;
    }

    applyCollisionImpulses(thisObj, otherObj, thisPhysics, otherPhysics, mtv);
  }


  /**
   * Calculate and apply impulses based on collision.
   */
  private static void applyCollisionImpulses(GameObject thisObj, GameObject otherObj,
      PhysicsComponent thisPhysics, PhysicsComponent otherPhysics, Vec2d mtv) {

    boolean thisStatic = thisPhysics.isStatic();
    boolean otherStatic = otherPhysics.isStatic();

    if (thisStatic && otherStatic) {
      // Both static - no impulses
      return;
    }

    // Get normalized MTV direction
    Vec2d mtvNormalized = mtv.normalize();


    // Get velocities
    Vec2d thisVel = thisPhysics.getVelocity();
    Vec2d otherVel = otherPhysics.getVelocity();

    // Project velocities onto MTV direction (use dot product for scalar)
    double ua = thisVel.dot(mtvNormalized);
    double ub = otherVel.dot(mtvNormalized);

    // If objects are moving apart, don't apply impulses
    if (ua - ub >= 0) {
      return;
    }

    // Calculate coefficient of restitution (geometric mean)
    double cor = Math.sqrt(thisPhysics.getRestitution() * otherPhysics.getRestitution());

    // Calculate impulse magnitude
    double numerator = (1 + cor) * (ua - ub);
    double denominator;

    if (thisStatic) {
      denominator = 1.0 / otherPhysics.getMass();
    } else if (otherStatic) {
      denominator = 1.0 / thisPhysics.getMass();
    } else {
      denominator = 1.0 / thisPhysics.getMass() + 1.0 / otherPhysics.getMass();
    }

    double impulseMagnitude = numerator / denominator;

    // Apply impulses
    Vec2d impulseVector = mtvNormalized.smult(impulseMagnitude);

    if (!thisStatic) {
      thisPhysics.applyImpulse(impulseVector.reflect());
    }
    if (!otherStatic) {
      otherPhysics.applyImpulse(impulseVector);
    }
  }
}
