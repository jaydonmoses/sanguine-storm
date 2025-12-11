package sanguine.player;

import java.util.ArrayList;
import java.util.List;
import sanguine.controller.PlayerActionListener;
import sanguine.model.PlayerColor;
import sanguine.model.ReadonlySanguineModel;

/**
 * Represents a human player in the Sanguine game.
 * Human players make decisions through GUI interaction, so this implementation
 * primarily serves as a placeholder that can hold listeners.
 * 
 * <p>Design Rationale: While human players don't actively publish events
 * (the view publishes them instead), this class maintains the Player interface
 * contract. Controllers can register themselves as listeners uniformly across
 * both human and machine players.</p>
 * 
 * <p>The human player's actual actions come from the view's event coordinator,
 * not from this class directly.</p>
 */
// Human Player Class: This class implements the human player who interacts via GUI.
// Unlike MachinePlayer, HumanPlayer doesn't publish events itself - the view's Features interface
// publishes actions directly to the controller. This class exists to maintain uniform Player interface.
public class HumanPlayer implements Player {

  private final PlayerColor color;
  private final ReadonlySanguineModel model;
  private final List<PlayerActionListener> listeners;

  /**
   * Constructs a human player with the given color.
   *
   * @param color the player's color (RED or BLUE)
   * @param model the read-only model for observing game state
   */
  public HumanPlayer(PlayerColor color, ReadonlySanguineModel model) {
    if (color == null) {
      throw new IllegalArgumentException("Player color cannot be null");
    }
    if (model == null) {
      throw new IllegalArgumentException("Model cannot be null");
    }

    this.color = color;
    this.model = model;
    this.listeners = new ArrayList<>();
  }

  @Override
  public PlayerColor getColor() {
    return color;
  }

  @Override
  public void addActionListener(PlayerActionListener listener) {
    if (listener != null && !listeners.contains(listener)) {
      listeners.add(listener);
    }
  }

  @Override
  public void removeActionListener(PlayerActionListener listener) {
    listeners.remove(listener);
  }

  @Override
  public void notifyTurn() {
    // Human players wait for GUI input, so this method does nothing.
    // The view's event coordinator will publish actions on behalf of the human player.
  }

}
