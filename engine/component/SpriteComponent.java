package engine.component;

import engine.SpriteSheet;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import engine.support.Vec2d;

/**
 * Component that handles rendering of a GameObject.
 * Supports colored rectangles and sprite sheets.
 */
public class SpriteComponent extends Component {
  private Color color;
  private int drawLayer;

  // Sprite sheet support
  protected SpriteSheet spriteSheet;
  private int spriteCol;
  private int spriteRow;

  private boolean useImage;

  // Constructor for colored rectangle (backward compatible)
  public SpriteComponent(Color color) {
    super(ComponentTag.SPRITE);
    this.color = color;
    this.drawLayer = 0;
    this.useImage = false;
  }

  public SpriteComponent(Color color, int drawLayer) {
    super(ComponentTag.SPRITE);
    this.color = color;
    this.drawLayer = drawLayer;
    this.useImage = false;
  }

  // Constructor for sprite sheet
  public SpriteComponent(SpriteSheet spriteSheet, int spriteCol, int spriteRow) {
    super(ComponentTag.SPRITE);
    this.spriteSheet = spriteSheet;
    this.spriteCol = spriteCol;
    this.spriteRow = spriteRow;
    this.drawLayer = 0;
    this.useImage = true;
    this.color = Color.WHITE; // Fallback color
  }

  public SpriteComponent(SpriteSheet spriteSheet, int spriteCol, int spriteRow, int drawLayer) {
    super(ComponentTag.SPRITE);
    this.spriteSheet = spriteSheet;
    this.spriteCol = spriteCol;
    this.spriteRow = spriteRow;
    this.drawLayer = drawLayer;
    this.useImage = true;
    this.color = Color.WHITE; // Fallback color
  }

  @Override
  public void draw(GraphicsContext g) {
    if (gameObject == null) return;

    TransformComponent transform = gameObject.getTransform();
    if (transform == null) return;

    Vec2d pos = transform.getPosition();
    Vec2d size = transform.getSize();

    // Save graphics state
    g.save();
    try {
      if (useImage && spriteSheet != null) {
        // Draw sprite from sprite sheet - NO BORDER
        int sourceX = spriteSheet.getSpriteX(spriteCol);
        int sourceY = spriteSheet.getSpriteY(spriteRow);
        int sourceWidth = spriteSheet.getSpriteWidth();
        int sourceHeight = spriteSheet.getSpriteHeight();

        g.drawImage(
            spriteSheet.getImage(),
            sourceX, sourceY, sourceWidth, sourceHeight,
            pos.x, pos.y, size.x, size.y
        );
      } else {
        // Draw colored rectangle
        g.setFill(color);
        g.setStroke(Color.BLACK);
        g.setLineWidth(2);

        g.fillRect(pos.x, pos.y, size.x, size.y);
        g.strokeRect(pos.x, pos.y, size.x, size.y);
      }

    } finally {
      g.restore();
    }
  }

  // Color methods (for rectangle mode)
  public Color getColor() { return color; }
  public void setColor(Color color) { this.color = color; }

  // Layer methods
  public int getDrawLayer() { return drawLayer; }
  public void setDrawLayer(int drawLayer) {
    this.drawLayer = drawLayer;
  }

  // Sprite sheet methods
  public void setSprite(int col, int row) {
    this.spriteCol = col;
    this.spriteRow = row;
  }

  public void setSpriteSheet(SpriteSheet spriteSheet, int col, int row) {
    this.spriteSheet = spriteSheet;
    this.spriteCol = col;
    this.spriteRow = row;
    this.useImage = true;
  }

  public boolean isUsingImage() { return useImage; }
  public void setUseImage(boolean useImage) { this.useImage = useImage; }

  public int getSpriteCol() { return spriteCol; }
  public int getSpriteRow() { return spriteRow; }
}