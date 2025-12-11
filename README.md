# Sanguine Storm - Homework 7
<!-- Images Location: The 4 required screenshots are located in the images/ directory at the root of the repository:
     - images/StartOfGame_Sanguine.png
     - images/RedTurn_Sanguine.png
     - images/BlueTurn_Sanguine.png
     - images/Intermediate_Sanguine.png
     These are the same images from HW6 as our view design did not change.
-->
<!-- View Features Status: All view features from HW6 are fully functional. No view features are broken or missing. -->

## Project Overview
This is a complete implementation of the Sanguine Storm card game with a graphical user interface, AI strategies, and controller components that enable both human and machine players.

## Architecture

### Model (Part 1)
The model represents the game state and enforces game rules.

**Key Classes:**
- `SanguineModel` / `ReadonlySanguineModel` - Main model interfaces
- `SanguineModelImplementation` - Complete game logic implementation
- `Board` - Manages the grid of cells
- `Cell` - Represents individual board positions
- `Card` - Represents game cards with influence grids
- `Player` / `IPlayer` - Manages player hands and decks
- `TurnManager` - Handles turn alternation
- `GameState` - Tracks game phase (not started, in progress, game over)
- `ScoreCalculator` - Computes row and total scores
- `PlacementValidator` - Validates card placement legality
- `InfluenceApplicator` - Applies card influence to adjacent cells

**Listeners:**
- `ModelListener` - Notifies views of state changes
- `TurnListener` - Notifies controllers when the active player changes

### View (Part 2)
The view displays the game state and captures user input.

**Key Classes:**
- `SanguineView` - Main GUI view implementing MVC Stage 5 pattern
- `SanguineGraphicsView` - Alternative graphics view
- `IView` - View interface with refresh and error display methods
- `Features` - High-level user action interface (place card, pass, etc.)
- `SelectionModel` - Tracks user's card and cell selections
- `EventCoordinator` - Translates low-level GUI events to high-level features
- `BoardPanel` - Renders the game board
- `HandPanel` - Displays current player's hand
- `RowScorePanel` - Shows row scores for each player
- `CardRenderer` / `CellRenderer` - Visual rendering components

### Controller (Part 3 - Current Assignment)
The controller mediates between model, view, and players.

**Key Classes:**
- `SanguineController` - Main controller managing one player
  - Implements `Features`, `PlayerActionListener`, and `TurnListener`
  - Enforces turn-based rules (only active player can act)
  - Validates selections before placing cards
  - Handles exceptions and displays error messages
  - Updates view titles to show turn status
  - Displays game-over dialog with scores

**Player Implementations:**
- `Player` - Interface for both human and AI players
- `HumanPlayer` - Waits for GUI input; actions published by view
- `MachinePlayer` - Uses strategies to compute moves automatically

**Listener Interfaces:**
- `PlayerActionListener` - Controller subscribes to player actions
  - `onCardSelected(int handIndex)`
  - `onCellSelected(int row, int col)`
  - `onMoveConfirmed()`
  - `onPassRequested()`

### Strategy (AI Players)
AI strategies compute optimal moves for machine players.

**Key Classes:**
- `PlayerStrategy` - Interface for all strategies
- `BasicAI` (strategy1) - Simple fill-first strategy
- `MaximizeRowScore` (strategy2) - Maximizes immediate row score
- `MaximizeRowScoreStrat` (strategy3) - Alternative row score maximization
- `Action` - Represents a player action (place card or pass)

### Other Components
- `DeckReader` - Reads deck configuration files
- `CardParser` / `InfluenceGridParser` - Parse card definitions
- `TextualView` - Console-based view for testing

## Running the Game

### Command-Line Usage
```bash
java -jar sanguine-hw07-dev.jar <rows> <cols> <redDeck> <blueDeck> <redPlayer> <bluePlayer>
```

**Arguments:**
- `rows` - Number of board rows (positive integer)
- `cols` - Number of board columns (odd integer > 1)
- `redDeck` - Path to Red player's deck file
- `blueDeck` - Path to Blue player's deck file
- `redPlayer` - Red player type: `human`, `strategy1`, `strategy2`, `strategy3`
- `bluePlayer` - Blue player type: `human`, `strategy1`, `strategy2`, `strategy3`

**Examples:**
```bash
# Two human players on a 5x7 board
java -jar sanguine-hw07-dev.jar 5 7 docs/red.config docs/blue.config human human

# Human vs AI on a 3x5 board
java -jar sanguine-hw07-dev.jar 3 5 docs/red.config docs/blue.config human strategy1

# Two AI players
java -jar sanguine-hw07-dev.jar 5 11 docs/red.config docs/blue.config strategy2 strategy3
```

## Changes for Part 3

### New Classes Added
1. **Controller Package:**
   - `SanguineController` - Main controller implementation
   - `PlayerActionListener` - Interface for controller to receive player actions

2. **Player Package:**
   - `Player` - Interface for all player types
   - `HumanPlayer` - Human player implementation
   - `MachinePlayer` - AI player implementation

3. **Model Package:**
   - `TurnListener` - Interface for turn change notifications

### Modified Classes
1. **SanguineModel / ReadonlySanguineModel:**
   - Added `addTurnListener()` and `removeTurnListener()` methods
   - Model now notifies turn listeners when active player changes

2. **SanguineModelImplementation:**
   - Implemented turn listener registration
   - Added `announceTurnChanged()` helper method
   - Notifies turn listeners after `startGame()`, `placeCard()`, and `pass()`

3. **IView Interface:**
   - Added `setTitle(String title)` method for dynamic window titles

4. **SanguineView / SanguineGraphicsView:**
   - Implemented `setTitle()` method

5. **SanguineGame (Main):**
   - Complete rewrite to support command-line configuration
   - Creates two views, two players, and two controllers
   - Calls `model.startGame()` after all components are wired
   - Positions windows side-by-side

6. **MockSanguineModel (Test):**
   - Added stubs for `addTurnListener()` and `removeTurnListener()`

### Design Decisions

#### Why Two Controllers?
In multi-player games with asynchronous input, each player needs their own controller. This design:
- Allows each controller to manage turn-taking for its player
- Enables controllers to run independently (important for future networked play)
- Cleanly separates concerns: each controller only cares about its player

#### Player Action Publishing
Both human and machine players can publish the same player action events:
- **Human players:** View publishes actions when user clicks
- **Machine players:** Strategy computes action, then player publishes it
- **Controller:** Subscribes to both, treats them uniformly

This design means the controller doesn't need to know if it's controlling a human or AI.

#### Turn-Based Coordination
The controller enforces turn rules by:
1. Subscribing to `TurnListener` from model
2. Setting `isMyTurn` flag based on notifications
3. Ignoring all player actions when `isMyTurn == false`
4. Notifying player when it becomes their turn (triggers AI computation)

#### View Title Updates
View window titles dynamically show:
- Player color (RED or BLUE)
- Turn status: "(Your Turn)", "(Waiting)", or "(Game Over)"
- Example: "Sanguine Storm - RED Player (Your Turn)"

This provides clear feedback about which player should act.

## Testing
Run tests with:
```bash
./gradlew test
```

Generate coverage report:
```bash
./gradlew jacocoTestReport
```

## Building
Create JAR file:
```bash
./gradlew jar
```

JAR will be created at: `build/libs/sanguine-hw07-dev.jar`
