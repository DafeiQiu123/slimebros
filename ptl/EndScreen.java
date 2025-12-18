package ptl;

import engine.Screen;
import engine.support.Vec2d;
import engine.ui.UIButton;
import engine.ui.UIText;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * End screen shown when all levels are completed
 */
public class EndScreen extends Screen {

  private UIText thanksText;
  private UIText congratsText;
  private UIButton menuButton;

  // Animation
  private double animationTime = 0;

  public EndScreen(App app) {
    super(app);
    setupUI();
  }

  private void setupUI() {
    // Congratulations text
    congratsText = new UIText("CONGRATULATIONS!", 0, 0);
    congratsText.setFont(Font.font("Arial", FontWeight.BOLD, 48));
    congratsText.setFillColor(Color.GOLD);
    congratsText.setStrokeWidth(0);

    // Thanks for playing text
    thanksText = new UIText("THANKS FOR PLAYING", 0, 0);
    thanksText.setFont(Font.font("Arial", FontWeight.BOLD, 64));
    thanksText.setFillColor(Color.WHITE);
    thanksText.setStrokeWidth(0);

    // Return to menu button
    menuButton = new UIButton("RETURN TO MENU", 0, 0, 300, 60);
    menuButton.setNormalColor(new Color(0.2, 0.5, 0.3, 1.0));
    menuButton.setHoverColor(new Color(0.3, 0.6, 0.4, 1.0));
    menuButton.setPressedColor(new Color(0.1, 0.4, 0.2, 1.0));
    menuButton.setTextColor(Color.WHITE);
    menuButton.setStrokeColor(Color.WHITE);
    menuButton.setStrokeWidth(2);
    menuButton.setOnClick(() -> {
      switchToScreen(App.START_SCREEN);
    });

    updateLayout();
  }

  @Override
  public void onEnter() {
    animationTime = 0;
    updateLayout();
  }

  @Override
  public void onResize(Vec2d newSize) {
    super.onResize(newSize);
    updateLayout();
  }

  private void updateLayout() {
    // Center congratulations text
    congratsText.setPosition(screenSize.x / 2 - 250, screenSize.y / 2 - 120);

    // Center thanks text
    thanksText.setPosition(screenSize.x / 2 - 350, screenSize.y / 2);

    // Center menu button below
    menuButton.setPosition(screenSize.x / 2 - 150, screenSize.y / 2 + 100);
  }

  @Override
  public void onTick(long nanosSincePreviousTick) {
    // Update animation time for effects
    animationTime += nanosSincePreviousTick / 1_000_000_000.0;
  }

  @Override
  public void onDraw(GraphicsContext g) {
    // Dark gradient background
    g.setFill(new Color(0.05, 0.05, 0.1, 1.0));
    g.fillRect(0, 0, screenSize.x, screenSize.y);

    // Draw animated stars/particles in background
    drawStars(g);

    // Draw UI elements
    congratsText.draw(g);
    thanksText.draw(g);
    menuButton.draw(g);

  }

  /**
   * Draw animated background stars
   */
  private void drawStars(GraphicsContext g) {
    g.setFill(Color.WHITE);

    // Create pseudo-random stars based on fixed positions
    for (int i = 0; i < 50; i++) {
      double x = (i * 137.5) % screenSize.x;
      double y = (i * 97.3) % screenSize.y;

      // Twinkle effect
      double brightness = 0.3 + 0.7 * Math.abs(Math.sin(animationTime * 2 + i));
      g.setFill(new Color(1, 1, 1, brightness));

      double size = 2 + (i % 3);
      g.fillOval(x, y, size, size);
    }
  }


  @Override
  public void onMouseClicked(MouseEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());

    if (menuButton.contains(mousePos)) {
      menuButton.onMouseClick(e);
    }
  }

  @Override
  public void onMouseMoved(MouseEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());

    if (menuButton.contains(mousePos)) {
      menuButton.onMouseEnter(e);
    } else {
      menuButton.onMouseExit(e);
    }
  }

  @Override
  public void onKeyPressed(KeyEvent e) {
    switch (e.getCode()) {
      case ENTER:
      case SPACE:
      case ESCAPE:
        switchToScreen(App.START_SCREEN);
        break;
    }
  }
}