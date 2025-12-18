package engine.collision;

import engine.support.Vec2d;

/**
 * Circle collision shape.
 * Position represents the center of the circle.
 */
public class Circle extends Shape {
  private Vec2d center;
  private double radius;

  public Circle(Vec2d center, double radius) {
    this.center = center;
    this.radius = radius;
    this.shapeTag = "Circle";
  }

  public Circle(double x, double y, double radius) {
    this.center = new Vec2d(x, y);
    this.radius = radius;
    this.shapeTag = "Circle";
  }

  @Override
  public boolean containsPoint(Vec2d point) {
    double dx = point.x - center.x;
    double dy = point.y - center.y;
    double distanceSquared = dx * dx + dy * dy;
    return distanceSquared <= radius * radius;
  }

  @Override
  public Vec2d collides(Shape other) {
    // Double dispatch: delegate to the other shape to calculate MTV
    return other.collidesCircle(this);
  }

  @Override
  public Vec2d collidesCircle(Circle other) {
    Vec2d between = other.center.minus(this.center);
    double distance = between.mag();
    double radiusSum = this.radius + other.radius;

    // Check if they're colliding
    if (distance >= radiusSum) {
      return null;
    }

    // Handle the case where circles have the same center
    if (distance == 0) {
      // Push in arbitrary direction (right)
      return new Vec2d(radiusSum, 0);
    }

    double magnitude = radiusSum - distance;
    Vec2d direction = between.normalize().reflect();
    return direction.smult(magnitude);
  }

  @Override
  public Vec2d collidesPolygon(Polygon other) {
    Vec2d f = other.collidesCircle(this);
    return f == null ? null :f.reflect();
  }

  @Override
  public Vec2d collidesAAB(AAB aab) {
    Vec2d f = aab.collidesCircle(this);
    return f == null ? null : f.reflect();
  }

  public float raycast(Ray ray) {
    Vec2d origin = ray.getOrigin();
    Vec2d dir = ray.getDirection();
    double radius = this.radius;

    // Vector from ray origin to circle center
    Vec2d oc = origin.minus(this.center);

    // Quadratic equation coefficients: at^2 + bt + c = 0
    double a = dir.dot(dir);
    double b = 2.0 * oc.dot(dir);
    double c = oc.dot(oc) - radius * radius;

    // Calculate discriminant
    double discriminant = b * b - 4 * a * c;

    // No intersection if discriminant is negative
    if (discriminant < 0) {
      return -1;
    }

    // Calculate both solutions
    double sqrtDiscriminant = Math.sqrt(discriminant);
    double t1 = (-b - sqrtDiscriminant) / (2 * a);
    double t2 = (-b + sqrtDiscriminant) / (2 * a);

    // Return the closest non-negative intersection
    if (t1 >= 0) {
      return (float) t1;
    } else if (t2 >= 0) {
      return (float) t2;
    }
    return -1;
  }
  @Override
  public AAB getBoundingBox() {
    // Return the smallest AAB that contains this circle
    Vec2d topLeft = new Vec2d(center.x - radius, center.y - radius);
    Vec2d size = new Vec2d(radius * 2, radius * 2);
    return new AAB(topLeft, size);
  }

  // Helper methods
  public Vec2d getCenter() {
    return center;
  }

  // Getters and setters
  @Override
  public Vec2d getPosition() {
    return center;
  }

  @Override
  public void setPosition(Vec2d position) {
    this.center = position;
  }

  public double getRadius() {
    return radius;
  }

  public void setRadius(double radius) {
    this.radius = radius;
  }

  public double getDiameter() {
    return radius * 2;
  }
}