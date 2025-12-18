package engine.ui;

import engine.support.Vec2d;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * UI element that draws an X symbol.
 */
public class UIX extends UIElement {

  private double lineThickness;

  public UIX(Vec2d position, Vec2d size) {
    super(position, size);
    this.lineThickness = 4.0;
    this.strokeColor = Color.BLACK;
    this.fillColor = Color.TRANSPARENT; // X is just lines, no fill
  }

  public UIX(double x, double y, double width, double height) {
    this(new Vec2d(x, y), new Vec2d(width, height));
  }

  @Override
  protected void applyStyle(GraphicsContext g) {
    g.setStroke(strokeColor);
    g.setLineWidth(lineThickness);
  }

  @Override
  protected void drawElement(GraphicsContext g) {
    // Draw X as two diagonal lines
    double margin = size.x * 0.2; // 20% margin from edges

    // Top-left to bottom-right
    g.strokeLine(margin, margin, size.x - margin, size.y - margin);

    // Top-right to bottom-left
    g.strokeLine(size.x - margin, margin, margin, size.y - margin);
  }

  // Setters for customization
  public void setLineThickness(double thickness) {
    this.lineThickness = thickness;
  }

  public double getLineThickness() {
    return lineThickness;
  }
}
