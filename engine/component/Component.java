package engine.component;

import engine.GameObject;
import javafx.scene.canvas.GraphicsContext;

/**
 * Base class for all components that can be attached to GameObjects.
 * Components are sorted by priority for update order.
 */
public abstract class Component {
  protected GameObject gameObject;
  protected ComponentTag tag;

  public Component(ComponentTag tag) {
    this.tag = tag;
  }

  public void setGameObject(GameObject gameObject) {
    this.gameObject = gameObject;
  }

  public GameObject getGameObject() {
    return gameObject;
  }

  public ComponentTag getTag() {
    return tag;
  }

  /**
   * Get the update priority of this component.
   * Lower values are updated first.
   */
  public int getPriority() {
    return tag.getPriority();
  }

  // Override these methods as needed
  public void tick(long deltaTime) {}
  public void lateTick() {}
  public void draw(GraphicsContext g) {}

  @Override
  public boolean equals(Object obj) {
    if (this == obj) return true;
    if (obj == null || getClass() != obj.getClass()) return false;
    Component component = (Component) obj;
    return tag == component.tag;
  }

  @Override
  public int hashCode() {
    return tag.hashCode();
  }
}