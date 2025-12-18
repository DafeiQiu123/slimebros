# ALC II Handin README
#### Fill out this README before turning in this project. Make sure to fill this out again for each assignment!

### Banner ID: B01662304

### Already uploaded demo onto Slack: Yes

### Git Repository Link: https://github.com/BrownCSCI1950N/2d-game-engines-2025-DafeiQiu123

### Git Commit Hash: bb67679a04391d8c98e09f4823093493098d096f

## Primary Engine Requirements:
| Requirement                                                                                                                               | Location in code or steps to view in game             |
|-------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------|
| Your handin must meet all global requirements                                                                                             | Yes | 
| Your handin only crashes under exceptional circumstances (edge cases)                                                                     | Yes | 
| Your engine must support collision detection between points, circles, and AABs. This includes a collision system and collision behaviors. | engine/collision/AAB,Circle,Shape; engine/system/CollisionSystem; engine/component/CollisionComponent | 

## Primary Game Requirements:
| Requirement                                                                                                                                                                 | Location in code or steps to view in game                               |
|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------|
| Your game should display at least 2 “units” in your viewport.                                                                                                               |   Drag elements out of the Menu to meet the requirement. Four base elements: Water, Fire, Earth, Air| 
| The player should be able to move the “units” around the screen.                                                                                                            |   Same as ALC1.0, achieved by DraggableComponent and TransformComponent| 
| The “units” should have sprites.                                                                                                                                            |   graphic system -> element -> SpriteComponent| 
| You must have at least 2 base “units”/elements, which can be combined to form a new element.                                                                                |   Water + Fire = Cat; Earth + Air = Dog| 
| You must be able to add elements to the work-space by dragging them from the menu.                                                                                          |   Same as ALC1.0 | 
| Your game must complete the debugger. Using the debugger, the TAs should quickly be able to verify collisions between any pair of the following: points, circles, and AABs. |  Yes, by running debugger/support/Main |


## Secondary Engine Requirements:
| Requirement                                           | Location in code or steps to view in game                                                                                                                                                               |
|-------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Your engine must meet all primary engine requirements | Yes | 
| Your engine must include a sprite component.          | Yes | 
| Sprites should only be loaded once.                   | Yes, alc/App onStartup -> loadSprites; however, the sprite of the trash bin is loaded when initializing UI in gameScreen, I was lazy to pass another parameter to gamescreen|

## Secondary Game Requirements:
| Requirement                                                                                                                                                                                                                                                                        | Location in code or steps to view in game                              |
|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------|
| Your game must meet all primary game requirements.                                                                                                                                                                                                                                 | Yes  |
| You must be able to remove elements from the work-space by dragging them to the menu or some sort of “trash” area.                                                                                                                                                                 | Alc/objects/Trash |
| You must have at least 4 base “units”/elements and at least 3 “units”/elements the player can make through combinations, one of which must be made by combining two non-base “units”/elements, and one of which must be a final “unit”/element (cannot be combined with anything). | Water + Fire = Cat; Earth + Air = Dog; Cat + Dog = Bunny |

## Extras:
| Requirement                                           | Location in code or steps to view in game                                                                                                                                                               |
|-------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Add labels (UI elements!) to “units”/elements. | UIMenuItem, has label on the each element, but not in the viewport |
| Store newly created “units”/elements in the menu. |  In Alc/GameScreen Set<ElementType> unlockedElements working with AlchemyManager|

--------------------------------------------------------------

Known bugs:
1. no known bugs

Hours spent on assignment: 20
