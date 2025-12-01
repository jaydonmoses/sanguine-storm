package sanguine.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Mock implementation of SanguineModel for testing strategies.
 * Records a transcript of all method calls and their parameters.
 * Can be configured to return specific values for testing various scenarios.
 */
public class MockSanguineModel implements SanguineModel {

  private final List<String> transcript;
  private final List<Card> hand;
  private final PlayerColor currentPlayer;
  private final int rows;
  private final int cols;
  private final boolean[][] validPlacements;
  private final int[][] redRowScores;
  private final int[][] blueRowScores;

  /**
   * Creates a new mock model with the specified configuration.
   *
   * @param hand the current player's hand of cards
   * @param currentPlayer the current player
   * @param rows number of rows on the board
   * @param cols number of columns on the board
   */
  public MockSanguineModel(List<Card> hand, PlayerColor currentPlayer, 
      int rows, int cols) {
    this.transcript = new ArrayList<>();
    this.hand = new ArrayList<>(hand);
    this.currentPlayer = currentPlayer;
    this.rows = rows;
    this.cols = cols;
    this.validPlacements = new boolean[rows][cols];
    this.redRowScores = new int[rows][cols];
    this.blueRowScores = new int[rows][cols];
  }

  /**
   * Gets the transcript of all method calls made to this mock.
   *
   * @return list of transcript entries
   */
  public List<String> getTranscript() {
    return new ArrayList<>(transcript);
  }

  /**
   * Configures whether a placement at the given position is valid.
   *
   * @param row the row position
   * @param col the column position
   * @param isValid whether the placement should be considered valid
   */
  public void setValidPlacement(int row, int col, boolean isValid) {
    validPlacements[row][col] = isValid;
  }

  /**
   * Configures the row score for a specific cell placement.
   *
   * @param row the row position
   * @param col the column position
   * @param player the player color
   * @param score the row score after placing at this position
   */
  public void setRowScoreAfterPlacement(int row, int col, 
      PlayerColor player, int score) {
    if (player == PlayerColor.RED) {
      redRowScores[row][col] = score;
    } else {
      blueRowScores[row][col] = score;
    }
  }

  @Override
  public int getNumRows() {
    transcript.add("getNumRows() -> " + rows);
    return rows;
  }

  @Override
  public int getNumCols() {
    transcript.add("getNumCols() -> " + cols);
    return cols;
  }

  @Override
  public List<Card> getCurrentPlayerHand() {
    transcript.add("getCurrentPlayerHand() -> hand with " + hand.size() + " cards");
    return new ArrayList<>(hand);
  }

  @Override
  public PlayerColor getCurrentPlayer() {
    transcript.add("getCurrentPlayer() -> " + currentPlayer);
    return currentPlayer;
  }

  @Override
  public boolean canPlaceCard(int row, int col, int handIndex) {
    boolean result = validPlacements[row][col];
    transcript.add("canPlaceCard(" + row + ", " + col + ", " 
        + handIndex + ") -> " + result);
    return result;
  }

  @Override
  public boolean canPlaceCard(BoardPosition position, int handIndex) {
    return canPlaceCard(position.getRow(), position.getCol(), handIndex);
  }

  @Override
  public int getRowScore(int rowIndex, PlayerColor player) {
    int score = 0;
    if (player == PlayerColor.RED) {
      for (int col = 0; col < cols; col++) {
        score += redRowScores[rowIndex][col];
      }
    } else {
      for (int col = 0; col < cols; col++) {
        score += blueRowScores[rowIndex][col];
      }
    }
    transcript.add("getRowScore(" + rowIndex + ", " + player + ") -> " + score);
    return score;
  }

  @Override
  public void addModelListener(ModelListener listener) {
    transcript.add("addModelListener(" + listener + ")");
  }

  @Override
  public void removeModelListener(ModelListener listener) {
    transcript.add("removeModelListener(" + listener + ")");
  }

  @Override
  public void addTurnListener(TurnListener listener) {
    transcript.add("addTurnListener(" + listener + ")");
  }

  @Override
  public void removeTurnListener(TurnListener listener) {
    transcript.add("removeTurnListener(" + listener + ")");
  }

  @Override
  public void startGame(List<Card> redDeck, List<Card> blueDeck, 
      int rows, int cols, int handSize) {
    transcript.add("startGame(redDeck, blueDeck, " + rows 
        + ", " + cols + ", " + handSize + ")");
  }

  @Override
  public void placeCard(int row, int col, int handIndex) {
    transcript.add("placeCard(" + row + ", " + col + ", " + handIndex + ")");
  }

  @Override
  public void placeCard(BoardPosition position, int handIndex) {
    placeCard(position.getRow(), position.getCol(), handIndex);
  }

  @Override
  public void pass() {
    transcript.add("pass()");
  }

  @Override
  public boolean isGameOver() {
    return false;
  }

  @Override
  public PlayerColor getWinner() {
    return null;
  }

  @Override
  public boolean hasCard(int row, int col) {
    return false;
  }

  @Override
  public boolean hasCard(BoardPosition position) {
    return false;
  }

  @Override
  public boolean hasPawns(int row, int col) {
    return false;
  }

  @Override
  public boolean hasPawns(BoardPosition position) {
    return false;
  }

  @Override
  public int getPawnCount(int row, int col) {
    return 0;
  }

  @Override
  public int getPawnCount(BoardPosition position) {
    return 0;
  }

  @Override
  public PlayerColor getCellOwner(int row, int col) {
    return null;
  }

  @Override
  public PlayerColor getCellOwner(BoardPosition position) {
    return null;
  }

  @Override
  public int getTotalScore(PlayerColor player) {
    return 0;
  }

  @Override
  public int getRemainingDeckSize(PlayerColor player) {
    return 0;
  }

  @Override
  public Card getCardAt(int row, int col) {
    return null;
  }
}
