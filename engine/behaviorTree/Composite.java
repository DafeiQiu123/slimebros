package engine.behaviorTree;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * composite nodes
 */
public abstract class Composite implements BTNode {
  protected List<BTNode> children;
  protected BTNode lastRunning;
  protected int currentChildIndex;

  public Composite() {
    this.children = new ArrayList<>();
    this.lastRunning = null;
    this.currentChildIndex = 0;
  }

  public Composite(BTNode... children) {
    this();
    this.children.addAll(Arrays.asList(children));
  }

  @Override
  public void reset() {
    lastRunning = null;
    currentChildIndex = 0;
    for (BTNode child : children) {
      child.reset();
    }
  }
}
