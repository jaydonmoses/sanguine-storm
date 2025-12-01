package sanguine.model;

/**
 * Handles the application of card influence to the Board.
 */
public class InfluenceApplicator {

  private final Board board;

  /**
   * Constructs a new applicator for the given board.
   * Package-private constructor to restrict creation to model package components.
   *
   * @param board the game board
   * @throws IllegalArgumentException if board is null
   */
  InfluenceApplicator(Board board) {
    if (board == null) {
      throw new IllegalArgumentException("Board may not be null.");
    }

    this.board = board;
  }

  /**
   * Applies a given card's influence to the board.
   * Influence is mirrored, horizontally, for the Blue player.
   * Package-private to allow SanguineModel to apply card influences during gameplay.
   *
   * @param card the card whose influence is being applied
   * @param position the position where the card was placed
   * @param playerColor the color of the player who placed the card
   */
  void applyInfluence(Card card, BoardPosition position, PlayerColor playerColor) {
    boolean[][] pattern = card.getInfluenceGrid();

    for (int inflRow = 0; inflRow < GameConsts.INFLUENCE_GRID_SIZE; inflRow++) {
      for (int inflCol = 0; inflCol < GameConsts.INFLUENCE_GRID_SIZE; inflCol++) {
        if (pattern[inflRow][inflCol]) {
          applyInfluenceAtGridPosition(inflRow, inflCol, position, playerColor);
        }
      }
    }
  }

  //applies influence at a given position on the influence grid
  //helper method for applyInfluence()
  private void applyInfluenceAtGridPosition(
      int gridRow, int gridCol,
      BoardPosition placedPosition,
      PlayerColor playerColor) {
    BoardPosition targetPosition
        = calculateTargetPosition(gridRow, gridCol, placedPosition, playerColor);

    if (board.isInBounds(targetPosition)) {
      Cell cell = board.getCellAt(targetPosition);
      cell.applyInfluence(playerColor);
    }

  }

  //calculates target board position for the application of influence
  //helper method for applyInfluenceAtGridPosition()
  private BoardPosition calculateTargetPosition(
      int gridRow, int gridCol,
      BoardPosition placedPosition,
      PlayerColor playerColor) {

    int rowOffset = calculateRowOffset(gridRow);
    int colOffset = calculateColOffset(gridCol, playerColor);

    return placedPosition.withOffset(rowOffset, colOffset);

  }

  //calculates row offset from influence grid position
  //helper method for calculateTargetPosition()
  private int calculateRowOffset(int gridRow) {
    return gridRow - GameConsts.INFLUENCE_CENTER;
  }

  //calculates column offset; mirrors for Blue player
  //helper method for calculateTargetPosition()
  private int calculateColOffset(int gridCol, PlayerColor playerColor) {
    int offset = gridCol - GameConsts.INFLUENCE_CENTER;
    if (playerColor == PlayerColor.BLUE) {
      offset = -offset;
    }
    return offset;
  }

}
