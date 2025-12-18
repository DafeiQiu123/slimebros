package engine;

import javafx.scene.canvas.GraphicsContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import engine.component.Component;
import engine.component.ComponentTag;
import engine.component.TransformComponent;

/**
 * GameObject holding components.
 * Components are stored in priority order for proper update sequencing.
 */
public class GameObject {
  private Map<ComponentTag, Component> componentMap;
  private List<Component> sortedComponents;
  private String name;
  private int drawLayer;
  private Set<String> tags;
  private boolean needsSort;

  public GameObject(String name) {
    this.name = name;
    this.componentMap = new HashMap<>();
    this.sortedComponents = new ArrayList<>();
    this.drawLayer = 10;
    this.tags = new HashSet<>();
    this.needsSort = false;

    // Every GameObject has a transform by default
    addComponent(new TransformComponent());
  }

  public void addComponent(Component c) {
    c.setGameObject(this);
    componentMap.put(c.getTag(), c);
    sortedComponents.add(c);
    needsSort = true;
  }

  public void removeComponent(Component c) {
    componentMap.remove(c.getTag());
    sortedComponents.remove(c);
    c.setGameObject(null);
  }

  public void removeComponent(ComponentTag tag) {
    Component c = componentMap.remove(tag);
    if (c != null) {
      sortedComponents.remove(c);
      c.setGameObject(null);
    }
  }

  public Component getComponent(ComponentTag tag) {
    return componentMap.get(tag);
  }

  public boolean hasComponent(ComponentTag tag) {
    return componentMap.containsKey(tag);
  }

  public TransformComponent getTransform() {
    return (TransformComponent) getComponent(ComponentTag.TRANSFORM);
  }

  /**
   * Sort components by priority if needed
   */
  private void sortComponentsIfNeeded() {
    if (needsSort) {
      sortedComponents.sort((a, b) -> Integer.compare(a.getPriority(), b.getPriority()));
      needsSort = false;
    }
  }

  public void tick(long deltaTime) {
    sortComponentsIfNeeded();
    // Create a copy to avoid concurrent modification issues
    List<Component> componentsCopy = new ArrayList<>(sortedComponents);
    for (Component component : componentsCopy) {
      component.tick(deltaTime);
    }
  }

  public void lateTick() {
    sortComponentsIfNeeded();
    // Create a copy to avoid concurrent modification issues
    List<Component> componentsCopy = new ArrayList<>(sortedComponents);
    for (Component component : componentsCopy) {
      component.lateTick();
    }
  }

  public void draw(GraphicsContext g) {
    for (Component component : sortedComponents) {
      component.draw(g);
    }
  }

  // Tag system methods
  public void addTag(String tag) {
    tags.add(tag);
  }

  public void removeTag(String tag) {
    tags.remove(tag);
  }

  public boolean hasTag(String tag) {
    return tags.contains(tag);
  }

  public Set<String> getTags() {
    return new HashSet<>(tags);
  }

  // Getters and setters
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }

  public int getDrawLayer() { return drawLayer; }
  public void setDrawLayer(int drawLayer) { this.drawLayer = drawLayer; }

  public List<Component> getComponents() { return new ArrayList<>(sortedComponents); }

  @Override
  public String toString() {
    return "GameObject{" +
        "name='" + name + '\'' +
        ", components=" + sortedComponents.size() +
        ", drawLayer=" + drawLayer +
        ", tags=" + tags +
        '}';
  }
}