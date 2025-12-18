package alc;

import alc.objects.Element;
import engine.GameObject;
import engine.SpriteSheet;
import engine.support.Vec2d;
import engine.system.CollisionSystem;
import engine.system.GraphicsSystem;
import engine.system.UnitSystem;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Manages alchemy combinations and element creation/deletion.
 * Handles the logic for combining elements to create new ones.
 */
public class AlchemyManager {

  private GraphicsSystem graphicsSystem;
  private UnitSystem unitSystem;
  private CollisionSystem collisionSystem;
  private Map<ElementType, SpriteSheet> elementSprites;
  private GameScreen gameScreen;

  // Track pending combinations (elements that collided while being dragged)
  private Map<Element, Element> pendingCombinations;

  // Track elements that collided with trash
  private Set<Element> pendingTrashDeletions;

  public AlchemyManager(GameScreen gameScreen,
      GraphicsSystem graphicsSystem,
      UnitSystem unitSystem,
      CollisionSystem collisionSystem,
      Map<ElementType, SpriteSheet> elementSprites) {
    this.gameScreen = gameScreen;
    this.graphicsSystem = graphicsSystem;
    this.unitSystem = unitSystem;
    this.collisionSystem = collisionSystem;
    this.elementSprites = elementSprites;
    this.pendingCombinations = new HashMap<>();
    this.pendingTrashDeletions = new HashSet<>();
  }

  /**
   * Record a collision between two elements while dragging
   */
  public void recordCollision(Element elementA, Element elementB) {
    // Only record if not already recorded
    if (!pendingCombinations.containsKey(elementA) &&
        !pendingCombinations.containsKey(elementB)) {
      pendingCombinations.put(elementA, elementB);
    }
  }

  /**
   * Record an element that collided with trash
   */
  public void recordTrashCollision(Element element) {
    pendingTrashDeletions.add(element);
  }

  /**
   * Process all pending combinations when mouse is released
   */
  public void processPendingCombinations() {
    // First, delete any elements that were in the trash
    processTrashDeletions();

    if (pendingCombinations.isEmpty()) {
      return;
    }

    // Process each combination
    for (Map.Entry<Element, Element> entry : pendingCombinations.entrySet()) {
      Element elementA = entry.getKey();
      Element elementB = entry.getValue();

      // Check if both elements still exist (weren't deleted by trash or another combination)
      if (stillExists(elementA) && stillExists(elementB)) {
        attemptCombination(elementA, elementB);
      }
    }

    // Clear pending combinations
    pendingCombinations.clear();
  }

  /**
   * Delete all elements that collided with trash
   */
  private void processTrashDeletions() {
    for (Element element : pendingTrashDeletions) {
      if (stillExists(element)) {
        deleteElement(element);
        System.out.println("Deleted " + element.getName() + " (trashed)");
      }
    }
    pendingTrashDeletions.clear();
  }

  /**
   * Check if an element still exists in the game world
   */
  private boolean stillExists(Element element) {
    return graphicsSystem.getGameObjects().contains(element);
  }

  /**
   * Attempt to combine two elements
   */
  private void attemptCombination(Element elementA, Element elementB) {
    ElementType typeA = elementA.getElementType();
    ElementType typeB = elementB.getElementType();

    ElementType result = getCombinationResult(typeA, typeB);

    if (result != null) {
      // Calculate position for new element (midpoint between the two)
      Vec2d posA = elementA.getTransform().getPosition();
      Vec2d posB = elementB.getTransform().getPosition();
      Vec2d newPosition = posA.plus(posB).smult(0.5);

      // Get the highest layer from the two original elements
      int layerA = elementA.getDrawLayer();
      int layerB = elementB.getDrawLayer();
      int maxLayer = Math.max(layerA, layerB);

      // Create new element
      Element newElement = createNewElement(result, newPosition);

      // Set the new element's layer to the highest of the originals
      newElement.setDrawLayer(maxLayer);

      // Update graphics system layer map for the new element
      graphicsSystem.moveToLayer(newElement, 10, maxLayer); // Move from default layer 10 to maxLayer

      // Delete both original elements
      deleteElement(elementA);
      deleteElement(elementB);

      // Unlock the new element if it was locked
      gameScreen.unlockElement(result);

      System.out.println("Created " + result.getDisplayName() + " from " +
          typeA.getDisplayName() + " + " + typeB.getDisplayName() +
          " at layer " + maxLayer);
    }
  }

  /**
   * Result of combining two element types
   */
  private ElementType getCombinationResult(ElementType typeA, ElementType typeB) {
    // Water + Fire = Cat
    if ((typeA == ElementType.WATER && typeB == ElementType.FIRE) ||
        (typeA == ElementType.FIRE && typeB == ElementType.WATER)) {
      return ElementType.CAT;
    }

    // Earth + Air = Dog
    if ((typeA == ElementType.EARTH && typeB == ElementType.AIR) ||
        (typeA == ElementType.AIR && typeB == ElementType.EARTH)) {
      return ElementType.DOG;
    }

    // Cat + Dog = Bunny
    if ((typeA == ElementType.CAT && typeB == ElementType.DOG) ||
        (typeA == ElementType.DOG && typeB == ElementType.CAT)) {
      return ElementType.BUNNY;
    }

    return null; // No combination exists
  }

  private Element createNewElement(ElementType type, Vec2d position) {
    SpriteSheet spriteSheet = elementSprites.get(type);
    Element newElement = new Element(type, position, spriteSheet);
    newElement.setAlchemyManager(this);

    // Add to all systems
    graphicsSystem.addGameObject(newElement);
    unitSystem.addGameObject(newElement);
    collisionSystem.addGameObject(newElement);

    return newElement;
  }

  private void deleteElement(Element element) {
    graphicsSystem.removeGameObject(element);
    unitSystem.removeGameObject(element);
    collisionSystem.removeGameObject(element);
  }

  public void clearPendingCombinations() {
    pendingCombinations.clear();
    pendingTrashDeletions.clear();
  }
}