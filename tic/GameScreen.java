package tic;

import engine.Screen;
import engine.ui.UIX;
import engine.ui.UIO;
import engine.ui.UIText;
import engine.ui.UIRectangle;
import engine.support.Vec2d;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

/**
 * Main game screen for tic with turn timer
 */
public class GameScreen extends Screen {

  // Game state
  private char[][] board = new char[3][3];
  private char currentPlayer = 'X';
  private boolean gameOver = false;
  private String winner = null;

  // Timer state
  private static final long TURN_TIME_LIMIT = 10_000_000_000L; // 10 seconds in nanoseconds
  private long currentTurnStartTime = 0;
  private long timeRemaining = TURN_TIME_LIMIT;

  // Hover state
  private int hoverRow = -1;
  private int hoverCol = -1;

  // UI elements for game pieces
  private UIX[][] xElements = new UIX[3][3];
  private UIO[][] oElements = new UIO[3][3];

  // UI text elements
  private UIText statusMessage;
  private UIText instructionMessage;
  private UIText timerText;

  // Timer bar elements
  private UIRectangle timerBarBackground;
  private UIRectangle timerBarForeground;

  // Board layout
  private double boardSize;
  private double boardStartX;
  private double boardStartY;
  private double cellSize;

  public GameScreen(App app) {
    super(app);
    resetGame();
    initializeUIElements();
    setupUIText();
    setupTimerUI();
  }

  private void initializeUIElements() {
    // Create UI elements for all board positions
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 3; col++) {
        xElements[row][col] = new UIX(0, 0, 50, 50);
        xElements[row][col].setStrokeColor(Color.DARKRED);
        xElements[row][col].setLineThickness(6);

        oElements[row][col] = new UIO(0, 0, 50, 50);
        oElements[row][col].setStrokeColor(Color.DARKBLUE);
        oElements[row][col].setLineThickness(6);
      }
    }
  }

  private void setupUIText() {
    // Status message (current player)
    statusMessage = new UIText("", 20, 40);
    statusMessage.setFont(new Font("Arial", 24));
    statusMessage.setFillColor(Color.BLACK);
    statusMessage.setStrokeWidth(0);

    // Instruction message
    instructionMessage = new UIText("", 20, 70);
    instructionMessage.setFont(new Font("Arial", 18));
    instructionMessage.setFillColor(Color.BLACK);
    instructionMessage.setStrokeWidth(0);

    // Timer text
    timerText = new UIText("", 20, 100);
    timerText.setFont(new Font("Arial", 20));
    timerText.setFillColor(Color.DARKRED);
    timerText.setStrokeWidth(0);
  }

  private void setupTimerUI() {
    // Timer bar background (gray)
    timerBarBackground = new UIRectangle(new Vec2d(20, 120), new Vec2d(200, 20));
    timerBarBackground.setFillColor(Color.LIGHTGRAY);
    timerBarBackground.setStrokeColor(Color.BLACK);
    timerBarBackground.setStrokeWidth(2);

    // Timer bar foreground (shrinks as time runs out)
    timerBarForeground = new UIRectangle(new Vec2d(21, 121), new Vec2d(199, 19));
    timerBarForeground.setFillColor(Color.GREEN);
    timerBarForeground.setStrokeWidth(0);
  }

  public void resetGame() {
    // Initialize empty board
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        board[i][j] = ' ';
      }
    }
    currentPlayer = 'X';
    gameOver = false;
    winner = null;
    hoverRow = -1;
    hoverCol = -1;

    // Reset timer
    currentTurnStartTime = System.nanoTime();
    timeRemaining = TURN_TIME_LIMIT;
  }

  @Override
  public void onTick(long nanosSincePreviousTick) {
    // Update UI element positions
    updateUIElementPositions();
    updateUIText();

    // Update timer if game is not over
    if (!gameOver) {
      updateTimer();
    }
  }

  private void updateTimer() {
    long currentTime = System.nanoTime();
    long elapsed = currentTime - currentTurnStartTime;
    timeRemaining = TURN_TIME_LIMIT - elapsed;
    if (timeRemaining <= 0) {
      switchPlayer();
      resetTimer();
    }

    // Update timer bar width based on time remaining
    double timeRatio = (double) timeRemaining / TURN_TIME_LIMIT;
    double maxWidth = 196; // Full width of timer bar
    double currentWidth = Math.max(0, maxWidth * timeRatio);
    timerBarForeground.setSize(new Vec2d(currentWidth, 16));

    // Change color based on time
    if (timeRatio > 0.67) {
      timerBarForeground.setFillColor(Color.GREEN);
    } else if (timeRatio > 0.33) {
      timerBarForeground.setFillColor(Color.YELLOW);
    } else {
      timerBarForeground.setFillColor(Color.RED);
    }
  }

  private void resetTimer() {
    currentTurnStartTime = System.nanoTime();
    timeRemaining = TURN_TIME_LIMIT;
  }

  private void switchPlayer() {
    currentPlayer = (currentPlayer == 'X') ? 'O' : 'X';
  }

  private void updateUIElementPositions() {
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 3; col++) {
        double x = boardStartX + col * cellSize;
        double y = boardStartY + row * cellSize;

        xElements[row][col].setPosition(x, y);
        xElements[row][col].setSize(new Vec2d(cellSize, cellSize));

        oElements[row][col].setPosition(x, y);
        oElements[row][col].setSize(new Vec2d(cellSize, cellSize));
      }
    }
  }

  private void updateUIText() {
    if (gameOver) {
      String message = (winner != null) ? winner + " Wins!" : "It's a Draw!";
      statusMessage.setText(message);
      instructionMessage.setText("Press R to restart, ESC for start screen");
      timerText.setText("");
    } else {
      statusMessage.setText("Current Player: " + currentPlayer);
      instructionMessage.setText("Press ESC for start screen");

      // Show countdown in seconds
      double secondsRemaining = timeRemaining / 1_000_000_000.0;
      timerText.setText(String.format("Time remaining: %.1fs", Math.max(0, secondsRemaining)));
    }
  }

  @Override
  public void onDraw(GraphicsContext g) {
    // Clear screen
    g.setFill(Color.LIGHTGRAY);
    g.fillRect(0, 0, screenSize.x, screenSize.y);

    // Draw UI text elements
    statusMessage.draw(g);
    instructionMessage.draw(g);

    // Draw timer elements if game is not over
    if (!gameOver) {
      timerText.draw(g);
      timerBarBackground.draw(g);
      timerBarForeground.draw(g);
    }

    // Calculate and draw the game board
    calculateBoardLayout();
    drawBoard(g);
    drawGamePieces(g);
    drawHoverEffect(g);
  }

  private void calculateBoardLayout() {
    // Calculate board size and position
    boardSize = Math.min(screenSize.x * 0.6, screenSize.y * 0.6);
    boardStartX = (screenSize.x - boardSize) / 2;
    boardStartY = (screenSize.y - boardSize) / 2 + 50;
    cellSize = boardSize / 3;
  }

  private void drawBoard(GraphicsContext g) {
    // Draw board background
    g.setFill(Color.WHITE);
    g.fillRect(boardStartX, boardStartY, boardSize, boardSize);

    // Draw grid lines
    g.setStroke(Color.BLACK);
    g.setLineWidth(3);

    // Vertical lines
    for (int i = 1; i < 3; i++) {
      double x = boardStartX + i * cellSize;
      g.strokeLine(x, boardStartY, x, boardStartY + boardSize);
    }

    // Horizontal lines
    for (int i = 1; i < 3; i++) {
      double y = boardStartY + i * cellSize;
      g.strokeLine(boardStartX, y, boardStartX + boardSize, y);
    }
  }

  private void drawGamePieces(GraphicsContext g) {
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 3; col++) {
        if (board[row][col] == 'X') {
          xElements[row][col].draw(g);
        } else if (board[row][col] == 'O') {
          oElements[row][col].draw(g);
        }
      }
    }
  }

  private void drawHoverEffect(GraphicsContext g) {
    if (!gameOver && hoverRow >= 0 && hoverCol >= 0 && board[hoverRow][hoverCol] == ' ') {
      double x = boardStartX + hoverCol * cellSize;
      double y = boardStartY + hoverRow * cellSize;

      // Draw semi-transparent highlight
      g.save();
      try {
        g.setFill(new Color(0.5, 0.8, 1.0, 0.3));
        g.fillRect(x + 2, y + 2, cellSize - 4, cellSize - 4);

        // Draw preview of next piece
        if (currentPlayer == 'X') {
          UIX previewX = new UIX(x, y, cellSize, cellSize);
          previewX.setStrokeColor(new Color(0.8, 0.2, 0.2, 0.5));
          previewX.setLineThickness(4);
          previewX.draw(g);
        } else {
          UIO previewO = new UIO(x, y, cellSize, cellSize);
          previewO.setStrokeColor(new Color(0.2, 0.2, 0.8, 0.5));
          previewO.setLineThickness(4);
          previewO.draw(g);
        }

      } finally {
        g.restore();
      }
    }
  }

  @Override
  public void onMouseClicked(MouseEvent e) {
    if (gameOver) return;

    int[] cell = getGridCell(e.getX(), e.getY());
    if (cell != null) {
      int row = cell[0];
      int col = cell[1];

      // Make move if valid
      if (board[row][col] == ' ') {
        board[row][col] = currentPlayer;

        // Check for win or draw
        if (checkWin(currentPlayer)) {
          gameOver = true;
          winner = "Player " + currentPlayer;
        } else if (isBoardFull()) {
          gameOver = true;
          winner = null; // Draw
        } else {
          // Switch players and reset timer
          switchPlayer();
          resetTimer();
        }
      }
    }
  }

  @Override
  public void onMouseMoved(MouseEvent e) {
    if (gameOver) return;

    int[] cell = getGridCell(e.getX(), e.getY());
    if (cell != null) {
      hoverRow = cell[0];
      hoverCol = cell[1];
    } else {
      hoverRow = -1;
      hoverCol = -1;
    }
  }

  private int[] getGridCell(double mouseX, double mouseY) {
    if (mouseX < boardStartX || mouseX > boardStartX + boardSize ||
        mouseY < boardStartY || mouseY > boardStartY + boardSize) {
      return null;
    }

    int col = (int) ((mouseX - boardStartX) / cellSize);
    int row = (int) ((mouseY - boardStartY) / cellSize);

    if (row >= 0 && row < 3 && col >= 0 && col < 3) {
      return new int[]{row, col};
    }

    return null;
  }

  private boolean checkWin(char player) {
    // Check rows
    for (int row = 0; row < 3; row++) {
      if (board[row][0] == player && board[row][1] == player && board[row][2] == player) {
        return true;
      }
    }

    // Check columns
    for (int col = 0; col < 3; col++) {
      if (board[0][col] == player && board[1][col] == player && board[2][col] == player) {
        return true;
      }
    }

    // Check diagonals
    if (board[0][0] == player && board[1][1] == player && board[2][2] == player) {
      return true;
    }
    if (board[0][2] == player && board[1][1] == player && board[2][0] == player) {
      return true;
    }

    return false;
  }

  private boolean isBoardFull() {
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 3; col++) {
        if (board[row][col] == ' ') {
          return false;
        }
      }
    }
    return true;
  }

  @Override
  public void onKeyPressed(KeyEvent e) {
    switch (e.getCode()) {
      case ESCAPE:
        switchToScreen(App.START_SCREEN);
        break;
      case R:
        resetGame();
        break;
    }
  }
}