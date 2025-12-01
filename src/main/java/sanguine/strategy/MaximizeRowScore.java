package sanguine.strategy;

import java.util.List;
import sanguine.model.Card;
import sanguine.model.PlayerColor;
import sanguine.model.SanguineModel;

/**
 * Strategy that attempts to maximize row scores by winning rows one at a time.
 * Examines rows from top to bottom. For each row where the current player's score
 * is less than or equal to the opponent's, tries to find a card placement that would
 * give the current player a higher row score.
 * 
 * <p>If no such move exists after checking all rows, the strategy passes.</p>
 */
public class MaximizeRowScore implements PlayerStrategy {

  @Override
  public Action decideAction(SanguineModel model) {
    PlayerColor currentPlayer = model.getCurrentPlayer();
    PlayerColor opponent = getOpponent(currentPlayer);
    List<Card> hand = model.getCurrentPlayerHand();

    for (int row = 0; row < model.getNumRows(); row++) {
      int currentScore = model.getRowScore(row, currentPlayer);
      int opponentScore = model.getRowScore(row, opponent);

      if (currentScore <= opponentScore) {
        Action action = findWinningMoveForRow(model, row, hand, 
            currentPlayer, opponentScore);
        if (action != null) {
          return action;
        }
      }
    }

    return new Action();
  }

  //finds a move that would win the specified row for the current player
  //helper method for decideAction()
  private Action findWinningMoveForRow(SanguineModel model, int row, 
      List<Card> hand, PlayerColor currentPlayer, int opponentScore) {

    for (int col = 0; col < model.getNumCols(); col++) {
      for (int handIndex = 0; handIndex < hand.size(); handIndex++) {
        if (model.canPlaceCard(row, col, handIndex)) {
          Card card = hand.get(handIndex);
          int potentialScore = calculatePotentialRowScore(
              model, row, currentPlayer, card);

          if (potentialScore > opponentScore) {
            return new Action(row, col, handIndex);
          }
        }
      }
    }
    return null;
  }

  //calculates what the row score would be after placing a card
  //helper method for findWinningMoveForRow()
  private int calculatePotentialRowScore(SanguineModel model, int row, 
      PlayerColor player, Card cardToPlace) {

    int currentScore = model.getRowScore(row, player);
    return currentScore + cardToPlace.getValue();
  }

  //gets the opponent's color
  //helper method for decideAction()
  private PlayerColor getOpponent(PlayerColor player) {
    return player == PlayerColor.RED ? PlayerColor.BLUE : PlayerColor.RED;
  }
}
