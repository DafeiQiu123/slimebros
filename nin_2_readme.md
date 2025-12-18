# NIN II Handin README
#### Fill out this README before turning in this project. Make sure to fill this out again for each assignment!

### Banner ID: B01662304

### Already uploaded demo onto Slack: Yes

### Git Repository Link: https://github.com/BrownCSCI1950N/2d-game-engines-2025-DafeiQiu123

### Git Commit Hash: 60e8032d271781f6bcacaa86ce0b6b93527c1003

## Primary Engine Requirements:
| Requirement                                                                             | Location in code or steps to view in game        |
|-----------------------------------------------------------------------------------------|--------------------------------------------------|
| Your handin must meet all global requirements.                                          | Yes |
| Your engine must correctly implement saving and loading through serialization.          | Yes, XMLDeserilaizer and XMLSerialzer, savegame.xml|
| Your engine must correctly support raycasting for polygons and AABs.                    | Yes |
| You must complete the debugger to demonstrate correct raycasting for polygons and AABs. | Yes |

## Primary Game Requirements:
| Requirement                                                                                                                                                                                                     | Location in code or steps to view in game                             |
|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------|
| Your player must be able to fire projectiles.                                                                                                                                                                   | Yes, shooting system|
| Your game must be loaded from a file. For this requirement, you can save your game using any file type, formatted as you please. You must provide at least one file that we can load in your game successfully. | Yes, XMLDeserilaizer and XMLSerialzer, savegame.xml|
| You must be able to save your game state, restart the game, and then load that game state.                                                                                                                      | Yes |
| The player must always be in view.                                                                                                                                                                              | Yes |
| It must be possible to start a new game without restarting the program.                                                                                                                                         | Yes, pressing R |

## Secondary Engine Requirements:
| Requirement                                                                   | Location in code or steps to view in game |
|-------------------------------------------------------------------------------|-------------------------------------------|
| Your engine must meet all primary engine requirements.                        | yes |
| Your engine must correctly support raycasting for circles.                    | yes, in the debugger, though there is no circle in my game for now | 
| You must complete the debugger to demonstrate correct raycasting for circles. | yes |

## Secondary Game Requirements:
| Requirement                                                                                                                                                              | Location in code or steps to view in game |
|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------|
| Your game must meet all primary game requirements.                                                                                                                       | yes |
| There must be a polished UI for saving and loading.                                                                                                                      | yes |
| Save files must be written in XML format. This will help organize your saves, and also java has code for parsing these files.                                            | yes |
| The player must be able to fire projectiles that travel instantly using raycasting. Projectiles must apply an impulse to whatever they hit in the direction of that ray. | yes |
| Your game must meet at least two of the extra game requirements.                                                                                                         | yes |

## Extra Game Requirements:
| Requirement                                                                                                                                                                                                 | Location in code or steps to view in game                                                                              |
|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------|
| <Insert Extra #1> Multiple levels that automatically load and transition as the player continues through the game                                                                           | 3 level, next level when collides with water tile |
| <Insert Extra #2> The player and enemies are drawn with sprites (and animations when appropriate) instead of vector graphics.                                                          | obviously in the game, except for projectile |


[//]: # (| Requirement | Location in code or steps to view in game  |)

[//]: # (|---|---|)

[//]: # (| [Copy and paste from handout] | ```File path, function name, or steps to replicate``` |)

--------------------------------------------------------------

Known bugs:
1.no known bugs

Hours spent on assignment: 10
