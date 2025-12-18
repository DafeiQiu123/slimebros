package engine.collision;

import engine.GameObject;
import engine.support.Vec2d;

/**
 * Struct-like class containing information about a collision event.
 * Passed to CollisionComponent when a collision occurs.
 */
public class CollisionInfo {
  private final GameObject thisObject;

  // The other GameObject involved in the collision
  private final GameObject other;

  // Name of this object
  private final String thisName;

  // Name of the other object
  private final String otherName;

  // Shape of this object
  private final Shape thisShape;

  // Shape of the other object
  private final Shape otherShape;

  // Layer of this object
  private final int thisLayer;

  // Layer of the other object
  private final int otherLayer;

  // Is this object static?
  private final boolean thisIsStatic;

  // Is the other object static?
  private final boolean otherIsStatic;

  // Minimum Translation Vector - the vector to move 'this' object to separate from 'other'
  private final Vec2d mtv;

  public CollisionInfo(GameObject thisObject, GameObject other,
      Shape thisShape, Shape otherShape,
      int thisLayer, int otherLayer,
      boolean thisIsStatic, boolean otherIsStatic,
      Vec2d mtv) {
    this.thisObject = thisObject;
    this.other = other;
    this.thisName = thisObject.getName();
    this.otherName = other.getName();
    this.thisShape = thisShape;
    this.otherShape = otherShape;
    this.thisLayer = thisLayer;
    this.otherLayer = otherLayer;
    this.thisIsStatic = thisIsStatic;
    this.otherIsStatic = otherIsStatic;
    this.mtv = mtv;
  }

  // Getters
  public GameObject getThisObject() {return thisObject;}
  public GameObject getOther() {
    return other;
  }

  public String getThisName() {
    return thisName;
  }

  public String getOtherName() {
    return otherName;
  }

  public Shape getThisShape() {
    return thisShape;
  }

  public Shape getOtherShape() {
    return otherShape;
  }

  public int getThisLayer() {
    return thisLayer;
  }

  public int getOtherLayer() {
    return otherLayer;
  }

  public boolean isThisStatic() {
    return thisIsStatic;
  }

  public boolean isOtherStatic() {
    return otherIsStatic;
  }

  /**
   * Get the Minimum Translation Vector (MTV).
   * This is the smallest vector that would separate 'this' object from 'other'.
   * Apply this vector to 'this' object's position to resolve the collision.
   */
  public Vec2d getMTV() {
    return mtv;
  }

  /**
   * Get the magnitude of the MTV (penetration depth).
   */
  public double getMTVMagnitude() {
    return mtv != null ? mtv.mag() : 0;
  }

  /**
   * Get the normalized direction of the MTV.
   */
  public Vec2d getMTVDirection() {
    return mtv != null && !mtv.isZero() ? mtv.normalize() : new Vec2d(0, 0);
  }

  // Convenience methods
  public String getThisShapeType() {
    return thisShape.getClass().getSimpleName();
  }

  public String getOtherShapeType() {
    return otherShape.getClass().getSimpleName();
  }

  @Override
  public String toString() {
    return "CollisionInfo{" +
        "this='" + thisName + "' (" + getThisShapeType() + ", Layer " + thisLayer +
        ", " + (thisIsStatic ? "static" : "dynamic") + ")" +
        ", other='" + otherName + "' (" + getOtherShapeType() + ", Layer " + otherLayer +
        ", " + (otherIsStatic ? "static" : "dynamic") + ")" +
        ", MTV=" + mtv +
        '}';
  }
}