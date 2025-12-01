package sanguine.view;

/**
 * Manages the current selection state for the Sanguine game GUI.
 * Tracks which card in the hand and which cell on the board are currently selected.
 * Uses -1 to indicate no selection for any component.
 * 
 * <p>This class separates selection state management from the view components,
 * making it easier to coordinate selections across multiple UI panels and
 * to implement features like click-to-select and click-to-deselect.</p>
 */
public class SelectionModel {

  private int selectedHandIndex = -1;
  private int selectedRow = -1;
  private int selectedCol = -1;

  /**
   * Selects a card at the given index in the current player's hand.
   * Deselects any previously selected card.
   *
   * @param index the index of the card to select (0-indexed)
   */
  public void selectCard(int index) {

    if (this.selectedHandIndex == index) {
      this.selectedHandIndex = -1;
    } else {
      this.selectedHandIndex = index;
    }

  }

  /**
   * Selects a cell at the given board coordinates.
   * Deselects any previously selected cell.
   *
   * @param row the row coordinate of the cell (0-indexed)
   * @param col the column coordinate of the cell (0-indexed)
   */
  public void selectCell(int row, int col) {

    if (this.selectedRow == row && this.selectedCol == col) {
      this.selectedRow = -1;
      this.selectedCol = -1;
    } else {
      this.selectedRow = row;
      this.selectedCol = col;
    }

  }

  /**
   * Clears all selections (card and cell).
   * Sets all selection indices to -1 (indicating no selection).
   */
  public void clearSelection() {
    this.selectedHandIndex = -1;
    this.selectedRow = -1;
    this.selectedCol = -1;
  }

  /**
   * Checks if both a card and a cell are currently selected.
   * Required for completing a card placement action.
   *
   * @return true if both card and cell are selected, false otherwise
   */
  public boolean hasCompleteSelection() {
    return selectedHandIndex >= 0 && selectedRow >= 0 && selectedCol >= 0;
  }

  /**
   * Gets the index of the currently selected card in the hand.
   *
   * @return the selected card index, or -1 if no card is selected
   */
  public int getSelectedHandIndex() {
    return selectedHandIndex;
  }

  /**
   * Gets the row coordinate of the currently selected cell.
   *
   * @return the selected row, or -1 if no cell is selected
   */
  public int getSelectedRow() {
    return selectedRow;
  }

  /**
   * Gets the column coordinate of the currently selected cell.
   *
   * @return the selected column, or -1 if no cell is selected
   */
  public int getSelectedCol() {
    return selectedCol;
  }

  /**
   * Checks if a specific card index is currently selected.
   *
   * @param index the card index to check
   * @return true if the given index matches the selected card, false otherwise
   */
  public boolean isCardSelected(int index) {
    return selectedHandIndex == index;
  }

  /**
   * Checks if a specific cell is currently selected.
   *
   * @param row the row coordinate to check
   * @param col the column coordinate to check
   * @return true if the given coordinates match the selected cell, false otherwise
   */
  public boolean isCellSelected(int row, int col) {
    return selectedRow == row && selectedCol == col;
  }

}
