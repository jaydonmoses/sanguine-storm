package sanguine;

import java.io.File;
import java.io.IOException;
import java.util.List;
import sanguine.controller.SanguineController;
import sanguine.model.Card;
import sanguine.model.PlayerColor;
import sanguine.model.SanguineModel;
import sanguine.model.SanguineModelImplementation;
import sanguine.player.HumanPlayer;
import sanguine.player.MachinePlayer;
import sanguine.player.Player;
import sanguine.reader.DeckReader;
import sanguine.strategy.BasicAI;
import sanguine.strategy.MaximizeRowScore;
import sanguine.strategy.MaximizeRowScoreStrat;
import sanguine.strategy.PlayerStrategy;
import sanguine.view.SanguineView;

/**
 * Main entry point for the Sanguine game.
 * Supports configurable game setup via command-line arguments.
 * 
 * <p>Command-line format:</p>
 * <pre>
 * java -jar sanguine.jar [rows] [cols] [redDeckPath] [blueDeckPath] [redPlayer] [bluePlayer]
 * </pre>
 * 
 * <p>Player types:</p>
 * <ul>
 *   <li>"human" - interactive player via GUI</li>
 *   <li>"strategy1" - BasicAI strategy</li>
 *   <li>"strategy2" - MaximizeRowScore strategy</li>
 *   <li>"strategy3" - MaximizeRowScoreStrat strategy</li>
 * </ul>
 * 
 * <p>Example:</p>
 * <pre>
 * java -jar sanguine.jar 5 11 docs/example.deck docs/example.deck human strategy1
 * </pre>
 */
public final class SanguineGame {

  private static final int HAND_SIZE = 5;
  private static final int REQUIRED_ARGS = 6;

  /**
   * Main entry point for the Sanguine game.
   *
   * @param args command line arguments: rows cols redDeck blueDeck redPlayer bluePlayer
   */
  public static void main(String[] args) {
    
    // Validate command-line arguments
    if (args.length < REQUIRED_ARGS) {
      printUsageAndExit();
      return;
    }

    try {
      // Parse command-line arguments
      final int rows = Integer.parseInt(args[0]);
      final int cols = Integer.parseInt(args[1]);
      String redDeckPath = args[2];
      String blueDeckPath = args[3];
      final String redPlayerType = args[4];
      final String bluePlayerType = args[5];

      // Load decks
      DeckReader reader = new DeckReader();
      final List<Card> redDeck = reader.readDeck(redDeckPath);
      final List<Card> blueDeck = reader.readDeck(blueDeckPath);

      // Create model
      SanguineModel model = new SanguineModelImplementation();

      // Create views (one for each player)
      SanguineView viewRed = new SanguineView(model);
      SanguineView viewBlue = new SanguineView(model);

      // Set window titles to identify players
      viewRed.setTitle("Sanguine Storm - Red Player");
      viewBlue.setTitle("Sanguine Storm - Blue Player");

      // Position windows so they don't overlap
      viewRed.setLocation(100, 100);
      viewBlue.setLocation(800, 100);

      // Create players
      Player redPlayer = createPlayer(PlayerColor.RED, redPlayerType, model);
      Player bluePlayer = createPlayer(PlayerColor.BLUE, bluePlayerType, model);

      // Create controllers
      SanguineController controllerRed = new SanguineController(model, redPlayer, viewRed);
      SanguineController controllerBlue = new SanguineController(model, bluePlayer, viewBlue);

      // Start the game
      model.startGame(redDeck, blueDeck, rows, cols, HAND_SIZE);

      // Make views visible
      viewRed.setVisible(true);
      viewBlue.setVisible(true);

    } catch (NumberFormatException e) {
      System.err.println("Error: rows and cols must be valid integers");
      printUsageAndExit();
    } catch (IOException e) {
      System.err.println("Error reading deck file: " + e.getMessage());
      System.exit(1);
    } catch (IllegalArgumentException e) {
      System.err.println("Invalid configuration: " + e.getMessage());
      System.exit(1);
    } catch (Exception e) {
      System.err.println("Unexpected error: " + e.getMessage());
      e.printStackTrace();
      System.exit(1);
    }
  }

  /**
   * Creates a player of the specified type.
   *
   * @param color the player's color
   * @param playerType the type of player ("human", "strategy1", "strategy2", "strategy3")
   * @param model the game model
   * @return the created player
   */
  private static Player createPlayer(PlayerColor color, String playerType, SanguineModel model) {
    switch (playerType.toLowerCase()) {
      case "human":
        return new HumanPlayer(color, model);
      case "strategy1":
        return new MachinePlayer(color, model, new BasicAI());
      case "strategy2":
        return new MachinePlayer(color, model, new MaximizeRowScore());
      case "strategy3":
        return new MachinePlayer(color, model, new MaximizeRowScoreStrat());
      default:
        throw new IllegalArgumentException("Unknown player type: " + playerType
            + ". Valid types are: human, strategy1, strategy2, strategy3");
    }
  }

  /**
   * Prints usage information and exits.
   */
  private static void printUsageAndExit() {
    System.out.println("Usage: java -jar sanguine.jar <rows> <cols> <redDeck> "
        + "<blueDeck> <redPlayer> <bluePlayer>");
    System.out.println();
    System.out.println("Arguments:");
    System.out.println("  rows        - number of rows on the board (positive integer)");
    System.out.println("  cols        - number of columns on the board (odd integer > 1)");
    System.out.println("  redDeck     - path to Red player's deck configuration file");
    System.out.println("  blueDeck    - path to Blue player's deck configuration file");
    System.out.println("  redPlayer   - Red player type: human, strategy1, strategy2, strategy3");
    System.out.println("  bluePlayer  - Blue player type: human, strategy1, strategy2, strategy3");
    System.out.println();
    System.out.println("Example:");
    System.out.println("  java -jar sanguine.jar 5 11 docs/example.deck docs/example.deck "
        + "human strategy1");
    System.exit(1);
  }

}

