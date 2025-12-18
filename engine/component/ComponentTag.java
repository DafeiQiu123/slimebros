package engine.component;

/**
 * Enum for component tags with update priorities.
 * Lower priority values are updated first.
 */
public enum ComponentTag {
  TRANSFORM("Transform", 0),

  HEALTH("Health", 1),
  COLLISION("Collision", 2),

  // Input components
  DRAGGABLE("Draggable", 3),
  CONTROL("Control", 4),
  PHYSICSCONTROL("PhysicsControl", 3),

  PATHFINDING("Pathfinding", 5),
  WEAPON("Weapon", 6),
  PROJECTILE("Projectile", 6),

  PHYSICS("Physics", 7),

  // Visual components - updated last
  SPRITE("Sprite", 8),
  ANIMATION("Animation", 9);

  private final String displayName;
  private final int priority;

  ComponentTag(String displayName, int priority) {
    this.displayName = displayName;
    this.priority = priority;
  }

  public String getDisplayName() {
    return displayName;
  }

  public int getPriority() {
    return priority;
  }

  @Override
  public String toString() {
    return displayName;
  }
}
