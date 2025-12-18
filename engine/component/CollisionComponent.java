package engine.component;

import engine.collision.Polygon;
import engine.collision.Shape;
import engine.collision.CollisionInfo;
import engine.collision.Circle;
import engine.collision.AAB;
import engine.GameObject;
import engine.support.Vec2d;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.HashSet;
import java.util.Set;

/**
 * Component that handles collision detection for a GameObject.
 * Contains the collision shape and layer information.
 */
public class CollisionComponent extends Component {
  private Shape shape;
  private int layer;
  private Set<Integer> collidesWithLayers;
  private boolean isStatic;  // If true, won't collide with other static objects


  // Debug visualization
  private static boolean debugDrawEnabled = false;

  public CollisionComponent(Shape shape) {
    super(ComponentTag.COLLISION);
    this.shape = shape;
    this.layer = 0;
    this.collidesWithLayers = new HashSet<>();
    this.isStatic = false;

    for (int i = 0; i < 10; i++) {
      collidesWithLayers.add(i);
    }
  }

  public CollisionComponent(Shape shape, int layer) {
    super(ComponentTag.COLLISION);
    this.shape = shape;
    this.layer = layer;
    this.collidesWithLayers = new HashSet<>();
    this.isStatic = false;

    for (int i = 0; i < 10; i++) {
      collidesWithLayers.add(i);
    }
  }

  public CollisionComponent(Shape shape, int layer, boolean isStatic) {
    super(ComponentTag.COLLISION);
    this.shape = shape;
    this.layer = layer;
    this.collidesWithLayers = new HashSet<>();
    this.isStatic = isStatic;

    for (int i = 0; i < 10; i++) {
      collidesWithLayers.add(i);
    }
  }

  @Override
  public void setGameObject(GameObject gameObject) {
    super.setGameObject(gameObject);
    // Initialize shape position immediately when attached to GameObject
    if (gameObject != null) {
      TransformComponent transform = gameObject.getTransform();
      if (transform != null) {
        updateShapePosition(transform);
      }
    }
  }

  @Override
  public void tick(long deltaTime) {
    // Update shape position to match GameObject's transform
    if (gameObject != null) {
      TransformComponent transform = gameObject.getTransform();
      if (transform != null) {
        updateShapePosition(transform);
      }
    }
  }

  /**
   * Update the collision shape's position based on the transform.
   */
  public void updateShapePosition(TransformComponent transform) {
    if (transform != null && !isStatic()) {
      Vec2d objPos = transform.getPosition();
      Vec2d objSize = transform.getSize();
      Vec2d center = objPos.plus(objSize.smult(0.5));
      shape.setPosition(center);
    }
  }

  /**
   * Check if this collision component should collide with another based on layers AND static status
   */
  public boolean shouldCollideWith(CollisionComponent other) {
    // Static objects don't collide with other static objects
    if (this.isStatic && other.isStatic) {
      return false;
    }

    // Check layer compatibility
    return collidesWithLayers.contains(other.layer);
  }

  /**
   * Calculate MTV with another collision component.
   * Returns MTV to separate this from other, or null if not colliding or shouldn't collide.
   */
  public Vec2d collidesWith(CollisionComponent other) {
    if (!shouldCollideWith(other)) {
      return null;
    }
    return shape.collides(other.shape);
  }

  /**
   * Check if a point is inside this collision shape (for mouse clicks)
   */
  public boolean containsPoint(Vec2d point) {
    return shape.containsPoint(point);
  }

  /**
   * Called when this GameObject collides with another.
   * Automatically applies MTV based on static status.
   */
  public void onCollision(CollisionInfo info) {
    // Only move if this object is not static
    if (!isStatic && gameObject != null) {
      Vec2d mtv = info.getMTV();
      if (mtv != null) {
        Vec2d mtvToAdd;

        if (info.isOtherStatic()) {
          mtvToAdd = mtv;
        } else {
          mtvToAdd = mtv.smult(0.5);
        }
        TransformComponent transform = gameObject.getTransform();
        if (transform != null) {
          Vec2d currentPos = transform.getPosition();
          Vec2d newPos = currentPos.plus(mtvToAdd);
          transform.setPosition(newPos);
          updateShapePosition(transform);
        }
        // enable jump
        if (mtv.normalize().y < -0.8 && gameObject.hasComponent(ComponentTag.PHYSICSCONTROL)){
          PhysicsControlComponent pcc = (PhysicsControlComponent) gameObject.getComponent(ComponentTag.PHYSICSCONTROL);
          pcc.setOnGround(true);
          }
        }
      }

  }

  /**
   * Called when this GameObject stops colliding with another.
   * Override this method in subclasses to handle collision exit events.
   */
  public void onCollisionExit(CollisionInfo info) {
    // Default: do nothing - override in subclasses
  }

  @Override
  public void draw(GraphicsContext g) {
    if (!debugDrawEnabled) {
      return;
    }

    // Draw collision shape outline
    g.save();
    g.setStroke(Color.GREEN);
    g.setLineWidth(2);

    if (shape.getShapeTag().equals("Circle")) {
      Circle circle = (Circle) shape;
      Vec2d center = circle.getCenter();
      double radius = circle.getRadius();
      g.strokeOval(center.x - radius, center.y - radius, radius * 2, radius * 2);
    } else if (shape.getShapeTag().equals("AAB")) {
      AAB aab = (AAB) shape;
      Vec2d topLeft = aab.getTopLeft();
      Vec2d size = aab.getSize();
      g.strokeRect(topLeft.x, topLeft.y, size.x, size.y);
    } else if (shape.getShapeTag().equals("Polygon")) {
      Polygon polygon = (Polygon) shape;
      Vec2d[] vertices = polygon.getVertices();
      int numVertices = polygon.getNumVertices();

      // Convert vertices to double arrays for drawing
      double[] xPoints = new double[numVertices];
      double[] yPoints = new double[numVertices];

      for (int i = 0; i < numVertices; i++) {
        xPoints[i] = vertices[i].x;
        yPoints[i] = vertices[i].y;
      }

      // Draw the polygon outline
      g.strokePolygon(xPoints, yPoints, numVertices);
    }

    g.restore();
  }

  // Static method to toggle debug drawing for ALL collision components
  public static void toggleDebugDraw() {
    debugDrawEnabled = !debugDrawEnabled;
  }

  public static boolean isDebugDrawEnabled() {
    return debugDrawEnabled;
  }

  // Layer management
  public int getLayer() {
    return layer;
  }

  public void setLayer(int layer) {
    this.layer = layer;
  }

  public void addCollisionLayer(int layer) {
    collidesWithLayers.add(layer);
  }

  public void removeCollisionLayer(int layer) {
    collidesWithLayers.remove(layer);
  }

  public void clearCollisionLayers() {
    collidesWithLayers.clear();
  }

  public void setCollisionLayers(Set<Integer> layers) {
    this.collidesWithLayers = new HashSet<>(layers);
  }

  public Set<Integer> getCollidesWithLayers() {
    return new HashSet<>(collidesWithLayers);
  }

  // Shape access
  public Shape getShape() {
    return shape;
  }

  public void setShape(Shape shape) {
    this.shape = shape;
  }

  // Static mode
  public boolean isStatic() {
    return isStatic;
  }

  public void setStatic(boolean isStatic) {
    this.isStatic = isStatic;
  }
}