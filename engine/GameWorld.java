package engine;

import engine.system.System;
import engine.support.Vec2d;
import javafx.scene.canvas.GraphicsContext;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the game world containing all systems.
 */
public class GameWorld {
  private List<System> systems;

  public GameWorld() {
    this.systems = new ArrayList<>();
  }

  public void addSystem(System system) {
    systems.add(system);
  }

  public void removeSystem(System system) {
    systems.remove(system);
  }

  public List<System> getSystems() {
    return new ArrayList<>(systems);
  }

  public void tick(long deltaTime) {
    for (System system : systems) {
      system.tick(deltaTime);
    }
  }

  public void lateTick() {
    for (System system : systems) {
      system.lateTick();
    }
  }

  public void draw(GraphicsContext g) {
    for (System system : systems) {
      system.draw(g);
    }
  }

  // Mouse event handling - passes events to all systems
  public void onMousePressed(Vec2d worldPos) {
    for (System system : systems) {
      system.onMousePressed(worldPos);
    }
  }

  public void onMouseDragged(Vec2d worldPos) {
    for (System system : systems) {
      system.onMouseDragged(worldPos);
    }
  }

  public void onMouseReleased(Vec2d worldPos) {
    for (System system : systems) {
      system.onMouseReleased(worldPos);
    }
  }

}