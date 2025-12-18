package engine;
import engine.support.Vec2d;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
/**
 * Abstract Screen class representing a distinct game state.
 * Each screen handles its own rendering and input processing.
 */
public abstract class Screen {
    protected Application app;
    protected Vec2d screenSize;

    public Screen(Application app) {
        this.app = app;
        this.screenSize = app.getWindowSize();
    }

    public abstract void onTick(long nanosSincePreviousTick);
    public abstract void onDraw(GraphicsContext g);

    // Input handling methods
    public void onKeyPressed(KeyEvent e) {}
    public void onKeyReleased(KeyEvent e) {}
    public void onKeyTyped(KeyEvent e) {}
    public void onMouseClicked(MouseEvent e) {}
    public void onMousePressed(MouseEvent e) {}
    public void onMouseReleased(MouseEvent e) {}
    public void onMouseDragged(MouseEvent e) {}
    public void onMouseMoved(MouseEvent e) {}
    public void onMouseWheelMoved(ScrollEvent e) {}

    public void onEnter() {}
    public void onExit() {}

    public void onResize(Vec2d newSize) {
        this.screenSize = newSize;
    }
    public void onFocusChanged(boolean newVal) {}

    protected void switchToScreen(String screenName) {
        app.setCurrentScreen(screenName);
    }
}
