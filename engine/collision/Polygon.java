package engine.collision;

import engine.support.Vec2d;

/**
 * Convex Polygon collision shape.
 */
public class Polygon extends Shape {
  private Vec2d[] vertices;
  private Vec2d center;

  public Polygon(Vec2d... vertices) {
    if (vertices.length < 3) {
      throw new IllegalArgumentException("Polygon must have at least 3 vertices");
    }
    this.vertices = vertices;
    this.center = calculateCenter();
    this.shapeTag = "Polygon";
  }

  private Vec2d calculateCenter() {
    double sumX = 0;
    double sumY = 0;
    for (Vec2d vertex : vertices) {
      sumX += vertex.x;
      sumY += vertex.y;
    }
    return new Vec2d(sumX / vertices.length, sumY / vertices.length);
  }

  @Override
  public boolean containsPoint(Vec2d point) {
    // Point in Polygon test using cross products (CCW polygons)
    for (int i = 0; i < vertices.length; i++) {
      Vec2d p1 = vertices[i];
      Vec2d p2 = vertices[(i + 1) % vertices.length];

      Vec2d edge = p2.minus(p1);
      Vec2d toPoint = point.minus(p1);

      // If cross product is positive, point is to the right (outside)
      if (edge.cross(toPoint) > 0) {
        return false;
      }
    }
    return true;
  }

  @Override
  public Vec2d collides(Shape other) {
    // Double dispatch: delegate to the other shape
    return other.collidesPolygon(this);
  }

  @Override
  public Vec2d collidesPolygon(Polygon other) {
    // Polygon vs Polygon SAT
    return satPolygonPolygon(this, other);
  }

  @Override
  public Vec2d collidesCircle(Circle circle) {
    // Circle vs Polygon - need to reflect the result
    Vec2d mtv = satCirclePolygon(circle, this);
    return mtv == null ? null : mtv.reflect();
  }

  @Override
  public Vec2d collidesAAB(AAB aab) {
    // AAB vs Polygon - need to reflect the result
    Vec2d mtv = satAABPolygon(aab, this);
    return mtv == null ? null : mtv.reflect();
  }

  @Override
  public float raycast(Ray ray) {
    Vec2d origin = ray.getOrigin();
    Vec2d dir = ray.getDirection();
    int numVertices = this.vertices.length;

    double minT = Double.POSITIVE_INFINITY;
    boolean hit = false;

    // Check intersection with each edge of the polygon
    for (int i = 0; i < numVertices; i++) {
      Vec2d p1 = this.vertices[i];
      Vec2d p2 = this.vertices[(i + 1) % numVertices];

      // Edge vector
      Vec2d edge = p2.minus(p1);

      double denominator = dir.cross(edge);

      // If denominator is zero, ray and edge are parallel
      if (Math.abs(denominator) < 1e-10) {
        continue;
      }

      Vec2d originToP1 = p1.minus(origin);
      double t = originToP1.cross(edge) / denominator;
      double s = originToP1.cross(dir) / denominator;

      // Check if intersection is valid (t >= 0, 0 <= s <= 1)
      if (t >= 0 && s >= 0 && s <= 1) {
        if (t < minT) {
          minT = t;
          hit = true;
        }
      }
    }

    return hit ? (float) minT : -1;
  }

  // ==================== SAT IMPLEMENTATIONS ====================

  /**
   * SAT collision detection between Circle and Polygon.
   * Returns MTV to push the circle away from the polygon.
   */
  private static Vec2d satCirclePolygon(Circle circle, Polygon polygon) {
    Vec2d circleCenter = circle.getCenter();
    double circleRadius = circle.getRadius();

    double minMagnitude = Double.POSITIVE_INFINITY;
    Vec2d mtv = null;

    // Test polygon edge normals
    for (int i = 0; i < polygon.vertices.length; i++) {
      Vec2d p1 = polygon.vertices[i];
      Vec2d p2 = polygon.vertices[(i + 1) % polygon.vertices.length];

      Vec2d edge = p2.minus(p1);
      Vec2d axis = edge.perpendicular().normalize();

      // Project both shapes
      Interval polyProj = projectPolygon(polygon, axis);
      Interval circleProj = projectCircle(circle, axis);

      // Check for separation
      Double mtv1d = intervalMTV(circleProj, polyProj);
      if (mtv1d == null) {
        return null; // Separating axis found
      }

      if (Math.abs(mtv1d) < minMagnitude) {
        minMagnitude = Math.abs(mtv1d);
        mtv = axis.smult(mtv1d);
      }
    }

    // Test axis from circle center to closest polygon vertex
    Vec2d closestVertex = polygon.vertices[0];
    double minDist2 = circleCenter.dist2(closestVertex);

    for (int i = 1; i < polygon.vertices.length; i++) {
      Vec2d vertex = polygon.vertices[i];
      double dist2 = circleCenter.dist2(vertex);
      if (dist2 < minDist2) {
        minDist2 = dist2;
        closestVertex = vertex;
      }
    }

    Vec2d toClosest = closestVertex.minus(circleCenter);
    if (!toClosest.isZero()) {
      Vec2d axis = toClosest.normalize();

      Interval polyProj = projectPolygon(polygon, axis);
      Interval circleProj = projectCircle(circle, axis);

      Double mtv1d = intervalMTV(circleProj, polyProj);
      if (mtv1d == null) {
        return null;
      }

      if (Math.abs(mtv1d) < minMagnitude) {
        minMagnitude = Math.abs(mtv1d);
        mtv = axis.smult(mtv1d);
      }
    }

    return mtv;
  }

  /**
   * SAT collision detection between AAB and Polygon.
   * Returns MTV to push the AAB away from the polygon.
   */
  private static Vec2d satAABPolygon(AAB aab, Polygon polygon) {
    double minMagnitude = Double.POSITIVE_INFINITY;
    Vec2d mtv = null;

    // Test polygon edge normals
    for (int i = 0; i < polygon.vertices.length; i++) {
      Vec2d p1 = polygon.vertices[i];
      Vec2d p2 = polygon.vertices[(i + 1) % polygon.vertices.length];

      Vec2d edge = p2.minus(p1);
      Vec2d axis = edge.perpendicular().normalize();

      Interval aabProj = projectAAB(aab, axis);
      Interval polyProj = projectPolygon(polygon, axis);

      Double mtv1d = intervalMTV(aabProj, polyProj);
      if (mtv1d == null) {
        return null;
      }

      if (Math.abs(mtv1d) < minMagnitude) {
        minMagnitude = Math.abs(mtv1d);
        mtv = axis.smult(mtv1d);
      }
    }

    // Test X-axis
    Vec2d xAxis = new Vec2d(1, 0);
    Interval aabProjX = projectAAB(aab, xAxis);
    Interval polyProjX = projectPolygon(polygon, xAxis);
    Double mtv1dX = intervalMTV(aabProjX, polyProjX);
    if (mtv1dX == null) {
      return null;
    }
    if (Math.abs(mtv1dX) < minMagnitude) {
      minMagnitude = Math.abs(mtv1dX);
      mtv = xAxis.smult(mtv1dX);
    }

    // Test Y-axis
    Vec2d yAxis = new Vec2d(0, 1);
    Interval aabProjY = projectAAB(aab, yAxis);
    Interval polyProjY = projectPolygon(polygon, yAxis);
    Double mtv1dY = intervalMTV(aabProjY, polyProjY);
    if (mtv1dY == null) {
      return null;
    }
    if (Math.abs(mtv1dY) < minMagnitude) {
      minMagnitude = Math.abs(mtv1dY);
      mtv = yAxis.smult(mtv1dY);
    }

    return mtv;
  }

  /**
   * SAT collision detection between two Polygons.
   * Returns MTV to push polygon1 away from polygon2.
   */
  private static Vec2d satPolygonPolygon(Polygon poly1, Polygon poly2) {
    double minMagnitude = Double.POSITIVE_INFINITY;
    Vec2d mtv = null;

    // Test poly1's edge normals
    for (int i = 0; i < poly1.vertices.length; i++) {
      Vec2d p1 = poly1.vertices[i];
      Vec2d p2 = poly1.vertices[(i + 1) % poly1.vertices.length];

      Vec2d edge = p2.minus(p1);
      Vec2d axis = edge.perpendicular().normalize();

      Interval proj1 = projectPolygon(poly1, axis);
      Interval proj2 = projectPolygon(poly2, axis);

      Double mtv1d = intervalMTV(proj1, proj2);
      if (mtv1d == null) {
        return null;
      }

      if (Math.abs(mtv1d) < minMagnitude) {
        minMagnitude = Math.abs(mtv1d);
        mtv = axis.smult(mtv1d);
      }
    }

    // Test poly2's edge normals
    for (int i = 0; i < poly2.vertices.length; i++) {
      Vec2d p1 = poly2.vertices[i];
      Vec2d p2 = poly2.vertices[(i + 1) % poly2.vertices.length];

      Vec2d edge = p2.minus(p1);
      Vec2d axis = edge.perpendicular().normalize();

      Interval proj1 = projectPolygon(poly1, axis);
      Interval proj2 = projectPolygon(poly2, axis);

      Double mtv1d = intervalMTV(proj1, proj2);
      if (mtv1d == null) {
        return null;
      }

      if (Math.abs(mtv1d) < minMagnitude) {
        minMagnitude = Math.abs(mtv1d);
        mtv = axis.smult(mtv1d);
      }
    }

    return mtv;
  }

  // ==================== HELPER METHODS ====================

  /**
   * Helper class for 1D intervals.
   */
  private static class Interval {
    double min;
    double max;

    Interval(double min, double max) {
      this.min = min;
      this.max = max;
    }
  }

  /**
   * Calculate 1D MTV between two intervals.
   */
  private static Double intervalMTV(Interval a, Interval b) {
    double aRight = b.max - a.min;
    double aLeft = a.max - b.min;

    if (aLeft < 0 || aRight < 0) {
      return null; // No overlap
    }

    if (aRight < aLeft) {
      return aRight;
    } else {
      return -aLeft;
    }
  }

  /**
   * Project polygon onto axis.
   */
  private static Interval projectPolygon(Polygon poly, Vec2d axis) {
    double min = poly.vertices[0].dot(axis);
    double max = min;

    for (int i = 1; i < poly.vertices.length; i++) {
      double projection = poly.vertices[i].dot(axis);
      if (projection < min) min = projection;
      if (projection > max) max = projection;
    }

    return new Interval(min, max);
  }

  /**
   * Project circle onto axis.
   */
  private static Interval projectCircle(Circle circle, Vec2d axis) {
    double center = circle.getCenter().dot(axis);
    double radius = circle.getRadius();
    return new Interval(center - radius, center + radius);
  }

  /**
   * Project AAB onto axis.
   */
  private static Interval projectAAB(AAB aab, Vec2d axis) {
    Vec2d topLeft = aab.getTopLeft();
    Vec2d size = aab.getSize();

    // Get all four corners
    Vec2d[] corners = {
        topLeft,
        topLeft.plus((float)size.x, 0),
        topLeft.plus(0, (float)size.y),
        topLeft.plus(size)
    };

    double min = corners[0].dot(axis);
    double max = min;

    for (int i = 1; i < 4; i++) {
      double projection = corners[i].dot(axis);
      if (projection < min) min = projection;
      if (projection > max) max = projection;
    }

    return new Interval(min, max);
  }

  // ==================== SHAPE INTERFACE METHODS ====================

  @Override
  public AAB getBoundingBox() {
    // Find min and max x, y coordinates
    double minX = vertices[0].x;
    double maxX = vertices[0].x;
    double minY = vertices[0].y;
    double maxY = vertices[0].y;

    for (int i = 1; i < vertices.length; i++) {
      if (vertices[i].x < minX) minX = vertices[i].x;
      if (vertices[i].x > maxX) maxX = vertices[i].x;
      if (vertices[i].y < minY) minY = vertices[i].y;
      if (vertices[i].y > maxY) maxY = vertices[i].y;
    }

    return new AAB(minX, minY, maxX - minX, maxY - minY);
  }

  @Override
  public Vec2d getPosition() {
    return center;
  }

  @Override
  public void setPosition(Vec2d position) {
    Vec2d offset = position.minus(center);
    // Move all vertices by the offset
    for (int i = 0; i < vertices.length; i++) {
      vertices[i] = vertices[i].plus(offset);
    }
    this.center = position;
  }

  // ==================== GETTERS ====================

  public Vec2d[] getVertices() {
    return vertices;
  }

  public Vec2d getVertex(int index) {
    return vertices[index];
  }

  public int getNumVertices() {
    return vertices.length;
  }

  public Vec2d getCenter() {
    return center;
  }
}
