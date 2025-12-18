
package tic;

import engine.Screen;
import engine.ui.UIButton;
import engine.ui.UIText;
import engine.ui.UIRectangle;
import engine.support.Vec2d;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

/**
 * Start screen for tic
 */
public class StartScreen extends Screen {

  private UIText gameTitle;
  private UIButton startButton;
  private UIRectangle background;
  private UIText instructionLine1;
  private UIText instructionLine2;

  public StartScreen(App app) {
    super(app);
    setupUI();
  }

  private void setupUI() {
    // Background
    background = new UIRectangle(new Vec2d(0, 0), new Vec2d(960, 540));
    background.setFillColor(Color.DARKBLUE);
    background.setStrokeWidth(0); // No border

    // Game title - static, no animations
    gameTitle = new UIText("TIC-TAC-TOE", 0, 0);
    gameTitle.setFont(new Font("Arial", 48)); // Smaller font
    gameTitle.setFillColor(Color.WHITE);
    gameTitle.setStrokeWidth(0); // No stroke outline

    // Start button - simple styling
    startButton = new UIButton("START GAME", 0, 0, 160, 50);
    startButton.setNormalColor(Color.GRAY);
    startButton.setHoverColor(Color.LIGHTGRAY);
    startButton.setPressedColor(Color.DARKGRAY);
    startButton.setTextColor(Color.BLACK);
    startButton.setStrokeColor(Color.BLACK);
    startButton.setStrokeWidth(2);

    // Set button action
    startButton.setOnClick(() -> {
      App ticApp = (App) app;
      ticApp.startNewGame();
    });

    // Instruction text using UIText
    instructionLine1 = new UIText("Click START GAME or press SPACE to begin", 0, 0);
    instructionLine1.setFont(new Font("Arial", 14));
    instructionLine1.setFillColor(Color.WHITE);
    instructionLine1.setStrokeWidth(0);

    instructionLine2 = new UIText("Press ESC to exit", 0, 0);
    instructionLine2.setFont(new Font("Arial", 14));
    instructionLine2.setFillColor(Color.WHITE);
    instructionLine2.setStrokeWidth(0);
  }

  @Override
  public void onEnter() {
    // Position elements based on current screen size
    updateLayout();
  }

  @Override
  public void onResize(Vec2d newSize) {
    super.onResize(newSize);
    updateLayout();
  }

  private void updateLayout() {
    // Update background size
    background.resize(screenSize);

    // Center the title
    gameTitle.setPosition(screenSize.x / 2 - 144, screenSize.y / 2 - 50);

    // Center the start button
    startButton.setPosition(screenSize.x / 2 - 80, screenSize.y / 2 + 20);

    // Position instruction text at the bottom
    instructionLine1.setPosition(screenSize.x / 2 - 130, screenSize.y - 40);
    instructionLine2.setPosition(screenSize.x / 2 - 50, screenSize.y - 20);
  }

  @Override
  public void onTick(long nanosSincePreviousTick) {
    // No animations - title stays static
  }

  @Override
  public void onDraw(GraphicsContext g) {
    // Draw all UI elements - each handles its own save/restore
    background.draw(g);
    gameTitle.draw(g);
    startButton.draw(g);
    instructionLine1.draw(g);
    instructionLine2.draw(g);
  }

  @Override
  public void onMouseClicked(MouseEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());

    // Check if start button was clicked
    if (startButton.contains(mousePos)) {
      startButton.onMouseClick(e);
    }
  }

  @Override
  public void onMouseMoved(MouseEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());

    // Handle button hover effects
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
        App ticApp = (App) app;
        ticApp.startNewGame();
        break;
      case ESCAPE:
        System.exit(0);
        break;
    }
  }
}