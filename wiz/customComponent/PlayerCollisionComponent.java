package wiz.customComponent;

import engine.collision.CollisionInfo;
import engine.collision.Shape;
import engine.component.CollisionComponent;
import engine.component.ComponentTag;
import engine.component.HealthComponent;
import java.util.HashMap;
import java.util.Map;

/**
 * Custom collision component for the player that handles:
 * - Water collision (death)
 * - Enemy collision (damage with cooldown)
 *
 * NO LONGER has reference to GameScreen - uses callback interface instead.
 */
public class PlayerCollisionComponent extends CollisionComponent {

  private Map<String, Long> damageCooldowns;
  private static final long DAMAGE_COOLDOWN_MS = 1000; // 1 second cooldown

  // Callback interface for when player dies
  private Runnable onPlayerDeath;

  public PlayerCollisionComponent(Shape shape, int layer, boolean isStatic) {
    super(shape, layer, isStatic);
    this.damageCooldowns = new HashMap<>();
    this.onPlayerDeath = null;
  }

  /**
   * Set callback to be called when player dies (to water or damage)
   */
  public void setOnPlayerDeath(Runnable callback) {
    this.onPlayerDeath = callback;
  }

  @Override
  public void onCollision(CollisionInfo info) {
    // First, apply normal collision physics (MTV)
    super.onCollision(info);

    // Check if colliding with water
    if (info.getOther().hasTag("Water")) {
      handleWaterCollision();
      return;
    }

    // Check if colliding with enemy
    if (info.getOther().hasTag("Enemy")) {
      handleEnemyCollision(info);
    }
  }

  /**
   * Handle water collision - win
   */
  private void handleWaterCollision() {
    System.out.println("Player touched water! You Win!!!!!!!!!!!!");
    if (onPlayerDeath != null) {
      onPlayerDeath.run();
    }
  }

  /**
   * Handle collision with enemy
   */
  private void handleEnemyCollision(CollisionInfo info) {
    String enemyName = info.getOtherName();
    long currentTime = System.currentTimeMillis();

    // Check cooldown for this specific enemy
    Long lastDamageTime = damageCooldowns.get(enemyName);
    if (lastDamageTime != null && (currentTime - lastDamageTime) < DAMAGE_COOLDOWN_MS) {
      return; // Still on cooldown
    }

    // Deal damage to player
    HealthComponent playerHealth =
        (HealthComponent) gameObject.getComponent(ComponentTag.HEALTH);

    if (playerHealth != null && playerHealth.isAlive()) {
      boolean died = playerHealth.takeDamage(1);

      // Update cooldown
      damageCooldowns.put(enemyName, currentTime);

      if (died) {
        System.out.println("Player killed by enemy collision!");
        if (onPlayerDeath != null) {
          onPlayerDeath.run();
        }
      } else {
        System.out.println("Player hit by " + enemyName + "! Health: " +
            playerHealth.getCurrentHealth() + "/" + playerHealth.getMaxHealth());
      }
    }
  }

  @Override
  public void onCollisionExit(CollisionInfo info) {
    // Clean up cooldown when enemy stops touching player
    if (info.getOther().hasTag("Enemy")) {
      String enemyName = info.getOtherName();
      damageCooldowns.remove(enemyName);
    }
  }
}