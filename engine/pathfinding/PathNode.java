package engine.pathfinding;

import engine.support.Vec2d;

/**
 * A* Node
 */
public class PathNode implements Comparable<PathNode> {

  // Grid coordinates
  public final int row;
  public final int col;

  // A* costs
  public float gCost; // Distance from start node
  public float hCost; // Heuristic distance to end node
  public float fCost; // Total cost (g + h)

  // Pathfinding data
  public PathNode parent;
  public boolean walkable;

  // World position (center of the tile)
  public Vec2d worldPosition;

  public PathNode(int row, int col, Vec2d worldPosition, boolean walkable) {
    this.row = row;
    this.col = col;
    this.worldPosition = worldPosition;
    this.walkable = walkable;
    this.gCost = Float.MAX_VALUE;
    this.hCost = 0;
    this.fCost = Float.MAX_VALUE;
    this.parent = null;
  }

  public void calculateFCost() {
    fCost = gCost + hCost;
  }

  /**
   * Reset this node for a new pathfinding search
   */
  public void reset() {
    gCost = Float.MAX_VALUE;
    hCost = 0;
    fCost = Float.MAX_VALUE;
    parent = null;
  }

  @Override
  public int compareTo(PathNode other) {
    // For priority queue - lower fCost = higher priority
    int compare = Float.compare(this.fCost, other.fCost);
    if (compare == 0) {
      // If fCost is equal, prefer lower hCost
      compare = Float.compare(this.hCost, other.hCost);
    }
    return compare;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) return true;
    if (obj == null || getClass() != obj.getClass()) return false;
    PathNode other = (PathNode) obj;
    return row == other.row && col == other.col;
  }

  @Override
  public int hashCode() {
    return row * 1000 + col;
  }

  @Override
  public String toString() {
    return "PathNode[" + row + "," + col + "] f=" + fCost + " (g=" + gCost + " h=" + hCost + ")";
  }
}