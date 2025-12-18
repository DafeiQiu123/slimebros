package wiz;

import engine.Screen;
import engine.support.Vec2d;
import engine.ui.UIButton;
import engine.ui.UIText;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

/**
 * Start screen for Wiz game with seed selection buttons
 */
public class StartScreen extends Screen {

  private UIText gameTitle;
  private UIButton seed1Button;
  private UIButton seed2Button;
  private UIButton seed3Button;

  public StartScreen(App app) {
    super(app);
    setupUI();
  }

  private void setupUI() {
    // Game title
    gameTitle = new UIText("THE SLIME", 0, 0);
    gameTitle.setFont(new Font("Arial", 56));
    gameTitle.setFillColor(Color.WHITE);
    gameTitle.setStrokeWidth(0);

    // Seed 1 button
    seed1Button = new UIButton("START WITH SEED 1", 0, 0, 300, 60);
    seed1Button.setNormalColor(new Color(0.2, 0.4, 0.6, 1.0));
    seed1Button.setHoverColor(new Color(0.3, 0.5, 0.7, 1.0));
    seed1Button.setPressedColor(new Color(0.1, 0.3, 0.5, 1.0));
    seed1Button.setTextColor(Color.WHITE);
    seed1Button.setStrokeColor(Color.WHITE);
    seed1Button.setStrokeWidth(2);
    seed1Button.setOnClick(() -> {
      App wizApp = (App) app;
      wizApp.startNewGame(1);
    });

    // Seed 2 button
    seed2Button = new UIButton("START WITH SEED 2", 0, 0, 300, 60);
    seed2Button.setNormalColor(new Color(0.2, 0.6, 0.4, 1.0));
    seed2Button.setHoverColor(new Color(0.3, 0.7, 0.5, 1.0));
    seed2Button.setPressedColor(new Color(0.1, 0.5, 0.3, 1.0));
    seed2Button.setTextColor(Color.WHITE);
    seed2Button.setStrokeColor(Color.WHITE);
    seed2Button.setStrokeWidth(2);
    seed2Button.setOnClick(() -> {
      App wizApp = (App) app;
      wizApp.startNewGame(2);
    });

    // Seed 3 button
    seed3Button = new UIButton("START WITH SEED 3", 0, 0, 300, 60);
    seed3Button.setNormalColor(new Color(0.6, 0.2, 0.4, 1.0));
    seed3Button.setHoverColor(new Color(0.7, 0.3, 0.5, 1.0));
    seed3Button.setPressedColor(new Color(0.5, 0.1, 0.3, 1.0));
    seed3Button.setTextColor(Color.WHITE);
    seed3Button.setStrokeColor(Color.WHITE);
    seed3Button.setStrokeWidth(2);
    seed3Button.setOnClick(() -> {
      App wizApp = (App) app;
      wizApp.startNewGame(3);
    });

    updateLayout();
  }

  @Override
  public void onEnter() {
    updateLayout();
  }

  @Override
  public void onResize(Vec2d newSize) {
    super.onResize(newSize);
    updateLayout();
  }

  private void updateLayout() {
    // Center the title
    gameTitle.setPosition(screenSize.x / 2 - 150, screenSize.y / 2 - 150);

    // Center the buttons vertically spaced
    seed1Button.setPosition(screenSize.x / 2 - 150, screenSize.y / 2 - 30);
    seed2Button.setPosition(screenSize.x / 2 - 150, screenSize.y / 2 + 50);
    seed3Button.setPosition(screenSize.x / 2 - 150, screenSize.y / 2 + 130);
  }

  @Override
  public void onTick(long nanosSincePreviousTick) {
    // No animations needed
  }

  @Override
  public void onDraw(GraphicsContext g) {
    // Dark background
    g.setFill(new Color(0.1, 0.1, 0.15, 1.0));
    g.fillRect(0, 0, screenSize.x, screenSize.y);

    // Draw UI elements
    gameTitle.draw(g);
    seed1Button.draw(g);
    seed2Button.draw(g);
    seed3Button.draw(g);
  }

  @Override
  public void onMouseClicked(MouseEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());

    if (seed1Button.contains(mousePos)) {
      seed1Button.onMouseClick(e);
    } else if (seed2Button.contains(mousePos)) {
      seed2Button.onMouseClick(e);
    } else if (seed3Button.contains(mousePos)) {
      seed3Button.onMouseClick(e);
    }
  }

  @Override
  public void onMouseMoved(MouseEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());

    // Update hover states
    if (seed1Button.contains(mousePos)) {
      seed1Button.onMouseEnter(e);
    } else {
      seed1Button.onMouseExit(e);
    }

    if (seed2Button.contains(mousePos)) {
      seed2Button.onMouseEnter(e);
    } else {
      seed2Button.onMouseExit(e);
    }

    if (seed3Button.contains(mousePos)) {
      seed3Button.onMouseEnter(e);
    } else {
      seed3Button.onMouseExit(e);
    }
  }

  @Override
  public void onKeyPressed(KeyEvent e) {
    switch (e.getCode()) {
      case DIGIT1:
      case NUMPAD1:
        App wizApp1 = (App) app;
        wizApp1.startNewGame(1);
        break;
      case DIGIT2:
      case NUMPAD2:
        App wizApp2 = (App) app;
        wizApp2.startNewGame(2);
        break;
      case DIGIT3:
      case NUMPAD3:
        App wizApp3 = (App) app;
        wizApp3.startNewGame(3);
        break;
      case ESCAPE:
        System.exit(0);
        break;
    }
  }
}