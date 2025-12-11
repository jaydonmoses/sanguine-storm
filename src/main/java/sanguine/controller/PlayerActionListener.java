package sanguine.controller;

/**
 * Listener interface for player actions in the Sanguine game.
 * Controllers implement this interface to respond to player choices
 * (whether from human GUI interaction or machine strategy computation).
 * 
 * <p>Design Rationale: This interface allows both human players (via view) 
 * and machine players (via strategy) to publish the same types of actions,
 * which the controller can then validate and forward to the model.</p>
 * 
 * <p>The controller subscribes to these events from both the view and the 
 * player implementation it controls, creating a unified action pathway.</p>
 */
// Player Actions Interface: This interface defines how subscribers (controllers) react to player actions.
// It includes methods for card selection, cell selection, move confirmation (onMoveConfirmed), and passing (onPassRequested).
// Both human (via view) and AI players (via strategy) publish these same events to the controller.
public interface PlayerActionListener {

  /**
   * Called when a player (human or machine) selects a card from their hand.
   * This represents an intention but not yet a committed move.
   *
   * @param handIndex the index of the card in the current player's hand (0-indexed)
   */
  void onCardSelected(int handIndex);

  /**
   * Called when a player (human or machine) selects a cell on the board.
   * This represents an intention but not yet a committed move.
   *
   * @param row the row of the selected cell (0-indexed)
   * @param col the column of the selected cell (0-indexed)
   */
  void onCellSelected(int row, int col);

  /**
   * Called when a player (human or machine) confirms their move.
   * The controller should validate that both a card and cell have been selected,
   * then execute the move on the model.
   */
  void onMoveConfirmed();

  /**
   * Called when a player (human or machine) chooses to pass their turn.
   * The controller should clear any pending selections and execute the pass.
   */
  void onPassRequested();

}
