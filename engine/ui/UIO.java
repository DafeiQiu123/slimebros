package engine.ui;

import engine.support.Vec2d;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * UI element that draws an O symbol.
 */
public class UIO extends UIElement {

  private double lineThickness;

  public UIO(Vec2d position, Vec2d size) {
    super(position, size);
    this.lineThickness = 4.0;
    this.strokeColor = Color.BLACK;
    this.fillColor = Color.TRANSPARENT; // O is just outline, no fill by default
  }

  public UIO(double x, double y, double width, double height) {
    this(new Vec2d(x, y), new Vec2d(width, height));
  }

  @Override
  protected void applyStyle(GraphicsContext g) {
    g.setStroke(strokeColor);
    g.setLineWidth(lineThickness);
    if (fillColor.getOpacity() > 0) {
      g.setFill(fillColor);
    }
  }

  @Override
  protected void drawElement(GraphicsContext g) {
    // Calculate circle dimensions with margin
    double margin = size.x * 0.2; // 20% margin from edges
    double diameter = size.x - (2 * margin);

    // Fill circle if fill color is set
    if (fillColor.getOpacity() > 0) {
      g.fillOval(margin, margin, diameter, diameter);
    }

    // Draw circle outline
    g.strokeOval(margin, margin, diameter, diameter);
  }

  // Setters for customization
  public void setLineThickness(double thickness) {
    this.lineThickness = thickness;
  }

  public double getLineThickness() {
    return lineThickness;
  }
}
