package sanguine.player;

import sanguine.controller.PlayerActionListener;
import sanguine.model.PlayerColor;

/**
 * Represents a player in the Sanguine game.
 * Players can be either human (waiting for GUI input) or machine (using strategies).
 * 
 * <p>Design Rationale: Both human and machine players publish player action events
 * that controllers subscribe to. This creates a unified interface where the controller
 * treats all players the same way, regardless of whether they're human or AI.</p>
 * 
 * <p>Human players never actually publish events (the view does that for them),
 * but machine players actively compute and publish their moves.</p>
 */
// User Player Interface: This interface is implemented by both MachinePlayer and HumanPlayer.
// It defines how players notify controllers of their actions through the PlayerActionListener pattern.
public interface Player {

  /**
   * Gets the color of this player (RED or BLUE).
   *
   * @return the player's color
   */
  PlayerColor getColor();

  /**
   * Adds a listener for this player's actions.
   * The listener will be notified when this player selects cards, cells, 
   * confirms moves, or requests to pass.
   *
   * @param listener the action listener to add
   */
  void addActionListener(PlayerActionListener listener);

  /**
   * Removes a listener for this player's actions.
   *
   * @param listener the action listener to remove
   */
  void removeActionListener(PlayerActionListener listener);

  /**
   * Notifies this player that it is their turn to act.
   * For human players, this may do nothing (waiting for GUI input).
   * For machine players, this triggers strategy computation and action publication.
   */
  void notifyTurn();

}
