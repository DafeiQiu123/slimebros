package alc;

import javafx.scene.paint.Color;

/**
 * Enum representing all element types in the game.
 * Each element has its own sprite sheet image with specific grid dimensions.
 */
public enum ElementType {
  WATER("Water", Color.BLUE, "resource/water.png", 3, 3, 1, 1, true, "AAB"),
  FIRE("Fire", Color.RED, "resource/fire.png", 3, 3, 0, 0, true, "AAB"),
  EARTH("Earth", Color.SADDLEBROWN, "resource/earth.png", 3, 3, 0, 0, true, "Circle"),
  AIR("Air", Color.LIGHTGRAY, "resource/air.png", 3, 4, 0, 0, true, "AAB"),

  CAT("Cat", Color.GREEN, "resource/cat.png", 8, 1, 0, 0, false, "AAB"),
  DOG("Dog", Color.YELLOW, "resource/dog.png", 4, 1, 0, 0, false, "AAB"),
  BUNNY("Bunny", Color.PURPLE, "resource/bunny.png", 4, 6, 0, 0, false, "AAB");

  private final String displayName;
  private final Color color;
  private final String imagePath;
  private final int spriteSheetCols;
  private final int spriteSheetRows;
  private final int defaultSpriteCol;
  private final int defaultSpriteRow;
  private final boolean starterElement; // True if shown in menu at start
  private final String shape; // "Circle" or "AAB"

  ElementType(String displayName, Color color, String imagePath,
      int spriteSheetCols, int spriteSheetRows,
      int defaultSpriteCol, int defaultSpriteRow,
      boolean starterElement, String shape) {
    this.displayName = displayName;
    this.color = color;
    this.imagePath = imagePath;
    this.spriteSheetCols = spriteSheetCols;
    this.spriteSheetRows = spriteSheetRows;
    this.defaultSpriteCol = defaultSpriteCol;
    this.defaultSpriteRow = defaultSpriteRow;
    this.starterElement = starterElement;
    this.shape = shape;
  }

  public String getDisplayName() {
    return displayName;
  }

  public Color getColor() {
    return color;
  }

  public String getImagePath() {
    return imagePath;
  }

  public int getSpriteSheetCols() {
    return spriteSheetCols;
  }

  public int getSpriteSheetRows() {
    return spriteSheetRows;
  }

  public int getDefaultSpriteCol() {
    return defaultSpriteCol;
  }

  public int getDefaultSpriteRow() {
    return defaultSpriteRow;
  }

  public boolean isStarterElement() {
    return starterElement;
  }

  public String getShape() {
    return shape;
  }

  public boolean isCircle() {
    return "Circle".equals(shape);
  }

  public boolean isAAB() {
    return "AAB".equals(shape);
  }
}