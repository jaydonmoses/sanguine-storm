package sanguine.reader;

import java.io.BufferedReader;
import java.io.IOException;
import sanguine.model.GameConsts;

/**
 * Parses influence grids from file.
 * Converts character representations to boolean arrays.
 */
public class InfluenceGridParser {

  private static final int GRID_SIZE = GameConsts.INFLUENCE_GRID_SIZE;
  private static final int CENTER_ROW = GameConsts.INFLUENCE_CENTER;
  private static final int CENTER_COLUMN = GameConsts.INFLUENCE_CENTER;

  /**
   * Parses an influence grid from the reader.
   * Expects to receive five lines, each of five characters.
   * Characters include 'X' (no influence), 'I' (influence), 'C' (card center).
   * Package-private to allow CardParser to parse influence grids.
   *
   * @param reader the reader, positioned at the first grid line
   * @return boolean array, where true indicates an influence
   * @throws IOException if reading fails
   * @throws IllegalArgumentException if format is not valid
   */
  boolean[][] parse(BufferedReader reader) throws IOException {
    boolean[][] grid = new boolean[GRID_SIZE][GRID_SIZE];

    for (int gridIdx = 0; gridIdx < GRID_SIZE; gridIdx++) {
      String line = reader.readLine();
      validateLine(line, gridIdx);
      parseLine(line, grid[gridIdx], gridIdx);
    }

    return grid;
  }

  //validates that the given grid line has correct formatting
  //helper method of parse()
  private void validateLine(String line, int rowIndex) {
    if (line == null) {
      throw new IllegalArgumentException("End of file in influence grid at row " + rowIndex);
    }
    if (line.length() != GRID_SIZE) {
      throw new IllegalArgumentException(
          "Invalid influence grid at row " + rowIndex
              + "Expect: " + GRID_SIZE
              + " Got " + line.length()
              + ". At line " + line);
    }
  }

  //parses a single row of the influence grid
  //helper method of parse()
  private void parseLine(String line, boolean[] row, int rowIndex) {
    for (int colIdx = 0; colIdx < GRID_SIZE; colIdx++) {
      char c = line.charAt(colIdx);
      row[colIdx] = parseChar(c, rowIndex, colIdx);
    }
  }

  //parses a single character in the given influence grid
  //helper method of parseLine()
  private boolean parseChar(char c, int row, int col) {
    if (c == GameConsts.INFLUENCE_CHAR) {
      return true;
    }
    if (c == GameConsts.NO_INFLUENCE_CHAR) {
      return false;
    }
    if (c == GameConsts.CENTER_CHAR) {
      validateCenterPosition(row, col);
      return false;
    } else {
      throw new IllegalArgumentException(
          "Invalid character, " + c
              + ", at row " + row + ", col " + col
              + " in the influence grid.");
    }

  }

  //validates that 'C' appears at the center of the grid
  //helper method of parseChar()
  private void validateCenterPosition(int row, int col) {
    if (row != CENTER_ROW || col != CENTER_COLUMN) {
      throw new IllegalArgumentException(
          GameConsts.CENTER_CHAR + " should be at the center of influence grid."
              + " Instead, found at "  + row + ", " + col);
    }
  }

}
