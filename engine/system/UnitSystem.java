package engine.system;

import javafx.scene.canvas.GraphicsContext;
import engine.GameObject;
import engine.component.ComponentTag;
import engine.component.DraggableComponent;
import engine.component.SpriteComponent;
import engine.component.TransformComponent;
import engine.support.Vec2d;
import java.util.ArrayList;
import java.util.List;
// NO LONGER USED
/**
 * System that manages game units (draggable entities in the world).
 * Handles interactions like clicking and dragging.
 */
public class UnitSystem extends System {

  private GameObject currentlyDragging;
  private GraphicsSystem graphicsSystem; // Reference to notify about layer changes

  public UnitSystem() {
    super();
    this.currentlyDragging = null;
  }

  /**
   * Set the graphics system reference for layer updates
   */
  public void setGraphicsSystem(GraphicsSystem graphicsSystem) {
    this.graphicsSystem = graphicsSystem;
  }

  /**
   * Handle mouse press in world coordinates
   */
  public void onMousePressed(Vec2d worldPos) {
    // Sort objects by layer (highest first) to check front objects first
    List<GameObject> sortedObjects = new ArrayList<>(gameObjects);
    sortedObjects.sort((a, b) -> Integer.compare(b.getDrawLayer(), a.getDrawLayer()));

    for (GameObject obj : sortedObjects) {
      TransformComponent transform = obj.getTransform();
      DraggableComponent draggable = (DraggableComponent) obj.getComponent(ComponentTag.DRAGGABLE);

      if (transform != null && draggable != null) {
        if (transform.contains(worldPos)) {
          // Get old layer BEFORE dragging starts
          int oldLayer = obj.getDrawLayer();

          // Start dragging (this changes the GameObject's layer)
          draggable.startDragging(worldPos);

          // Get new layer AFTER dragging starts
          int newLayer = obj.getDrawLayer();

          // Notify graphics system about layer change
          if (graphicsSystem != null && oldLayer != newLayer) {
            graphicsSystem.moveToLayer(obj, oldLayer, newLayer);
          }

          currentlyDragging = obj;
          return; // Only one unit can be dragged at a time
        }
      }
    }
  }

  /**
   * Handle mouse drag in world coordinates
   */
  public void onMouseDragged(Vec2d worldPos) {
    if (currentlyDragging != null) {
      DraggableComponent draggable = (DraggableComponent) currentlyDragging.getComponent(ComponentTag.DRAGGABLE);
      if (draggable != null) {
        draggable.updateDrag(worldPos);
      }
    }
  }

  /**
   * Handle mouse release
   */
  public void onMouseReleased(Vec2d worldPos) {
    if (currentlyDragging != null) {
      DraggableComponent draggable = (DraggableComponent) currentlyDragging.getComponent(ComponentTag.DRAGGABLE);

      if (draggable != null) {
        draggable.stopDragging();
      }

      currentlyDragging = null;
    }
  }

  /**
   * Add a unit GameObject to this system
   */
  @Override
  public void addGameObject(GameObject gameObject) {
    // Only add if it has the required components (Transform is guaranteed, check for Draggable)
    if (gameObject.hasComponent(ComponentTag.DRAGGABLE)) {
      super.addGameObject(gameObject);
    }
  }

  /**
   * Get the currently dragging unit
   */
  public GameObject getCurrentlyDragging() {
    return currentlyDragging;
  }

  /**
   * Check if any unit is currently being dragged
   */
  public boolean isDragging() {
    return currentlyDragging != null;
  }

  @Override
  public void draw(GraphicsContext g) {
    // Do nothing - let GraphicsSystem handle all drawing
  }
}