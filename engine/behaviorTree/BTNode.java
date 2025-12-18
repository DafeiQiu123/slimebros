package engine.behaviorTree;

public interface BTNode {
  BTStatus update(float seconds);
  void reset();
}
