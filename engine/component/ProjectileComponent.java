package engine.component;

import engine.support.Vec2d;

/**
 * Component that makes a GameObject move in a specific direction.
 */
public class ProjectileComponent extends Component {

  private String owner; // Who shot this projectile (e.g., "Player", "Enemy")

  private Vec2d velocity;      // Current velocity vector
  private double speed;        // Speed magnitude
  private Vec2d direction;     // Direction of movement (normalized)
  private double lifetime;     // How long the projectile lives (seconds)
  private double timeAlive;    // How long it has been alive (seconds)
  private boolean shouldDestroy; // Flag to mark for destruction

  public ProjectileComponent(Vec2d direction, double speed, double lifetime, String owner) {
    super(ComponentTag.PROJECTILE);
    this.direction = direction.isZero() ? new Vec2d(1, 0) : direction.normalize();
    this.speed = speed;
    this.velocity = this.direction.smult(speed);
    this.lifetime = lifetime;
    this.timeAlive = 0;
    this.shouldDestroy = false;
    this.owner = owner;
  }

  @Override
  public void tick(long deltaTime) {
    if (gameObject == null) return;

    TransformComponent transform = gameObject.getTransform();
    if (transform == null) return;

    // Convert nanoseconds to seconds
    double deltaSeconds = deltaTime / 1_000_000_000.0;
    timeAlive += deltaSeconds;

    // Check lifetime
    if (lifetime > 0 && timeAlive >= lifetime) {
      shouldDestroy = true;
      return;
    }

    // Move the projectile
    Vec2d currentPos = transform.getPosition();
    Vec2d movement = velocity.smult(deltaSeconds);
    transform.setPosition(currentPos.plus(movement));
  }

  // Getters and setters
  public double getSpeed() {
    return speed;
  }

  public void setSpeed(double speed) {
    this.speed = speed;
    this.velocity = direction.smult(speed);
  }

  public Vec2d getDirection() {
    return direction;
  }

  public void setDirection(Vec2d direction) {
    this.direction = direction.isZero() ? this.direction : direction.normalize();
    this.velocity = this.direction.smult(speed);
  }

  public double getTimeAlive() {
    return timeAlive;
  }

  public boolean shouldDestroy() {
    return shouldDestroy;
  }

  public void markForDestruction() {
    this.shouldDestroy = true;
  }

  public String getOwner() {
    return owner;
  }

  public void setOwner(String owner) {
    this.owner = owner;
  }
}