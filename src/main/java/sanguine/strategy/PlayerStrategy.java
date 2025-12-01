package sanguine.strategy;

import sanguine.model.SanguineModel;

/**
 * Represents player strategies.
 */
public interface PlayerStrategy {

  /**
   * Decides what action to take, given the current state of game.
   *
   * @param model the current game state
   * @return the action to take
   */
  Action decideAction(SanguineModel model);
}
