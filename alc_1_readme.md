# ALC I Handin README
#### Fill out this README before turning in this project. Make sure to fill this out again for each assignment!

### Banner ID: B01662304

### Already uploaded demo onto Slack: Yes 

### Git Repository Link: https://github.com/BrownCSCI1950N/2d-game-engines-2025-DafeiQiu123

### Git Commit Hash: 23f5741fcb79e14fb648dc6d35dd7eeb57609958

## Primary Requirements:
| Requirement                                                                                                                                                                                                                       | Location in code or steps to view in game             |
|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------|
| Your handin must meet all global requirements                                                                                                                                                                                     |   all met |
| Your handin only crashes under exceptional circumstances (edge cases)                                                                                                                                                             |  yes|
| The engine must have a “viewport” UI element that draws the GameWorld from a different coordinate system onto the screen coordinate system. The viewport must support panning (translation of the currently viewable game state). |  engine/ui/UIViewport |
| Your engine must have a System class that contains GameObjects.                                                                                                                                                                   |   engine/system/System - protected List<GameObject> gameObjects; |
| Your engine must have a class representing the game world. That class must hold at least one system.                                                                                                                              |  engine/GameWorld - private List<System> systems; |
| The viewport should be visible once the game is run (either directly or through a menu). The player must be able to pan the viewport (the viewport cannot display a solid color).                                                 |   alc/GameScreen - initializeUI() viewport = new UIViewport(viewportPos, viewportSize, gameWorld); alc/GameScreen/onMousePressed & onMouseDragged Handle viewport interactions for panning; |
| There must be a “unit” visible in the viewport.                                                                                                                                                                                   |   alc/GameScreen - initializeGameWorld() |
| The “unit” must respond to being clicked (only when the unit itself is clicked).                                                                                                                                                  |   GameScreen onMousePressed -> viewport.onMousePressed -> gameworld.onMousePressed -> system.onMousePressed -> unitsystem.onMousePressed -> gameobject components do something |
| The “unit” must be able to be dragged freely.                                                                                                                                                                                     |  GameScreen onMousePressed -> viewport.onMousePressed -> gameworld.onMousePressed -> system.onMousePressed -> unitsystem.onMousePressed -> gameobject components do something; GameScreen onMouseDragged -> viewport.onMouseDragged -> gameworld.onMouseDragged -> system.onMouseDragged -> unitsystem.onMouseDragged -> gameobject components do something |
| The “unit” should be drawn and moved using separate components.                                                                                                                                                                   |   engine/component/SpriteComponent vs DraggableComponent & TransformComponent 


## Secondary Requirements:
| Requirement                                                                                                                                                                                                                                   | Location in code or steps to view in game |
|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------|
| Your engine must meet all primary engine requirements                                                                                                                                                                                         |  all met |
| The viewport must support zooming (scaling of the currently viewable GameState). When zooming, the viewport must either keep the center of the game in the same position or keep the location currently under the mouse in the same position. |   engine/ui/UiViewport zoomAt & onScroll|
| Your game must meet all primary game requirements.                                                                                                                                                                                            |   all met|
| The player must be able to zoom the map (make sure the unit still responds to being clicked!).                                                                                                                                                |   alc/GameScreen onMouseWheelMoved -> viewport.onScroll(e)|
| There must be a menu from which the player can make a copy of a “unit” by clicking and dragging it, without the original being destroyed or moved.                                                                                            |   alc/GameScreen initializeUI() -> engine/UIMenuItem|

[//]: # (## Extras:)

[//]: # (| Requirement | Location in code or steps to view in game  |)

[//]: # (|---|---|)

[//]: # (| [Copy and paste from handout] | ```File path, function name, or steps to replicate``` |)

--------------------------------------------------------------

Known bugs:
1. no known bugs, but there is one debugging that took me lots of time I wanna to point out: I called for each system: system.draw(),
    // yet my System default draw all objects, so both system were drawing GraphicsSystem drew them in correct layer order,
    // but the UnitSystem drew them again in insertion order
    // I was focusing on whether the layerMap was wrong.

Hours spent on assignment: 25
