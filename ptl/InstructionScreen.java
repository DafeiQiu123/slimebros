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
 * Instruction screen showing controls for both players
 */
public class InstructionScreen extends Screen {

  private UIText titleText;
  private UIButton backButton;

  // Fonts
  private Font titleFont;
  private Font headerFont;
  private Font controlFont;
  private Font keyFont;

  public InstructionScreen(App app) {
    super(app);
    setupFonts();
    setupUI();
  }

  private void setupFonts() {
    titleFont = Font.font("Arial", FontWeight.BOLD, 48);
    headerFont = Font.font("Arial", FontWeight.BOLD, 32);
    controlFont = Font.font("Arial", FontWeight.NORMAL, 24);
    keyFont = Font.font("Arial", FontWeight.BOLD, 28);
  }

  private void setupUI() {
    // Title
    titleText = new UIText("CONTROLS", 0, 0);
    titleText.setFont(titleFont);
    titleText.setFillColor(Color.WHITE);
    titleText.setStrokeWidth(0);

    // Back button
    backButton = new UIButton("BACK", 0, 0, 200, 50);
    backButton.setNormalColor(new Color(0.5, 0.3, 0.3, 1.0));
    backButton.setHoverColor(new Color(0.6, 0.4, 0.4, 1.0));
    backButton.setPressedColor(new Color(0.4, 0.2, 0.2, 1.0));
    backButton.setTextColor(Color.WHITE);
    backButton.setStrokeColor(Color.WHITE);
    backButton.setStrokeWidth(2);
    backButton.setOnClick(() -> {
      switchToScreen(App.START_SCREEN);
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
    // Center title at top
    titleText.setPosition(screenSize.x / 2 - 100, 60);

    // Back button at top-left
    backButton.setPosition(30, 30);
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

    // Draw title
    titleText.draw(g);

    // Draw back button
    backButton.draw(g);

    // Calculate layout positions
    double centerX = screenSize.x / 2;
    double player1X = centerX - 300;  // Left side
    double player2X = centerX + 100;  // Right side
    double startY = 140;
    double rowHeight = 60;

    // Draw dividing line
    g.setStroke(Color.GRAY);
    g.setLineWidth(2);
    g.strokeLine(centerX, startY, centerX, startY + rowHeight * 6);

    // Draw Player Headers
    g.setFont(headerFont);
    g.setFill(Color.LIMEGREEN);
    g.fillText("PLAYER 1", player1X, startY);
    g.setFill(Color.RED);
    g.fillText("PLAYER 2", player2X, startY);

    // Draw controls
    double controlY = startY + rowHeight;

    // Move Left
    drawControlRow(g, "Move Left:", "A", player1X, controlY);
    drawControlRowWithArrow(g, "Move Left:", "LEFT", player2X, controlY);

    // Move Right
    controlY += rowHeight;
    drawControlRow(g, "Move Right:", "D", player1X, controlY);
    drawControlRowWithArrow(g, "Move Right:", "RIGHT", player2X, controlY);

    // Jump
    controlY += rowHeight;
    drawControlRow(g, "Jump:", "W", player1X, controlY);
    drawControlRowWithArrow(g, "Jump:", "UP", player2X, controlY);

    // Aiming
    controlY += rowHeight;
    drawControlRow(g, "Aim:", "Q / E", player1X, controlY);
    drawControlRow(g, "Aim:", "J / K", player2X, controlY);

    // Shooting
    controlY += rowHeight;
    drawControlRow(g, "Shoot:", "SPACE", player1X, controlY);
    drawControlRow(g, "Shoot:", "L", player2X, controlY);

    // Draw shared controls at bottom center
    double bottomY = screenSize.y - 120;
    g.setFont(headerFont);
    g.setFill(Color.YELLOW);
    String sharedTitle = "SHARED CONTROLS";
    double sharedTitleWidth = 200;
    g.fillText(sharedTitle, centerX - sharedTitleWidth / 2, bottomY);

    g.setFont(controlFont);
    g.setFill(Color.WHITE);

    // Reset Current Level
    double resetY = bottomY + 40;
    drawCenteredControlRow(g, "Reset Current Level:", "R", centerX, resetY);

    // Quit with Auto Save
    double quitY = bottomY + 80;
    drawCenteredControlRow(g, "Quit with Auto Save:", "ESC", centerX, quitY);
  }

  /**
   * Draw a control row with text key
   */
  private void drawControlRow(GraphicsContext g, String action, String key, double x, double y) {
    // Draw action text
    g.setFont(controlFont);
    g.setFill(Color.LIGHTGRAY);
    g.fillText(action, x, y);

    // Draw key box
    double keyX = x + 130;
    drawKeyBox(g, key, keyX, y - 25, 150, 35);
  }

  /**
   * Draw a control row with arrow key
   */
  private void drawControlRowWithArrow(GraphicsContext g, String action, String direction, double x, double y) {
    // Draw action text
    g.setFont(controlFont);
    g.setFill(Color.LIGHTGRAY);
    g.fillText(action, x, y);

    // Draw arrow key box
    double keyX = x + 130;
    drawArrowKeyBox(g, direction, keyX, y - 25, 150, 35);
  }

  /**
   * Draw a centered control row (for shared controls)
   */
  private void drawCenteredControlRow(GraphicsContext g, String action, String key, double centerX, double y) {
    g.setFont(controlFont);
    g.setFill(Color.LIGHTGRAY);

    double actionWidth = action.length() * 10;
    double keyWidth = getKeyBoxWidth(key);
    double totalWidth = actionWidth + 20 + keyWidth;
    double startX = centerX - totalWidth / 2;

    g.fillText(action, startX, y);
    drawKeyBox(g, key, startX + actionWidth + 20, y - 25, 150, 35);
  }

  /**
   * Draw a key box with text
   */
  private void drawKeyBox(GraphicsContext g, String key, double x, double y, double width, double height) {
    // Box background
    g.setFill(new Color(0.3, 0.3, 0.35, 1.0));
    g.fillRoundRect(x, y, width, height, 8, 8);

    // Box border
    g.setStroke(Color.WHITE);
    g.setLineWidth(2);
    g.strokeRoundRect(x, y, width, height, 8, 8);

    // Key text
    g.setFont(keyFont);
    g.setFill(Color.WHITE);
    double textX = x + (width - key.length() * 12) / 2;
    double textY = y + height - 8;
    g.fillText(key, textX, textY);
  }

  /**
   * Draw an arrow key box
   */
  private void drawArrowKeyBox(GraphicsContext g, String direction, double x, double y, double width, double height) {
    // Box background
    g.setFill(new Color(0.3, 0.3, 0.35, 1.0));
    g.fillRoundRect(x, y, width, height, 8, 8);

    // Box border
    g.setStroke(Color.WHITE);
    g.setLineWidth(2);
    g.strokeRoundRect(x, y, width, height, 8, 8);

    // Draw arrow
    g.setFill(Color.WHITE);
    g.setStroke(Color.WHITE);
    g.setLineWidth(3);

    double centerX = x + width / 2;
    double centerY = y + height / 2;
    double arrowSize = 10;

    switch (direction) {
      case "UP":
        drawUpArrow(g, centerX, centerY, arrowSize);
        break;
      case "DOWN":
        drawDownArrow(g, centerX, centerY, arrowSize);
        break;
      case "LEFT":
        drawLeftArrow(g, centerX, centerY, arrowSize);
        break;
      case "RIGHT":
        drawRightArrow(g, centerX, centerY, arrowSize);
        break;
    }
  }

  private void drawUpArrow(GraphicsContext g, double cx, double cy, double size) {
    // Arrow shaft
    g.strokeLine(cx, cy + size, cx, cy - size / 2);
    // Arrow head
    double[] xPoints = {cx, cx - size * 0.6, cx + size * 0.6};
    double[] yPoints = {cy - size, cy - size / 2, cy - size / 2};
    g.fillPolygon(xPoints, yPoints, 3);
  }

  private void drawDownArrow(GraphicsContext g, double cx, double cy, double size) {
    // Arrow shaft
    g.strokeLine(cx, cy - size, cx, cy + size / 2);
    // Arrow head
    double[] xPoints = {cx, cx - size * 0.6, cx + size * 0.6};
    double[] yPoints = {cy + size, cy + size / 2, cy + size / 2};
    g.fillPolygon(xPoints, yPoints, 3);
  }

  private void drawLeftArrow(GraphicsContext g, double cx, double cy, double size) {
    // Arrow shaft
    g.strokeLine(cx + size, cy, cx - size / 2, cy);
    // Arrow head
    double[] xPoints = {cx - size, cx - size / 2, cx - size / 2};
    double[] yPoints = {cy, cy - size * 0.6, cy + size * 0.6};
    g.fillPolygon(xPoints, yPoints, 3);
  }

  private void drawRightArrow(GraphicsContext g, double cx, double cy, double size) {
    // Arrow shaft
    g.strokeLine(cx - size, cy, cx + size / 2, cy);
    // Arrow head
    double[] xPoints = {cx + size, cx + size / 2, cx + size / 2};
    double[] yPoints = {cy, cy - size * 0.6, cy + size * 0.6};
    g.fillPolygon(xPoints, yPoints, 3);
  }

  private double getKeyBoxWidth(String key) {
    if (key.equals("SPACE")) return 80;
    if (key.equals("ESC")) return 60;
    if (key.length() > 3) return key.length() * 15;
    return 50;
  }

  @Override
  public void onMouseClicked(MouseEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());

    if (backButton.contains(mousePos)) {
      backButton.onMouseClick(e);
    }
  }

  @Override
  public void onMouseMoved(MouseEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());

    if (backButton.contains(mousePos)) {
      backButton.onMouseEnter(e);
    } else {
      backButton.onMouseExit(e);
    }
  }

  @Override
  public void onKeyPressed(KeyEvent e) {
    switch (e.getCode()) {
      case ESCAPE:
      case BACK_SPACE:
        switchToScreen(App.START_SCREEN);
        break;
    }
  }
}