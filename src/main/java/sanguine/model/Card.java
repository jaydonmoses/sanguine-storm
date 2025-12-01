package sanguine.model;

import java.util.Arrays;
import java.util.Objects;

/**
 * Card represents an immutable playable card that has the parameters:
 * name, cost in pawns, value for scoring, and a 5x5 influenceGrid.
 */
public final class Card {
  private final String name;
  private final int cost;
  private final int value;
  private final boolean[][] influenceGrid;

  /**
   * Initializes cards with the following parameters: name, cost, value, influenceGrid.
   * Class Invariants: Grid must be 5×5, Exactly one C (center), Cost in [1,3], Value > 0
   *
   * @param name          represents the name of the card in the game, Sanguine.
   * @param cost          represents the cost of the card in the game, Sanguine.
   * @param value         represents the value of the card in the game, Sanguine.
   * @param influenceGrid represents the grid used in the game, Sanguine.
   * @throws IllegalArgumentException if any parameter is invalid.
   */
  public Card(String name, int cost, int value, boolean[][] influenceGrid) {

    this.name = validateName(name);
    this.cost = validateCost(cost);
    this.value = validateValue(value);
    this.influenceGrid = validateGrid(influenceGrid);
  }

  //validates the card name
  //helper method for Card constructor
  private String validateName(String name) {
    if (name == null || name.trim().isEmpty()) {
      throw new IllegalArgumentException("Card name may not be null or empty.");
    }
    return name;
  }

  //validates the card cost
  //helper method for Card constructor
  private int validateCost(int cost) {
    if (cost < GameConsts.MIN_COST || cost > GameConsts.MAX_COST) {
      throw new IllegalArgumentException(
          "Cost must be between "
              + GameConsts.MIN_COST + " and "
              + GameConsts.MAX_COST + ". "
              + "Got: " + cost + ".");
    }
    return cost;
  }

  //validates the card value
  //helper method for Card constructor
  private int validateValue(int value) {
    if (value < GameConsts.MIN_VALUE) {
      throw new IllegalArgumentException("Value must be positive. Got: " + value + ".");
    }
    return value;
  }

  //validates the card's influence grid
  //helper method for Card constructor
  private boolean[][] validateGrid(boolean[][] influenceGrid) {

    if (influenceGrid == null || influenceGrid.length != GameConsts.INFLUENCE_GRID_SIZE) {
      throw new IllegalArgumentException(
          "Influence grid must be of"
              + GameConsts.INFLUENCE_GRID_SIZE + "x" + GameConsts.INFLUENCE_GRID_SIZE
              + ".");
    }

    boolean[][] gridCopy = new boolean[GameConsts.INFLUENCE_GRID_SIZE][];
    for (int row = 0; row < GameConsts.INFLUENCE_GRID_SIZE; row++) {

      if (influenceGrid[row] == null
          || influenceGrid[row].length != GameConsts.INFLUENCE_GRID_SIZE) {
        throw new IllegalArgumentException(
            "Influence grid row must be of " + GameConsts.INFLUENCE_GRID_SIZE + " elements.");
      }
      gridCopy[row] = Arrays.copyOf(influenceGrid[row], GameConsts.INFLUENCE_GRID_SIZE);
    }

    return gridCopy;
  }

  /**
   * Checks if the influence grid has a single center cell.
   *
   * @param influenceGrid the influence grid to check
   * @return true if there is exactly one center cell, false otherwise
   */
  private boolean hasSingleCenter(Influence[][] influenceGrid) {
    int count = 0;
    for (Influence[] row : influenceGrid) {
      for (Influence cell : row) {
        if (cell == Influence.C) {
          count++;
        }
      }
    }
    return count == 1;
  }

  /**
   * Gets the name of this card.
   *
   * @return the card's name
   */
  public String getName() {
    return name;
  }

  /**
   * Gets the cost, in pawns, required to play this card.
   *
   * @return the cost (1, 2, or 3)
   */
  public int getCost() {
    return cost;
  }

  /**
   * Gets the scoring value of this card.
   *
   * @return the value of this card (positive int)
   */
  public int getValue() {
    return value;
  }

  /**
   * Returns a copy of the influence grid.
   * The influence grid displays which cells, relative to the card's position,
   * will be influenced when the card is played.
   *
   * @return a 5x5 boolean array (by default), where true indicates an influence
   */
  public boolean[][] getInfluenceGrid() {
    boolean[][] gridCopy = new boolean[GameConsts.INFLUENCE_GRID_SIZE][];
    for (int row = 0; row < GameConsts.INFLUENCE_GRID_SIZE; row++) {
      gridCopy[row] = Arrays.copyOf(influenceGrid[row], GameConsts.INFLUENCE_GRID_SIZE);
    }
    return gridCopy;
  }

  /**
   * Checks whether or not this card has an influence at the given grid position.
   *
   * @param gridRow the row in the influence grid (0-4, by default)
   * @param gridCol the column in the influence grid (0-4, by default)
   * @return true, if the card has an influence at that position
   */
  public boolean hasInfluenceAt(int gridRow, int gridCol) {
    if (gridRow < 0
        || gridRow >= GameConsts.INFLUENCE_GRID_SIZE
        || gridCol < 0
        || gridCol >= GameConsts.INFLUENCE_GRID_SIZE) {
      return false;
    }
    return influenceGrid[gridRow][gridCol];
  }

  //checks equality, based on card properties
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }

    Card card = (Card) o;
    return cost == card.cost
        && value == card.value
        && Objects.equals(name, card.name)
        && Arrays.deepEquals(influenceGrid, card.influenceGrid);
  }

  //creates a has code, based on card properties
  @Override
  public int hashCode() {
    int result = Objects.hash(name, cost, value);
    result = 31 * result + Arrays.deepHashCode(influenceGrid);
    return result;
  }

  @Override
  public String toString() {
    return String.format("Card{name='%s', cost=%d, value=%d", name, cost, value);
  }

  /**
   * Creates a Mirrored Grid for the blue player.
   * The mirrored grid is flips the row's contents from left to right,
   * but keeps the rows the same.
   *
   * @return a boolean[][] grid that is mirrored.
   */
  public boolean[][] getMirroredGrid() {
    int size = influenceGrid.length;
    boolean[][] mirroredGrid = new boolean[size][size];

    for (int r = 0; r < size; r++) {
      for (int c = 0; c < size; c++) {
        mirroredGrid[r][c] = influenceGrid[r][size - 1 - c];
      }
    }
    return mirroredGrid;
  }
}
