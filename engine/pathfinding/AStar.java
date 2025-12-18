package engine.pathfinding;

import engine.support.Vec2d;
import java.util.*;

/**
 * A* pathfinding algorithm
 */
public class AStar {

  private PathfindingGrid grid;
  private boolean allowDiagonal;

  public AStar(PathfindingGrid grid, boolean allowDiagonal) {
    this.grid = grid;
    this.allowDiagonal = allowDiagonal;
  }

  public List<Vec2d> findPath(Vec2d startWorld, Vec2d endWorld) {
    // Reset grid for new search
    grid.resetGrid();

    // Get start and end nodes
    PathNode startNode = grid.getNodeFromWorld(startWorld);
    PathNode endNode = grid.getNodeFromWorld(endWorld);

    if (startNode == null || endNode == null) {
      return new ArrayList<>();
    }

    if (!startNode.walkable || !endNode.walkable) {
      return new ArrayList<>();
    }

    return findPath(startNode, endNode);
  }

  /**
   * Find path between two grid nodes
   */
  public List<Vec2d> findPath(PathNode startNode, PathNode endNode) {
    // Priority queue for open set (nodes to evaluate)
    PriorityQueue<PathNode> openSet = new PriorityQueue<>();

    // Set for closed nodes (already evaluated)
    Set<PathNode> closedSet = new HashSet<>();

    // Initialize start node
    startNode.gCost = 0;
    startNode.hCost = calculateHeuristic(startNode, endNode);
    startNode.calculateFCost();

    openSet.add(startNode);

    // A* main loop
    while (!openSet.isEmpty()) {
      // Get node with lowest fCost
      PathNode currentNode = openSet.poll();

      // Check if we reached the goal
      if (currentNode.equals(endNode)) {
        return reconstructPath(startNode, endNode);
      }

      closedSet.add(currentNode);

      // Check all neighbors
      List<PathNode> neighbors = allowDiagonal ?
          grid.getNeighbors8(currentNode) : grid.getNeighbors4(currentNode);

      for (PathNode neighbor : neighbors) {
        if (closedSet.contains(neighbor)) {
          continue; // Already evaluated
        }

        // Calculate tentative gCost
        float moveCost = allowDiagonal ?
            calculateDistance(currentNode, neighbor) : 1.0f;
        float tentativeGCost = currentNode.gCost + moveCost;

        // Check if this path to neighbor is better
        if (tentativeGCost < neighbor.gCost) {
          // Update neighbor
          neighbor.parent = currentNode;
          neighbor.gCost = tentativeGCost;
          neighbor.hCost = calculateHeuristic(neighbor, endNode);
          neighbor.calculateFCost();

          // Add to open set if not already there
          if (!openSet.contains(neighbor)) {
            openSet.add(neighbor);
          }
        }
      }
    }

    // No path found
    return new ArrayList<>();
  }

  /**
   * Reconstruct the path from start to end by following parent pointers
   */
  private List<Vec2d> reconstructPath(PathNode startNode, PathNode endNode) {
    List<Vec2d> path = new ArrayList<>();
    PathNode currentNode = endNode;

    // Build path backwards from end to start
    while (currentNode != null && !currentNode.equals(startNode)) {
      path.add(currentNode.worldPosition);
      currentNode = currentNode.parent;
    }

    // Reverse to get start->end order
    Collections.reverse(path);

    return path;
  }

  /**
   * Calculate heuristic (estimated distance to goal).
   * Using Manhattan distance for 4-directional, Euclidean for 8-directional.
   */
  private float calculateHeuristic(PathNode a, PathNode b) {
    if (allowDiagonal) {
      // Euclidean distance for diagonal movement
      int dx = Math.abs(a.col - b.col);
      int dy = Math.abs(a.row - b.row);
      return (float) Math.sqrt(dx * dx + dy * dy);
    } else {
      // Manhattan distance for 4-directional
      return Math.abs(a.col - b.col) + Math.abs(a.row - b.row);
    }
  }

  /**
   * Calculate actual distance between two adjacent nodes
   */
  private float calculateDistance(PathNode a, PathNode b) {
    int dx = Math.abs(a.col - b.col);
    int dy = Math.abs(a.row - b.row);

    if (dx == 1 && dy == 1) {
      // Diagonal
      return 1.414f; // sqrt(2)
    } else {
      // Orthogonal
      return 1.0f;
    }
  }

  /**
   * Set whether diagonal movement is allowed
   */
  public void setAllowDiagonal(boolean allowDiagonal) {
    this.allowDiagonal = allowDiagonal;
  }

  public boolean isAllowDiagonal() {
    return allowDiagonal;
  }
}
