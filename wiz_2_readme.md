# WIZ II Handin README
#### Fill out this README before turning in this project. Make sure to fill this out again for each assignment!

### Banner ID: B01662304

### Already uploaded demo onto Slack: Yes

### Git Repository Link: https://github.com/BrownCSCI1950N/2d-game-engines-2025-DafeiQiu123

### Git Commit Hash: 3019dd06090071e5007d18ef754a7b85582f91db

## Primary Engine Requirements:
| Requirement                                                                                                                                           | Location in code or steps to view in game |
|-------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------|
| Your handin must meet all global requirements.                                                                                                        | Yes |
| Your handin only crashes under exceptional circumstances (edge cases)                                                                                 | Yes |
| Your engine must implement an AI library using either behavior trees or goal-oriented action planning.                                                | engine/behaviorTree  |
| If using behavior trees: You must include a behavior tree, selector, and sequence class. You must also include a node and action/condition interface. | Yes |
| In both cases, your engine must have an A* implementation of pathfinding.                                                                             | engine/pathfinding & engine/component/pathfindingComponent |

## Primary Game Requirements:
| Requirement                                                                                                                                                                                                                                                | Location in code or steps to view in game                        |
|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------|
| Your game should have a map containing passable and impassable tiles.                                                                                                                                                                                      | Yes  |
| Your game must have a unit that can be controlled by the player.                                                                                                                                                                                           | Yes |
| Your game must have at least one enemy unit that moves around deterministically (i.e., the same actions by the player result in the same enemy behavior). There must be a visible reaction when the player and item collide.                               | Yes, wiz/customComponent/SimpleEnemyAI |
| The player-controlled unit must not be able to leave the map.                                                                                                                                                                                              | Yes |
| The enemy unit should use your engine’s AI framework. All of the AI tools included in the engine requirements should be used when constructing your AI. All of the behaviors defined for your enemy should be visible at some point when playing the game. | Yes, wiz/customComponent/SimpleEnemyAI |
| It must be possible to start a new game without restarting the program.                                                                                                                                                                                    | Yes, pressing R |


## Secondary Engine Requirements:
| Requirement                                                                                                                                          | Location in code or steps to view in game                                                                                                                                                               |
|------------------------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Your engine must meet all primary engine requirements.                                                                                               | Yes |

## Secondary Game Requirements:
| Requirement                                                                                                            | Location in code or steps to view in game       |
|------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------|
| Your game must meet all primary game requirements.                                                                     | Yes |
| The enemy unit should move according to a path generated using A*.                                                     | Yes, engine/pathfinding |
| Your game must meet at least two of the extra game requirements (that weren’t used for last week’s game requirements). | Yes |



## Extra Game Requirements:
| Requirement                                                                                                                                                                                                 | Location in code or steps to view in game                                                                              |
|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------|
| Add a floating minimap UI element                                                                                                                                                                                           | engine/ui/UIMinimap |
| Allow two people to play together cooperatively                                                                                                                                                                             | Shown in the game |
| <Insert Extra #3>                                                                                                                                                                                           |  |
| <Insert Extra #4>                                                                                                                                                                                           |  |

[//]: # (| Requirement | Location in code or steps to view in game  |)

[//]: # (|---|---|)

[//]: # (| [Copy and paste from handout] | ```File path, function name, or steps to replicate``` |)

--------------------------------------------------------------

Known bugs:
1. No known bugs.
## Previous bugs in WIZ 1 was fixed, I was using the mtv without accumulating, resulting in the player could squzee into the cornor.

Hours spent on assignment: 10
