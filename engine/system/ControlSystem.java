package engine.system;

import engine.GameObject;
import engine.component.ComponentTag;
import engine.component.ControlComponent;
import engine.component.PhysicsControlComponent;
import engine.support.Vec2d;
import javafx.scene.input.KeyEvent;

/**
 * System that manages keyboard and mouse-controlled GameObjects.
 */
public class ControlSystem extends System {

  public ControlSystem() {
    super();
  }

  @Override
  public void addGameObject(GameObject gameObject) {
    if (gameObject.hasComponent(ComponentTag.CONTROL) ||
        gameObject.hasComponent(ComponentTag.PHYSICSCONTROL)) {
      super.addGameObject(gameObject);
    }
  }

  public void onKeyPressed(KeyEvent e) {
    String keyCode = e.getCode().toString();

    for (GameObject obj : gameObjects) {
      ControlComponent control = (ControlComponent) obj.getComponent(ComponentTag.CONTROL);
      if (control != null) {
        control.onKeyPressed(keyCode);
      }
    }

    for (GameObject obj : gameObjects) {
      PhysicsControlComponent control = (PhysicsControlComponent) obj.getComponent(ComponentTag.PHYSICSCONTROL);
      if (control != null) {
        control.onKeyPressed(keyCode);
      }
    }
  }

  public void onKeyReleased(KeyEvent e) {
    String keyCode = e.getCode().toString();

    for (GameObject obj : gameObjects) {
      ControlComponent control = (ControlComponent) obj.getComponent(ComponentTag.CONTROL);
      if (control != null) {
        control.onKeyReleased(keyCode);
      }
    }

    for (GameObject obj : gameObjects) {
      PhysicsControlComponent control = (PhysicsControlComponent) obj.getComponent(ComponentTag.PHYSICSCONTROL);
      if (control != null) {
        control.onKeyReleased(keyCode);
      }
    }
  }

  /**
   * Handle mouse press with world coordinates
   */
  public void onMousePressed(Vec2d worldPos) {
//    for (GameObject obj : gameObjects) {
//      PhysicsControlComponent control = (PhysicsControlComponent) obj.getComponent(ComponentTag.PHYSICSCONTROL);
//      if (control != null) {
//        control.onMousePressed(worldPos);
//      }
//    }
  }

  /**
   * Handle mouse release with world coordinates
   */
  public void onMouseReleased(Vec2d worldPos) {
//    for (GameObject obj : gameObjects) {
//      PhysicsControlComponent control = (PhysicsControlComponent) obj.getComponent(ComponentTag.PHYSICSCONTROL);
//      if (control != null) {
//        control.onMouseReleased(worldPos);
//      }
//    }
  }

  /**
   * Handle mouse move with world coordinates
   */
  public void onMouseMoved(Vec2d worldPos) {
//    for (GameObject obj : gameObjects) {
//      PhysicsControlComponent control = (PhysicsControlComponent) obj.getComponent(ComponentTag.PHYSICSCONTROL);
//      if (control != null) {
//        control.onMouseMoved(worldPos);
//      }
//    }
  }
}