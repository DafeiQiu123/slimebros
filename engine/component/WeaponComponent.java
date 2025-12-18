package engine.component;

import ptl.ElementType;

/**
 * Component for instant hitscan weapons (raycast-based).
 */
public class WeaponComponent extends Component {

  private int damage;
  private float range;
  private double cooldown;
  private double timeSinceShot;
  private String owner;
  private ElementType portalType; // Which portal this weapon creates

  public WeaponComponent(int damage, float range, double cooldown, String owner) {
    super(ComponentTag.WEAPON);
    this.damage = damage;
    this.range = range;
    this.cooldown = cooldown;
    this.timeSinceShot = cooldown;
    this.owner = owner;
    this.portalType = null; // No portal by default
  }

  public WeaponComponent(int damage, float range, double cooldown, String owner, ElementType portalType) {
    super(ComponentTag.WEAPON);
    this.damage = damage;
    this.range = range;
    this.cooldown = cooldown;
    this.timeSinceShot = cooldown;
    this.owner = owner;
    this.portalType = portalType;
  }

  @Override
  public void tick(long deltaTime) {
    double deltaSeconds = deltaTime / 1_000_000_000.0;
    timeSinceShot += deltaSeconds;
  }

  public boolean canShoot() {
    return timeSinceShot >= cooldown;
  }

  public void shoot() {
    timeSinceShot = 0;
  }

  public int getDamage() {
    return damage;
  }

  public float getRange() {
    return range;
  }

  public String getOwner() {
    return owner;
  }

  public ElementType getPortalType() {
    return portalType;
  }

  public void setPortalType(ElementType portalType) {
    this.portalType = portalType;
  }
}