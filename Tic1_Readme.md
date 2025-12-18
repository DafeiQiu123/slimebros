# TIC Handin README
#### Fill out this README before turning in this project. Make sure to fill this out again for each assignment!
---
### Banner ID: B01662304
---
### Already uploaded demo onto Slack: Yes
---
## Primary Requirements:
| Requirement | Location in code or steps to view in game  |
|---|---|
| Your handin must meet all global requirements | ```the global requirements are met``` |
| Your handin only crashes under exceptional circumstances (edge cases) | ```no known crashing scenario``` |
| Your engine must draw the current screen on every “draw” event (originating from support code). Each screen must be able to define the way in which it is drawn independently from other screens | ```engine/screen, public abstract void onDraw(GraphicsContext g);``` |
| Your engine must be able to process mouse events (originating from support code) and allow each screen to define how they are handled | ```engine/application, onMouse... method; engine/screen, onMouse... Method  ``` |
| Your engine must be able to process keyboard events (originating from the support code) and allow each screen to define how they are handled | ```engine/application, onKey... method; engine/screen, onKey... Method``` |
| Your current screen must update itself on every “tick” event (originating from the support code) | ```engine/application, onTick; engine/screen, onTick``` |
| Your engine must be able to process resizable windows (originating from support code) and adjust the internal state when the draw area is resized. It must also ensure that size information is preserved when the current screen changes – if the current screen changes after a resize event, the new current screen must be aware of the correct window size as well | ```engine/appication onResize; engine/screen onResize``` |
| Your engine should have a basic UI toolkit. At a minimum, this toolkit should allow a game to display text and rectangles | ```engine/ui/UIRectangle; engine/ui/UIText; engine/ui/UIX; engine/ui/UIO; engine/ui/UIButton all extend engine/ui/UIElement``` |
| Your engine must have a correct and easily extensible implementation of a button | ``engine/ui/UIButton``` |
| Your handin must meet all playtesting requirements | ```all requirement met``` |
| A 3x3 square board must be accessible from the screen once the application is run (either directly or through a menu) | ```tic/GameScreen, onDraw calls drawBoard``` |
| An X or an O must appear on a box when that box is clicked | ```tic/GameScreen, onMouseClicked``` |
| Your game must implement the rules of Tic-Tac-Toe: two players, X and O, take turns marking squares on a 3x3 grid with their respective symbols. If a player succeeds in placing three symbols in a horizontal, vertical, or diagonal row, that player wins. If all the squares are filled without either player completing a row, the game is a draw. Both players can be human players: you do not need an AI opponent for this assignment | ```tic/GameScreen, checkWin``` |
| Have at least two screens: an in-game screen and another screen, such as a title screen | ```tic/GameScreen; tic/StartScreen``` |
| Clearly display which player’s turn it is | ```tic/GameScreen, onDraw calls statusMessage (UIText)``` |
| At the end of the game, effectively communicate which player won, or if it was a draw | ```tic/GameScreen, onDraw calls statusMessage (UIText)``` |
| Display the state of the game on a square board that scales with window size. The board must remain square at all times, no matter the window’s aspect ratio | ```tic/GameScreen, calculateBoardLayout and drawBoard``` |
| Your game must implement keyboard events (e.g., exit game on escape) | ```tic/GameScreen onKeyPressed``` |
| Your game must never crash. | ```no known crashing scenario``` |


## Secondary Requirements:
| Requirement | Location in code or steps to view in game  |
|---|---|
| Your engine must meet all primary engine requirements | ```all met``` |
| Your buttons should display differently when they are hovered | ```engine/ui/UIBotton stores a hover color, onMouseEnter the isHovered is set to true``` |
| Each player’s turn should have a time limit. If the player does not make a move when the time expires, it becomes the other player’s turn and the timer resets | ```tic/GameScreen setupTimerUI and updateTimer; in onMouseClicked, if a player makes a move and no win or draw, resetTimer()``` |
| Show the countdown timer (e.g., shrinking bar, text in seconds) | ```tic/GameScreen, setupTimerUI and updateTimer``` |
| It must be possible to start a new game without restarting the program | ```tic/GameScreen, onkeyPressed R calls resetGame``` |

## Extras:
| Requirement | Location in code or steps to view in game  |
|---|---|
| [Copy and paste from handout] | ```File path, function name, or steps to replicate``` |

--------------------------------------------------------------

Instructions on how to run: The game begins in Start screen, click Start game button or press Space to begin, press ESC to exit; Once started, player can press ESC for start screen; Once draw or wins, player can press R to restart and ESC for start screen.

Known bugs: no known bugs

Hours spent on assignment: 35 hours
