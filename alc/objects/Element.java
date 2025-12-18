package alc.objects;
import alc.AlchemyManager;
import alc.ElementType;
import engine.GameObject;
import engine.SpriteSheet;
import engine.collision.AAB;
import engine.collision.Circle;
import engine.collision.CollisionInfo;
import engine.collision.Shape;
import engine.component.CollisionComponent;
import engine.component.DraggableComponent;
import engine.component.SpriteComponent;
import engine.component.TransformComponent;
import engine.support.Vec2d;

/**
 * Represents an element in the Alchemy game world.
 * Uses ElementType enum to determine properties including collision shape.
 */
public class Element extends GameObject {

  private ElementType elementType;
  private AlchemyManager alchemyManager;

  public Element(ElementType elementType, Vec2d position, SpriteSheet spriteSheet) {
    super(elementType.getDisplayName());
    this.elementType = elementType;
    this.alchemyManager = null; // Set later via setAlchemyManager

    // Set up transform
    TransformComponent transform = getTransform();
    transform.setPosition(position);
    transform.setSize(new Vec2d(60, 60)); // Element size

    // Add sprite (either image or colored rectangle)
    if (spriteSheet != null) {
      SpriteComponent sprite = new SpriteComponent(
          spriteSheet,
          elementType.getDefaultSpriteCol(),
          elementType.getDefaultSpriteRow(),
          10
      );
      addComponent(sprite);
    } else {
      // Fallback to colored rectangle if no sprite sheet
      SpriteComponent sprite = new SpriteComponent(elementType.getColor(), 10);
      addComponent(sprite);
    }

    // Add collision component with custom behavior
    Shape collisionShape = createCollisionShape(position);
    CollisionComponent collision = new ElementCollision(collisionShape, 0, false);
    addComponent(collision);

    // Add draggable component
    DraggableComponent draggable = new DraggableComponent();
    addComponent(draggable);

    // Add tag to identify as Element
    addTag("Element");
  }

  /**
   * Create the appropriate collision shape based on the element type
   */
  private Shape createCollisionShape(Vec2d position) {
    Vec2d center = position.plus(new Vec2d(30, 30)); // Center of 60x60 element

    if (elementType.isCircle()) {
      // Create circle shape (radius = 30 to match 60x60 size)
      return new Circle(center, 30);
    } else {
      // Create AAB shape (60x60)
      return new AAB(position, new Vec2d(60, 60));
    }
  }

  // Convenience constructor for backward compatibility (uses null sprite sheet)
  public Element(ElementType elementType, Vec2d position) {
    this(elementType, position, null);
  }

  public ElementType getElementType() {
    return elementType;
  }

  /**
   * Set the alchemy manager for this element
   */
  public void setAlchemyManager(AlchemyManager manager) {
    this.alchemyManager = manager;
  }

  /**
   * Create a copy of this element at a new position
   */
  public Element createCopy(Vec2d newPosition) {
    return new Element(elementType, newPosition);
  }

  /**
   * Custom collision handler with CollisionInfo
   * Records collisions while dragging - actual combination happens on mouse release
   */
  public void onElementCollision(CollisionInfo info) {
    // Only process collisions with other Elements (check using tag)
    GameObject other = info.getOther();
    if (other.hasTag("Element") && alchemyManager != null) {
      // We know it's an Element because it has the tag
      Element otherElement = (Element) other;

      // Record this collision for processing on mouse release
      alchemyManager.recordCollision(this, otherElement);

      System.out.println("Elements touching: " + this.elementType.getDisplayName() +
          " + " + otherElement.getElementType().getDisplayName());
    }
  }

  /**
   * Custom collision exit handler
   */
  public void onElementCollisionExit(CollisionInfo info) {
    // Optional: handle collision exit if needed
  }

  /**
   * Inner class: Custom CollisionComponent that forwards to Element methods
   */
  private class ElementCollision extends CollisionComponent {
    public ElementCollision(Shape shape, int layer, boolean isStatic) {
      super(shape, layer, isStatic);
    }

    @Override
    public void onCollision(CollisionInfo info) {
      onElementCollision(info);
    }

    @Override
    public void onCollisionExit(CollisionInfo info) {
      onElementCollisionExit(info);
    }
  }
}