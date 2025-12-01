package sanguine.model;

import java.util.Objects;

/**
 * An immutable representation of a position of the board.
 * Encapsulation result: row and column coordinates are represented as a single object.
 */
public class BoardPosition {

  private final int row;
  private final int col;

  /**
   * Creates a new board position, with given coordinates.
   *
   * @param row the given row coordinate
   * @param col the given column coordinate
   */
  public BoardPosition(int row, int col) {
    this.row = row;
    this.col = col;
  }

  /**
   * Gets the row coordinate.
   *
   * @return the row coordinate
   */
  public int getRow() {
    return row;
  }

  /**
   * Gets the column coordinate.
   *
   * @return the column coordinate
   */
  public int getCol() {
    return col;
  }

  /**
   * Determines the offset from this position to another.
   *
   * @param other the other position
   * @return the new position, representing the offset
   */
  public BoardPosition offsetTo(BoardPosition other) {
    return new BoardPosition(other.row - this.row, other.col - this.col);
  }

  /**
   * Adds an offset to this position.
   *
   * @param rowOffset the row offset to add to this position
   * @param colOffset the column offset to add to this position
   * @return the new position, with the offset applied
   */
  public BoardPosition withOffset(int rowOffset, int colOffset) {
    return new BoardPosition(row + rowOffset, col + colOffset);
  }

  //checks for equality, equal if same row and col
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }

    BoardPosition position = (BoardPosition) o;
    return row == position.row && col == position.col;
  }

  //creates a hash code, based on row and col
  @Override
  public int hashCode() {
    return Objects.hash(row, col);
  }

  @Override
  public String toString() {
    return String.format("(%d, %d)", row, col);
  }

}
