package engine.system;

import engine.GameObject;
import engine.component.ComponentTag;
import engine.component.SpriteComponent;
import javafx.scene.canvas.GraphicsContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * System responsible for rendering GameObjects with SpriteComponents.
 */
public class GraphicsSystem extends System {

  // Map of draw layers to lists of GameObjects
  // TreeMap keeps layers sorted automatically
  private Map<Integer, List<GameObject>> layerMap;

  public GraphicsSystem() {
    super();
    this.layerMap = new TreeMap<>();
  }

  @Override
  public void addGameObject(GameObject gameObject) {
    // Only add if it has a SpriteComponent
    if (gameObject.hasComponent(ComponentTag.SPRITE)||gameObject.hasComponent(ComponentTag.ANIMATION)) {
      super.addGameObject(gameObject);

      // Add to appropriate layer list using GameObject's layer
      int layer = gameObject.getDrawLayer();
      layerMap.computeIfAbsent(layer, k -> new ArrayList<>()).add(gameObject);
    }
  }

  @Override
  public void removeGameObject(GameObject gameObject) {
    if (gameObject.hasComponent(ComponentTag.SPRITE)||gameObject.hasComponent(ComponentTag.ANIMATION)) {
      // Remove from its current layer
      int layer = gameObject.getDrawLayer();
      List<GameObject> layerList = layerMap.get(layer);
      if (layerList != null) {
        layerList.remove(gameObject);
        // Clean up empty layer lists
        if (layerList.isEmpty()) {
          layerMap.remove(layer);
        }
      }
    }
    super.removeGameObject(gameObject);
  }

  /**
   * Move a GameObject from one layer to another.
   * Call this when an object's draw layer changes (e.g., during dragging).
   */
  public void moveToLayer(GameObject gameObject, int oldLayer, int newLayer) {
    // Remove from old layer
    List<GameObject> oldLayerList = layerMap.get(oldLayer);
    if (oldLayerList != null) {
      oldLayerList.remove(gameObject);
      if (oldLayerList.isEmpty()) {
        layerMap.remove(oldLayer);
      }
    }

    // Add to new layer
    layerMap.computeIfAbsent(newLayer, k -> new ArrayList<>()).add(gameObject);
  }

  @Override
  public void draw(GraphicsContext g) {
    // Get all layer keys and sort them in ascending order
    List<Integer> sortedLayers = new ArrayList<>(layerMap.keySet());
    Collections.sort(sortedLayers);

    for (Integer layer : sortedLayers) {
      List<GameObject> layerObjects = layerMap.get(layer);
      if (layerObjects != null) {
        List<GameObject> objectsCopy = new ArrayList<>(layerObjects);
        for (GameObject obj : objectsCopy) {
          obj.draw(g);
        }
      }
    }
  }

  public boolean shouldRender(GameObject gameObject) {
    return gameObject.hasComponent(ComponentTag.SPRITE);
  }

  public void printLayerMap() {
    java.lang.System.out.println("=== GraphicsSystem LayerMap ===");
    java.lang.System.out.println("Total layers: " + layerMap.size());
    for (Map.Entry<Integer, List<GameObject>> entry : layerMap.entrySet()) {
      int layer = entry.getKey();
      List<GameObject> objects = entry.getValue();
      java.lang.System.out.println("Layer " + layer + ": " + objects.size() + " objects");
      for (GameObject obj : objects) {
        java.lang.System.out.println("    - " + obj.getName());
      }
    }
    java.lang.System.out.println("================================");
  }

}