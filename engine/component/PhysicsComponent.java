package engine.component;

import engine.support.Vec2d;

/**
 * Component that handles physics simulation for GameObjects.
 * Manages mass, velocity, position, forces, and impulses.
 *
 * Physics equations:
 * - vel += t*force/mass + impulse/mass
 * - pos += t*vel
 *
 * Static objects (mass = 0 or infinite) are not affected by forces/impulses.
 */
public class PhysicsComponent extends Component {

  private double mass;           // Mass of the object (kg)
  private Vec2d velocity;        // Velocity vector (pixels/second)

  private Double maxVerticalVel;

  private Double maxHorizontalVel;

  private Vec2d force;           // Accumulated force for this frame
  private Vec2d impulse;         // Accumulated impulse for this frame

  private double restitution;    // Coefficient of restitution (0-1)
  private boolean isStatic;      // Static objects don't move
  private boolean hasGravity;    // Whether to apply gravity to this object

  // Default gravity: ~9.8 m/s^2 scaled to pixels (adjust as needed)
  private static final Vec2d DEFAULT_GRAVITY = new Vec2d(0, 250);

  /**
   * Create a physics component.
   *
   * @param mass Mass in kg. Use 0 or Double.POSITIVE_INFINITY for static objects.
   * @param restitution Coefficient of restitution (0 = inelastic, 1 = elastic)
   * @param hasGravity Whether to apply gravity to this object
   */
  public PhysicsComponent(double mass, double restitution, boolean hasGravity) {
    super(ComponentTag.PHYSICS);

    if (mass <= 0 || Double.isInfinite(mass)) {
      this.mass = Double.POSITIVE_INFINITY;
      this.isStatic = true;
    } else {
      this.mass = mass;
      this.isStatic = false;
    }

    this.velocity = new Vec2d(0, 0);
    this.force = new Vec2d(0, 0);
    this.impulse = new Vec2d(0, 0);
    this.restitution = Math.max(0, Math.min(1, restitution)); // Clamp [0,1]
    this.hasGravity = hasGravity;
    this.maxHorizontalVel = (double) 200;
    this.maxVerticalVel = (double) 300;
  }

  public PhysicsComponent(double mass, double restitution, boolean hasGravity, double maxHorizontalVel, double maxVerticalVel) {
    super(ComponentTag.PHYSICS);

    if (mass <= 0 || Double.isInfinite(mass)) {
      this.mass = Double.POSITIVE_INFINITY;
      this.isStatic = true;
    } else {
      this.mass = mass;
      this.isStatic = false;
    }

    this.velocity = new Vec2d(0, 0);
    this.force = new Vec2d(0, 0);
    this.impulse = new Vec2d(0, 0);
    this.restitution = Math.max(0, Math.min(1, restitution)); // Clamp [0,1]
    this.hasGravity = hasGravity;
    this.maxHorizontalVel = maxHorizontalVel;
    this.maxVerticalVel = maxVerticalVel;
  }

  public void applyForce(Vec2d f) {
    if (isStatic) return;
    force = force.plus(f);
  }


  public void applyImpulse(Vec2d p) {
    if (isStatic) return;
    impulse = impulse.plus(p);
  }

  @Override
  public void tick(long deltaTime) {
    if (isStatic || gameObject == null) return;
    // Convert nanoseconds to seconds
    double t = deltaTime / 1_000_000_000.0;

    // Apply gravity force if enabled: F = m * g
    if (hasGravity) {
      Vec2d gravityForce = DEFAULT_GRAVITY.smult(mass);
      applyForce(gravityForce);
    }

    // Update velocity: vel += t*force/mass + impulse/mass
    Vec2d acceleration = force.sdiv((float) mass);
    Vec2d impulseEffect = impulse.sdiv((float) mass);
    // Fail to fix the double impulse bug, clamping added here
    Vec2d clampImpulseEffect = impulseEffect;
    if (impulseEffect.y < -300) {
      clampImpulseEffect = new Vec2d(impulseEffect.x, -300);}
    velocity = velocity.plus(acceleration.smult(t)).plus(clampImpulseEffect);
//    if (Math.abs(velocity.x) > maxHorizontalVel) {
//      double clampedX = Math.signum(velocity.x) * maxHorizontalVel;
//      velocity = new Vec2d(clampedX, velocity.y);
//    }
    // Update position through transform: pos += t*vel
    TransformComponent transform = gameObject.getTransform();
    if (transform != null) {
      Vec2d currentPos = transform.getPosition();
      Vec2d displacement = velocity.smult(t);
      transform.setPosition(currentPos.plus(displacement));
      CollisionComponent cc = (CollisionComponent) gameObject.getComponent(ComponentTag.COLLISION);
      cc.updateShapePosition(transform);
    }

    // Clear forces and impulses for next frame
    force = new Vec2d(0, 0);
    impulse = new Vec2d(0, 0);

    if (gameObject.hasComponent(ComponentTag.PHYSICSCONTROL)){
      PhysicsControlComponent pcc = (PhysicsControlComponent) gameObject.getComponent(ComponentTag.PHYSICSCONTROL);
      pcc.setOnGround(false);
    }

  }

  // Getters and setters
  public double maxHorizontalVel() {return maxHorizontalVel;}
  public double getMass() {
    return mass;
  }

  public void setMass(double mass) {
    if (mass <= 0 || Double.isInfinite(mass)) {
      this.mass = Double.POSITIVE_INFINITY;
      this.isStatic = true;
    } else {
      this.mass = mass;
      this.isStatic = false;
    }
  }

  public Vec2d getVelocity() {
    return velocity;
  }

  public void setVelocity(Vec2d velocity) {
    if (!isStatic) {
      this.velocity = velocity;
    }
  }

  public double getRestitution() {
    return restitution;
  }

  public void setRestitution(double restitution) {
    this.restitution = Math.max(0, Math.min(1, restitution));
  }

  public boolean isStatic() {
    return isStatic;
  }

  public boolean hasGravity() {
    return hasGravity;
  }

  public void setHasGravity(boolean hasGravity) {
    this.hasGravity = hasGravity;
  }


  public Vec2d getForce() {
    return force;
  }

  public Vec2d getImpulse() {
    return impulse;
  }

  @Override
  public String toString() {
    return "PhysicsComponent{" +
        "mass=" + (isStatic ? "STATIC" : mass) +
        ", velocity=" + velocity +
        ", restitution=" + restitution +
        ", hasGravity=" + hasGravity +
        '}';
  }
}