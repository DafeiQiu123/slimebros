package engine.component;

import engine.support.Vec2d;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Control component that uses physics-based movement and keyboard shooting.
 */
public class PhysicsControlComponent extends Component {
  private double horizontalImpulseStrength;
  private double verticalImpulseStrength;
  private boolean useArrowKeys;

  // Movement state
  private boolean movingLeft;
  private boolean movingRight;
  private boolean jumpPressed;
  private boolean onGround;

  // Double jump
  private boolean doubleJumpEnabled;
  private boolean hasDoubleJump;

  // Keyboard aiming state
  private double aimAngle; // in radians, 0 = right, PI/2 = down
  private double rotationSpeed = Math.PI; // radians per second (full rotation in 1 sec)
  private boolean rotatingCCW;
  private boolean rotatingCW;
  private boolean shootPressed;

  // Arrow visual
  private double arrowLength = 50;
  private Color arrowColor;

  public PhysicsControlComponent(double horizontalImpulseStrength, double verticalImpulseStrength, boolean useArrowKeys) {
    super(ComponentTag.PHYSICSCONTROL);
    this.horizontalImpulseStrength = horizontalImpulseStrength;
    this.verticalImpulseStrength = verticalImpulseStrength;
    this.useArrowKeys = useArrowKeys;
    this.movingLeft = false;
    this.movingRight = false;
    this.jumpPressed = false;
    this.onGround = false;
    this.doubleJumpEnabled = false;
    this.hasDoubleJump = true;

    // Aiming
    this.aimAngle = 0; // Start pointing right
    this.rotatingCCW = false;
    this.rotatingCW = false;
    this.shootPressed = false;

    // Arrow color based on player
    this.arrowColor = useArrowKeys ? Color.RED : Color.LIMEGREEN;
  }

  public void onKeyPressed(String keyCode) {
    if (gameObject == null) return;
    String key = keyCode.toUpperCase();

    // Movement keys
    if (isJumpKey(key)) {
      jumpPressed = true;
    } else if (isLeftKey(key)) {
      movingLeft = true;
    } else if (isRightKey(key)) {
      movingRight = true;
    }

    // Aiming keys
    if (isRotateCCWKey(key)) {
      rotatingCCW = true;
    } else if (isRotateCWKey(key)) {
      rotatingCW = true;
    } else if (isShootKey(key)) {
      shootPressed = true;
    }
  }

  public void onKeyReleased(String keyCode) {
    String key = keyCode.toUpperCase();

    // Movement keys
    if (isJumpKey(key)) {
      jumpPressed = false;
    } else if (isLeftKey(key)) {
      movingLeft = false;
    } else if (isRightKey(key)) {
      movingRight = false;
    }

    // Aiming keys
    if (isRotateCCWKey(key)) {
      rotatingCCW = false;
    } else if (isRotateCWKey(key)) {
      rotatingCW = false;
    } else if (isShootKey(key)) {
      shootPressed = false;
    }
  }

  @Override
  public void tick(long deltaTime) {
    if (gameObject == null) return;

    double deltaSeconds = deltaTime / 1_000_000_000.0;

    // Update aim angle
    if (rotatingCCW && !rotatingCW) {
      aimAngle -= rotationSpeed * deltaSeconds;
    } else if (rotatingCW && !rotatingCCW) {
      aimAngle += rotationSpeed * deltaSeconds;
    }

    // Keep angle in [0, 2*PI] range
    while (aimAngle < 0) aimAngle += Math.PI * 2;
    while (aimAngle >= Math.PI * 2) aimAngle -= Math.PI * 2;

    PhysicsComponent physics = (PhysicsComponent) gameObject.getComponent(ComponentTag.PHYSICS);
    if (physics == null) return;

    // Handle jumping
    if (jumpPressed) {
      if (onGround) {
        physics.applyImpulse(new Vec2d(0, -verticalImpulseStrength));
        hasDoubleJump = true;
        jumpPressed = false;
      } else if (doubleJumpEnabled && hasDoubleJump) {
        physics.applyImpulse(new Vec2d(0, -verticalImpulseStrength));
        hasDoubleJump = false;
        jumpPressed = false;
      }
    }

    double goalVel;
    double friction = 0.8;
    double movementConstant = 50;

    // Handle horizontal movement
    if (onGround) {
      goalVel = 0;
      physics.applyForce(new Vec2d(friction * movementConstant * (-physics.getVelocity().x), 0));
    }
    if (movingLeft && !movingRight) {
      if (physics.getVelocity().x < -physics.maxHorizontalVel()) { return; }
      goalVel = -physics.maxHorizontalVel();
      physics.applyForce(new Vec2d(movementConstant * (goalVel - physics.getVelocity().x), 0));
    } else if (movingRight && !movingLeft) {
      if (physics.getVelocity().x > physics.maxHorizontalVel()) { return; }
      goalVel = physics.maxHorizontalVel();
      physics.applyForce(new Vec2d(movementConstant * (goalVel - physics.getVelocity().x), 0));
    }
  }

  @Override
  public void draw(GraphicsContext g) {
    if (gameObject == null) return;

    // Draw aiming arrow
    Vec2d origin = getShootOrigin();
    Vec2d direction = getAimDirection();
    Vec2d arrowEnd = origin.plus(direction.smult(arrowLength));

    // Arrow line
    g.setStroke(arrowColor);
    g.setLineWidth(3);
    g.strokeLine(origin.x, origin.y, arrowEnd.x, arrowEnd.y);

    // Arrow head
    double headLength = 10;
    double headAngle = Math.PI / 6; // 30 degrees

    Vec2d left = new Vec2d(
        Math.cos(aimAngle + Math.PI - headAngle),
        Math.sin(aimAngle + Math.PI - headAngle)
    ).smult(headLength);

    Vec2d right = new Vec2d(
        Math.cos(aimAngle + Math.PI + headAngle),
        Math.sin(aimAngle + Math.PI + headAngle)
    ).smult(headLength);

    g.strokeLine(arrowEnd.x, arrowEnd.y, arrowEnd.x + left.x, arrowEnd.y + left.y);
    g.strokeLine(arrowEnd.x, arrowEnd.y, arrowEnd.x + right.x, arrowEnd.y + right.y);
  }

  // Key mapping methods
  private boolean isJumpKey(String key) {
    return useArrowKeys ? key.equals("UP") : key.equals("W");
  }

  private boolean isLeftKey(String key) {
    return useArrowKeys ? key.equals("LEFT") : key.equals("A");
  }

  private boolean isRightKey(String key) {
    return useArrowKeys ? key.equals("RIGHT") : key.equals("D");
  }

  private boolean isRotateCCWKey(String key) {
    return useArrowKeys ? key.equals("J") : key.equals("Q");
  }

  private boolean isRotateCWKey(String key) {
    return useArrowKeys ? key.equals("K") : key.equals("E");
  }

  private boolean isShootKey(String key) {
    return useArrowKeys ? key.equals("L") : key.equals("SPACE");
  }

  // Shooting interface for ShootingSystem
  public boolean isPressingShoot() {
    return shootPressed;
  }

  public Vec2d getAimDirection() {
    return new Vec2d(Math.cos(aimAngle), Math.sin(aimAngle));
  }

  public Vec2d getShootOrigin() {
    if (gameObject == null) return new Vec2d(0, 0);
    CollisionComponent cc = (CollisionComponent) gameObject.getComponent(ComponentTag.COLLISION);
    if (cc == null) return new Vec2d(0, 0);
    return cc.getShape().getPosition(); // Center of player
  }

  public double getAimAngle() {
    return aimAngle;
  }

  public void setAimAngle(double angle) {
    this.aimAngle = angle;
  }

  public void setArrowColor(Color color) {
    this.arrowColor = color;
  }

  // Existing getters/setters
  public boolean isOnGround() {
    return onGround;
  }

  public void setOnGround(boolean onGround) {
    this.onGround = onGround;
    if (onGround) {
      hasDoubleJump = true;
    }
  }

  public void setDoubleJumpEnabled(boolean enabled) {
    this.doubleJumpEnabled = enabled;
  }

  public boolean hasDoubleJump() {
    return hasDoubleJump;
  }

  public boolean isUsingArrowKeys() {
    return useArrowKeys;
  }
}