package engine.system;

import engine.GameObject;
import engine.support.Vec2d;
import javafx.scene.canvas.GraphicsContext;
import java.util.ArrayList;
import java.util.List;

/**
 * Base class for systems that manage collections of GameObjects.
 */
public abstract class System {
  protected List<GameObject> gameObjects;

  public System() {
    this.gameObjects = new ArrayList<>();
  }

  public void addGameObject(GameObject gameObject) {
    if (!gameObjects.contains(gameObject)) {
      gameObjects.add(gameObject);
    }
  }

  public void removeGameObject(GameObject gameObject) {
    gameObjects.remove(gameObject);
  }

  public List<GameObject> getGameObjects() {
    return new ArrayList<>(gameObjects);
  }

  public void tick(long deltaTime) {}

  public void lateTick() {}

  public void draw(GraphicsContext g) {}

  // Mouse event handling methods - override in subclasses as needed
  public void onMousePressed(Vec2d worldPos) {}
  public void onMouseDragged(Vec2d worldPos) {}
  public void onMouseReleased(Vec2d worldPos) {}
}