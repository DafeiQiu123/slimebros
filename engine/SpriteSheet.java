package engine;

import javafx.scene.image.Image;

/**
 * Represents a sprite sheet that can be divided into individual sprites.
 * Treats the sprite sheet like a 2D grid.
 */
public class SpriteSheet {
  private Image image;
  private int spriteWidth;
  private int spriteHeight;
  private int columns;
  private int rows;

  /**
   * Create a sprite sheet from an image file
   */
  public SpriteSheet(String imagePath, int columns, int rows) {
    this.image = new Image(imagePath);
    this.columns = columns;
    this.rows = rows;

    // Calculate individual sprite dimensions
    this.spriteWidth = (int) (image.getWidth() / columns);
    this.spriteHeight = (int) (image.getHeight() / rows);
  }

  public int getSpriteX(int col) {
    return col * spriteWidth;
  }

  public int getSpriteY(int row) {
    return row * spriteHeight;
  }

  // Getters
  public Image getImage() { return image; }
  public int getSpriteWidth() { return spriteWidth; }
  public int getSpriteHeight() { return spriteHeight; }
  public int getColumns() { return columns; }
  public int getRows() { return rows; }
}