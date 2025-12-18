package engine.ui;

import engine.support.Vec2d;
import engine.GameWorld;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;

/**
 * UI element that displays the game world from a different coordinate system.
 * Handles coordinate transformation between screen space and world space.
 */
public class UIViewport {
  private Vec2d position;      // Position in screen space
  private Vec2d size;          // Size of viewport in screen space
  private Vec2d worldCenter;   // What world coordinate is at the center
  private double zoom;         // Zoom level (1.0 = normal, 2.0 = 2x zoom)
  private GameWorld gameWorld;

  // Zoom constraints
  private static final double MIN_ZOOM = 0.5;
  private static final double MAX_ZOOM = 3.0;

  public UIViewport(Vec2d position, Vec2d size, GameWorld gameWorld) {
    this.position = position;
    this.size = size;
    this.gameWorld = gameWorld;
    this.worldCenter = new Vec2d(0, 0);
    this.zoom = 1.0;
  }

  // Convert world coordinates to screen coordinates
  public Vec2d worldToScreen(Vec2d worldPos) {
    Vec2d relative = worldPos.minus(worldCenter);
    Vec2d scaled = relative.smult(zoom);
    Vec2d centered = scaled.plus(size.smult(0.5));
    return centered.plus(position);
  }

  // Convert screen coordinates to world coordinates
  public Vec2d screenToWorld(Vec2d screenPos) {
    Vec2d relative = screenPos.minus(position);
    Vec2d centered = relative.minus(size.smult(0.5));
    Vec2d scaled = centered.smult(1.0 / zoom);
    return scaled.plus(worldCenter);
  }

  public void draw(GraphicsContext g) {
    // Save graphics state
    g.save();
    try {
      // Set up clipping rectangle for viewport
      g.beginPath();
      g.rect(position.x, position.y, size.x, size.y);
      g.clip();

      // Transform graphics context for world coordinate system
      g.translate(position.x + size.x / 2, position.y + size.y / 2);
      g.scale(zoom, zoom);
      g.translate(-worldCenter.x, -worldCenter.y);

      // Draw the game world
      gameWorld.draw(g);

    } finally {
      g.restore();
    }
  }

  // Mouse event handlers
  public void onMousePressed(MouseEvent e) {
    if (contains(new Vec2d(e.getX(), e.getY()))) {
      Vec2d worldPos = screenToWorld(new Vec2d(e.getX(), e.getY()));
      gameWorld.onMousePressed(worldPos);
    }
  }

  public void onMouseDragged(MouseEvent e) {
    Vec2d worldPos = screenToWorld(new Vec2d(e.getX(), e.getY()));
    gameWorld.onMouseDragged(worldPos);
  }

  public void onMouseReleased(MouseEvent e) {
    Vec2d worldPos = screenToWorld(new Vec2d(e.getX(), e.getY()));
    gameWorld.onMouseReleased(worldPos);
  }

  public void onScroll(ScrollEvent e) {
    if (contains(new Vec2d(e.getX(), e.getY()))) {
      double zoomDelta = e.getDeltaY() > 0 ? 0.1 : -0.1;
      zoomAt(new Vec2d(e.getX(), e.getY()), zoomDelta);
    }
  }

  // Viewport controls
  public void pan(Vec2d delta) {
    worldCenter = worldCenter.plus(delta.smult(1.0 / zoom));
  }

  public void setZoom(double newZoom) {
    zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, newZoom)); // Clamp zoom
  }

  public void zoomAt(Vec2d screenPoint, double zoomDelta) {
    Vec2d worldPoint = screenToWorld(screenPoint);
    double newZoom = zoom + zoomDelta;
    newZoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, newZoom));

    setZoom(newZoom);

    // Keep the world point under the same screen position
    Vec2d newScreenPoint = worldToScreen(worldPoint);
    Vec2d correction = screenPoint.minus(newScreenPoint);
    pan(correction.smult(-1.0 / zoom));
  }

  // Getters and setters
  public Vec2d getPosition() { return position; }
  public void setPosition(Vec2d position) { this.position = position; }

  public Vec2d getSize() { return size; }
  public void setSize(Vec2d size) { this.size = size; }

  public Vec2d getWorldCenter() { return worldCenter; }
  public void setWorldCenter(Vec2d worldCenter) { this.worldCenter = worldCenter; }

  public double getZoom() { return zoom; }

  public GameWorld getGameWorld() { return gameWorld; }

  public boolean contains(Vec2d screenPoint) {
    return screenPoint.x >= position.x && screenPoint.x <= position.x + size.x &&
        screenPoint.y >= position.y && screenPoint.y <= position.y + size.y;
  }
}