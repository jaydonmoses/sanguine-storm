package sanguine;

import java.io.File;
import java.io.IOException;
import java.util.List;
import sanguine.model.Card;
import sanguine.model.GameConsts;
import sanguine.model.PlayerColor;
import sanguine.model.SanguineModel;
import sanguine.model.SanguineModelImplementation;
import sanguine.reader.DeckReader;
import sanguine.strategy.Action;
import sanguine.strategy.BasicAI;
import sanguine.strategy.PlayerStrategy;
import sanguine.view.TextualView;

/**
 * Runs the Sanguine game.
 * Reads a deck configuration file. Initializes the game.
 */
public class Sanguine {

  private static final int BOARD_ROWS = 3;
  private static final int BOARD_COLUMNS = 5;
  private static final int HAND_SIZE = 5;
  private static final int MIN_DECK_SIZE = 8;

  /**
   * Entry point to the Sanguine game.
   * Takes in a deck config file path as first arg.
   * By default, creates a 3x5 board.
   *
   * @param args command line args (first of which is deck filepath)
   */
  public static void main(String[] args) {
    if (!validateArgs(args)) {
      printUsageThenExit();
      return;
    }

    String filepath = args[0];
    if (!validateFile(filepath)) {
      printFileNotFoundThenExit(filepath);
      return;
    }

    try {
      runGame(filepath);
    } catch (IOException ex) {
      System.err.println("Error when reading deck file: " + ex.getMessage());
    } catch (Exception ex) {
      System.err.println("Error duing game: " + ex.getMessage());
      ex.printStackTrace();
    }
  }

  //validates command line arguments
  //helper method of main()
  private static boolean validateArgs(String[] args) {
    return args != null && args.length >= 1;
  }

  //validates file exists
  //helper method of main()
  private static boolean validateFile(String filepath) {
    File file = new File(filepath);
    return file.exists() && file.isFile();
  }

  //prints usage instructions
  //helper method of main()
  private static void printUsageThenExit() {
    System.out.println("Usage: java Sanguine <deckfile>");
  }

  //prints file not found error
  //helper method of main()
  private static void printFileNotFoundThenExit(String filepath) {
    System.err.println("Error when reading deck file: " + filepath);
  }

  //runs a game with the given deck file
  //helper method of main()
  private static void runGame(String filepath) throws IOException {

    List<Card> deck = loadDeck(filepath);

    if (!validateDeckSize(deck)) {
      return;
    }

    SanguineModel model = new SanguineModelImplementation();
    TextualView view = new TextualView();

    startGame(model, deck);

    System.out.println("Initial board:");
    view.printBoard(model);
    System.out.println();

    playGameAuto(model, view);
    printFinalResults(model, view);

  }

  //plays the game with a basic AI strategy
  private static void playGameAuto(SanguineModel model, TextualView view) {
    PlayerStrategy strategy = new BasicAI();
    int turnCount = 0;

    while (!model.isGameOver() && turnCount < GameConsts.MAX_TURNS) {
      PlayerColor currentPlayer = model.getCurrentPlayer();
      Action action = strategy.decideAction(model);
      executeAction(model, action, currentPlayer);
      view.printBoard(model);
      System.out.println();
      turnCount++;
    }

    if (turnCount >= GameConsts.MAX_TURNS) {
      System.out.println("Maximum number of turns reached.");
    }
  }

  //executes an action, printing to console what happened
  private static void executeAction(
      SanguineModel model,
      Action action,
      PlayerColor currentPlayer) {

    if (action.getActionType() == Action.ActionType.PLACE_CARD) {
      System.out.println(currentPlayer
          + " placed card at (" + action.getRow() + ", " + action.getCol() + ")");
      model.placeCard(action.getRow(), action.getCol(), action.getHandIndex());
    } else {
      System.out.println(currentPlayer + " passed");
      model.pass();
    }

  }

  //loads the deck from the given filepath
  //helper method of runGame()
  private static List<Card> loadDeck(String filepath) throws IOException {
    DeckReader reader = new DeckReader();
    return reader.readDeck(filepath);
  }

  //validates deck has enough cards
  //helper method of runGame()
  private static boolean validateDeckSize(List<Card> deck) {
    if (deck.size() < MIN_DECK_SIZE) {
      System.err.println("Invalid deck size: " + deck.size());
      return false;
    }
    return true;
  }

  //starts game with the given deck
  private static void startGame(SanguineModel model, List<Card> deck) {
    model.startGame(deck, deck, BOARD_ROWS, BOARD_COLUMNS, HAND_SIZE);
  }

  //prints final game results
  //helper method of runGame()
  private static void printFinalResults(SanguineModel model, TextualView view) {
    if (!model.isGameOver()) {
      return;
    }

    System.out.println("Game Over");
    System.out.println("\nFinal Board:");
    view.printBoard(model);
    System.out.println();
    printFinalScores(model);
    printWinner(model);
  }

  //prints the final score
  //helper method of printFinalResults()
  private static void printFinalScores(SanguineModel model) {
    System.out.println("Final Scores:");
    System.out.println("Red's Score: " + model.getTotalScore(PlayerColor.RED));
    System.out.println("Blues's Score: " + model.getTotalScore(PlayerColor.BLUE));
  }

  //prints the winner of the game
  //helper method of printFinalResults()
  private static void printWinner(SanguineModel model) {
    PlayerColor winner = model.getWinner();
    System.out.println();
    if (winner != null) {
      System.out.println("Winner: " + winner);
    } else {
      System.out.println("Tied game.");
    }
  }




}

