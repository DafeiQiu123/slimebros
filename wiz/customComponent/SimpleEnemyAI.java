package wiz.customComponent;

import engine.GameObject;
import engine.behaviorTree.*;
import engine.component.Component;
import engine.component.ComponentTag;
import engine.component.PathfindingComponent;
import engine.component.TransformComponent;
import engine.pathfinding.PathfindingGrid;
import engine.support.Vec2d;

/**
 * Within 3 Tile chase player.
 * Once Start chasing, give up if player runs outside 5 Tiles.
 * Stay Idle otherwise.
 */
public class SimpleEnemyAI extends Component {

  private BTNode rootNode;
  private PathfindingComponent pathfinding;

  public SimpleEnemyAI(GameObject enemy, GameObject player, PathfindingGrid grid, int tileSize) {
    super(ComponentTag.CONTROL);

    // Add pathfinding component to enemy
    pathfinding = new PathfindingComponent(grid, 80.0); // Speed: 80 pixels/second
    pathfinding.setAllowDiagonal(false); // 4-directional movement
    pathfinding.setDebugDraw(true); // Show path for debugging
    enemy.addComponent(pathfinding);

    // Build behavior tree
    rootNode = buildBehaviorTree(enemy, player, tileSize);
  }

  /**
   * Build behavior tree:
   * Selector
   *   - Sequence (chase if within 3 tiles)
   *       - IsPlayerWithin3Tiles?
   *       - ChasePlayerWithPathfinding,
   *   - Action (do nothing)
   */
  private BTNode buildBehaviorTree(GameObject enemy, GameObject player, int tileSize) {
    double detectionRange = tileSize * 3;
    double giveUpRange = tileSize * 5;

    return new Selector(
        // Option 1: Chase if player is within 3 tiles
        new Sequence(
            new IsPlayerInRange(enemy, player, detectionRange),
            new ChasePlayerWithPathfinding(enemy, player, pathfinding, giveUpRange)
        ),
        // Option 2: Stay idle (always succeeds, does nothing)
        new Idle()
    );
  }

  @Override
  public void tick(long deltaTime) {
    // Convert nanoseconds to seconds
    float seconds = deltaTime / 1_000_000_000.0f;

    // Update behavior tree
    BTStatus status = rootNode.update(seconds);

    // Optional: reset if completed
    if (status == BTStatus.SUCCESS || status == BTStatus.FAIL) {
      rootNode.reset();
    }
  }

  /**
   * Condition: Check if player is within 3 tiles
   */
  private static class IsPlayerInRange extends Condition {
    private GameObject enemy;
    private GameObject player;
    private double detectionRange;

    public IsPlayerInRange(GameObject enemy, GameObject player, double detectionRange) {
      this.enemy = enemy;
      this.player = player;
      this.detectionRange = detectionRange;
    }

    @Override
    public BTStatus update(float seconds) {
      if (enemy == null || player == null) {
        return BTStatus.FAIL;
      }

      TransformComponent enemyTransform = enemy.getTransform();
      TransformComponent playerTransform = player.getTransform();

      if (enemyTransform == null || playerTransform == null) {
        return BTStatus.FAIL;
      }

      // Get centers
      Vec2d enemyCenter = enemyTransform.getPosition().plus(enemyTransform.getSize().smult(0.5));
      Vec2d playerCenter = playerTransform.getPosition().plus(playerTransform.getSize().smult(0.5));

      // Calculate distance
      double distance = enemyCenter.minus(playerCenter).mag();

      return distance <= detectionRange ? BTStatus.SUCCESS : BTStatus.FAIL;
    }
  }

  /**
   * Action: Chase player using pathfinding
   * Will return SUCCESS (stop chasing) if player moves out of range
   */
  private static class ChasePlayerWithPathfinding extends Action {
    private GameObject enemy;
    private GameObject player;
    private PathfindingComponent pathfinding;
    private double detectionRange;

    public ChasePlayerWithPathfinding(GameObject enemy, GameObject player,
        PathfindingComponent pathfinding,
        double detectionRange) {
      this.enemy = enemy;
      this.player = player;
      this.pathfinding = pathfinding;
      this.detectionRange = detectionRange;
    }

    @Override
    public BTStatus update(float seconds) {
      if (enemy == null || player == null || pathfinding == null) {
        return BTStatus.FAIL;
      }

      // Check if player is still in range EVERY frame
      TransformComponent enemyTransform = enemy.getTransform();
      TransformComponent playerTransform = player.getTransform();

      if (enemyTransform == null || playerTransform == null) {
        return BTStatus.FAIL;
      }

      Vec2d enemyCenter = enemyTransform.getPosition()
          .plus(enemyTransform.getSize().smult(0.5));
      Vec2d playerCenter = playerTransform.getPosition()
          .plus(playerTransform.getSize().smult(0.5));

      double distance = enemyCenter.minus(playerCenter).mag();

      // If player moved out of range, stop chasing
      if (distance > detectionRange) {
        pathfinding.stopFollowingPath();
        return BTStatus.SUCCESS; // Stop chasing, go back to idle
      }

      // Set path to player (pathfinding component handles recalculation)
      if (!pathfinding.isFollowingPath()) {
        boolean success = pathfinding.setTarget(playerCenter);
        if (!success) {
          return BTStatus.FAIL; // No path found
        }
      }

      return BTStatus.RUNNING; // Keep chasing
    }

    @Override
    public void reset() {
      if (pathfinding != null) {
        pathfinding.stopFollowingPath();
      }
    }
  }

  /**
   * Action: Do nothing (idle)
   */
  private static class Idle extends Action {
    @Override
    public BTStatus update(float seconds) {
      return BTStatus.SUCCESS; // Always succeeds, does nothing
    }
  }

  public void setDebugDraw(boolean debug) {
    if (pathfinding != null) {
      pathfinding.setDebugDraw(debug);
    }
  }
}