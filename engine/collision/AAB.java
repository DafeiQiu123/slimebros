package engine.collision;

import engine.support.Vec2d;

/**
 * Axis-Aligned Box (Rectangle) collision shape.
 * Position represents the top-left corner.
 */
public class AAB extends Shape {
  private Vec2d topLeft;
  private Vec2d size;


  public AAB(Vec2d topLeft, Vec2d size) {
    this.topLeft = topLeft;
    this.size = size;
    this.shapeTag = "AAB";
  }

  public AAB(double x, double y, double width, double height) {
    this.topLeft = new Vec2d(x, y);
    this.size = new Vec2d(width, height);
    this.shapeTag = "AAB";
  }

  @Override
  public boolean containsPoint(Vec2d point) {
    return point.x >= topLeft.x &&
        point.x <= topLeft.x + size.x &&
        point.y >= topLeft.y &&
        point.y <= topLeft.y + size.y;
  }

  @Override
  public Vec2d collides(Shape other) {
    // Double dispatch: delegate to the other shape to calculate MTV
    return other.collidesAAB(this);
  }

  @Override
  public Vec2d collidesAAB(AAB other) {
    // Check if they're colliding first using overlap test
    boolean overlapping = this.topLeft.x < other.topLeft.x + other.size.x &&
        this.topLeft.x + this.size.x > other.topLeft.x &&
        this.topLeft.y < other.topLeft.y + other.size.y &&
        this.topLeft.y + this.size.y > other.topLeft.y;

    if (!overlapping) {
      return null;
    }

    // Calculate the four possible MTVs to push 'this' away from 'other'
    double moveRight = (other.topLeft.x + other.size.x) - this.topLeft.x;  // Move this right
    double moveLeft = (this.topLeft.x + this.size.x) - other.topLeft.x;    // Move this left
    double moveDown = (other.topLeft.y + other.size.y) - this.topLeft.y;   // Move this down
    double moveUp = (this.topLeft.y + this.size.y) - other.topLeft.y;      // Move this up

    // Find the smallest magnitude
    double minMagnitude = Math.min(Math.min(moveRight, moveLeft),
        Math.min(moveDown, moveUp));

    // Return the MTV with the smallest magnitude
    if (minMagnitude == moveRight) {
      return new Vec2d(moveRight, 0);
    } else if (minMagnitude == moveLeft) {
      return new Vec2d(-moveLeft, 0);
    } else if (minMagnitude == moveDown) {
      return new Vec2d(0, moveDown);
    } else {
      return new Vec2d(0, -moveUp);
    }

  }

  @Override
  public Vec2d collidesCircle(Circle circle) {
    Vec2d circleCenter = circle.getCenter();
    double radius = circle.getRadius();

    // Find the closest point on the AAB to the circle center
    double closestX = Math.max(topLeft.x, Math.min(circleCenter.x, topLeft.x + size.x));
    double closestY = Math.max(topLeft.y, Math.min(circleCenter.y, topLeft.y + size.y));

    Vec2d closestPoint = new Vec2d(closestX, closestY);
    Vec2d toCircle = circleCenter.minus(closestPoint);
    double distance = toCircle.mag();

    // Check if they're colliding
    if (distance >= radius) {
      return null;
    }

    // If the circle center is inside the AAB
    if (closestPoint.x == circleCenter.x && closestPoint.y == circleCenter.y) {
      // Find the closest edge
      double distToLeft = circleCenter.x - topLeft.x;
      double distToRight = (topLeft.x + size.x) - circleCenter.x;
      double distToTop = circleCenter.y - topLeft.y;
      double distToBottom = (topLeft.y + size.y) - circleCenter.y;

      double minDist = Math.min(Math.min(distToLeft, distToRight),
          Math.min(distToTop, distToBottom));

      // Push AAB away from circle (opposite direction)
      if (minDist == distToLeft) {
        return new Vec2d(distToLeft + radius, 0);
      } else if (minDist == distToRight) {
        return new Vec2d(-(distToRight + radius), 0);
      } else if (minDist == distToTop) {
        return new Vec2d(0, distToTop + radius);
      } else {
        return new Vec2d(0, -(distToBottom + radius));
      }
    } else {
      // Circle center is outside AAB
      // Push AAB away from circle
      double magnitude = radius - distance;
      Vec2d direction = toCircle.normalize().smult(-1);
      return direction.smult(magnitude);
    }
  }

  @Override
  public float raycast(Ray ray) {
    Vec2d origin = ray.getOrigin();
    Vec2d dir = ray.getDirection();
    Vec2d boxMin = this.topLeft;
    Vec2d boxMax = boxMin.plus(this.size);

    // Handle division by zero for parallel rays
    double tmin = Double.NEGATIVE_INFINITY;
    double tmax = Double.POSITIVE_INFINITY;

    // Check X axis
    if (Math.abs(dir.x) < 1e-10) {
      // Ray is parallel to X axis
      if (origin.x < boxMin.x || origin.x > boxMax.x) {
        return -1; // No intersection
      }
    } else {
      double tx1 = (boxMin.x - origin.x) / dir.x;
      double tx2 = (boxMax.x - origin.x) / dir.x;

      tmin = Math.max(tmin, Math.min(tx1, tx2));
      tmax = Math.min(tmax, Math.max(tx1, tx2));
    }

    // Check Y axis
    if (Math.abs(dir.y) < 1e-10) {
      // Ray is parallel to Y axis
      if (origin.y < boxMin.y || origin.y > boxMax.y) {
        return -1; // No intersection
      }
    } else {
      double ty1 = (boxMin.y - origin.y) / dir.y;
      double ty2 = (boxMax.y - origin.y) / dir.y;

      tmin = Math.max(tmin, Math.min(ty1, ty2));
      tmax = Math.min(tmax, Math.max(ty1, ty2));
    }

    // Check if there's an intersection
    if (tmax < tmin || tmax < 0) {
      return -1; // No intersection
    }

    // Return the closest intersection point (must be non-negative)
    if (tmin >= 0) {
      return (float) tmin;
    } else if (tmax >= 0) {
      return (float) tmax;
    }

    return -1;
  }

  @Override
  public Vec2d collidesPolygon(Polygon polygon) {
    Vec2d f = polygon.collidesAAB(this);
    return f == null ? null : f.reflect();
  }

  @Override
  public AAB getBoundingBox() {
    return this; // AAB is already its own bounding box
  }

  // Helper methods
  public Vec2d getCenter() {
    return topLeft.plus(size.smult(0.5));
  }

  public double getMinX() { return topLeft.x; }
  public double getMaxX() { return topLeft.x + size.x; }
  public double getMinY() { return topLeft.y; }
  public double getMaxY() { return topLeft.y + size.y; }

  // Getters and setters
  public Vec2d getTopLeft() {
    return topLeft;
  }

  @Override
  public Vec2d getPosition() {
    return topLeft.plus(size.smult(0.5));
  }

  @Override
  public void setPosition(Vec2d position) {
    this.topLeft = new Vec2d(position.minus(size.smult(0.5)));
  }

  public Vec2d getSize() {
    return size;
  }

  public void setSize(Vec2d size) {
    this.size = size;
  }

  public double getWidth() {
    return size.x;
  }

  public double getHeight() {
    return size.y;
  }
}