package sanguine.model;

/**
 * Validates the placement moves of cards.
 * Checks ownership, contents of cell, as well as requirements of pawns.
 */
public class PlacementValidator {

  /**
   * Checks whether or not a card can be placed at the given position,
   * by the given player.
   * Package-private to allow SanguineModel to validate card placement moves.
   *
   * <p>Conditions:
   *  - The position is valid.
   *  - The cell is owned by that player.
   *  - The cell contains pawns.
   *  - The cell has enough pawns to pay for the card's cost.
   *
   * @param board the game board
   * @param position the position to check
   * @param player the player placing the card
   * @param card the card to place
   * @return true, if the placement is valid/legal. Otherwise, false
   */
  boolean canPlace(Board board, BoardPosition position, Player player, Card card) {
    if (!board.isInBounds(position)) {
      return false;
    }

    Cell cell = board.getCellAt(position);
    return canPlaceAtCell(cell, player, card);
  }

  //checks whether or not a card can be placed at a given cell
  private boolean canPlaceAtCell(Cell cell, Player player, Card card) {
    return isOwnedByPlayer(cell, player)
        && cellHasPawns(cell)
        && hasEnoughPawns(cell, card);
  }

  //checks whether or not a cell is owned by the given player
  //helper method for canPlaceAtCell()
  private boolean isOwnedByPlayer(Cell cell, Player player) {
    return cell.getOwner() == player.getColor();
  }

  //checks whether or not a cell contains pawns
  //helper method for canPlaceAtCell()
  private boolean cellHasPawns(Cell cell) {
    return cell.hasPawns();
  }

  //checks whether or not a cell has enough pawns to cover the cost of the given card
  private boolean hasEnoughPawns(Cell cell, Card card) {
    return cell.getPawnCount() >= card.getCost();
  }

}
