package alc;

import engine.Screen;
import engine.support.Vec2d;
import engine.ui.UIButton;
import engine.ui.UIRectangle;
import engine.ui.UIText;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

/**
 * Start screen for Little Alchemy
 */
public class StartScreen extends Screen {

  private UIText gameTitle;
  private UIButton startButton;
  private UIRectangle background;
  private UIText instructionLine;

  public StartScreen(App app) {
    super(app);
    setupUI();
  }

  private void setupUI() {
    // Background
    background = new UIRectangle(new Vec2d(0, 0), new Vec2d(1920, 1080));
    background.setFillColor(new Color(0.2, 0.3, 0.4, 1.0));
    background.setStrokeWidth(0);

    // Game title
    gameTitle = new UIText("Little Alchemy", 0, 0);
    gameTitle.setFont(new Font("Arial", 56));
    gameTitle.setFillColor(Color.WHITE);
    gameTitle.setStrokeWidth(0);

    // Start button
    startButton = new UIButton("START GAME", 0, 0, 200, 50);
    startButton.setNormalColor(new Color(0.3, 0.6, 0.8, 1.0));
    startButton.setHoverColor(new Color(0.4, 0.7, 0.9, 1.0));
    startButton.setPressedColor(new Color(0.2, 0.5, 0.7, 1.0));
    startButton.setTextColor(Color.WHITE);
    startButton.setStrokeColor(Color.WHITE);
    startButton.setStrokeWidth(2);

    // Set button action
    startButton.setOnClick(() -> {
      App alcApp = (App) app;
      alcApp.startNewGame();
    });

    // Instruction text
    instructionLine = new UIText("Press SPACE to begin or ESC to exit", 0, 0);
    instructionLine.setFont(new Font("Arial", 14));
    instructionLine.setFillColor(Color.WHITE);
    instructionLine.setStrokeWidth(0);
  }

  @Override
  public void onEnter() {
    updateLayout();
  }


  @Override
  public void onResize(Vec2d newSize) {
    super.onResize(newSize);

//    // Add text resizing
//    double scaleFactor = newSize.y / 540.0;
//    gameTitle.resize(56 * scaleFactor);
//    instructionLine.resize(16 * scaleFactor);

    updateLayout();
  }

  private void updateLayout() {
    // Update background size
    background.resize(screenSize);

    // Center the title
    gameTitle.setPosition(screenSize.x / 2 - 170, screenSize.y / 2 - 80);

    // Center the start button
    startButton.setPosition(screenSize.x / 2 - 100, screenSize.y / 2 + 20);

    // Position instruction text
    instructionLine.setPosition(screenSize.x / 2 - 110, screenSize.y - 40);
  }

  @Override
  public void onTick(long nanosSincePreviousTick) {
    // No animations needed for now
  }

  @Override
  public void onDraw(GraphicsContext g) {
    // Draw all UI elements
    background.draw(g);
    gameTitle.draw(g);
    startButton.draw(g);
    instructionLine.draw(g);
  }

  @Override
  public void onMouseClicked(MouseEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());

    if (startButton.contains(mousePos)) {
      startButton.onMouseClick(e);
    }
  }

  @Override
  public void onMouseMoved(MouseEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());

    if (startButton.contains(mousePos)) {
      startButton.onMouseEnter(e);
    } else {
      startButton.onMouseExit(e);
    }
  }

  @Override
  public void onKeyPressed(KeyEvent e) {
    switch (e.getCode()) {
      case SPACE:
      case ENTER:
        App alcApp = (App) app;
        alcApp.startNewGame();
        break;
      case ESCAPE:
        System.exit(0);
        break;
    }
  }
}