package engine.component;

import engine.pathfinding.AStar;
import engine.pathfinding.PathfindingGrid;
import engine.support.Vec2d;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * Component that enables pathfinding and path-following for a GameObject.
 * Uses A* algorithm to find paths and moves GameObject along them.
 */
public class PathfindingComponent extends Component {

  private PathfindingGrid grid;
  private AStar pathfinder;

  private List<Vec2d> currentPath;
  private int currentWaypointIndex;
  private Vec2d targetPosition;

  private double moveSpeed;
  private double waypointReachedDistance;

  private boolean isFollowingPath;
  private boolean debugDraw;

  // Path recalculation
  private float recalculateTimer;
  private float recalculateInterval;

  public PathfindingComponent(PathfindingGrid grid, double moveSpeed) {
    super(ComponentTag.PATHFINDING);
    this.grid = grid;
    this.pathfinder = new AStar(grid, false); // Default: no diagonal
    this.currentPath = new ArrayList<>();
    this.currentWaypointIndex = 0;
    this.moveSpeed = moveSpeed;
    this.waypointReachedDistance = grid.getTileSize() * 0.3; // 30% of tile size
    this.isFollowingPath = false;
    this.debugDraw = false;
    this.recalculateTimer = 0;
    this.recalculateInterval = 1.0f; // Recalculate every 1 second
  }

  @Override
  public void tick(long deltaTime) {
    if (!isFollowingPath || gameObject == null) {
      return;
    }

    TransformComponent transform = gameObject.getTransform();
    if (transform == null) {
      return;
    }

    // Convert nanoseconds to seconds
    double deltaSeconds = deltaTime / 1_000_000_000.0;
    recalculateTimer -= deltaSeconds;

    // Recalculate path periodically (in case target moved)
    if (recalculateTimer <= 0 && targetPosition != null) {
      recalculatePath();
      recalculateTimer = recalculateInterval;
    }

    // Check if we have a valid path
    if (currentPath.isEmpty()) {
      isFollowingPath = false;
      return;
    }

    // Get current position (center of GameObject)
    Vec2d currentPos = transform.getPosition().plus(transform.getSize().smult(0.5));

    // Get current waypoint
    if (currentWaypointIndex >= currentPath.size()) {
      // Reached end of path
      isFollowingPath = false;
      onPathCompleted();
      return;
    }

    Vec2d waypoint = currentPath.get(currentWaypointIndex);
    Vec2d toWaypoint = waypoint.minus(currentPos);
    double distanceToWaypoint = toWaypoint.mag();

    // Check if reached current waypoint
    if (distanceToWaypoint <= waypointReachedDistance) {
      currentWaypointIndex++;
      if (currentWaypointIndex >= currentPath.size()) {
        // Reached end of path
        isFollowingPath = false;
        onPathCompleted();
        return;
      }
      // Move to next waypoint
      waypoint = currentPath.get(currentWaypointIndex);
      toWaypoint = waypoint.minus(currentPos);
      distanceToWaypoint = toWaypoint.mag();
    }

    // Move toward waypoint
    if (distanceToWaypoint > 0) {
      Vec2d direction = toWaypoint.normalize();
      double moveDistance = Math.min(moveSpeed * deltaSeconds, distanceToWaypoint);
      Vec2d movement = direction.smult(moveDistance);

      // Update position (account for size since position is top-left)
      Vec2d newCenter = currentPos.plus(movement);
      Vec2d newPosition = newCenter.minus(transform.getSize().smult(0.5));
      transform.setPosition(newPosition);
    }
  }

  @Override
  public void draw(GraphicsContext g) {
    if (!debugDraw || currentPath.isEmpty()) {
      return;
    }

    g.save();

    // Draw path line
    g.setStroke(Color.CYAN);
    g.setLineWidth(3);

    for (int i = 0; i < currentPath.size() - 1; i++) {
      Vec2d p1 = currentPath.get(i);
      Vec2d p2 = currentPath.get(i + 1);
      g.strokeLine(p1.x, p1.y, p2.x, p2.y);
    }

    // Draw waypoints
    g.setFill(Color.YELLOW);
    for (int i = 0; i < currentPath.size(); i++) {
      Vec2d waypoint = currentPath.get(i);
      double radius = 5;

      // Highlight current waypoint
      if (i == currentWaypointIndex) {
        g.setFill(Color.RED);
        radius = 8;
      } else {
        g.setFill(Color.YELLOW);
        radius = 5;
      }

      g.fillOval(waypoint.x - radius, waypoint.y - radius, radius * 2, radius * 2);
    }

    g.restore();
  }

  /**
   * Find and follow a path to the target world position
   */
  public boolean setTarget(Vec2d targetWorldPos) {
    if (gameObject == null) {
      return false;
    }

    TransformComponent transform = gameObject.getTransform();
    if (transform == null) {
      return false;
    }

    // Get current position (center)
    Vec2d currentPos = transform.getPosition().plus(transform.getSize().smult(0.5));

    // Find path
    List<Vec2d> path = pathfinder.findPath(currentPos, targetWorldPos);

    if (path.isEmpty()) {
      return false; // No path found
    }

    // Set new path
    currentPath = path;
    currentWaypointIndex = 0;
    targetPosition = targetWorldPos;
    isFollowingPath = true;
    recalculateTimer = recalculateInterval;

    return true;
  }

  /**
   * Follow a specific GameObject (dynamic target)
   */
  public boolean followGameObject(engine.GameObject target) {
    if (target == null) {
      return false;
    }

    TransformComponent targetTransform = target.getTransform();
    if (targetTransform == null) {
      return false;
    }

    Vec2d targetPos = targetTransform.getPosition()
        .plus(targetTransform.getSize().smult(0.5));

    return setTarget(targetPos);
  }

  /**
   * Recalculate the path (useful if target moved)
   */
  private void recalculatePath() {
    if (targetPosition != null) {
      setTarget(targetPosition);
    }
  }

  /**
   * Stop following the current path
   */
  public void stopFollowingPath() {
    isFollowingPath = false;
    currentPath.clear();
    currentWaypointIndex = 0;
    targetPosition = null;
  }

  /**
   * Called when the GameObject reaches the end of the path
   */
  protected void onPathCompleted() {
    // Override in subclasses to handle path completion
    java.lang.System.out.println(gameObject.getName() + " reached destination!");
  }

  /**
   * Called when no path can be found
   */
  protected void onPathFailed() {
    // Override in subclasses to handle path failure
    java.lang.System.out.println(gameObject.getName() + " couldn't find path!");
  }

  // Getters and setters

  public boolean isFollowingPath() {
    return isFollowingPath;
  }

  public List<Vec2d> getCurrentPath() {
    return new ArrayList<>(currentPath);
  }

  public Vec2d getCurrentWaypoint() {
    if (currentWaypointIndex < currentPath.size()) {
      return currentPath.get(currentWaypointIndex);
    }
    return null;
  }

  public double getMoveSpeed() {
    return moveSpeed;
  }

  public void setMoveSpeed(double moveSpeed) {
    this.moveSpeed = moveSpeed;
  }

  public void setAllowDiagonal(boolean allowDiagonal) {
    pathfinder.setAllowDiagonal(allowDiagonal);
  }

  public boolean isAllowDiagonal() {
    return pathfinder.isAllowDiagonal();
  }

  public void setDebugDraw(boolean debugDraw) {
    this.debugDraw = debugDraw;
  }

  public boolean isDebugDraw() {
    return debugDraw;
  }

  public void setRecalculateInterval(float seconds) {
    this.recalculateInterval = seconds;
  }

  public PathfindingGrid getGrid() {
    return grid;
  }

  public AStar getPathfinder() {
    return pathfinder;
  }
}
