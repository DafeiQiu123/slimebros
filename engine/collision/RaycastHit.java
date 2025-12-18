package engine.collision;
import engine.GameObject;
import engine.support.Vec2d;
public class RaycastHit {
  private final GameObject hitObject;
  private final Vec2d hitPoint;
  private final float distance;

  public RaycastHit(GameObject hitObject, Vec2d hitPoint, float distance) {
    this.hitObject = hitObject;
    this.hitPoint = hitPoint;
    this.distance = distance;
  }

  public static RaycastHit noHit() {
    return new RaycastHit(null, null, -1);
  }

  public boolean didHit() {
    return hitObject != null;
  }

  public GameObject getObject() {
    return hitObject;
  }

  public Vec2d getPoint() {
    return hitPoint;
  }

  public float getDistance() {
    return distance;
  }
}







