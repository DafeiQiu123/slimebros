package ptl;

import engine.GameObject;
import engine.collision.RaycastHit;
import engine.support.Vec2d;
import engine.system.CollisionSystem;
import engine.system.GraphicsSystem;
import engine.system.TickSystem;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages portal creation when player shoots RockTiles.
 * Only one green and one red portal can exist at a time.
 * Pre-calculates valid portal positions for better performance.
 */
public class PortalManager {

  private GraphicsSystem graphicsSystem;
  private CollisionSystem collisionSystem;
  private TickSystem tickSystem;
  private ElementFactory elementFactory;

  // Only two portals - one of each color
  private GameObject greenPortal;
  private GameObject redPortal;

  // Portal creation mode (which color to spawn next)
  private ElementType currentPortalType = ElementType.PORTALGREEN;

  // Map data for validation
  private int[][] map;
  private int tileSize;

  // Pre-calculated valid portal positions
  private List<PortalPlacement> validPlacements;

  // Pre-calculated corner positions
  private List<Vec2d> corners;

  // Sound manager
  private SoundManager soundManager;

  public PortalManager(GraphicsSystem graphicsSystem,
      CollisionSystem collisionSystem,
      TickSystem tickSystem,
      ElementFactory elementFactory) {
    this.graphicsSystem = graphicsSystem;
    this.collisionSystem = collisionSystem;
    this.tickSystem = tickSystem;
    this.elementFactory = elementFactory;
    this.greenPortal = null;
    this.redPortal = null;
    this.validPlacements = new ArrayList<>();
    this.corners = new ArrayList<>();
  }

  public void setSoundManager(SoundManager soundManager) {
    this.soundManager = soundManager;
  }

  /**
   * Set map data and pre-calculate all valid portal positions
   */
  public void setMapData(int[][] map, int tileSize) {
    this.map = map;
    this.tileSize = tileSize;
    preCalculateCorners();
    preCalculateValidPlacements();
  }

  /**
   * Pre-calculate all corners in the map where rock tiles form L-shapes
   */
  private void preCalculateCorners() {
    corners.clear();

    if (map == null) {
      return;
    }

    System.out.println("Pre-calculating corners...");

    // Check every grid point (intersection of 4 tiles)
    for (int row = 0; row < map.length - 1; row++) {
      for (int col = 0; col < map[0].length - 1; col++) {
        // Get the 2x2 block of tiles
        boolean topLeft = map[row][col] == 0;
        boolean topRight = map[row][col + 1] == 0;
        boolean bottomLeft = map[row + 1][col] == 0;
        boolean bottomRight = map[row + 1][col + 1] == 0;

        // Count how many are rocks
        int rockCount = (topLeft ? 1 : 0) + (topRight ? 1 : 0) +
            (bottomLeft ? 1 : 0) + (bottomRight ? 1 : 0);

        // A corner exists when exactly 3 tiles are rocks (forming an L-shape)
        // or when exactly 1 tile is rock (forming an outside corner)
        if (rockCount == 3 || rockCount == 1) {
          // This is a corner at the grid intersection point
          Vec2d corner = new Vec2d((col + 1) * tileSize, (row + 1) * tileSize);
          corners.add(corner);

          System.out.println("Found corner at grid point [" + (row + 1) + "," + (col + 1) +
              "] - pattern: TL=" + topLeft + " TR=" + topRight +
              " BL=" + bottomLeft + " BR=" + bottomRight);
        }
      }
    }

    System.out.println("Found " + corners.size() + " corners");
  }

  /**
   * Pre-calculate all valid portal positions on the map
   */
  private void preCalculateValidPlacements() {
    validPlacements.clear();

    if (map == null) {
      return;
    }

    System.out.println("Pre-calculating valid portal placements...");
    int validCount = 0;

    // Check every rock tile
    for (int row = 0; row < map.length; row++) {
      for (int col = 0; col < map[row].length; col++) {
        if (map[row][col] == 0) { // Rock tile
          Vec2d tilePos = new Vec2d(col * tileSize, row * tileSize);
          Vec2d tileCenter = tilePos.plus(new Vec2d(tileSize / 2.0, tileSize / 2.0));

          // Check all four surfaces of this tile
          // LEFT surface
          if (hasEnoughRocksForSurface(row, col, SurfaceType.LEFT)) {
            Vec2d portalPos = new Vec2d(tilePos.x - 17.5, tileCenter.y - 60);
            Vec2d portalSize = new Vec2d(35, 120);
            if (isNotTooCloseToCorners(portalPos, portalSize)) {
              validPlacements.add(new PortalPlacement(portalPos, portalSize, SurfaceType.LEFT, row, col));
              validCount++;
            }
          }

          // RIGHT surface
          if (hasEnoughRocksForSurface(row, col, SurfaceType.RIGHT)) {
            Vec2d portalPos = new Vec2d(tilePos.x + tileSize - 17.5, tileCenter.y - 60);
            Vec2d portalSize = new Vec2d(35, 120);
            if (isNotTooCloseToCorners(portalPos, portalSize)) {
              validPlacements.add(new PortalPlacement(portalPos, portalSize, SurfaceType.RIGHT, row, col));
              validCount++;
            }
          }

          // TOP surface
          if (hasEnoughRocksForSurface(row, col, SurfaceType.TOP)) {
            Vec2d portalPos = new Vec2d(tileCenter.x - 60, tilePos.y - 17.5);
            Vec2d portalSize = new Vec2d(120, 35);
            if (isNotTooCloseToCorners(portalPos, portalSize)) {
              validPlacements.add(new PortalPlacement(portalPos, portalSize, SurfaceType.TOP, row, col));
              validCount++;
            }
          }

          // BOTTOM surface
          if (hasEnoughRocksForSurface(row, col, SurfaceType.BOTTOM)) {
            Vec2d portalPos = new Vec2d(tileCenter.x - 60, tilePos.y + tileSize - 17.5);
            Vec2d portalSize = new Vec2d(120, 35);
            if (isNotTooCloseToCorners(portalPos, portalSize)) {
              validPlacements.add(new PortalPlacement(portalPos, portalSize, SurfaceType.BOTTOM, row, col));
              validCount++;
            }
          }
        }
      }
    }

    System.out.println("Pre-calculation complete: " + validCount + " valid portal placements found");
  }

  /**
   * Check if there are enough contiguous rock tiles for a portal on this surface.
   * Portal needs to span at least 3 tiles (120px across 3×60px tiles).
   */
  private boolean hasEnoughRocksForSurface(int row, int col, SurfaceType surface) {
    switch (surface) {
      case LEFT:
      case RIGHT:
        // Vertical portal spans 3 rows, all in the same column
        for (int r = row - 1; r <= row + 1; r++) {
          if (r < 0 || r >= map.length || col < 0 || col >= map[0].length) {
            return false; // Out of bounds
          }
          if (map[r][col] != 0) {
            return false; // Not a rock tile
          }
        }
        return true;

      case TOP:
      case BOTTOM:
        // Horizontal portal spans 3 columns, all in the same row
        for (int c = col - 1; c <= col + 1; c++) {
          if (row < 0 || row >= map.length || c < 0 || c >= map[0].length) {
            return false; // Out of bounds
          }
          if (map[row][c] != 0) {
            return false; // Not a rock tile
          }
        }
        return true;
    }

    return false;
  }

  /**
   * Check if a portal placement is not too close to any corner (at least 60px away)
   */
  private boolean isNotTooCloseToCorners(Vec2d portalPos, Vec2d portalSize) {
    Vec2d portalCenter = portalPos.plus(portalSize.smult(0.5));

    for (Vec2d corner : corners) {
      double distance = portalCenter.dist(corner);
      if (distance < 60) {
        return false;
      }
    }

    return true;
  }

  /**
   * Check if the raycast hit a RockTile and create portal if so.
   */
  public void handleShot(RaycastHit hit, ElementType portalType) {
    if (!hit.didHit()) {
      return;
    }

    // Validate portal type
    if (portalType != ElementType.PORTALGREEN && portalType != ElementType.PORTALRED) {
      System.out.println("Invalid portal type: " + portalType);
      return;
    }

    GameObject target = hit.getObject();

    // Check if the hit object is a RockTile
    if (target.hasTag("Rock")) {
      Vec2d hitPoint = hit.getPoint();

      Vec2d tilePos = target.getTransform().getPosition();

      int hitCol = (int)(tilePos.x / this.tileSize);
      int hitRow = (int)(tilePos.y / this.tileSize);

      Vec2d tileSize = target.getTransform().getSize();
      Vec2d tileCenter = tilePos.plus(tileSize.smult(0.5));
      Vec2d fromCenter = hitPoint.minus(tileCenter);

      SurfaceType surface = determineSurface(fromCenter, tileSize);

      PortalPlacement placement = findExactPlacement(hitRow, hitCol, surface);

      if (placement != null) {
        createPortal(placement, portalType);
      } else {
        System.out.println("Cannot place portal here - invalid placement at [" + hitRow + "," + hitCol + "] on " + surface);
      }
    }
  }

  /**
   * Determine which surface of the tile was hit
   */
  private SurfaceType determineSurface(Vec2d fromCenter, Vec2d tileSize) {
    // Check if hit is more horizontal or vertical
    double horizontalRatio = Math.abs(fromCenter.x) / (tileSize.x / 2);
    double verticalRatio = Math.abs(fromCenter.y) / (tileSize.y / 2);

    if (verticalRatio > horizontalRatio) {
      // Hit top or bottom
      return fromCenter.y < 0 ? SurfaceType.TOP : SurfaceType.BOTTOM;
    } else {
      // Hit left or right
      return fromCenter.x < 0 ? SurfaceType.LEFT : SurfaceType.RIGHT;
    }
  }

  /**
   * Find the exact pre-calculated placement for a specific tile and surface
   */
  private PortalPlacement findExactPlacement(int row, int col, SurfaceType surface) {
    for (PortalPlacement placement : validPlacements) {
      if (placement.row == row && placement.col == col && placement.surface == surface) {
        return placement;
      }
    }
    return null;
  }

  /**
   * Create a portal at a pre-calculated valid placement
   */
  private boolean createPortal(PortalPlacement placement, ElementType portalType) {
    // Remove old portal of this color if it exists
    if (portalType == ElementType.PORTALGREEN && greenPortal != null) {
      removePortal(greenPortal);
      greenPortal = null;
    } else if (portalType == ElementType.PORTALRED && redPortal != null) {
      removePortal(redPortal);
      redPortal = null;
    }

    // Create new portal using ElementFactory
    GameObject portal = elementFactory.createTileElement(
        portalType,
        placement.position,
        placement.size
    );

    portal.addTag("Portal");
    portal.addTag(portalType.getDisplayName());
    portal.addTag("Surface_" + placement.surface.toString());

    // Add to systems
    graphicsSystem.addGameObject(portal);
    collisionSystem.addGameObject(portal);
    tickSystem.addGameObject(portal);

    // Store reference
    if (portalType == ElementType.PORTALGREEN) {
      greenPortal = portal;
    } else {
      redPortal = portal;
    }

    // Play positional portal creation sound
    Vec2d portalCenter = placement.position.plus(placement.size.smult(0.5));
    if (soundManager != null) {
      soundManager.playPositionalSound("portal", portalCenter);
    }

    System.out.println("Created " + portalType.getDisplayName() + " portal (" +
        (int)placement.size.x + "×" + (int)placement.size.y + ") on " +
        placement.surface + " at tile [" + placement.row + "," + placement.col + "]");
    return true;
  }

  /**
   * Remove a portal from all systems
   */
  private void removePortal(GameObject portal) {
    graphicsSystem.removeGameObject(portal);
    collisionSystem.removeGameObject(portal);
    tickSystem.removeGameObject(portal);
  }

  /**
   * Update portals each frame (optional - for future features)
   */
  public void tick(long deltaTime) {
    // No custom component, so nothing to update here
  }

  /**
   * Remove all portals
   */
  public void clearAllPortals() {
    if (greenPortal != null) {
      removePortal(greenPortal);
      greenPortal = null;
    }
    if (redPortal != null) {
      removePortal(redPortal);
      redPortal = null;
    }
    System.out.println("Cleared all portals");
  }

  /**
   * Get the exit portal for a given entry portal
   */
  public GameObject getExitPortal(GameObject entryPortal) {
    if (entryPortal == greenPortal) {
      return redPortal;
    } else if (entryPortal == redPortal) {
      return greenPortal;
    }
    return null;
  }

  // Getters
  public GameObject getGreenPortal() { return greenPortal; }
  public GameObject getRedPortal() { return redPortal; }
  public boolean hasGreenPortal() { return greenPortal != null; }
  public boolean hasRedPortal() { return redPortal != null; }
  public int getPortalCount() {
    int count = 0;
    if (greenPortal != null) count++;
    if (redPortal != null) count++;
    return count;
  }
  public boolean hasBothPortals() { return greenPortal != null && redPortal != null; }
  public void setCurrentPortalType(ElementType type) {
    if (type == ElementType.PORTALGREEN || type == ElementType.PORTALRED) {
      this.currentPortalType = type;
    }
  }
  public ElementType getCurrentPortalType() { return currentPortalType; }
  public List<PortalPlacement> getValidPlacements() { return new ArrayList<>(validPlacements); }
  public List<Vec2d> getCorners() { return new ArrayList<>(corners); }

  /**
   * Enum for surface types
   */
  private enum SurfaceType {
    TOP,    // Ceiling
    BOTTOM, // Floor
    LEFT,   // Left wall
    RIGHT   // Right wall
  }

  /**
   * Class to store pre-calculated portal placement information
   */
  public static class PortalPlacement {
    public final Vec2d position;
    public final Vec2d size;
    public final SurfaceType surface;
    public final int row;
    public final int col;

    public PortalPlacement(Vec2d position, Vec2d size, SurfaceType surface, int row, int col) {
      this.position = position;
      this.size = size;
      this.surface = surface;
      this.row = row;
      this.col = col;
    }
  }
}