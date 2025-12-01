package sanguine.strategy;

import java.util.List;
import sanguine.model.Card;
import sanguine.model.PlayerColor;
import sanguine.model.SanguineModel;

/**
 * Strategy. Tries to win rows by maximizing row-score.
 * It traverses rows from top to bottom, finding a move that
 * gives the current player a higher row-score than their opponent.
 */
public class MaximizeRowScoreStrat implements PlayerStrategy {

  @Override
  public Action decideAction(SanguineModel model) {
    PlayerColor currentPlayer = model.getCurrentPlayer();
    PlayerColor opponent = getOpponent(currentPlayer);

    for (int row = 0; row < model.getNumRows(); row++) {
      if (isWinningRow(model, row, currentPlayer, opponent)) {
        continue;
      }

      Action winningMove = findWinningMoveForRow(model, row, currentPlayer, opponent);
      if (winningMove != null) {
        return winningMove;
      }
    }

    return new Action();

  }

  //helper method for decideAction()
  private PlayerColor getOpponent(PlayerColor player) {
    return (player == PlayerColor.RED) ? PlayerColor.BLUE : PlayerColor.RED;
  }

  //helper method for decideAction()
  private boolean isWinningRow(
      SanguineModel model,
      int row,
      PlayerColor player, PlayerColor opponent) {

    int currScore = model.getRowScore(row, player);
    int oppScore = model.getRowScore(row, opponent);
    return currScore > oppScore;

  }

  //helper method for decideAction()
  private Action findWinningMoveForRow(
      SanguineModel model,
      int row,
      PlayerColor player, PlayerColor opponent) {

    int currScore = model.getRowScore(row, player);
    int oppScore = model.getRowScore(row, opponent);
    int scoreToWin = oppScore - currScore + 1;

    for (int col = 0; col < model.getNumCols(); col++) {
      if (!isValidCellForPlacement(model, row, col, player)) {
        continue;
      }

      Action move = findCardForCell(model, row, col, scoreToWin);
      if (move != null) {
        return move;
      }
    }

    return null;
  }

  //helper method for findWinningMoveForRow()
  private boolean isValidCellForPlacement(
      SanguineModel model,
      int row, int col,
      PlayerColor player) {

    return model.getCellOwner(row, col) == player && !model.hasCard(row, col);
  }

  //helper method for findWinningMoveForRow()
  private Action findCardForCell(
      SanguineModel model,
      int row, int col,
      int minScore) {

    List<Card> hand = model.getCurrentPlayerHand();

    for (int handIndex = 0; handIndex < hand.size(); handIndex++) {
      if (!model.canPlaceCard(row, col, handIndex)) {
        continue;
      }

      Card card = hand.get(handIndex);
      if (card.getValue() >= minScore) {
        return new Action(row, col, handIndex);
      }
    }

    return null;
  }

}
