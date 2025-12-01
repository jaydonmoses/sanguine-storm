package sanguine.strategy;


import java.util.List;
import sanguine.model.Card;
import sanguine.model.SanguineModel;

/**
 * Represents a very basic AI strategy for Sanguine.
 * A fill-first strategy.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public class BasicAI implements PlayerStrategy {

  @Override
  public Action decideAction(SanguineModel model) {

    List<Card> hand = model.getCurrentPlayerHand();

    for (int row = 0; row < model.getNumRows(); row++) {
      for (int col = 0; col < model.getNumCols(); col++) {
        for (int handIndex = 0; handIndex < hand.size(); handIndex++) {
          if (model.canPlaceCard(row, col, handIndex)) {
            return new Action(row, col, handIndex);
          }
        }
      }
    }
    return new Action();
  }

}
