package engine.ui;

import engine.SpriteSheet;
import engine.support.Vec2d;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * A menu item that visually matches the element it represents.
 * Can display either a colored rectangle or a sprite from a sprite sheet.
 */
public class UIMenuItem extends UIElement {

  private Color elementColor;
  private Color hoverBorderColor;
  private boolean isHovered;

  // Sprite support
  private SpriteSheet spriteSheet;
  private int spriteCol;
  private int spriteRow;
  private boolean useSprite;

  // Constructor for colored rectangle
  public UIMenuItem(Color elementColor, Vec2d position, Vec2d size) {
    super(position, size);
    this.elementColor = elementColor;
    this.fillColor = elementColor;
    this.strokeColor = Color.GREEN;
    this.strokeWidth = 1;
    this.hoverBorderColor = Color.YELLOW;
    this.isHovered = false;
    this.useSprite = false;
  }

  public UIMenuItem(Color elementColor, double x, double y, double width, double height) {
    this(elementColor, new Vec2d(x, y), new Vec2d(width, height));
  }

  // Constructor for sprite
  public UIMenuItem(SpriteSheet spriteSheet, int spriteCol, int spriteRow, Vec2d position, Vec2d size) {
    super(position, size);
    this.spriteSheet = spriteSheet;
    this.spriteCol = spriteCol;
    this.spriteRow = spriteRow;
    this.useSprite = true;
    this.strokeColor = Color.GREEN;
    this.strokeWidth = 1;
    this.hoverBorderColor = Color.YELLOW;
    this.isHovered = false;
  }

  public UIMenuItem(SpriteSheet spriteSheet, int spriteCol, int spriteRow, double x, double y, double width, double height) {
    this(spriteSheet, spriteCol, spriteRow, new Vec2d(x, y), new Vec2d(width, height));
  }

  @Override
  protected void applyStyle(GraphicsContext g) {
    if (!useSprite) {
      g.setFill(elementColor);
    }
    // Use hover border color when hovered
    g.setStroke(isHovered ? hoverBorderColor : strokeColor);
    g.setLineWidth(isHovered ? 4 : strokeWidth);
  }

  @Override
  protected void drawElement(GraphicsContext g) {
    if (useSprite && spriteSheet != null) {
      // Draw sprite from sprite sheet
      int sourceX = spriteSheet.getSpriteX(spriteCol);
      int sourceY = spriteSheet.getSpriteY(spriteRow);
      int sourceWidth = spriteSheet.getSpriteWidth();
      int sourceHeight = spriteSheet.getSpriteHeight();

      g.drawImage(
          spriteSheet.getImage(),
          sourceX, sourceY, sourceWidth, sourceHeight,
          0, 0, size.x, size.y
      );
    } else {
      // Draw filled rectangle at (0,0) since transforms are applied
      g.fillRect(0, 0, size.x, size.y);
    }

    // Draw border
    g.strokeRect(0, 0, size.x, size.y);
  }

  // Hover handling
  public void setHovered(boolean hovered) {
    this.isHovered = hovered;
  }

  public boolean isHovered() {
    return isHovered;
  }

  // Getters and setters
  public Color getElementColor() {
    return elementColor;
  }

  public void setElementColor(Color color) {
    this.elementColor = color;
    this.fillColor = color;
  }

  public void setHoverBorderColor(Color color) {
    this.hoverBorderColor = color;
  }

  public void setSprite(SpriteSheet spriteSheet, int col, int row) {
    this.spriteSheet = spriteSheet;
    this.spriteCol = col;
    this.spriteRow = row;
    this.useSprite = true;
  }
}