package sanguine.model;

/**
 * Represents the Board used in the Sanguine game.
 * All we need rows and cols to make a board.
 * Handles operations, cell accessing, scoring calculations.
 * First column initialized with Red pawns.
 * Last column initialized with Blue pawns.
 * 
 * <p><b>Coordinate System:</b> This board uses a <b>ROW-FIRST</b> coordinate system.
 * All methods that accept coordinates use the signature (row, col) or (int row, int col).
 * The grid is accessed as grid[row][col], where:
 * <ul>
 *   <li>row: vertical position (0 = top, increases downward)</li>
 *   <li>col: horizontal position (0 = leftmost, increases rightward)</li>
 * </ul>
 * Example: getCellAt(2, 3) retrieves the cell at row 2, column 3.
 * </p>
 */
public class Board {
  private final Cell[][] grid;
  private final int rows;
  private final int cols;

  // Invariants:
  // Odd number of columns
  // 1+ rows, 2+ cols
  // Column 0 = Red pawns, last column = Blue pawns
  // All rows are of same length

  /**
   * Constructor that represents the board that will be created for the Game.
   * All cells are initialized as empty, at start. Afterward, Red pawns are placed
   * in the first column, Blue pawns are placed in last column.
   *
   * @param rows represents the rows on the board.
   * @param cols represents the columns on the board.
   * @throws IllegalArgumentException if dimensions are invalid.
   */
  public Board(int rows, int cols) {

    validateDimensions(rows, cols);

    this.rows = rows;
    this.cols = cols;
    this.grid = new Cell[rows][cols];

    initializeCells();
    placeStartingPawns();

  }

  //validates that the board dimension meet the game reqs
  //helper method for Board constructor
  private void validateDimensions(int rows, int cols) {
    if (rows < GameConsts.MIN_ROWS) {
      throw new IllegalArgumentException(
          "Rows must, at least, be of size " + GameConsts.MIN_ROWS
          + ". Got: " + rows + ".");
    }
    if (cols < GameConsts.MIN_COLS || cols % 2 == 0) {
      throw new IllegalArgumentException(
          "Columns must, at least, be of size " + GameConsts.MIN_COLS
          + ". Got: " + cols + ".");
    }
  }

  //initializes all cells to empty
  //helper method for Board constructor
  private void initializeCells() {
    for (int row = 0; row < rows; row++) {
      for (int col = 0; col < cols; col++) {
        this.grid[row][col] = new Cell();
      }
    }
  }

  //places the initial, starting pawns for both players
  //helper method for Board constructor
  private void placeStartingPawns() {
    for (int row = 0; row < rows; row++) {
      grid[row][0].placePawns(1, PlayerColor.RED);
      grid[row][cols - 1].placePawns(1, PlayerColor.BLUE);
    }
  }

  /**
   * Gets the cell at the given position.
   * Package-private: Only used by other model classes (PlacementValidator, 
   * InfluenceApplicator) that need direct cell access. Public interface uses 
   * observation methods that don't expose Cell objects.
   *
   * @param position the board position
   * @return the cell at that position
   * @throws IndexOutOfBoundsException if position is out of bounds
   */
  Cell getCellAt(BoardPosition position) {
    return getCellAt(position.getRow(), position.getCol());
  }

  /**
   * Gets the cell at the given coordinates.
   * Package-private: Only used by other model classes that need direct cell access
   * for placement validation, influence application, and scoring. Public interface
   * uses observation methods instead.
   *
   * @param row the row index
   * @param col the column index
   * @return the cell at the given position
   * @throws IndexOutOfBoundsException if the position is out of bounds
   */
  Cell getCellAt(int row, int col) {
    if (!isInBounds(row, col)) {
      throw new IndexOutOfBoundsException(
          "The position, (" + row + ", " + col + ") is out of bounds.");
    }
    return grid[row][col];
  }

  /**
   * Checks whether or not a given position is within the Board's bounds.
   * Package-private: Used internally by model classes for validation before
   * accessing cells. Not exposed to public interface.
   *
   * @param position the position to check
   * @return true, if the position is valid. Otherwise, false
   */
  boolean isInBounds(BoardPosition position) {
    return isInBounds(position.getRow(), position.getCol());
  }

  /**
   * Checks whether or not the coordinates are within the Board's bounds.
   * Package-private: Used internally for bounds checking before cell access.
   * Public interface provides dimensions via SanguineModel methods.
   *
   * @param row the row to check
   * @param col the column to check
   * @return true, if the position is valid. Otherwise, false
   */
  boolean isInBounds(int row, int col) {
    return row >= 0 && row < rows
        && col >= 0 && col < cols;
  }

  /**
   * Gets the number of rows on the Board.
   * Package-private: Used by other model classes (ScoreCalculator, validators).
   * Public interface exposes this via SanguineModel.getNumRows().
   *
   * @return the number on rows on the Board
   */
  int getRows() {
    return rows;
  }

  /**
   * Gets the number of columns on the Board.
   * Package-private: Used by other model classes for iteration and validation.
   * Public interface exposes this via SanguineModel.getNumCols().
   *
   * @return the number of columns on the Board
   */
  int getCols() {
    return cols;
  }

  /**
   * Calculates the row score for a given player.
   * The score for a player is the sum of all the card values
   * owned by the given player, in that row.
   * Package-private: Used by ScoreCalculator to compute totals.
   * Public interface exposes this via SanguineModel.getRowScore().
   *
   * @param rowIndex the row to calculate score for
   * @param player the player to calculate score for
   * @return sum of card values owned by the player in that row
   * @throws IllegalArgumentException if row index is invalid
   */
  int calculateRowScore(int rowIndex, PlayerColor player) {
    if (rowIndex < 0 || rowIndex >= rows) {
      throw new IllegalArgumentException(
          "The provided row index is invalid. Got: " + rowIndex + ".");
    }

    int score = 0;
    for (int c = 0; c < cols; c++) {
      Cell cell = grid[rowIndex][c];
      if (cell.hasCard() && cell.getOwner() == player) {
        score += cell.getCard().getValue();
      }
    }
    return score;
  }

}
