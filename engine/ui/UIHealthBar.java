package engine.ui;

import engine.component.HealthComponent;
import engine.support.Vec2d;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/**
 * UI element that displays a health bar.
 * Shows current/max health with a colored bar and text.
 */
public class UIHealthBar extends UIElement {

  private HealthComponent healthComponent;
  private Color healthColor;
  private Color backgroundColor;
  private Color borderColor;
  private Font font;

  public UIHealthBar(Vec2d position, Vec2d size, HealthComponent healthComponent, Color healthColor) {
    super(position, size);
    this.healthComponent = healthComponent;
    this.healthColor = healthColor;
    this.backgroundColor = Color.DARKGRAY;
    this.borderColor = Color.BLACK;
    this.font = new Font("Arial", 16);
    this.strokeWidth = 2;
  }

  @Override
  protected void drawElement(GraphicsContext g) {
    if (healthComponent == null) {
      return;
    }

    int currentHealth = healthComponent.getCurrentHealth();
    int maxHealth = healthComponent.getMaxHealth();

    // Calculate health percentage
    double healthPercent = (double) currentHealth / maxHealth;
    healthPercent = Math.max(0, Math.min(1, healthPercent)); // Clamp 0-1

    // Draw background
    g.setFill(backgroundColor);
    g.fillRect(0, 0, size.x, size.y);

    // Draw health bar
    g.setFill(healthColor);
    double barWidth = size.x * healthPercent;
    g.fillRect(0, 0, barWidth, size.y);

    // Draw border
    g.setStroke(borderColor);
    g.setLineWidth(strokeWidth);
    g.strokeRect(0, 0, size.x, size.y);

    // Draw health text
    g.setFill(Color.WHITE);
    g.setFont(font);
    g.setTextAlign(TextAlignment.CENTER);

    String healthText = currentHealth + " / " + maxHealth;
    double textX = size.x / 2;
    double textY = size.y / 2 + font.getSize() / 3;

    // Draw text with black outline for visibility
    g.setStroke(Color.BLACK);
    g.setLineWidth(3);
    g.strokeText(healthText, textX, textY);
    g.setFill(Color.WHITE);
    g.fillText(healthText, textX, textY);
  }

  // Setters for customization
  public void setHealthColor(Color color) {
    this.healthColor = color;
  }

  public void setBackgroundColor(Color color) {
    this.backgroundColor = color;
  }

  public void setBorderColor(Color color) {
    this.borderColor = color;
  }

  public void setFont(Font font) {
    this.font = font;
  }

  public void setHealthComponent(HealthComponent healthComponent) {
    this.healthComponent = healthComponent;
  }
}