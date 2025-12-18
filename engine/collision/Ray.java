package engine.collision;
import engine.support.Vec2d;
public class Ray extends Shape {
  private Vec2d origin;
  private Vec2d direction;

  /**
   * Create a ray with the given origin and direction.
   * The direction should be normalized for proper distance calculations.
   */
  public Ray(Vec2d origin, Vec2d direction) {
    this.origin = origin;
    this.direction = direction;
    this.shapeTag = "Ray";
  }

  public Ray(double originX, double originY, double dirX, double dirY) {
    this.origin = new Vec2d(originX, originY);
    this.direction = new Vec2d(dirX, dirY);
    this.shapeTag = "Ray";
  }

  @Override
  public boolean containsPoint(Vec2d point) {
    // A ray doesn't contain points in the traditional sense
    // We check if the point lies on the ray line
    Vec2d toPoint = point.minus(origin);

    // Check if point is in the direction of the ray
    double t = toPoint.dot(direction) / direction.dot(direction);
    if (t < 0) {
      return false; // Point is behind the ray origin
    }

    // Check if point is on the line
    Vec2d pointOnRay = origin.plus(direction.smult(t));
    return point.dist2(pointOnRay) < 0.0001; // Small epsilon for floating point comparison
  }

  @Override
  public Vec2d collides(Shape other) {
    // Rays don't "collide" in the traditional MTV sense
    // Use raycast instead for ray-shape intersection
    return null;
  }

  @Override
  public Vec2d collidesAAB(AAB aab) {
    return null; // Rays don't produce MTV collisions
  }

  @Override
  public Vec2d collidesCircle(Circle circle) {
    return null; // Rays don't produce MTV collisions
  }

  @Override
  public Vec2d collidesPolygon(Polygon polygon) {
    return null; // Rays don't produce MTV collisions
  }

  @Override
  public float raycast(Ray other) {
    // Ray-ray intersection is not typically useful
    return -1;
  }

  /**
   * Cast this ray against another shape.
   * Returns the parameter t where intersection occurs, or -1 if no hit.
   */
  public float castAgainst(Shape shape) {
    return shape.raycast(this);
  }

  @Override
  public AAB getBoundingBox() {
    // Rays extend infinitely, so bounding box doesn't make sense
    // Return a small box at the origin
    return new AAB(origin, new Vec2d(0.1, 0.1));
  }

  @Override
  public Vec2d getPosition() {
    return origin;
  }

  @Override
  public void setPosition(Vec2d position) {
    this.origin = position;
  }

  // Getters and setters
  public Vec2d getOrigin() {
    return origin;
  }

  public void setOrigin(Vec2d origin) {
    this.origin = origin;
  }

  public Vec2d getDirection() {
    return direction;
  }

  public void setDirection(Vec2d direction) {
    this.direction = direction;
  }

  /**
   * Get a point along the ray at parameter t.
   * point = origin + t * direction
   */
  public Vec2d getPointAt(double t) {
    return origin.plus(direction.smult(t));
  }

  /**
   * Normalize the direction vector.
   * This ensures t values represent actual distances.
   */
  public void normalize() {
    this.direction = direction.normalize();
  }
}







