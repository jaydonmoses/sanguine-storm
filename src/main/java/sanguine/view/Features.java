package sanguine.view;

/**
 * Represents high-level user actions in the Sanguine game.
 * This interface defines application-specific events rather than low-level
 * GUI events (e.g., "place card" instead of "button clicked").
 * 
 * <p>Design Rationale: By abstracting user intentions into high-level features,
 * the view can change its UI implementation (different buttons, keyboard shortcuts,
 * menu items) without affecting the controller. The controller implements this
 * interface and receives semantic events about what the user wants to do.</p>
 * 
 * <p>This follows the MVC Stage 5 pattern from the course materials, promoting
 * loose coupling between view and controller.</p>
 */
public interface Features {

  /**
   * User requests to place a card from their hand onto the board.
   * This is a request that may be validated and potentially rejected by the controller.
   *
   * @param row the board row where the card should be placed (0-indexed)
   * @param col the board column where the card should be placed (0-indexed)
   * @param handIndex the index of the card in the current player's hand (0-indexed)
   */
  void placeCard(int row, int col, int handIndex);

  /**
   * User requests to pass their turn without playing a card.
   * Two consecutive passes end the game.
   */
  void pass();

  /**
   * User requests to start a new game.
   * Implementation should handle cleanup of current game state.
   */
  void newGame();

  /**
   * User requests to exit the game application.
   * Implementation should handle cleanup and graceful shutdown.
   */
  void exitGame();

}
