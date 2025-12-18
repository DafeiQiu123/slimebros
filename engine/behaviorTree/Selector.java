package engine.behaviorTree;

public class Selector extends Composite {

  public Selector() {
    super();
  }

  public Selector(BTNode... children) {
    super(children);
  }

  @Override
  public BTStatus update(float seconds) {
    // If we have a child that was running, continue from there
    if (lastRunning != null) {
      BTStatus status = lastRunning.update(seconds);

      if (status == BTStatus.RUNNING) {
        return BTStatus.RUNNING;
      } else if (status == BTStatus.SUCCESS) {
        lastRunning = null;
        currentChildIndex = 0;
        return BTStatus.SUCCESS;
      }
      // If it failed, continue to next child
      lastRunning = null;
      currentChildIndex++;
    }

    // Update children in order until one succeeds or is running
    for (; currentChildIndex < children.size(); currentChildIndex++) {
      BTNode child = children.get(currentChildIndex);
      BTStatus status = child.update(seconds);

      if (status == BTStatus.SUCCESS) {
        // A child succeeded - selector succeeds
        currentChildIndex = 0;
        return BTStatus.SUCCESS;
      } else if (status == BTStatus.RUNNING) {
        // Child is still running - remember it and return running
        lastRunning = child;
        return BTStatus.RUNNING;
      }
      // If child failed, continue to next child
    }

    // All children failed - selector fails
    currentChildIndex = 0;
    return BTStatus.FAIL;
  }
}