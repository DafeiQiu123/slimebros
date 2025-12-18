package engine.behaviorTree;
public class Sequence extends Composite {

  public Sequence() {
    super();
  }

  public Sequence(BTNode... children) {
    super(children);
  }

  @Override
  public BTStatus update(float seconds) {
    // If we have a child that was running, continue from there
    if (lastRunning != null) {
      BTStatus status = lastRunning.update(seconds);

      if (status == BTStatus.RUNNING) {
        return BTStatus.RUNNING;
      } else if (status == BTStatus.FAIL) {
        lastRunning = null;
        currentChildIndex = 0;
        return BTStatus.FAIL;
      }
      // If it succeeded, continue to next child
      lastRunning = null;
      currentChildIndex++;
    }

    // Update children in order until one fails or is running
    for (; currentChildIndex < children.size(); currentChildIndex++) {
      BTNode child = children.get(currentChildIndex);
      BTStatus status = child.update(seconds);

      if (status == BTStatus.FAIL) {
        // A child failed - sequence fails
        currentChildIndex = 0;
        return BTStatus.FAIL;
      } else if (status == BTStatus.RUNNING) {
        // Child is still running - remember it and return running
        lastRunning = child;
        return BTStatus.RUNNING;
      }
      // If child succeeded, continue to next child
    }

    // All children succeeded - sequence succeeds
    currentChildIndex = 0;
    return BTStatus.SUCCESS;
  }
}