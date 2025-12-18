# WIZ I Handin README
#### Fill out this README before turning in this project. Make sure to fill this out again for each assignment!

### Banner ID: B01662304

### Already uploaded demo onto Slack: Yes

### Git Repository Link: https://github.com/BrownCSCI1950N/2d-game-engines-2025-DafeiQiu123

### Git Commit Hash: 23a15c8f1c065ada880c1d04536914370c9a9efe

## Playtesting Requirements:
| Requirement                                                                        | Location in code or steps to view in game  |
|------------------------------------------------------------------------------------|--------------------------------------------|
| Your handin must meet all global requirements.                                     | Yes |
| Your handin only crashes under exceptional circumstances (edge cases)              | Yes |
| Your game should have a map with at least two visually distinct tile types.        | obviously in the game, wiz/GameScreen loadMapObjects() |
| Your debugger should correctly show MTVs for circle-circle and AAB-AAB collisions. | Yes |
| Your game should have a “unit” that the player can move freely.                    | Yes, PLAYER("Player", Color.BLUE, true, true, false, true, false, "Circle", 2,
      "resource/slime.png", 6, 9, 0, 0, 100, 80, 5) |


## Primary Engine Requirements:
| Requirement                                                                              | Location in code or steps to view in game                                     |
|------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------|
| Your engine must be able to calculate MTVs in addition to normal collision calculations. | Yes, mtv calculated in collidesWith, stored in CollisionInfo, and pass to onCollides Method|

## Primary Game Requirements:
| Requirement                                                                                                                                                             | Location in code or steps to view in game |
|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------|
| Your handin must meet all playtesting requirements.                                                                                                                     | Yes |
| Your debugger should be extended to display the respective MTVs for all collision pairs. TAs should quickly be able to verify that the correct MTV is being calculated. | By pressing C, the collisionbox will be display. |
| One of the tile types should be passable. One should be impassable.                                                                                                     | Yes, Sand passable, Rock&Grass impassable |
| The player-controller “unit” should not be able to enter the impassable tiles. The unit should be able to enter passable tiles.                                         | Yes |
| Your game never crashes.                                                                                                                                                | Yes |


## Secondary Engine Requirements:
| Requirement                                                                                                                                          | Location in code or steps to view in game                                                                                                                                                               |
|------------------------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Your engine must meet all primary engine requirements.                                                                                               | Yes |
| Your engine must implement a procedural map generation algorithm (space portioning or similar complexity) OR support level loading from a text file. | I chose level loading from a text file, stored in resource/wizMap |
| Your engine must correctly support an animation behavior.                                                                                            | Yes, by animationComponent extend spriteComponent |

## Secondary Game Requirements:
| Requirement                                                                                                                                       | Location in code or steps to view in game                                                                                                            |
|---------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------|
| Your game must meet all primary game requirements.                                                                                                | Yes | 
| Your game must use a procedurally generated map OR a map loaded from a level file.                                                                | I chose level loading from a text file, stored in resource/wizMap | 
| If using a procedurally generated map, the player must be able to select a seed, either using a text box or using buttons with pre-selected seed. | I chose level loading, I have three selfmade map | 
| The generated or loaded tiles must be stored in a grid (2D-Array).                                                                                | Yes | 
| Your game must include a sprite animation.                                                                                                        | Yes, player and enemy both have animation | 
| Your game must meet at least two of the extra game requirements.                                                                                  | Yes | 


## Extra Game Requirements:
| Requirement                                                                                                                                                                                                 | Location in code or steps to view in game                                                                              |
|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------|
| Allow the player or enemies to launch ranged projectiles that damage their target on contact.       | Left click on the screen, the player will shoot, enemy will be destroy after shooted three times. Related Class: HealthComponent, ProjectileComponent, ProjectileSystem, ProjectileCollisionCompoent |
| Distinguish between impassable tiles that block ranged weapons, and impassable tiles that ranged weapons can still pass through.       | wiz/customComponent/ProjectileCollisionCompoent; bullet can pass through grass while the player cannot, bullet cannot pass through rock while the player cannot either  |


[//]: # (## Extras:)

[//]: # (| Requirement | Location in code or steps to view in game  |)

[//]: # (|---|---|)

[//]: # (| [Copy and paste from handout] | ```File path, function name, or steps to replicate``` |)

--------------------------------------------------------------

Known bugs:
1. mtv related, player could squeeze into impassible tile when pressing two control continuously at certain angle ;
2. mtv related, player is able to squeeze the enemy into impassible tile at certain angle; 

Hours spent on assignment: 25
