package engine.behaviorTree;

public abstract class Condition implements BTNode {

  @Override
  public abstract BTStatus update(float seconds);

  @Override
  public void reset() {
    // Default: do nothing
    // Override in subclasses if needed
  }
}