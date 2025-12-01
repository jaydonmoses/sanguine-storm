package sanguine.strategy;

import java.util.Objects;

/**
 * Represents an action taken by a player.
 * Either places a card at a given position or passes turn.
 */
public class Action {

  /**
   * Represents the different types of actions available in the game.
   */
  public enum ActionType {
    PLACE_CARD,
    PASS
  }

  private final ActionType actionType;
  private final int row;
  private final int col;
  private final int handIndex;

  /**
   * Constructs a PLACE_CARD action, with given position and card.
   *
   * @param row the row to place card at
   * @param col the column to place card at
   * @param handIndex the index of the card in hand, to be placed
   */
  public Action(int row, int col, int handIndex) {
    if (row < 0) {
      throw new IllegalArgumentException("Row may not be negative.");
    }
    if (col < 0) {
      throw new IllegalArgumentException("Column may not be negative.");
    }
    if (handIndex < 0) {
      throw new IllegalArgumentException("Hand index may not be negative.");
    }

    this.actionType = ActionType.PLACE_CARD;
    this.row = row;
    this.col = col;
    this.handIndex = handIndex;
  }

  /**
   * Constructs a PASS action.
   */
  public Action() {
    this.actionType = ActionType.PASS;
    this.row = -1;
    this.col = -1;
    this.handIndex = -1;
  }

  /**
   * Gets the type of this action.
   *
   * @return the action type
   */
  public ActionType getActionType() {
    return actionType;
  }

  /**
   * Gets the row for PLACE_CARD action.
   *
   * @return the row, or -1 for PASS action
   */
  public int getRow() {
    return row;
  }

  /**
   * Gets the column for PLACE_CARD action.
   *
   * @return the column, or -1 for PASS action
   */
  public int getCol() {
    return col;
  }

  /**
   * Gets the hand index for PLACE_CARD action.
   *
   * @return the hand index, or -1 for PASS action
   */
  public int getHandIndex() {
    return handIndex;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }

    Action action = (Action) o;
    if (actionType != action.actionType) {
      return false;
    }
    if (actionType == ActionType.PASS) {
      return true;
    }

    return row == action.row
        && col == action.col
        && handIndex == action.handIndex;
  }

  @Override
  public int hashCode() {
    if (actionType == ActionType.PASS) {
      return Objects.hash(actionType);
    }

    return Objects.hash(actionType, row, col, handIndex);
  }

  @Override
  public String toString() {
    if (actionType == ActionType.PASS) {
      return "Action{PASS}";
    } else {
      return "Action{PLACE_CARD at ("
          + row + ", " + col + "), with card "
          + handIndex + "}";
    }
  }
}
