package engine.component;

import engine.support.Vec2d;

/**
 * Component that enables keyboard control for a GameObject.
 * Supports two control schemes: WASD (player 1) and Arrow Keys (player 2)
 */
public class ControlComponent extends Component {
  private double moveSpeed;

  // Current movement state
  private boolean movingUp;
  private boolean movingDown;
  private boolean movingLeft;
  private boolean movingRight;

  // Control scheme: false = WASD (player 1), true = Arrow Keys (player 2)
  private boolean useArrowKeys;

  public ControlComponent() {
    super(ComponentTag.CONTROL);
    this.moveSpeed = 20.0;
    this.movingUp = false;
    this.movingDown = false;
    this.movingLeft = false;
    this.movingRight = false;
    this.useArrowKeys = false;
  }

  public ControlComponent(double moveSpeed) {
    super(ComponentTag.CONTROL);
    this.moveSpeed = moveSpeed;
    this.movingUp = false;
    this.movingDown = false;
    this.movingLeft = false;
    this.movingRight = false;
    this.useArrowKeys = false;
  }

  public ControlComponent(double moveSpeed, boolean useArrowKeys) {
    super(ComponentTag.CONTROL);
    this.moveSpeed = moveSpeed;
    this.movingUp = false;
    this.movingDown = false;
    this.movingLeft = false;
    this.movingRight = false;
    this.useArrowKeys = useArrowKeys;
  }

  @Override
  public void tick(long deltaTime) {
    if (gameObject == null) return;

    TransformComponent transform = gameObject.getTransform();
    if (transform == null) return;

    // Calculate movement direction
    Vec2d movement = new Vec2d(0, 0);

    if (movingUp) {
      movement = movement.plus(new Vec2d(0, -1));
    }
    if (movingDown) {
      movement = movement.plus(new Vec2d(0, 1));
    }
    if (movingLeft) {
      movement = movement.plus(new Vec2d(-1, 0));
    }
    if (movingRight) {
      movement = movement.plus(new Vec2d(1, 0));
    }

    // Normalize diagonal movement so it doesn't move faster
    if (!movement.isZero()) {
      movement = movement.normalize();

      // Apply speed and delta time
      double deltaSeconds = deltaTime / 1_000_000_000.0; // nanoseconds to seconds
      Vec2d velocity = movement.smult(moveSpeed * deltaSeconds);

      // Update position
      Vec2d newPosition = transform.getPosition().plus(velocity);
      transform.setPosition(newPosition);
    }
  }

  // Key press/release handlers
  public void onKeyPressed(String keyCode) {
    if (useArrowKeys) {
      // Player 2: Arrow Keys
      switch (keyCode.toUpperCase()) {
        case "UP":
          movingUp = true;
          break;
        case "DOWN":
          movingDown = true;
          break;
        case "LEFT":
          movingLeft = true;
          break;
        case "RIGHT":
          movingRight = true;
          break;
      }
    } else {
      // Player 1: WASD
      switch (keyCode.toUpperCase()) {
        case "W":
          movingUp = true;
          break;
        case "S":
          movingDown = true;
          break;
        case "A":
          movingLeft = true;
          break;
        case "D":
          movingRight = true;
          break;
      }
    }
  }

  public void onKeyReleased(String keyCode) {
    if (useArrowKeys) {
      // Player 2: Arrow Keys
      switch (keyCode.toUpperCase()) {
        case "UP":
          movingUp = false;
          break;
        case "DOWN":
          movingDown = false;
          break;
        case "LEFT":
          movingLeft = false;
          break;
        case "RIGHT":
          movingRight = false;
          break;
      }
    } else {
      // Player 1: WASD
      switch (keyCode.toUpperCase()) {
        case "W":
          movingUp = false;
          break;
        case "S":
          movingDown = false;
          break;
        case "A":
          movingLeft = false;
          break;
        case "D":
          movingRight = false;
          break;
      }
    }
  }

}