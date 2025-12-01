package sanguine.model;

import java.util.List;

/**
 * A read-only model interface for the Sanguine game.
 * The view subscribes to this in order to receive notifications.
 */
public interface ReadonlySanguineModel {

  /**
   * Adds a subscriber to this publisher.
   *
   * @param listener the subscriber to add
   */
  void addModelListener(ModelListener listener);

  /**
   * Removes a subscriber from this publisher.
   *
   * @param listener the subscriber to remove
   */
  void removeModelListener(ModelListener listener);

  /**
   * Adds a turn listener to receive notifications when the active player changes.
   *
   * @param listener the turn listener to add
   */
  void addTurnListener(TurnListener listener);

  /**
   * Removes a turn listener.
   *
   * @param listener the turn listener to remove
   */
  void removeTurnListener(TurnListener listener);

  /**
   * Checks whether or not the game has ended.
   * The game ends when both players pass, consecutively.
   *
   * @return true, if the game is over. Otherwise, false
   */
  boolean isGameOver();

  /**
   * Gets the winner of the game, based on total score.
   *
   * @return the winning player's color, or null if tied, or null if game not over
   */
  PlayerColor getWinner();

  /**
   * Gets the current player whose turn it is.
   *
   * @return the current player's color, or null if game not in progress
   */
  PlayerColor getCurrentPlayer();

  /**
   * Gets the number of rows on the Board.
   *
   * @return the number of rows on the Board
   */
  int getNumRows();

  /**
   * Gets the number of columns on the Board.
   *
   * @return the number of columns on the Board
   */
  int getNumCols();

  /**
   * Checks whether or not a cell contains a card.
   *
   * @param row the row position
   * @param col the column position
   * @return true, if the cell contains a card. Otherwise, false
   */
  boolean hasCard(int row, int col);

  /**
   * Checks whether or not a cell contains a card.
   *
   * @param position the board position
   * @return true, if the cell contains a card. Otherwise, false
   */
  boolean hasCard(BoardPosition position);

  /**
   * Checks whether or not a cell contains pawns.
   *
   * @param row the row position
   * @param col the column position
   * @return true, if the cell contains pawns. Otherwise, false
   */
  boolean hasPawns(int row, int col);

  /**
   * Checks whether or not a cell contains pawns.
   *
   * @param position the board position
   * @return true, if the cell contains pawns. Otherwise, false
   */
  boolean hasPawns(BoardPosition position);

  /**
   * Gets the number of pawns in a given cell.
   *
   * @param row the row position
   * @param col the column position
   * @return the number of pawns (0, 1, 2, or 3)
   */
  int getPawnCount(int row, int col);

  /**
   * Gets the number of pawns in a given cell.
   *
   * @param position the board position
   * @return the number of pawns (0, 1, 2, or 3)
   */
  int getPawnCount(BoardPosition position);

  /**
   * Gets the owner of a cell.
   *
   * @param row the row position
   * @param col the column position
   * @return the owner's color, or null if the cell is empty
   */
  PlayerColor getCellOwner(int row, int col);

  /**
   * Gets the owner of a cell.
   *
   * @param position the board position
   * @return the owner's color, or null if the cell is empty
   */
  PlayerColor getCellOwner(BoardPosition position);

  /**
   * Gets the row score for a give player, in a given row.
   * The score is the sum of all card values owned by the given player in the given row.
   *
   * @param rowIndex the row to check
   * @param player the player whose score is to be calculated
   * @return the row score
   */
  int getRowScore(int rowIndex, PlayerColor player);

  /**
   * Gets the total score for a player, across all rows.
   * A player only scores points for rows where they have the higher row score.
   *
   * @param player the player whose score is to be calculated
   * @return the total score
   */
  int getTotalScore(PlayerColor player);

  /**
   * Gets the current player's hand of cards.
   *
   * @return list of cards in the current player's hand
   */
  List<Card> getCurrentPlayerHand();

  /**
   * Gets the number of cards remaining in a given player's deck.
   *
   * @param player the player to check
   * @return the number of cards in the player's deck
   */
  int getRemainingDeckSize(PlayerColor player);

  /**
   * Checks whether or not the current player can place a card at the given position.
   *
   * @param row the row position
   * @param col the column position
   * @param handIndex the index of the card in the player's hand
   * @return true, if the placement would be valid. Otherwise, false
   */
  boolean canPlaceCard(int row, int col, int handIndex);

  /**
   * Checks whether or not the current player can place a card at the given position.
   *
   * @param position the board position
   * @param handIndex the index of the card in the player's hand
   * @return true, if the placement would be valid. Otherwise, false
   */
  boolean canPlaceCard(BoardPosition position, int handIndex);

  /**
   * Gets the card at the given position.
   *
   * @param row the row position
   * @param col the column position
   * @return the card at that position, or null if no card
   */
  Card getCardAt(int row, int col);

}
