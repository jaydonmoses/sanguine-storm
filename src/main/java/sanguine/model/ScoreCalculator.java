package sanguine.model;

/**
 * Handles score calculations.
 * Determines winners of rows, calculates total scores for both players.
 */
public class ScoreCalculator {

  private final Board board;

  /**
   * Constructs a new calculator for the given board.
   * Package-private constructor to restrict creation to model package components.
   *
   * @param board the game board
   * @throws IllegalArgumentException if board is null
   */
  ScoreCalculator(Board board) {
    if (board == null) {
      throw new IllegalArgumentException("Board may not be null.");
    }

    this.board = board;
  }

  /**
   * Determines total score for a given player across all rows.
   * A player only scores points for a given row if they have a higher
   * row score, relative to their opponent.
   * If row scores are tied, no player scores points for that row.
   * Package-private to allow SanguineModel to calculate scores for game logic.
   *
   * @param player the player to calculate points for
   * @return the total score across all rows, for some given player
   */
  int calculateTotalScore(PlayerColor player) {

    int totalScore = 0;

    for (int row = 0; row < board.getRows(); row++) {
      if (isRowWinner(row, player)) {
        totalScore += board.calculateRowScore(row, player);
      }
    }

    return totalScore;
  }

  //checks whether or not a player wins for a specific row
  //helper method for calculateTotalScore()
  private boolean isRowWinner(int row, PlayerColor player) {
    PlayerColor winner = getRowWinner(row);
    return winner == player;
  }

  /**
   * Gets the winner of a given row.
   * Package-private to allow model classes to determine row winners.
   *
   * @param row the row to check
   * @return the winning player, or null if tied
   */
  PlayerColor getRowWinner(int row) {
    int redScore = board.calculateRowScore(row, PlayerColor.RED);
    int blueScore = board.calculateRowScore(row, PlayerColor.BLUE);

    if (redScore > blueScore) {
      return PlayerColor.RED;
    } else if (blueScore > redScore) {
      return PlayerColor.BLUE;
    } else {
      return null; //for a tie
    }
  }

  /**
   * Determines the overall game winner, based on total score.
   * Package-private to allow SanguineModel to determine game winner.
   *
   * @return the winning player, or null if tied
   */
  PlayerColor determineWinner() {
    int redTotalScore = calculateTotalScore(PlayerColor.RED);
    int blueTotalScore = calculateTotalScore(PlayerColor.BLUE);

    if (redTotalScore > blueTotalScore) {
      return PlayerColor.RED;
    } else if (blueTotalScore > redTotalScore) {
      return PlayerColor.BLUE;
    } else {
      return null; //for a tie
    }
  }

  /**
   * Gets the score difference between the two players.
   * Package-private to allow model classes to query score differences.
   *
   * @return positive if red is winning, or negative if blue is winning, 0 if tied
   */
  int getScoreDifference() {
    int redTotalScore = calculateTotalScore(PlayerColor.RED);
    int blueTotalScore = calculateTotalScore(PlayerColor.BLUE);
    return redTotalScore - blueTotalScore;
  }

}
