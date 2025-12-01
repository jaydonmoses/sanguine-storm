package sanguine;

import java.io.IOException;
import java.util.List;
import sanguine.model.Card;
import sanguine.model.SanguineModel;
import sanguine.model.SanguineModelImplementation;
import sanguine.reader.DeckReader;
import sanguine.view.SanguineView;

/**
 * Main entry point for the Sanguine Storm game with 5x7 board for screenshots.
 * Creates a game instance with the example deck configuration and launches the GUI view.
 * This version uses a 5 row x 7 column board as required for assignment screenshots.
 */
public final class SanguineGameScreenshots {

  private static final int BOARD_ROWS = 5;
  private static final int BOARD_COLUMNS = 7;
  private static final int HAND_SIZE = 5;

  /**
   * Main method to start the Sanguine game with GUI view.
   * Reads the example deck configuration and creates a 5x7 game board.
   *
   * @param args command line arguments (not used)
   */
  public static void main(String[] args) {
    try {
      DeckReader reader = new DeckReader();
      List<Card> deck = reader.readDeck("example_deck.txt");

      SanguineModel model = new SanguineModelImplementation();
      model.startGame(deck, deck, BOARD_ROWS, BOARD_COLUMNS, HAND_SIZE);

      SanguineView view = new SanguineView(model);
      view.setVisible(true);

    } catch (IOException ex) {
      System.err.println("Error reading deck file: " + ex.getMessage());
      System.exit(1);
    } catch (IllegalArgumentException ex) {
      System.err.println("Invalid game configuration: " + ex.getMessage());
      System.exit(1);
    }
  }
}
