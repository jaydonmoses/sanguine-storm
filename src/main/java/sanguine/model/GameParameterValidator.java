package sanguine.model;

import java.util.List;

/**
 * Validates all game initialization params.
 */
public class GameParameterValidator {

  /**
   * Validates all game parameters.
   * Package-private to allow GameInitializer to validate parameters during setup.
   *
   * @param redDeck the Red player's deck
   * @param blueDeck the Blue player's deck
   * @param rows number of board rows
   * @param cols number of board columns
   * @param handSize starting hand size
   * @throws IllegalArgumentException if any parameter is invalid
   */
  void validate(List<Card> redDeck, List<Card> blueDeck, int rows, int cols, int handSize) {
    validateDecks(redDeck, blueDeck);
    validateBoardDimensions(rows, cols);
    validateHandSize(handSize, redDeck, blueDeck);
    validateDeckHasEnough(redDeck, blueDeck, rows, cols);
  }

  //validates that the decks are neither null nor empty
  //helper method for GameParameterValidator constructor
  private void validateDecks(List<Card> redDeck, List<Card> blueDeck) {
    if (redDeck == null || blueDeck == null) {
      throw new IllegalArgumentException("Decks may not be null.");
    }
    if (redDeck.isEmpty() || blueDeck.isEmpty()) {
      throw new IllegalArgumentException("Decks may not be empty.");
    }
  }

  //validates board dimensions
  //helper method for GameParamterValidator constructor
  private void validateBoardDimensions(int rows, int cols) {
    if (rows < GameConsts.MIN_ROWS) {
      throw new IllegalArgumentException(
          "Rows may not be less than " + GameConsts.MIN_ROWS + "."
              + " Got: " + rows);
    }
    if (cols < GameConsts.MIN_COLS || cols % 2 == 0) {
      throw new IllegalArgumentException(
          "Columns may not be less than " + GameConsts.MIN_COLS + "."
              + "Must also be odd."
              + "Got: " + cols);
    }
  }

  //validates that hand size doesn't exceed the hand size ratio, comparative to deck size
  //helper method for GameParameterValidator constructor
  private void validateHandSize(int handSize, List<Card> redDeck, List<Card> blueDeck) {

    if (handSize <= 0) {
      throw new IllegalArgumentException(
          "Hand size must be non-zero, positive. Got: " + handSize);
    }

    int maxRedAllowed = redDeck.size() / GameConsts.MAX_HAND_SIZE_RATIO;
    int maxBlueAllowed = blueDeck.size() / GameConsts.MAX_HAND_SIZE_RATIO;

    if (handSize > maxRedAllowed || handSize > maxBlueAllowed) {
      throw new IllegalArgumentException(
          "Hand size, " + handSize
              + ", is greater than 1/" + GameConsts.MAX_HAND_SIZE_RATIO + "of deck size. "
              + "Max Red: " + maxRedAllowed +  " Max Blue: " + maxBlueAllowed);
    }
  }

  //validates decks have enough cards to fill the board
  //helper method for GameParameterValidator constructor
  private void validateDeckHasEnough(List<Card> redDeck, List<Card> blueDeck, int rows, int cols) {
    int boardSize = rows * cols;
    int minRequiredCards = boardSize / 2;

    if (redDeck.size() < minRequiredCards || blueDeck.size() < minRequiredCards) {
      throw new IllegalArgumentException(
          "Each player's deck must have, at least, " + minRequiredCards
              + " cards in order to fill the " + rows + "x" + cols + " board."
              + "As of now, Red: " + redDeck.size() + " Blue: " + blueDeck.size());
    }
  }
}
