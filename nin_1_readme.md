# NIN I Handin README
#### Fill out this README before turning in this project. Make sure to fill this out again for each assignment!

### Banner ID: B01662304

### Already uploaded demo onto Slack: Yes

### Git Repository Link: https://github.com/BrownCSCI1950N/2d-game-engines-2025-DafeiQiu123

### Git Commit Hash: 46bd88507c420f966bf703e86d6bf5add754866f

## Primary Engine Requirements:
| Requirement                                                                                                                    | Location in code or steps to view in game  |
|--------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------|
| Your handin must meet all global requirements.                                                                                 | Yes |
| Your handin only crashes under exceptional circumstances (edge cases)                                                          | Yes |
| Your engine must contain a physics behavior that correctly holds and updates mass, force, impulse, velocity, and acceleration. | engine/component/physicComponent, engine/collision/collisionPhysics |
| Your engine must handle static objects and restitution.                                                                        | Yes |

## Primary Game Requirements:
| Requirement                                                                                                   | Location in code or steps to view in game            |
|---------------------------------------------------------------------------------------------------------------|------------------------------------------------------|
| Your game must contain a player-controller unit above an immobile platform.                                   | Yes  |
| The player-controller unit must fall when in the air.                                                         | Yes |
| The player-controller unit must not fall through the platform.                                                | Yes |
| The player-controller unit must have a constant downward acceleration.                                        | Yes, engine/component/physicComponent gravity |
| The player-controller unit must be able to jump, but only when standing on top of a platform.                 | Yes |
| Your game must have three objects with visibly different restitution values that can collide with each other. | Yes, rock tile, player, movable tile |
| Your game never crashes.                                                                                      | Yes |

### Secondary Engine Requirements
| Requirement                                                                                                   | Location in code or steps to view in game            |
|---------------------------------------------------------------------------------------------------------------|------------------------------------------------------|
| Your engine must meet all primary engine requirements.                                                        | Yes  |
| Your engine must support collisions/MTVs with convex polygons.                                                | The player is polygon |

### Secondary Game Requirements
| Requirement                                                                                                   | Location in code or steps to view in game            |
|---------------------------------------------------------------------------------------------------------------|------------------------------------------------------|
| Your game must meet all primary game requirements.                                                            | Yes |
| The TA debugger must be extended to show collisions and MTVs with convex polygons.                            | Yes |
| Your game must include a convex polygon.                                                                      | Yes |



[//]: # (## Extras:)
### Extras
| Requirement                                                                                                   | Location in code or steps to view in game            |
|---------------------------------------------------------------------------------------------------------------|------------------------------------------------------|
| Double Jump                                                     | Can double jump by pressing "w" |
[//]: # (| Requirement | Location in code or steps to view in game  |)

[//]: # (|---|---|)

[//]: # (| [Copy and paste from handout] | ```File path, function name, or steps to replicate``` |)

--------------------------------------------------------------

Known bugs:
1.

Hours spent on assignment: 18
