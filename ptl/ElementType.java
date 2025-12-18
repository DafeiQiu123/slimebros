package ptl;

import javafx.scene.paint.Color;

/**
 * Enum representing all game object types in the Wiz game.
 * Contains complete configuration for creating GameObjects - no separate classes needed.
 */
public enum ElementType {
  PLAYER("Player", Color.GREEN, true, true, false, true, false, "Circle", 2,
      "resource/slime.png", 6, 9, 0, 0, 54, 80, 5),

  PLAYER2("Player2", Color.RED, true, true, false, true, false, "Circle", 2,
      "resource/slime2.png", 6, 9, 0, 0, 100, 80, 5),
  MOVABLE("Movable", Color.BLUE, true, false, true, false, false, "AAB", 1,
      "resource/grassTile.png", 1, 1, 0, 0, 0, 0, 0),

  ROCK("RockTile", Color.GRAY, true, false, true, false, true, "AAB", 1,
      "resource/rockTile.png", 1, 1, 0, 0, 0, 0, 0),

  SAND("SandTile", Color.ORANGE, false, false, true, false, true, "AAB", 0,
      "resource/sandTile.png", 1, 1, 0, 0, 0, 0, 0),

  DOOR("Door", Color.GREEN, true, false, true, false, true, "AAB", 1,
      "resource/greenDoor.png", 2, 1, 0, 0, 0, 0, 0),
  DOORRED("DoorRed", Color.RED, true, false, true, false, true, "AAB", 1,
      "resource/redDoor.png", 2, 1, 0, 0, 0, 0, 0),

  PORTALGREEN("PortalGreen", Color.GREEN, true, false, true, false, true, "AAB", 2,
      "resource/green_portal.png", 1, 1, 0, 0, 0, 0, 0),

  PORTALRED("PortalRed", Color.RED, true, false, true, false, true, "AAB", 2,
      "resource/red_portal.png", 1, 1, 0, 0, 0, 0, 0);
  // Display properties
  private final String displayName;
  private final Color color;

  // Component flags
  private final boolean hasCollisionComponent;
  private final boolean hasControlComponent;
  private final boolean hasSpriteComponent;      // Plain sprite (no animation)
  private final boolean hasAnimationComponent;   // Animated sprite

  // Collision properties
  private final boolean isStatic;
  private final String shape; // "Circle" or "AAB"

  // Rendering
  private final int layer;

  // Sprite properties
  private final String imagePath;
  private final int spriteSheetCols;
  private final int spriteSheetRows;
  private final int defaultSpriteCol;
  private final int defaultSpriteRow;

  // Animation properties
  private final long frameDuration; // milliseconds, 0 if not animated

  // Movement properties
  private final int movingSpeed; // pixels per second

  // Health properties
  private final int maxHealth; // 0 = no health component

  ElementType(String displayName, Color color,
      boolean hasCollisionComponent, boolean hasControlComponent,
      boolean hasSpriteComponent, boolean hasAnimationComponent,
      boolean isStatic, String shape, int layer,
      String imagePath, int spriteSheetCols, int spriteSheetRows,
      int defaultSpriteCol, int defaultSpriteRow, long frameDuration,
      int movingSpeed, int maxHealth) {
    this.displayName = displayName;
    this.color = color;
    this.hasCollisionComponent = hasCollisionComponent;
    this.hasControlComponent = hasControlComponent;
    this.hasSpriteComponent = hasSpriteComponent;
    this.hasAnimationComponent = hasAnimationComponent;
    this.isStatic = isStatic;
    this.shape = shape;
    this.layer = layer;
    this.imagePath = imagePath;
    this.spriteSheetCols = spriteSheetCols;
    this.spriteSheetRows = spriteSheetRows;
    this.defaultSpriteCol = defaultSpriteCol;
    this.defaultSpriteRow = defaultSpriteRow;
    this.frameDuration = frameDuration;
    this.movingSpeed = movingSpeed;
    this.maxHealth = maxHealth;
  }

  // Getters
  public String getDisplayName() { return displayName; }
  public Color getColor() { return color; }
  public boolean hasCollisionComponent() { return hasCollisionComponent; }
  public boolean hasControlComponent() { return hasControlComponent; }
  public boolean hasSpriteComponent() { return hasSpriteComponent; }
  public boolean hasAnimationComponent() { return hasAnimationComponent; }
  public boolean isStatic() { return isStatic; }
  public String getShape() { return shape; }
  public int getLayer() { return layer; }
  public String getImagePath() { return imagePath; }
  public int getSpriteSheetCols() { return spriteSheetCols; }
  public int getSpriteSheetRows() { return spriteSheetRows; }
  public int getDefaultSpriteCol() { return defaultSpriteCol; }
  public int getDefaultSpriteRow() { return defaultSpriteRow; }
  public long getFrameDuration() { return frameDuration; }
  public int getMovingSpeed() { return movingSpeed; }
  public int getMaxHealth() { return maxHealth; }

  public boolean hasHealthComponent() { return maxHealth > 0; }

  public boolean isCircle() {
    return "Circle".equals(shape);
  }

  public boolean isAAB() {
    return "AAB".equals(shape);
  }

  public boolean isPolygon() {return "Polygon".equals(shape);}
}