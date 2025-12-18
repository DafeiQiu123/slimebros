package engine.component;

import engine.SpriteSheet;

/**
 * Component that handles simple sprite sheet animation.
 * Inherits from SpriteComponent
 */
public class AnimationComponent extends SpriteComponent {

  private int totalFrames;        // Total number of frames in the sprite sheet
  private long frameDuration;     // Duration of each frame in milliseconds
  private long timeSinceLastFrame;
  private int currentFrameIndex;

  public AnimationComponent(SpriteSheet spriteSheet, long frameDuration) {
    super(spriteSheet, 0, 0);
    this.tag = ComponentTag.ANIMATION;
    this.totalFrames = spriteSheet.getColumns() * spriteSheet.getRows();
    this.frameDuration = frameDuration;
    this.timeSinceLastFrame = 0;
    this.currentFrameIndex = 0;
  }

  public AnimationComponent(SpriteSheet spriteSheet, long frameDuration, int drawLayer) {

    super(spriteSheet, 0, 0, drawLayer);
    this.tag = ComponentTag.ANIMATION;
    this.totalFrames = spriteSheet.getColumns() * spriteSheet.getRows();
    this.frameDuration = frameDuration;
    this.timeSinceLastFrame = 0;
    this.currentFrameIndex = 0;
  }

  @Override
  public void tick(long deltaTime) {
    // Convert nanoseconds to milliseconds
    long deltaMillis = deltaTime / 1_000_000;
    timeSinceLastFrame += deltaMillis;
    // Check if it's time to advance to the next frame
    if (timeSinceLastFrame >= frameDuration) {
      timeSinceLastFrame = 0;
      currentFrameIndex = (currentFrameIndex + 1) % totalFrames;

      // Update sprite to show current frame
      int col = currentFrameIndex % spriteSheet.getColumns();
      int row = currentFrameIndex / spriteSheet.getColumns();
      setSprite(col, row);
    }
  }

  // Getters
  public int getCurrentFrameIndex() {
    return currentFrameIndex;
  }

  public long getFrameDuration() {
    return frameDuration;
  }

  public void setFrameDuration(long frameDuration) {
    this.frameDuration = frameDuration;
  }
}