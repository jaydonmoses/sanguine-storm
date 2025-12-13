# Sanguine Storm

A sophisticated strategic card game implementation featuring a complete MVC architecture, intelligent AI opponents, and an interactive GUI. Built with Java and Swing, this project demonstrates advanced software design patterns, clean code principles, and comprehensive testing practices.

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat&logo=openjdk&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-02303A?style=flat&logo=gradle&logoColor=white)
![Swing](https://img.shields.io/badge/Swing-GUI-blue)

## 🎮 Project Overview

Sanguine Storm is a turn-based strategy card game where two players compete to control territory on a grid-based board. Each card has directional influence values that affect adjacent cells when played, creating dynamic strategic opportunities throughout the game.

This implementation showcases:
- **Clean MVC Architecture** - Clear separation of concerns with well-defined interfaces
- **Multiple AI Strategies** - Three different AI implementations with varying difficulty levels
- **Flexible Player System** - Support for human vs. human, human vs. AI, or AI vs. AI matches
- **Real-time GUI** - Responsive Swing-based interface with visual feedback
- **Comprehensive Testing** - Extensive unit test coverage with JUnit
- **Professional Build System** - Gradle-based build with Checkstyle enforcement

## 🏗️ Technical Architecture

### Model-View-Controller Pattern
The application implements a clean MVC architecture with well-defined boundaries and interfaces.

#### **Model Layer**
Encapsulates all game logic and state management:
- **SanguineModel** - Core game interface with methods for game flow control
- **ReadonlySanguineModel** - Read-only view of game state for observers
- **Board & Cell** - Grid-based game board representation
- **Card** - Card entities with directional influence mechanics
- **Player Management** - Player state, hands, and deck tracking
- **Game Logic Components**:
  - `TurnManager` - Alternates turns between players
  - `ScoreCalculator` - Computes scores based on territory control
  - `PlacementValidator` - Validates move legality
  - `InfluenceApplicator` - Applies card effects to the board
- **Observer Pattern** - `ModelListener` and `TurnListener` for reactive updates

#### **View Layer**
Swing-based GUI with component-driven design:
- **SanguineView** - Main graphical interface implementation
- **Custom Panels**:
  - `BoardPanel` - Interactive game board visualization
  - `HandPanel` - Current player's card display
  - `RowScorePanel` - Real-time score tracking
- **Rendering System** - Custom renderers for cards and cells with theme support
- **Event Coordination** - Translates low-level mouse events to high-level game actions
- **SelectionModel** - Tracks user selections with visual feedback

#### **Controller Layer**
Mediates between model, view, and player logic:
- **SanguineController** - Per-player controller implementing:
  - `Features` interface for high-level view actions
  - `PlayerActionListener` for receiving player moves
  - `TurnListener` for turn-based coordination
- **Turn Enforcement** - Ensures only the active player can perform actions
- **Error Handling** - Validates actions and displays user-friendly error messages
- **Game Flow** - Manages game initialization, turn progression, and game-over states

#### **Player System**
Abstraction supporting both human and AI players:
- **Player Interface** - Unified API for all player types
- **HumanPlayer** - Receives input from GUI interactions
- **MachinePlayer** - Uses strategies to compute moves automatically
- **Publisher Pattern** - Players publish actions that controllers consume

#### **AI Strategy System**
Pluggable AI strategies with varying sophistication:
- **Strategy Interface** - Common API for all AI implementations
- **BasicAI** - Simple fill-first approach for beginners
- **MaximizeRowScore** - Evaluates moves to maximize immediate score gain
- **Action Abstraction** - Encapsulates player decisions (place card or pass)

#### **Configuration System**
Flexible game setup through configuration files:
- **DeckReader** - Parses deck configuration files
- **CardParser** - Converts text definitions to card objects
- **InfluenceGridParser** - Parses directional influence values

## 🚀 Getting Started

### Prerequisites
- Java 11 or higher
- Gradle (wrapper included)

### Building the Project
```bash
# Clone the repository
git clone https://github.com/jaydonmoses/sanguine-storm.git
cd sanguine-storm

# Build the project
./gradlew build

# Create executable JAR
./gradlew jar
```

The JAR file will be generated at `build/libs/sanguine-hw07-dev.jar`

### Running the Game

**Command Syntax:**
```bash
java -jar sanguine-hw07-dev.jar <rows> <cols> <redDeck> <blueDeck> <redPlayer> <bluePlayer>
```

**Parameters:**
- `rows` - Board height (positive integer)
- `cols` - Board width (odd integer > 1)
- `redDeck` - Path to Red player's deck configuration
- `blueDeck` - Path to Blue player's deck configuration
- `redPlayer` - Player type: `human`, `strategy1`, `strategy2`, or `strategy3`
- `bluePlayer` - Player type: `human`, `strategy1`, `strategy2`, or `strategy3`

**Example Gameplay Scenarios:**

```bash
# Human vs. Human (5x7 board)
java -jar sanguine-hw07-dev.jar 5 7 docs/red.config docs/blue.config human human

# Human vs. AI - Basic difficulty (3x5 board)
java -jar sanguine-hw07-dev.jar 3 5 docs/red.config docs/blue.config human strategy1

# Human vs. AI - Advanced difficulty (5x7 board)
java -jar sanguine-hw07-dev.jar 5 7 docs/red.config docs/blue.config human strategy2

# Watch AI vs. AI match (5x11 board)
java -jar sanguine-hw07-dev.jar 5 11 docs/red.config docs/blue.config strategy2 strategy3
```

## 💡 Key Design Highlights

### Design Patterns Implemented

#### **Observer Pattern**
Multiple implementations for reactive programming:
- Model notifies views via `ModelListener` when state changes
- Model notifies controllers via `TurnListener` when turns change
- Players publish actions via `PlayerActionListener` that controllers consume

#### **Strategy Pattern**
AI behaviors are encapsulated in interchangeable strategies:
- `PlayerStrategy` interface allows runtime strategy selection
- Multiple AI implementations with different decision-making algorithms
- Easy to add new strategies without modifying existing code

#### **MVC Architecture**
Strict separation of concerns:
- Model contains zero UI code and zero controller references
- View is passive - it displays state and forwards user input
- Controller orchestrates interactions and enforces game rules

#### **Dual Controller Design**
Each player gets their own controller for several architectural benefits:
- **Scalability** - Design supports future networked multiplayer
- **Independence** - Each controller manages its own player's lifecycle
- **Simplicity** - Controllers don't need complex multi-player coordination logic
- **Testability** - Each controller can be tested in isolation

### Technical Decisions

#### **Per-Player Views**
Two separate windows provide each player with their own perspective:
- Window titles dynamically update: "(Your Turn)", "(Waiting)", "(Game Over)"
- Clear visual feedback prevents confusion in hotseat play
- Simulates networked play architecture

#### **Player Abstraction**
Unified interface for human and AI players:
- Controllers treat all players identically
- Input source (GUI vs. strategy) is transparent to the controller
- Enables any combination: human vs. human, human vs. AI, AI vs. AI

#### **Turn-Based Enforcement**
Controllers enforce turn rules at the controller layer, not the view:
- Controller ignores actions when it's not the player's turn
- Model remains unaware of which controller made a request
- Clean separation allows model reuse in other contexts (e.g., networked play)

#### **Event-Driven Architecture**
Asynchronous communication between components:
- Views don't directly call model methods
- Players publish actions; controllers subscribe and forward to model
- Loose coupling enables independent testing and future extensions

## 🧪 Testing & Quality Assurance

### Comprehensive Test Suite
The project includes extensive unit tests covering all major components:
- **Model Tests** - Game logic, placement validation, score calculation, influence application
- **Controller Tests** - Turn enforcement, action handling, error management
- **View Tests** - Component rendering, event handling, selection tracking
- **Strategy Tests** - AI decision-making algorithms
- **Reader Tests** - Configuration file parsing

**Run all tests:**
```bash
./gradlew test
```

**Generate coverage report:**
```bash
./gradlew jacocoTestReport
```
Coverage report will be available at: `build/reports/jacoco/test/html/index.html`

### Code Quality
- **Checkstyle** - Enforces consistent coding standards
- **Mock Objects** - Isolated unit testing with mock implementations
- **JUnit** - Industry-standard testing framework

## 🛠️ Development Tools

### Gradle Build System
```bash
# Clean build artifacts
./gradlew clean

# Build without tests
./gradlew build -x test

# Run checkstyle
./gradlew check

# Create executable JAR
./gradlew jar
```

### Project Structure
- `src/main/java/` - Production source code
- `src/test/java/` - Test source code
- `docs/` - Sample deck configurations
- `config/checkstyle/` - Code quality rules
- `build.gradle` - Build configuration

## 🎯 Skills Demonstrated

This project showcases proficiency in:
- **Object-Oriented Design** - SOLID principles, design patterns, clean architecture
- **Java Development** - Advanced Java features, Swing GUI, event-driven programming
- **Software Architecture** - MVC pattern, observer pattern, strategy pattern
- **Testing** - Unit testing, mock objects, test-driven development
- **Build Tools** - Gradle configuration, dependency management
- **Code Quality** - Checkstyle compliance, code reviews, documentation
- **Problem Solving** - AI algorithms, game logic, state management
- **Version Control** - Git workflow, commit history, code organization

## 📸 Screenshots

Game screenshots are available in the `images/` directory:
- `StartOfGame_Sanguine.png` - Initial game state
- `RedTurn_Sanguine.png` - Red player's turn
- `BlueTurn_Sanguine.png` - Blue player's turn
- `Intermediate_Sanguine.png` - Mid-game state

## 📝 License

This project was developed as part of an academic software development course.

## 👤 Author

**Jaydon Moses**
- GitHub: [@jaydonmoses](https://github.com/jaydonmoses)

---

*Built with Java, Swing, and a passion for clean code architecture.*
