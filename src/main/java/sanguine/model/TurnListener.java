package sanguine.model;

/**
 * Listener interface for turn-related events from the model.
 * Controllers implement this interface to be notified when the active player changes.
 * 
 * <p>Design Rationale: This interface separates turn notifications from generic
 * state change notifications. While ModelListener.stateChanged() notifies about
 * any model change, TurnListener.onTurnChanged() specifically signals when
 * a different player becomes active.</p>
 * 
 * <p>This allows controllers to enforce turn-based rules: only the active player's
 * controller should allow input, while the waiting player's controller should
 * block actions.</p>
 * 
 * <p>The model notifies all registered listeners when the turn changes, typically
 * after a card is placed or a pass occurs.</p>
 */
// Model Status Listener Interface: This interface allows controllers to listen for turn changes.
// The model also has ModelListener for general state changes, but TurnListener specifically
// notifies about player turn switches, which is crucial for turn-based gameplay coordination.
public interface TurnListener {

  /**
   * Called when the active player changes in the game.
   * Controllers should use this to enable/disable their player's ability to act.
   *
   * @param newPlayer the player whose turn it now is
   * @param isGameOver true if the game has ended, false if play continues
   */
  void onTurnChanged(PlayerColor newPlayer, boolean isGameOver);

}
