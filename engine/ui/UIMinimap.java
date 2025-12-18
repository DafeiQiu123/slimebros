package engine.ui;

import engine.GameObject;
import engine.support.Vec2d;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simple minimap UI element that shows the game world from above.
 * Displays tiles, player, and enemies as colored rectangles.
 */
public class UIMinimap extends UIElement {

  private int[][] map;
  private int tileSize;
  private GameObject player;

  private GameObject player2;

  // Tile colors
  private Map<Integer, Color> tileColors;

  // Entity colors
  private Color playerColor;

  private Color playerColor2;
  private Color backgroundColor;

  // Scale factor (how much to shrink the world)
  private double scale;

  public UIMinimap(Vec2d position, Vec2d size, int[][] map, int tileSize) {
    super(position, size);
    this.map = map;
    this.tileSize = tileSize;
    this.scale = 1.0;
    this.playerColor = Color.GREEN;
    this.playerColor2 = Color.RED;
    this.backgroundColor = new Color(0, 0, 0, 0.5); // Semi-transparent black
    this.strokeColor = Color.WHITE;
    this.strokeWidth = 2;

    // Initialize tile colors
    initializeTileColors();

    // Calculate scale to fit map in minimap size
    calculateScale();
  }

  private void initializeTileColors() {
    tileColors = new HashMap<>();
    tileColors.put(0, new Color(0.3, 0.3, 0.3, 1.0)); // Rock - Dark gray
    tileColors.put(1, new Color(0.9, 0.8, 0.6, 1.0)); // Sand - Tan
    tileColors.put(2, new Color(0.2, 0.4, 0.8, 1.0)); // Water - Blue
    tileColors.put(3, new Color(0.9, 0.8, 0.6, 1.0)); // Sand + Enemy - Tan
    tileColors.put(4, new Color(0.3, 0.4, 0.3, 1.0)); // Grass - Green
  }

  private void calculateScale() {
    if (map == null || map.length == 0) return;

    int mapWidth = map[0].length * tileSize;
    int mapHeight = map.length * tileSize;

    double scaleX = (size.x - 10) / mapWidth;  // 5px margin on each side
    double scaleY = (size.y - 10) / mapHeight;

    scale = Math.min(scaleX, scaleY);
  }

  @Override
  protected void drawElement(GraphicsContext g) {
    // Draw background
    g.setFill(backgroundColor);
    g.fillRect(0, 0, size.x, size.y);

    // Draw map tiles
    if (map != null) {
      drawMap(g);
    }

    // Draw player (on top)
    if (player != null) {
      drawEntity(g, player, playerColor, 4);
    }

    if (player2 != null) {
      drawEntity(g, player2, playerColor2, 4);
    }

    // Draw border
    g.setStroke(strokeColor);
    g.setLineWidth(strokeWidth);
    g.strokeRect(0, 0, size.x, size.y);
  }

  private void drawMap(GraphicsContext g) {
    double offsetX = 5; // Center the map with margin
    double offsetY = 5;

    for (int row = 0; row < map.length; row++) {
      for (int col = 0; col < map[row].length; col++) {
        int tileType = map[row][col];
        Color color = tileColors.getOrDefault(tileType, Color.GRAY);

        double x = offsetX + col * tileSize * scale;
        double y = offsetY + row * tileSize * scale;
        double w = tileSize * scale;
        double h = tileSize * scale;

        g.setFill(color);
        g.fillRect(x, y, w, h);
      }
    }
  }

  private void drawEntity(GraphicsContext g, GameObject entity, Color color, double radius) {
    engine.component.TransformComponent transform = entity.getTransform();
    if (transform == null) return;

    Vec2d entityPos = transform.getPosition();
    Vec2d entitySize = transform.getSize();
    Vec2d entityCenter = entityPos.plus(entitySize.smult(0.5));

    // Convert world position to minimap position
    double minimapX = 5 + entityCenter.x * scale;
    double minimapY = 5 + entityCenter.y * scale;

    // Draw entity as a circle
    g.setFill(color);
    g.fillOval(minimapX - radius, minimapY - radius, radius * 2, radius * 2);

    // Draw outline for visibility
    g.setStroke(Color.WHITE);
    g.setLineWidth(1);
    g.strokeOval(minimapX - radius, minimapY - radius, radius * 2, radius * 2);
  }

  // Setters
  public void setPlayer(GameObject player) {
    this.player = player;
  }
  public void setPlayer2(GameObject player2) {this.player2 = player2;}


  public void setPlayerColor(Color color) {
    this.playerColor = color;
  }

  public void setTileColor(int tileType, Color color) {
    tileColors.put(tileType, color);
  }

  public void setBackgroundColor(Color color) {
    this.backgroundColor = color;
  }
}
