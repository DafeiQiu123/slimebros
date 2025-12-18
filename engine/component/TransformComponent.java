package engine.component;

import engine.support.Vec2d;
import engine.component.ComponentTag;

/**
 * Component that handles position, rotation, and scale of a GameObject.
 */
public class TransformComponent extends Component {
  private Vec2d position;
  private Vec2d size;
  private double rotation;
  private Vec2d scale;

  public TransformComponent() {
    super(ComponentTag.TRANSFORM);
    this.position = new Vec2d(0, 0);
    this.size = new Vec2d(50, 50);
    this.rotation = 0.0;
    this.scale = new Vec2d(1.0, 1.0);
  }

  public TransformComponent(Vec2d position, Vec2d size) {
    super(ComponentTag.TRANSFORM);
    this.position = position;
    this.size = size;
    this.rotation = 0.0;
    this.scale = new Vec2d(1.0, 1.0);
  }

  // Getters and setters
  public Vec2d getPosition() { return position; }
  public void setPosition(Vec2d position) { this.position = position; }

  public Vec2d getSize() { return size; }
  public void setSize(Vec2d size) { this.size = size; }

  public double getRotation() { return rotation; }
  public void setRotation(double rotation) { this.rotation = rotation; }

  public Vec2d getScale() { return scale; }
  public void setScale(Vec2d scale) { this.scale = scale; }

  // Utility methods
  public boolean contains(Vec2d worldPoint) {
    return worldPoint.x >= position.x && worldPoint.x <= position.x + size.x &&
        worldPoint.y >= position.y && worldPoint.y <= position.y + size.y;
  }
}