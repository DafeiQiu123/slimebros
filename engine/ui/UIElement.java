package engine.ui;

import engine.support.Vec2d;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;

/**
 * Base class for all UI elements
 */
public abstract class UIElement {

  protected Vec2d position;
  protected Vec2d size;
  protected Vec2d scale;           // Scale factor (1.0 = normal size)
  protected double rotation;       // Rotation in degrees
  protected Color fillColor;
  protected Color strokeColor;
  protected double strokeWidth;
  protected boolean visible;

  public UIElement(Vec2d position, Vec2d size) {
    this.position = position;
    this.size = size;
    this.scale = new Vec2d(1.0, 1.0);  // Normal scale
    this.rotation = 0.0;               // No rotation
    this.fillColor = Color.WHITE;
    this.strokeColor = Color.BLACK;
    this.strokeWidth = 1.0;
    this.visible = true;
  }

  /**
   * Draw this UI element with proper save/restore for state isolation.
   */
  public final void draw(GraphicsContext g) {
    if (!visible) return;

    // SAVE the current graphics state
    g.save();

    try {
      // Apply transformations (position, rotation, scale)
      applyTransforms(g);

      // Apply styling (colors, stroke width, etc.)
      applyStyle(g);

      // Draw the actual element (implemented by subclasses)
      drawElement(g);

    } finally {
      // RESTORE the previous graphics state
      g.restore();
    }
  }

  // Transformation
  protected void applyTransforms(GraphicsContext g) {
    g.translate(position.x, position.y);
    if (rotation != 0) {
      double centerX = size.x / 2;
      double centerY = size.y / 2;
      g.translate(centerX, centerY);  // Move to center
      g.rotate(rotation);             // Rotate
      g.translate(-centerX, -centerY); // Move back
    }
    if (scale.x != 1.0 || scale.y != 1.0) {
      g.scale(scale.x, scale.y);
    }
  }

  // Styling
  protected void applyStyle(GraphicsContext g) {
    g.setFill(fillColor);
    g.setStroke(strokeColor);
    g.setLineWidth(strokeWidth);
  }

  /**
   * Draw the actual element. Implemented by subclasses.
   * Coordinates are relative to (0,0) since transforms are already applied.
   */
  protected abstract void drawElement(GraphicsContext g);

  // Check if a point is within this element's bounds (before transforms).
  public boolean contains(Vec2d point) {
    return point.x >= position.x && point.x <= position.x + size.x * scale.x &&
        point.y >= position.y && point.y <= position.y + size.y * scale.y;
  }

  // Resize
  public void resize(Vec2d newSize) {
    this.size = newSize;
  }
  public void resize(double width, double height) {
    this.size = new Vec2d(width, height);
  }

  // Scaling
  public void setScale(double scaleX, double scaleY) {
    this.scale = new Vec2d(scaleX, scaleY);
  }
  public void setScale(double uniformScale) {
    setScale(uniformScale, uniformScale);
  }

  // Rotation
  public void setRotation(double degrees) {
    this.rotation = degrees;
  }
  public void rotate(double degrees) {
    this.rotation += degrees;
  }


  // Handle event
  public void onMouseClick(MouseEvent e) {}
  public void onMouseEnter(MouseEvent e) {}
  public void onMouseExit(MouseEvent e) {}

  // Getter and setter

  public Vec2d getPosition() { return position; }
  public void setPosition(Vec2d position) { this.position = position; }
  public void setPosition(double x, double y) { this.position = new Vec2d(x, y); }

  public Vec2d getSize() { return size; }
  public void setSize(Vec2d size) { this.size = size; }

  public Vec2d getScale() { return scale; }
  public double getRotation() { return rotation; }

  public Color getFillColor() { return fillColor; }
  public void setFillColor(Color fillColor) { this.fillColor = fillColor; }

  public Color getStrokeColor() { return strokeColor; }
  public void setStrokeColor(Color strokeColor) { this.strokeColor = strokeColor; }

  public double getStrokeWidth() { return strokeWidth; }
  public void setStrokeWidth(double strokeWidth) { this.strokeWidth = strokeWidth; }

  public boolean isVisible() { return visible; }
  public void setVisible(boolean visible) { this.visible = visible; }
}