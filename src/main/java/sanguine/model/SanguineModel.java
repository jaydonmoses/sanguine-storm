package sanguine.model;

import java.util.List;

/**
 * The model interface for the Sanguine game. Includes both
 * observer (extended from the read-only model) and mutator methods.
 */
public interface SanguineModel extends ReadonlySanguineModel {

  /**
   * Starts a new game with the given parameters.
   * Initializes the board. Deals cards to the players. Sets up game state.
   * Red player always starts.
   * CLASS INVARIANTS:
   *  - The board dimensions are to stay fixed after initialization.
   *  - There are always exactly two players (those being 'Red' and 'Blue').
   *  - Each cell may have, at most, one card.
   *  - The game state must be: NOT_STARTED, IN_PROGRESS, or GAME_OVER.
   *  - A given player's hand size may not exceed the maximum hand size.
   *
   * @param redDeck the deck for the Red player
   * @param blueDeck the deck for the Blue player
   * @param rows number of rows (non-zero, positive integer)
   * @param cols number of columns (integer greater than 1, odd)
   * @param handSize starting size of hand (<= 1/3 of deck size)
   * @throws IllegalArgumentException if parameters are invalid
   * @throws IllegalStateException if game has already started
   *
   *
   */
  void startGame(List<Card> redDeck, List<Card> blueDeck, int rows, int cols, int handSize);

  /**
   * Places a card from the current player's hand onto the board at the specified position.
   *
   * @param row the row where the card should be placed
   * @param col the column where the card should be placed
   * @param handIndex the index of the card in the player's hand
   */
  void placeCard(int row, int col, int handIndex);

  /**
   * Places a card from the current player's hand onto the board.
   * The card is applied at the given position, its influence is then applied.
   * The turn then passes to the next/other player.
   *
   * @param position the board position
   * @param handIndex the index of the card in the player's hand
   * @throws IllegalArgumentException if the move is illegal
   * @throws IllegalStateException if the game is not in progress
   */
  void placeCard(BoardPosition position, int handIndex);

  /**
   * Current player passes their turn, not placing a card.
   * If both player pass, consecutively, the game then ends.
   *
   * @throws IllegalStateException if the game is not in progress
   */
  void pass();

}
