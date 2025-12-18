package engine.system;

import engine.GameObject;
import javafx.scene.canvas.GraphicsContext;

/**
 * Centralized TICKING system that handles ticking of ALL GameObjects and their components.
 */
public class TickSystem extends System {

  public TickSystem() {
    super();
  }

  @Override
  public void tick(long deltaTime) {
    for (GameObject gameObject : gameObjects) {
      gameObject.tick(deltaTime);
    }
  }

  @Override
  public void lateTick() {
    for (GameObject gameObject : gameObjects) {
      gameObject.lateTick();
    }
  }

  @Override
  public void draw(GraphicsContext g) {
    // TickSystem does not handle drawing
  }

  @Override
  public String toString() {
    return "TickSystem{objects=" + gameObjects.size() + "}";
  }
}