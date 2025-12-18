package engine.ui;

import engine.support.Vec2d;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/**
 * A clickable button with hover effects, resize and rotation.
 */
public class UIButton extends UIElement {

  private String text;
  private Font font;
  private Color normalColor;
  private Color hoverColor;
  private Color pressedColor;
  private Color textColor;
  private boolean isHovered;
  private boolean isPressed;
  private Runnable onClickAction;

  public UIButton(String text, Vec2d position, Vec2d size) {
    super(position, size);
    this.text = text;
    this.font = new Font("Arial", 16);
    this.normalColor = Color.LIGHTGRAY;
    this.hoverColor = Color.GRAY;
    this.pressedColor = Color.DARKGRAY;
    this.textColor = Color.BLACK;
    this.strokeColor = Color.BLACK;
    this.strokeWidth = 2;
  }

  public UIButton(String text, double x, double y, double width, double height) {
    this(text, new Vec2d(x, y), new Vec2d(width, height));
  }

  @Override
  protected void applyStyle(GraphicsContext g) {
    // Choose button color based on state
    Color currentColor = normalColor;
    if (isPressed) {
      currentColor = pressedColor;
    } else if (isHovered) {
      currentColor = hoverColor;
    }

    g.setFill(currentColor);
    g.setStroke(strokeColor);
    g.setLineWidth(strokeWidth);
  }

  @Override
  protected void drawElement(GraphicsContext g) {
    // Draw button background at (0,0) since transforms are applied
    g.fillRect(0, 0, size.x, size.y);

    if (strokeWidth > 0) {
      g.strokeRect(0, 0, size.x, size.y);
    }

    // Draw text - save/restore for text styling
    g.save();
    try {
      g.setFill(textColor);
      g.setFont(font);
      g.setTextAlign(TextAlignment.CENTER);

      // Center text in button
      double textX = size.x / 2;
      double textY = size.y / 2 + font.getSize() / 3; // Approximate vertical center

      g.fillText(text, textX, textY);

    } finally {
      g.restore();
    }
  }

  @Override
  public void onMouseClick(MouseEvent e) {
    if (onClickAction != null) {
      onClickAction.run();
    }
  }

  @Override
  public void onMouseEnter(MouseEvent e) {
    isHovered = true;
  }

  @Override
  public void onMouseExit(MouseEvent e) {
    isHovered = false;
    isPressed = false;
  }

  // Button-specific methods
  public void setOnClick(Runnable action) { this.onClickAction = action; }

  public void setPressed(boolean pressed) { this.isPressed = pressed; }
  public boolean isPressed() { return isPressed; }
  public boolean isHovered() { return isHovered; }

  public void setNormalColor(Color color) { this.normalColor = color; }
  public void setHoverColor(Color color) { this.hoverColor = color; }
  public void setPressedColor(Color color) { this.pressedColor = color; }
  public void setTextColor(Color color) { this.textColor = color; }

  public String getText() { return text; }
  public void setText(String text) { this.text = text; }
}