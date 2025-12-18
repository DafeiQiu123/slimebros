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

/**
 * Start screen for ptl game with New Game, Load Save, and Instructions options
 */
public class StartScreen extends Screen {

  private UIText gameTitle;
  private UIButton newGameButton;
  private UIButton loadSaveButton;
  private UIButton instructionsButton;

  public StartScreen(App app) {
    super(app);
    setupUI();
  }

  private void setupUI() {
    // Game title
    gameTitle = new UIText("SLIME BROS", 0, 0);
    gameTitle.setFont(new Font("Arial", 56));
    gameTitle.setFillColor(Color.WHITE);
    gameTitle.setStrokeWidth(0);

    // New Game button
    newGameButton = new UIButton("START NEW GAME", 0, 0, 300, 60);
    newGameButton.setNormalColor(new Color(0.2, 0.6, 0.4, 1.0));
    newGameButton.setHoverColor(new Color(0.3, 0.7, 0.5, 1.0));
    newGameButton.setPressedColor(new Color(0.1, 0.5, 0.3, 1.0));
    newGameButton.setTextColor(Color.WHITE);
    newGameButton.setStrokeColor(Color.WHITE);
    newGameButton.setStrokeWidth(2);
    newGameButton.setOnClick(() -> {
      App ptlApp = (App) app;
      ptlApp.startNewGame(1); // Default to seed 1
    });

    // Load Save button
    loadSaveButton = new UIButton("LOAD FROM SAVE", 0, 0, 300, 60);
    loadSaveButton.setNormalColor(new Color(0.6, 0.4, 0.2, 1.0));
    loadSaveButton.setHoverColor(new Color(0.7, 0.5, 0.3, 1.0));
    loadSaveButton.setPressedColor(new Color(0.5, 0.3, 0.1, 1.0));
    loadSaveButton.setTextColor(Color.WHITE);
    loadSaveButton.setStrokeColor(Color.WHITE);
    loadSaveButton.setStrokeWidth(2);
    loadSaveButton.setOnClick(() -> {
      App ptlApp = (App) app;
      ptlApp.loadGameFromSave("savegame.xml");
    });

    // Instructions button
    instructionsButton = new UIButton("INSTRUCTIONS", 0, 0, 300, 60);
    instructionsButton.setNormalColor(new Color(0.3, 0.3, 0.6, 1.0));
    instructionsButton.setHoverColor(new Color(0.4, 0.4, 0.7, 1.0));
    instructionsButton.setPressedColor(new Color(0.2, 0.2, 0.5, 1.0));
    instructionsButton.setTextColor(Color.WHITE);
    instructionsButton.setStrokeColor(Color.WHITE);
    instructionsButton.setStrokeWidth(2);
    instructionsButton.setOnClick(() -> {
      switchToScreen(App.INSTRUCTION_SCREEN);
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
    gameTitle.setPosition(screenSize.x / 2 - 165, screenSize.y / 2 - 180);

    // Center the buttons vertically spaced
    newGameButton.setPosition(screenSize.x / 2 - 150, screenSize.y / 2 - 60);
    loadSaveButton.setPosition(screenSize.x / 2 - 150, screenSize.y / 2 + 20);
    instructionsButton.setPosition(screenSize.x / 2 - 150, screenSize.y / 2 + 100);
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
    newGameButton.draw(g);
    loadSaveButton.draw(g);
    instructionsButton.draw(g);
  }

  @Override
  public void onMouseClicked(MouseEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());

    if (newGameButton.contains(mousePos)) {
      newGameButton.onMouseClick(e);
    } else if (loadSaveButton.contains(mousePos)) {
      loadSaveButton.onMouseClick(e);
    } else if (instructionsButton.contains(mousePos)) {
      instructionsButton.onMouseClick(e);
    }
  }

  @Override
  public void onMouseMoved(MouseEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());

    // Update hover states
    if (newGameButton.contains(mousePos)) {
      newGameButton.onMouseEnter(e);
    } else {
      newGameButton.onMouseExit(e);
    }

    if (loadSaveButton.contains(mousePos)) {
      loadSaveButton.onMouseEnter(e);
    } else {
      loadSaveButton.onMouseExit(e);
    }

    if (instructionsButton.contains(mousePos)) {
      instructionsButton.onMouseEnter(e);
    } else {
      instructionsButton.onMouseExit(e);
    }
  }

  @Override
  public void onKeyPressed(KeyEvent e) {
    switch (e.getCode()) {
      case DIGIT1:
      case NUMPAD1:
      case N:
        App ptlApp1 = (App) app;
        ptlApp1.startNewGame(1);
        break;
      case L:
        App ptlApp2 = (App) app;
        ptlApp2.loadGameFromSave("savegame.xml");
        break;
      case I:
        switchToScreen(App.INSTRUCTION_SCREEN);
        break;
      case ESCAPE:
        System.exit(0);
        break;
    }
  }
}