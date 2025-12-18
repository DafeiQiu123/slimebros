package engine;

import engine.support.FXFrontEnd;
import engine.support.Vec2d;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import java.util.HashMap;
import java.util.Map;

/**
 * This is your main Application class that you will contain your
 * 'draws' and 'ticks'. This class is also used for controlling
 * user input.
 */
public abstract class Application extends FXFrontEnd {
  protected Vec2d windowSize;
  protected Screen currentScreen;
  // Store screen by string names
  protected Map<String, Screen> screens;

  public Application(String title) {

    super(title);
    this.windowSize = new Vec2d(1920,1080);
    this.screens = new HashMap<>();
  }
  public Application(String title, Vec2d windowSize, boolean debugMode, boolean fullscreen) {
    super(title, windowSize, debugMode, fullscreen);
    this.windowSize = windowSize;
    this.screens = new HashMap<>();
  }

  // name and add screen to application
  public void addScreen(String name, Screen screen) {
    screens.put(name, screen);
  }

  // get screen by name
  public Screen getScreen(String name) {
    return screens.get(name);
  }

  // Set current screen by name
  public void setCurrentScreen(String screenName) {
    Screen screen = getScreen(screenName);
    if (screen != null) {
      setCurrentScreen(screen);
    } else {
      System.err.println("Screen not found: " + screenName);
    }
  }

  // Set current screen by reference
  public void setCurrentScreen(Screen screen) {
    if (currentScreen != null) {
      currentScreen.onExit();
    }
    currentScreen = screen;
    if (currentScreen != null) {
      currentScreen.onEnter();
      currentScreen.onResize(windowSize);
    }
  }
  // Get current screen
  public Screen getCurrentScreen() {
    return currentScreen;
  }
  // Get all screen names
  public String[] getScreenNames() {
    return screens.keySet().toArray(new String[0]);
  }
  // Get window size
  public Vec2d getWindowSize() {
    return windowSize;
  }

  /**
   * Called periodically and used to update the state of your game.
   * @param nanosSincePreviousTick	approximate number of nanoseconds since the previous call
   */
  @Override
  protected void onTick(long nanosSincePreviousTick) {
    if (currentScreen != null) {
      currentScreen.onTick(nanosSincePreviousTick);
    }
  }

  /**
   * Called after onTick().
   */
  @Override
  protected void onLateTick() {
    // Don't worry about this method until you need it. (It'll be covered in class.)
  }

  /**
   *  Called periodically and meant to draw graphical components.
   * @param g		a {@link GraphicsContext} object used for drawing.
   */
  @Override
  protected void onDraw(GraphicsContext g) {
    if (currentScreen != null) {
      currentScreen.onDraw(g);
    }
  }

  /**
   * Called when a key is typed.
   * @param e		an FX {@link KeyEvent} representing the input event.
   */
  @Override
  protected void onKeyTyped(KeyEvent e) {

  }

  /**
   * Called when a key is pressed.
   * @param e		an FX {@link KeyEvent} representing the input event.
   */
  @Override
  protected void onKeyPressed(KeyEvent e) {
    if (currentScreen != null) {
      currentScreen.onKeyPressed(e);
    }
  }

  /**
   * Called when a key is released.
   * @param e		an FX {@link KeyEvent} representing the input event.
   */
  @Override
  protected void onKeyReleased(KeyEvent e) {
    if (currentScreen != null) {
      currentScreen.onKeyReleased(e);
    }
  }

  /**
   * Called when the mouse is clicked.
   * @param e		an FX {@link MouseEvent} representing the input event.
   */
  @Override
  protected void onMouseClicked(MouseEvent e) {
    if (currentScreen != null) {
      currentScreen.onMouseClicked(e);
    }
  }

  /**
   * Called when the mouse is pressed.
   * @param e		an FX {@link MouseEvent} representing the input event.
   */
  @Override
  protected void onMousePressed(MouseEvent e) {
    if (currentScreen != null) {
      currentScreen.onMousePressed(e);
    }
  }

  /**
   * Called when the mouse is released.
   * @param e		an FX {@link MouseEvent} representing the input event.
   */
  @Override
  protected void onMouseReleased(MouseEvent e) {
    if (currentScreen != null) {
      currentScreen.onMouseReleased(e);
    }
  }

  /**
   * Called when the mouse is dragged.
   * @param e		an FX {@link MouseEvent} representing the input event.
   */
  @Override
  protected void onMouseDragged(MouseEvent e) {
    if (currentScreen != null) {
      currentScreen.onMouseDragged(e);
    }
  }

  /**
   * Called when the mouse is moved.
   * @param e		an FX {@link MouseEvent} representing the input event.
   */
  @Override
  protected void onMouseMoved(MouseEvent e) {
    if (currentScreen != null) {
      currentScreen.onMouseMoved(e);
    }
  }

  /**
   * Called when the mouse wheel is moved.
   * @param e		an FX {@link ScrollEvent} representing the input event.
   */
  @Override
  protected void onMouseWheelMoved(ScrollEvent e) {
    if (currentScreen != null) {
      currentScreen.onMouseWheelMoved(e);
    }
  }

  /**
   * Called when the window's focus is changed.
   * @param newVal	a boolean representing the new focus state
   */
  @Override
  protected void onFocusChanged(boolean newVal) {
    if (currentScreen != null) {
      currentScreen.onFocusChanged(newVal);
    }
  }

  /**
   * Called when the window is resized.
   * @param newSize	the new size of the drawing area.
   */
  @Override
  protected void onResize(Vec2d newSize) {
    this.windowSize = newSize;
    if (currentScreen != null) {
      currentScreen.onResize(newSize);
    }
    // Notify all screens about resize in case they need to prepare
    for (Screen screen : screens.values()) {
      if (screen != currentScreen) {
        screen.onResize(newSize);
      }
    }
  }

  /**
   * Called when the app is shutdown.
   */
  @Override
  protected void onShutdown() {
    for (Screen screen : screens.values()) {
      screen.onExit();
    }
  }

  /**
   * Called when the app is starting up.s
   */
  @Override
  protected abstract void onStartup();

}
