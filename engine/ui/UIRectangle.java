package engine.ui;

import engine.support.Vec2d;
import javafx.scene.canvas.GraphicsContext;

/**
 * Rectangle UI element.
 */
public class UIRectangle extends UIElement {

  public UIRectangle(Vec2d position, Vec2d size) {
    super(position, size);
  }

  @Override
  protected void drawElement(GraphicsContext g) {
    // Fill the rectangle
    g.fillRect(position.x, position.y, size.x, size.y);

    // Draw the stroke if stroke width > 0
    if (strokeWidth > 0) {
      g.strokeRect(position.x, position.y, size.x, size.y);
    }
  }

}
