package alc;

import alc.objects.*;
import engine.component.ComponentTag;
import engine.GameWorld;
import engine.Screen;
import engine.SpriteSheet;
import engine.component.SpriteComponent;
import engine.support.Vec2d;
import engine.system.CollisionSystem;
import engine.system.GraphicsSystem;
import engine.system.UnitSystem;
import engine.ui.UIMenuItem;
import engine.ui.UIText;
import engine.ui.UIViewport;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Main game screen for Alchemy
 */
public class GameScreen extends Screen {

  private GameWorld gameWorld;
  private UIViewport viewport;
  private GraphicsSystem graphicsSystem;
  private UnitSystem unitSystem;
  private CollisionSystem collisionSystem;
  private AlchemyManager alchemyManager;

  // Sprite sheets for elements
  private Map<ElementType, SpriteSheet> elementSprites;

  // Menu UI elements - dynamic list for unlocked elements
  private List<UIMenuItem> menuItems;
  private List<UIText> menuLabels;
  private Set<ElementType> unlockedElements;

  // Panning state
  private boolean isPanning = false;
  private Vec2d lastPanPosition;

  // Menu dragging state
  private Element draggedFromMenu = null;

  public GameScreen(App app, Map<ElementType, SpriteSheet> elementSprites) {
    super(app);
    this.elementSprites = elementSprites;
    this.menuItems = new ArrayList<>();
    this.menuLabels = new ArrayList<>();
    this.unlockedElements = new HashSet<>();

    // Unlock starter elements
    for (ElementType type : ElementType.values()) {
      if (type.isStarterElement()) {
        unlockedElements.add(type);
      }
    }

    initializeGameWorld();
    initializeUI();
  }

  private void initializeGameWorld() {
    // Create game world and systems
    gameWorld = new GameWorld();

    graphicsSystem = new GraphicsSystem();
    unitSystem = new UnitSystem();
    collisionSystem = new CollisionSystem();

    // Connect systems so UnitSystem can notify GraphicsSystem about layer changes
    unitSystem.setGraphicsSystem(graphicsSystem);

    gameWorld.addSystem(graphicsSystem);
    gameWorld.addSystem(unitSystem);
    gameWorld.addSystem(collisionSystem);

    // Create alchemy manager
    alchemyManager = new AlchemyManager(this, graphicsSystem, unitSystem, collisionSystem, elementSprites);
  }

  private void initializeUI() {
    // Create viewport (takes most of the screen)
    Vec2d viewportPos = new Vec2d(200, 0);
    Vec2d viewportSize = new Vec2d(760, 540);
    viewport = new UIViewport(viewportPos, viewportSize, gameWorld);

    // Build menu for unlocked elements
    rebuildMenu();

    // Create trash bin after viewport is created
    createTrashBin();
  }

  /**
   * Create the trash bin GameObject that stays fixed on screen
   */
  private void createTrashBin() {
    // Offset from bottom-right corner of viewport (in screen space)
    Vec2d screenOffset = new Vec2d(50, 50);
    Vec2d trashSize = new Vec2d(60, 60);

    // Load trash sprite sheet (1x1 grid since it's just one image)
    SpriteSheet trashSprite = null;
    try {
      trashSprite = new SpriteSheet("resource/trash.png", 1, 1);
      System.out.println("Loaded trash sprite");
    } catch (Exception e) {
      System.out.println("Could not load trash.png - using colored rectangle");
    }

    Trash trash = new Trash(screenOffset, trashSize, trashSprite, viewport);
    trash.setAlchemyManager(alchemyManager);

    // Add to graphics and collision systems (not unit system - it's not draggable)
    graphicsSystem.addGameObject(trash);
    collisionSystem.addGameObject(trash);
  }

  /**
   * Rebuild the entire menu based on currently unlocked elements
   */
  private void rebuildMenu() {
    menuItems.clear();
    menuLabels.clear();

    int yPos = 20;
    for (ElementType elementType : unlockedElements) {
      UIMenuItem menuItem = createMenuItem(elementType, 70, yPos);
      menuItems.add(menuItem);
      String labelText = elementType.getDisplayName();
      UIText label = createMenuLabel(labelText, 140, yPos + 25);
      menuLabels.add(label);

      yPos += 70; // Space between menu items
    }
  }

  /**
   * Unlock a new element and add it to the menu
   */
  public void unlockElement(ElementType elementType) {
    if (!unlockedElements.contains(elementType)) {
      unlockedElements.add(elementType);
      rebuildMenu();
      System.out.println("Unlocked new element: " + elementType.getDisplayName());
    }
  }

  /**
   * Helper method to create a menu item with sprite if available, otherwise colored rectangle
   */
  private UIMenuItem createMenuItem(ElementType elementType, double x, double y) {
    SpriteSheet spriteSheet = elementSprites.get(elementType);
    if (spriteSheet != null) {
      return new UIMenuItem(spriteSheet,
          elementType.getDefaultSpriteCol(),
          elementType.getDefaultSpriteRow(),
          x, y, 60, 60);
    } else {
      return new UIMenuItem(elementType.getColor(), x, y, 60, 60);
    }
  }

  /**
   * Helper method to create a menu label
   */
  private UIText createMenuLabel(String text, double x, double y) {
    UIText label = new UIText(text, x, y);
    label.setFont(new Font("Arial", 14));
    label.setFillColor(Color.WHITE);
    return label;
  }

  @Override
  public void onEnter() {
    // Reset viewport position
    viewport.setWorldCenter(new Vec2d(0, 0));
    viewport.setZoom(1.0);
  }

  @Override
  public void onTick(long nanosSincePreviousTick) {
    gameWorld.tick(nanosSincePreviousTick);
    gameWorld.lateTick();
  }

  @Override
  public void onDraw(GraphicsContext g) {
    // Clear screen with light background
    g.setFill(Color.LIGHTGRAY);
    g.fillRect(0, 0, screenSize.x, screenSize.y);

    // Draw menu background
    g.setFill(Color.DARKGRAY);
    g.fillRect(0, 0, 200, screenSize.y);

    // Draw menu UI - draw all unlocked elements
    for (UIMenuItem menuItem : menuItems) {
      menuItem.draw(g);
    }
    for (UIText label : menuLabels) {
      label.draw(g);
    }

    // Draw viewport
    viewport.draw(g);

    // Draw dragged element from menu if any
    if (draggedFromMenu != null && lastPanPosition != null) {
      Vec2d mousePos = lastPanPosition;
      // Draw semi-transparent preview
      g.save();
      g.setGlobalAlpha(0.7);

      SpriteComponent sprite = (SpriteComponent) draggedFromMenu.getComponent(ComponentTag.SPRITE);
      if (sprite != null && sprite.isUsingImage()) {
        // Draw sprite preview
        ElementType elementType = draggedFromMenu.getElementType();
        SpriteSheet spriteSheet = elementSprites.get(elementType);
        if (spriteSheet != null) {
          int sourceX = spriteSheet.getSpriteX(elementType.getDefaultSpriteCol());
          int sourceY = spriteSheet.getSpriteY(elementType.getDefaultSpriteRow());
          int sourceWidth = spriteSheet.getSpriteWidth();
          int sourceHeight = spriteSheet.getSpriteHeight();

          g.drawImage(
              spriteSheet.getImage(),
              sourceX, sourceY, sourceWidth, sourceHeight,
              mousePos.x - 30, mousePos.y - 30, 60, 60
          );
        }
      } else if (sprite != null) {
        // Fallback to colored rectangle
        g.setFill(sprite.getColor());
        g.fillRect(mousePos.x - 30, mousePos.y - 30, 60, 60);
        g.setStroke(Color.BLACK);
        g.setLineWidth(2);
        g.strokeRect(mousePos.x - 30, mousePos.y - 30, 60, 60);
      }

      g.restore();
    }
  }

  @Override
  public void onMousePressed(MouseEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());

    // Check all menu items dynamically
    for (int i = 0; i < menuItems.size(); i++) {
      UIMenuItem menuItem = menuItems.get(i);
      if (menuItem.contains(mousePos)) {
        // Find which element this menu item represents
        int index = 0;
        for (ElementType elementType : unlockedElements) {
          if (index == i) {
            draggedFromMenu = createElement(elementType, new Vec2d(0, 0));
            return;
          }
          index++;
        }
      }
    }

    // Handle viewport interactions
    if (viewport.contains(mousePos)) {
      if (e.isSecondaryButtonDown()) {
        // Right click - start panning
        isPanning = true;
        lastPanPosition = mousePos;
      } else {
        // Left click - interact with elements
        viewport.onMousePressed(e);
      }
    }
  }

  @Override
  public void onMouseDragged(MouseEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());

    // Update menu drag preview
    if (draggedFromMenu != null) {
      lastPanPosition = mousePos;
      return;
    }

    // Handle viewport panning
    if (isPanning && lastPanPosition != null) {
      Vec2d delta = mousePos.minus(lastPanPosition);
      viewport.pan(delta.smult(-1)); // Invert for natural panning
      lastPanPosition = mousePos;
      return;
    }

    // Handle element dragging in viewport
    if (viewport.contains(mousePos)) {
      viewport.onMouseDragged(e);
    }
  }

  @Override
  public void onMouseReleased(MouseEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());

    // Handle menu drag release
    if (draggedFromMenu != null) {
      // Check if released in viewport
      if (viewport.contains(mousePos)) {
        // Convert to world coordinates and create element
        Vec2d worldPos = viewport.screenToWorld(mousePos);
        Element newElement = createElement(draggedFromMenu.getElementType(), worldPos);
        graphicsSystem.addGameObject(newElement);
        unitSystem.addGameObject(newElement);
        collisionSystem.addGameObject(newElement);
      }
      draggedFromMenu = null;
      return;
    }

    // Handle panning release
    if (isPanning) {
      isPanning = false;
      lastPanPosition = null;
      return;
    }

    // Handle viewport release - PROCESS ALCHEMY COMBINATIONS
    viewport.onMouseReleased(e);

    // Process all pending alchemy combinations when mouse is released
    alchemyManager.processPendingCombinations();
  }

  @Override
  public void onMouseMoved(MouseEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());
    lastPanPosition = mousePos;

    // Update menu item hover states for all menu items
    for (UIMenuItem menuItem : menuItems) {
      menuItem.setHovered(menuItem.contains(mousePos));
    }
  }

  @Override
  public void onMouseWheelMoved(ScrollEvent e) {
    Vec2d mousePos = new Vec2d(e.getX(), e.getY());
    if (viewport.contains(mousePos)) {
      viewport.onScroll(e);
    }
  }

  @Override
  public void onKeyPressed(KeyEvent e) {
    switch (e.getCode()) {
      case ESCAPE:
        switchToScreen(App.START_SCREEN);
        break;
      case R:
        // Reset game world
        gameWorld = new GameWorld();
        graphicsSystem = new GraphicsSystem();
        unitSystem = new UnitSystem();
        collisionSystem = new CollisionSystem();

        // Connect systems
        unitSystem.setGraphicsSystem(graphicsSystem);

        gameWorld.addSystem(graphicsSystem);
        gameWorld.addSystem(unitSystem);
        gameWorld.addSystem(collisionSystem);

        // Recreate alchemy manager
        alchemyManager = new AlchemyManager(this, graphicsSystem, unitSystem, collisionSystem, elementSprites);

        viewport = new UIViewport(new Vec2d(200, 0), new Vec2d(screenSize.x-200, screenSize.y), gameWorld);

        // Recreate trash bin after viewport is created
        createTrashBin();
        break;
      case C:
        // Debug: print collisions
        collisionSystem.printCollisions();
        break;
      case G:
        // Debug: print graphics layers
        graphicsSystem.printLayerMap();
        break;
    }
  }

  @Override
  public void onResize(Vec2d newSize) {
    super.onResize(newSize);

    // Resize viewport to maintain layout
    // Keep 200px for menu, rest for viewport
    Vec2d viewportPos = new Vec2d(200, 0);
    Vec2d viewportSize = new Vec2d(newSize.x - 200, newSize.y);
    viewport.setPosition(viewportPos);
    viewport.setSize(viewportSize);
  }

  /**
   * Helper method to create an element with sprite if available, otherwise colored rectangle
   */
  private Element createElement(ElementType elementType, Vec2d position) {
    SpriteSheet spriteSheet = elementSprites.get(elementType);
    Element element = new Element(elementType, position, spriteSheet);
    element.setAlchemyManager(alchemyManager);
    return element;
  }
}