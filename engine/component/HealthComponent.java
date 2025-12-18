package engine.component;

/**
 * Component that manages health/hit points for GameObjects.
 * Supports damage, healing, and death callbacks.
 */
public class HealthComponent extends Component {

  private int maxHealth;
  private int currentHealth;
  private boolean isDead;

  public HealthComponent(int maxHealth) {
    super(ComponentTag.HEALTH);
    this.maxHealth = maxHealth;
    this.currentHealth = maxHealth;
    this.isDead = false;
  }

  /**
   * Deal damage to this entity
   * return true if the entity died from this damage
   */
  public boolean takeDamage(int amount) {
    if (isDead || amount <= 0) {
      return false;
    }

    currentHealth -= amount;

    if (currentHealth <= 0) {
      currentHealth = 0;
      isDead = true;
      onDeath();
      return true;
    }

    onDamaged(amount);
    return false;
  }

  protected void onDamaged(int amount) {
    // Default: print to console
    if (gameObject != null) {
      java.lang.System.out.println(gameObject.getName() + " took " + amount +
          " damage! (" + currentHealth + "/" + maxHealth + " HP)");
    }
  }

  protected void onDeath() {
    // Default: print to console
    if (gameObject != null) {
      java.lang.System.out.println(gameObject.getName() + " died!");
    }
  }

  // Getters and setters
  public int getMaxHealth() {
    return maxHealth;
  }

  public int getCurrentHealth() {
    return currentHealth;
  }


  public boolean isAlive() {
    return !isDead;
  }


  @Override
  public String toString() {
    return "HealthComponent{" +
        "HP=" + currentHealth + "/" + maxHealth +
        ", dead=" + isDead +
        '}';
  }
}
