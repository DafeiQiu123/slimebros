package engine.collision;

import engine.support.Vec2d;

/**
 * Base class for all collision shapes.
 * Uses double dispatch pattern for collision detection.
 */
public abstract class Shape {

  protected String shapeTag;

  /**
   * Check if a point is inside this shape
   */
  public abstract boolean containsPoint(Vec2d point);

  /**
   * Calculate MTV for collision with another shape (double dispatch entry point)
   * Returns the MTV to separate this shape from other, or null if not colliding
   */
  public abstract Vec2d collides(Shape other);

  /**
   * Calculate MTV specifically with Circle (double dispatch)
   * Returns MTV to separate this shape from the circle, or null if not colliding
   */
  public abstract Vec2d collidesCircle(Circle circle);

  /**
   * Calculate MTV specifically with AAB (double dispatch)
   * Returns MTV to separate this shape from the AAB, or null if not colliding
   */
  public abstract Vec2d collidesAAB(AAB aab);

  /**
   * Collision with Polygon - implemented by subclasses.
   */
  public abstract Vec2d collidesPolygon(Polygon polygon);
  /**
   * Get position/center of the shape
   */
  public abstract Vec2d getPosition();

  /**
   * Set position of the shape
   */
  public abstract void setPosition(Vec2d position);

  public abstract float raycast(Ray ray);

  /**
   * Get the bounding box of this shape (useful for broad-phase collision)
   */
  public abstract AAB getBoundingBox();

  public String getShapeTag(){
    return shapeTag;
  }
}