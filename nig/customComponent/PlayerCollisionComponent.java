package nig.customComponent;

import engine.collision.CollisionInfo;
import engine.collision.Shape;
import engine.component.CollisionComponent;
import engine.component.ComponentTag;
import engine.component.HealthComponent;
import java.util.HashMap;
import java.util.Map;

public class PlayerCollisionComponent extends CollisionComponent {
  private Runnable onPlayerDeath;
  private Runnable onDoorCollision;

  public PlayerCollisionComponent(Shape shape, int layer, boolean isStatic) {
    super(shape, layer, isStatic);
    this.onPlayerDeath = null;
    this.onDoorCollision = null;
  }

  /**
   * Set callback to be called when player dies (to water or damage)
   */
  public void setOnPlayerDeath(Runnable callback) {
    this.onPlayerDeath = callback;
  }

  /**
   * Set callback to be called when player collides with a door
   */
  public void setOnDoorCollision(Runnable callback) {
    this.onDoorCollision = callback;
  }

  @Override
  public void onCollision(CollisionInfo info) {
    // might use in future
    super.onCollision(info);

    // Check if player collided with a door
    if (info.getOther().hasTag("Door")) {
      if (onDoorCollision != null) {
        onDoorCollision.run();
      }
    }
  }

  @Override
  public void onCollisionExit(CollisionInfo info) {
    // might use in future
  }
}