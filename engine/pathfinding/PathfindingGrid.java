package engine.pathfinding;

import engine.support.Vec2d;
import java.util.*;

/**
 * Grid for A* pathfinding.
 */
public class PathfindingGrid {

  private PathNode[][] grid;
  private int rows;
  private int cols;
  private int tileSize;

  // Walkable tile types - customize based on your game
  private Set<Integer> walkableTiles;

  public PathfindingGrid(int[][] map, int tileSize) {
    this.rows = map.length;
    this.cols = map[0].length;
    this.tileSize = tileSize;
    this.walkableTiles = new HashSet<>();
    this.grid = new PathNode[rows][cols];

    // By default, tile types 1, 3 are walkable (sand, enemy spawn)
    walkableTiles.add(1);
    walkableTiles.add(3);

    createGrid(map);
  }

  /**
   * Create the pathfinding grid from the map
   */
  private void createGrid(int[][] map) {
    for (int row = 0; row < rows; row++) {
      for (int col = 0; col < cols; col++) {
        int tileType = map[row][col];
        boolean walkable = walkableTiles.contains(tileType);

        // Calculate world position (center of tile)
        Vec2d worldPos = new Vec2d(
            col * tileSize + tileSize / 2.0,
            row * tileSize + tileSize / 2.0
        );

        grid[row][col] = new PathNode(row, col, worldPos, walkable);
      }
    }
  }

  public PathNode getNode(int row, int col) {
    if (row < 0 || row >= rows || col < 0 || col >= cols) {
      return null;
    }
    return grid[row][col];
  }

  public PathNode getNodeFromWorld(Vec2d worldPos) {
    int col = (int) (worldPos.x / tileSize);
    int row = (int) (worldPos.y / tileSize);
    return getNode(row, col);
  }

  public List<PathNode> getNeighbors4(PathNode node) {
    List<PathNode> neighbors = new ArrayList<>();

    // Up
    addNeighbor(neighbors, node.row - 1, node.col);
    // Down
    addNeighbor(neighbors, node.row + 1, node.col);
    // Left
    addNeighbor(neighbors, node.row, node.col - 1);
    // Right
    addNeighbor(neighbors, node.row, node.col + 1);

    return neighbors;
  }

  public List<PathNode> getNeighbors8(PathNode node) {
    List<PathNode> neighbors = new ArrayList<>();

    for (int dRow = -1; dRow <= 1; dRow++) {
      for (int dCol = -1; dCol <= 1; dCol++) {
        if (dRow == 0 && dCol == 0) continue; // Skip self
        addNeighbor(neighbors, node.row + dRow, node.col + dCol);
      }
    }

    return neighbors;
  }

  private void addNeighbor(List<PathNode> neighbors, int row, int col) {
    PathNode neighbor = getNode(row, col);
    if (neighbor != null && neighbor.walkable) {
      neighbors.add(neighbor);
    }
  }

  public void resetGrid() {
    for (int row = 0; row < rows; row++) {
      for (int col = 0; col < cols; col++) {
        grid[row][col].reset();
      }
    }
  }

  public void setWalkableTiles(Set<Integer> walkableTiles) {
    this.walkableTiles = new HashSet<>(walkableTiles);
  }

  public void addWalkableTile(int tileType) {
    walkableTiles.add(tileType);
  }

  public void setWalkable(int row, int col, boolean walkable) {
    PathNode node = getNode(row, col);
    if (node != null) {
      node.walkable = walkable;
    }
  }

  // Getters
  public int getRows() { return rows; }
  public int getCols() { return cols; }
  public int getTileSize() { return tileSize; }
  public PathNode[][] getGrid() { return grid; }
}
