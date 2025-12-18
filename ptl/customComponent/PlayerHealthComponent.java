package ptl.customComponent;

import engine.component.HealthComponent;

/**
 * Custom health component for the player.
 * Uses callback interface instead of GameScreen reference.
 */
public class PlayerHealthComponent extends HealthComponent {

  private Runnable onPlayerDeath;

  public PlayerHealthComponent(int maxHealth) {
    super(maxHealth);
    this.onPlayerDeath = null;
  }

  /**
   * Set callback to be called when player dies
   */
  public void setOnPlayerDeath(Runnable callback) {
    this.onPlayerDeath = callback;
  }

  @Override
  protected void onDeath() {
    super.onDeath(); // Print death message

    System.out.println("Player died! Game Over!");

    if (onPlayerDeath != null) {
      onPlayerDeath.run();
    }
  }

  @Override
  protected void onDamaged(int amount) {
    // Custom damage feedback
    if (gameObject != null) {
      int current = getCurrentHealth();
      int max = getMaxHealth();

      System.out.println("PLAYER HIT! -" + amount + " HP [" +
          current + "/" + max + "]");
    }
  }
}