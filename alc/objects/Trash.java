package alc.objects;
import alc.AlchemyManager;
import engine.GameObject;
import engine.SpriteSheet;
import engine.collision.AAB;
import engine.collision.CollisionInfo;
import engine.collision.Shape;
import engine.component.CollisionComponent;
import engine.component.SpriteComponent;
import engine.component.TransformComponent;
import engine.support.Vec2d;
import engine.ui.UIViewport;
import javafx.scene.paint.Color;

/**
 * Trash bin object that deletes elements when they collide with it on mouse release.
 * Static object on layer 10 that stays fixed on screen regardless of panning/zooming.
 */
public class Trash extends GameObject {

  private AlchemyManager alchemyManager;
  private UIViewport viewport;
  private Vec2d screenOffset; // Offset from screen corner

  public Trash(Vec2d screenOffset, Vec2d size, SpriteSheet trashSprite, UIViewport viewport) {
    super("Trash");
    this.alchemyManager = null;
    this.viewport = viewport;
    this.screenOffset = screenOffset;

    // Set draw layer to 0
    setDrawLayer(0);

    // Set up transform
    TransformComponent transform = getTransform();
    transform.setPosition(new Vec2d(0, 0)); // Will be updated in tick
    transform.setSize(size);

    // Add sprite - either from sprite sheet or fallback to colored rectangle
    if (trashSprite != null) {
      SpriteComponent sprite = new SpriteComponent(trashSprite, 0, 0, 10);
      addComponent(sprite);
    } else {
      // Fallback to red colored rectangle if sprite not available
      SpriteComponent sprite = new SpriteComponent(Color.DARKRED, 10);
      addComponent(sprite);
    }

    // Add collision component - static AAB on layer 0
    Shape collisionShape = new AAB(new Vec2d(0, 0), size);
    CollisionComponent collision = new TrashCollision(collisionShape, 0, true); // static = true
    addComponent(collision);
  }

  @Override
  public void tick(long deltaTime) {
    super.tick(deltaTime);

    // Update position to stay fixed on screen
    updatePositionForViewport();
  }

  /**
   * Update the trash bin's world position to counteract viewport pan
   */
  private void updatePositionForViewport() {
    if (viewport == null) return;

    TransformComponent transform = getTransform();
    if (transform == null) return;

    // Convert screen position to world position
    Vec2d screenPos = viewport.getPosition().plus(viewport.getSize()).minus(screenOffset);
    Vec2d worldPos = viewport.screenToWorld(screenPos);

    // Adjust for the trash bin's size so it stays in the corner
    Vec2d adjustedPos = worldPos.minus(transform.getSize());

    transform.setPosition(adjustedPos);
  }

  /**
   * Set the alchemy manager for this trash bin
   */
  public void setAlchemyManager(AlchemyManager manager) {
    this.alchemyManager = manager;
  }

  /**
   * Handle collision with elements - mark them for deletion
   */
  public void onTrashCollision(CollisionInfo info) {
    GameObject other = info.getOther();

    // Only delete Elements, not other objects (check using tag)
    if (other.hasTag("Element") && alchemyManager != null) {
      Element element = (Element) other;

      // Record this element for deletion on mouse release
      alchemyManager.recordTrashCollision(element);

      System.out.println("Element " + element.getName() + " entered trash bin");
    }
  }

  /**
   * Inner class: Custom CollisionComponent for Trash
   */
  private class TrashCollision extends CollisionComponent {
    public TrashCollision(Shape shape, int layer, boolean isStatic) {
      super(shape, layer, isStatic);
    }

    @Override
    public void onCollision(CollisionInfo info) {
      onTrashCollision(info);
    }

    @Override
    public void onCollisionExit(CollisionInfo info) {
      // future implementation
    }
  }
}