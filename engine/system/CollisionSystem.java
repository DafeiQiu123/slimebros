package engine.system;

import engine.GameObject;
import engine.collision.CollisionInfo;
import engine.collision.CollisionPhysics;
import engine.collision.RaycastHit;
import engine.collision.Ray;
import engine.component.CollisionComponent;
import engine.component.ComponentTag;
import engine.support.Vec2d;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.canvas.GraphicsContext;

/**
 * System that manages collision detection between GameObjects.
 * Keeps track of all GameObjects with CollisionComponents and checks for collisions.
 */
public class CollisionSystem extends System {

  // Track which pairs are currently colliding
  private List<CollisionPair> activeCollisions;

  public CollisionSystem() {
    super();
    this.activeCollisions = new ArrayList<>();
  }

  @Override
  public void addGameObject(GameObject gameObject) {
    // Only add if it has a CollisionComponent
    if (gameObject.hasComponent(ComponentTag.COLLISION)) {
      super.addGameObject(gameObject);
    }
  }

  @Override
  public void tick(long deltaTime) {
    checkCollisions();
  }

  /**
   * Check collisions between all pairs of GameObjects.
   * Only checks each pair once using nested loop optimization.
   */
  private void checkCollisions() {
    List<GameObject> objects = getGameObjects();
    int size = objects.size();

    // Track pairs we've checked this frame
    List<CollisionPair> currentFrameCollisions = new ArrayList<>();

    // Check each unique pair only once
    for (int i = 0; i < size; i++) {
      GameObject objA = objects.get(i);
      CollisionComponent collA = (CollisionComponent) objA.getComponent(ComponentTag.COLLISION);

      if (collA == null) continue;

      for (int j = i + 1; j < size; j++) {
        GameObject objB = objects.get(j);
        CollisionComponent collB = (CollisionComponent) objB.getComponent(ComponentTag.COLLISION);

        if (collB == null) continue;

        // Check if these objects should collide based on layers
        if (!collA.shouldCollideWith(collB) && !collB.shouldCollideWith(collA)) {
          continue;
        }

        // Calculate MTV - null means no collision
        Vec2d mtvA = collA.collidesWith(collB);

        if (mtvA != null && mtvA.mag()>0.0001) {
          mtvA = mtvA.reflect(); // since double dispatch !!!!!!!!!!
          // They are colliding
          CollisionPair pair = new CollisionPair(objA, objB);
          currentFrameCollisions.add(pair);

          // Calculate MTV for objB (opposite of mtvA)
          Vec2d mtvB = mtvA.reflect();

          // Create CollisionInfo for both objects
          CollisionInfo infoA = new CollisionInfo(
              objA, objB,
              collA.getShape(), collB.getShape(),
              collA.getLayer(), collB.getLayer(),
              collA.isStatic(), collB.isStatic(),
              mtvA
          );

          CollisionInfo infoB = new CollisionInfo(
              objB, objA,
              collB.getShape(), collA.getShape(),
              collB.getLayer(), collA.getLayer(),
              collB.isStatic(), collA.isStatic(),
              mtvB
          );

          // Applies MTV separation
          collA.onCollision(infoA);
          collB.onCollision(infoB);

          // Apply physics impulses
          CollisionPhysics.handleCollision(infoA);
        }
      }
    }

    // Check for collision exits
    for (CollisionPair oldPair : activeCollisions) {
      if (!isInList(currentFrameCollisions, oldPair.objA, oldPair.objB)) {
        // Collision ended - create CollisionInfo for both objects
        CollisionComponent collA = (CollisionComponent) oldPair.objA.getComponent(ComponentTag.COLLISION);
        CollisionComponent collB = (CollisionComponent) oldPair.objB.getComponent(ComponentTag.COLLISION);

        if (collA != null && collB != null) {
          // No MTV needed for collision exit
          CollisionInfo infoA = new CollisionInfo(
              oldPair.objA, oldPair.objB,
              collA.getShape(), collB.getShape(),
              collA.getLayer(), collB.getLayer(),
              collA.isStatic(), collB.isStatic(),
              null
          );

          CollisionInfo infoB = new CollisionInfo(
              oldPair.objB, oldPair.objA,
              collB.getShape(), collA.getShape(),
              collB.getLayer(), collA.getLayer(),
              collB.isStatic(), collA.isStatic(),
              null
          );

          collA.onCollisionExit(infoA);
          collB.onCollisionExit(infoB);
        }
      }
    }

    // Update active collisions list
    activeCollisions = currentFrameCollisions;
  }

  /**
   * Check if two objects were colliding in the previous frame
   */
  private boolean wasCollidingLastFrame(GameObject objA, GameObject objB) {
    return isInList(activeCollisions, objA, objB);
  }

  /**
   * Check if a pair exists in a list (order doesn't matter)
   */
  private boolean isInList(List<CollisionPair> list, GameObject objA, GameObject objB) {
    for (CollisionPair pair : list) {
      if ((pair.objA == objA && pair.objB == objB) ||
          (pair.objA == objB && pair.objB == objA)) {
        return true;
      }
    }
    return false;
  }

  @Override
  public void removeGameObject(GameObject gameObject) {
    super.removeGameObject(gameObject);

    // Remove all collision pairs involving this object
    activeCollisions.removeIf(pair ->
        pair.objA == gameObject || pair.objB == gameObject
    );
  }

  /**
   * Raycast and return the first hit.
   */
  public RaycastHit raycast(Ray ray) {
    return raycast(ray, Float.POSITIVE_INFINITY);
  }

  /**
   * Raycast with max distance.
   */
  public RaycastHit raycast(Ray ray, float maxDistance) {
    float closestT = maxDistance;
    GameObject hitObject = null;

    for (GameObject obj : getGameObjects()) {
      CollisionComponent coll = (CollisionComponent) obj.getComponent(ComponentTag.COLLISION);
      if (coll == null) continue;

      float t = coll.getShape().raycast(ray);
      if (t >= 0 && t < closestT) {
        closestT = t;
        hitObject = obj;
      }
    }

    if (hitObject != null) {
      return new RaycastHit(hitObject, ray.getPointAt(closestT), closestT);
    }
    return RaycastHit.noHit();
  }

  /**
   * Raycast ignoring a specific GameObject.
   */
  public RaycastHit raycastIgnore(Ray ray, GameObject ignore) {
    float closestT = Float.POSITIVE_INFINITY;
    GameObject hitObject = null;

    for (GameObject obj : getGameObjects()) {
      if (obj == ignore) continue;

      CollisionComponent coll = (CollisionComponent) obj.getComponent(ComponentTag.COLLISION);
      if (coll == null) continue;

      float t = coll.getShape().raycast(ray);
      if (t >= 0 && t < closestT) {
        closestT = t;
        hitObject = obj;
      }
    }

    if (hitObject != null) {
      return new RaycastHit(hitObject, ray.getPointAt(closestT), closestT);
    }
    return RaycastHit.noHit();
  }
  /**
   * Debug method to print all current collisions
   */
  public void printCollisions() {
    java.lang.System.out.println("=== CollisionSystem Debug ===");
    java.lang.System.out.println("Total registered objects: " + gameObjects.size());
    java.lang.System.out.println("Active collisions: " + activeCollisions.size());

    if (activeCollisions.isEmpty()) {
      java.lang.System.out.println("No active collisions");
    } else {
      for (int i = 0; i < activeCollisions.size(); i++) {
        CollisionPair pair = activeCollisions.get(i);
        CollisionComponent collA = (CollisionComponent) pair.objA.getComponent(ComponentTag.COLLISION);
        CollisionComponent collB = (CollisionComponent) pair.objB.getComponent(ComponentTag.COLLISION);

        String shapeA = collA != null ? collA.getShape().getClass().getSimpleName() : "Unknown";
        String shapeB = collB != null ? collB.getShape().getClass().getSimpleName() : "Unknown";
        int layerA = collA != null ? collA.getLayer() : -1;
        int layerB = collB != null ? collB.getLayer() : -1;
        String staticA = collA != null ? (collA.isStatic() ? "static" : "dynamic") : "unknown";
        String staticB = collB != null ? (collB.isStatic() ? "static" : "dynamic") : "unknown";

        // Calculate MTV for debugging
        Vec2d mtv = collA != null && collB != null ? collA.collidesWith(collB) : null;
        String mtvStr = mtv != null ? String.format("MTV=(%.2f, %.2f)", mtv.x, mtv.y) : "MTV=null";

        java.lang.System.out.println("  [" + i + "] " + pair.objA.getName() +
            " (" + shapeA + ", Layer " + layerA + ", " + staticA + ") <-> " +
            pair.objB.getName() +
            " (" + shapeB + ", Layer " + layerB + ", " + staticB + ") " + mtvStr);
      }
    }
    java.lang.System.out.println("============================");
  }

  /**
   * Inner class to represent a pair of GameObjects.
   */
  private static class CollisionPair {
    final GameObject objA;
    final GameObject objB;

    CollisionPair(GameObject a, GameObject b) {
      this.objA = a;
      this.objB = b;
    }
  }

}