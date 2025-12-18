package engine.ui;

import engine.support.Vec2d;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/**
 * A text UI element
 */
public class UIText extends UIElement {

  private String text;
  private Font font;
  private TextAlignment alignment;

  public UIText(String text, Vec2d position) {
    super(position, new Vec2d(0, 0)); // Size calculated from text
    this.text = text;
    this.font = new Font("Arial", 16);
    this.alignment = TextAlignment.LEFT;
    this.strokeWidth = 0; // Text usually doesn't have stroke
  }

  public UIText(String text, double x, double y) {
    this(text, new Vec2d(x, y));
  }

  @Override
  protected void applyStyle(GraphicsContext g) {
    super.applyStyle(g);
    g.setFont(font);
    g.setTextAlign(alignment);
  }

  @Override
  protected void drawElement(GraphicsContext g) {
    // Draw at (0,0) because transforms are already applied

    // Draw filled text
    if (fillColor.getOpacity() > 0) {
      g.fillText(text, 0, 0);
    }

    // Draw stroke text if stroke width > 0
    if (strokeWidth > 0) {
      g.strokeText(text, 0, 0);
    }
  }

  // Text-specific methods
  public String getText() { return text; }
  public void setText(String text) { this.text = text; }

  public Font getFont() { return font; }
  public void setFont(Font font) { this.font = font; }

  public TextAlignment getAlignment() { return alignment; }
  public void setAlignment(TextAlignment alignment) { this.alignment = alignment; }


  /**
   * Resize the text by changing the font size newly implemented based on feedback
   */
  public void resize(double newSize) {
    this.font = new Font(font.getName(), newSize);
  }
}
