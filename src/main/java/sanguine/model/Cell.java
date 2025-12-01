package sanguine.model;

/**
 * Represents a single cell that makes up a board in the game, Sanguine.
 * A cell may be empty, contain pawns (1-3), or contain a card.
 * To be owned by a player: a cell must be occupied with that player's pawns or cards.
 */
public class Cell {

  private enum CellContents {
    EMPTY,
    PAWNS,
    CARD
  }

  private CellContents contents;
  private PlayerColor owner;
  private int pawnCount;
  private Card card; //Optional


  //INVARIANTS:
  //  - if contents == EMPTY: (owner == null) && (pawnCount == 0) && (card == null)
  //  - if contents == PAWNS: (owner != null) && (pawnCount > 0) && (pawnCount <= 3)
  //    && (card == null)
  //  - if contents == CARD: (owner != null) && (pawnCount == 0) && (card != null)

  /**
   * Constructs an empty cell, has no owner/contents.
   */
  Cell() {
    this.contents = CellContents.EMPTY;
    this.owner = null;
    this.pawnCount = 0;
    this.card = null;
  }

  /**
   * Places pawns in an empty cell / modifies existing pawns.
   *  - If cell is empty, it becomes owned by given player
   *  - If cell already has pawns of same color, more are added (max of 3)
   *  - If cell has opponent's pawns, ownership changes, count remains same
   * Package-private: Only called by Board during initialization and by
   * InfluenceApplicator when applying card influences. Not part of public API.
   *
   * @param count number of pawns to place (max of 3)
   * @param color the owner of the given pawns
   * @throws IllegalArgumentException if color is null or count <= 0
   * @throws IllegalStateException if cell contains a card
   */
  void placePawns(int count, PlayerColor color) {
    validatePawnPlacement(count, color);

    if (contents == CellContents.EMPTY) {
      placeInEmptyCell(count, color);
    } else if (contents == CellContents.PAWNS) {
      modifyExistingPawns(count, color);
    }
  }

  //validates that the pawn placement is valid/legal
  //helper method for placePawns()
  private void validatePawnPlacement(int count, PlayerColor color) {
    if (color == null) {
      throw new IllegalArgumentException("Color may not be null.");
    }
    if (count <= 0) {
      throw new IllegalArgumentException("Count must be of positive value. Got: " + count + ".");
    }
    if (contents == CellContents.CARD) {
      throw new IllegalStateException("May not place pawns on a cell occupied by a card.");
    }
  }

  //places pawns in an empty cell
  //helper method for placePawns()
  private void placeInEmptyCell(int count, PlayerColor color) {
    contents = CellContents.PAWNS;
    owner = color;
    pawnCount = Math.min(count, GameConsts.MAX_PAWNS);
  }

  //modifies the existing pawns in a given cell
  //helper method for placePawns()
  private void modifyExistingPawns(int count, PlayerColor color) {
    if (owner == color) {
      pawnCount = Math.min(pawnCount + count, GameConsts.MAX_PAWNS);
    } else {
      owner = color;
    }
  }

  /**
   * Places a card in this cell, removes any pawns.
   * The cell becomes permanently owned by the player who placed the card.
   *
   * @param c the card to be placed
   * @param color the owner of the given card
   * @throws IllegalArgumentException if card or color is null
   * @throws IllegalStateException if cell already contains a card
   */
  public void placeCard(Card c, PlayerColor color) {

    validateCardPlacement(c, color);

    this.contents = CellContents.CARD;
    this.owner = color;
    this.card = c;
    this.pawnCount = 0;

  }

  //validates that the card placement is valid/legal
  //helper method for placeCard()
  private void validateCardPlacement(Card c, PlayerColor color) {
    if (c == null || color == null) {
      throw new IllegalArgumentException("Card and color may not be null.");
    }
    if (contents == CellContents.CARD) {
      throw new IllegalStateException("Cell already contains a card.");
    }
  }

  /**
   * Applies an influence from a card to this cell.
   *  - If empty: adds a pawn owned by the player using influence card
   *  - If has pawns of same color: adds a pawn (max of 3)
   *  - If has opponent's pawns: changes ownership (count remains same)
   *  - If has a card: no effect
   * Package-private: Only called by InfluenceApplicator when processing
   * card placements. Not exposed in public model interface.
   *
   * @param color the player using an influence card
   */
  void applyInfluence(PlayerColor color) {
    if (contents == CellContents.CARD) {
      return;
    } else if (contents == CellContents.EMPTY) {
      placePawns(1, color);
    } else if (contents == CellContents.PAWNS) {
      applyInfluenceToPawns(color);
    }
  }

  //applies an influence to a cell containing pawns
  //helper method for applyInfluence()
  private void applyInfluenceToPawns(PlayerColor color) {
    if (owner == color) {
      pawnCount = Math.min(pawnCount + 1, GameConsts.MAX_PAWNS);
    } else {
      owner = color;
    }
  }

  /**
   * Checks whether or not the given cell is empty.
   *
   * @return true, if the cell has no contents. Otherwise, false
   */
  public boolean isEmpty() {
    return contents == CellContents.EMPTY;
  }

  /**
   * Checks whether or not the given cell contains pawns.
   * Package-private: Used by Board and other model components for internal
   * state checking. Public interface uses SanguineModel.hasPawns(row, col).
   *
   * @return true, if the cell contains pawns. Otherwise, false
   */
  boolean hasPawns() {
    return contents == CellContents.PAWNS;
  }

  /**
   * Checks if there is a card in the cell.
   *
   * @return true, if the cell contains a card. Otherwise, false
   */
  public boolean hasCard() {
    return contents == CellContents.CARD;
  }

  /**
   * Gets the number of pawns in this cell.
   * Package-private: Used by Board and InfluenceApplicator for game logic.
   * Public interface exposes this via SanguineModel.getPawnCount(row, col).
   *
   * @return the pawn count (0, 1, 2, 3)
   */
  int getPawnCount() {
    return pawnCount;
  }

  /**
   * Gets the owner of this cell.
   * Package-private: Used by Board for scoring calculations and game logic.
   * Public interface exposes this via SanguineModel.getCellOwner(row, col).
   *
   * @return the owner's color, or null if the cell is empty
   */
  PlayerColor getOwner() {
    return owner;
  }

  /**
   * Gets the card in this cell.
   * Package-private: Used by Board and ScoreCalculator for game logic.
   * Public interface exposes this via SanguineModel.getCardAt(row, col).
   *
   * @return the card, or null if the cell doesn't contain a card
   */
  Card getCard() {
    return card;
  }
}
