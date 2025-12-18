package engine.behaviorTree;

public abstract class Action implements BTNode {

  @Override
  public abstract BTStatus update(float seconds);

  @Override
  public void reset() {
    // Default: do nothing
    // Override in subclasses if needed
  }
}
