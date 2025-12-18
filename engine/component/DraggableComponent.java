package engine.component;

import engine.support.Vec2d;

/**
 * Component that makes a GameObject draggable.
 * Elements that are dragged move to front and stay there.
 */
public class DraggableComponent extends Component {
  private boolean isDragging;
  private Vec2d dragOffset;
  private static int nextDrawLayer = 20; // Counter for assigning layers

  public DraggableComponent() {
    super(ComponentTag.DRAGGABLE);
    this.isDragging = false;
    this.dragOffset = new Vec2d(0, 0);
  }

  public void startDragging(Vec2d clickPosition) {
    if (gameObject == null) return;

    TransformComponent transform = gameObject.getTransform();
    if (transform != null) {
      isDragging = true;
      dragOffset = clickPosition.minus(transform.getPosition());

      // Move to front by assigning a new higher layer to the GameObject
      gameObject.setDrawLayer(nextDrawLayer++);
    }
  }

  public void updateDrag(Vec2d mousePosition) {
    if (isDragging && gameObject != null) {
      TransformComponent transform = gameObject.getTransform();
      if (transform != null) {
        Vec2d newPosition = mousePosition.minus(dragOffset);
        transform.setPosition(newPosition);
      }
    }
  }

  public void stopDragging() {
    isDragging = false;
    dragOffset = new Vec2d(0, 0);
    // Don't change layer - element stays at front
  }

  public boolean isDragging() { return isDragging; }
}