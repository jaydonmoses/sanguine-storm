package sanguine.player;

import java.util.ArrayList;
import java.util.List;
import sanguine.controller.PlayerActionListener;
import sanguine.model.PlayerColor;
import sanguine.model.SanguineModel;
import sanguine.strategy.Action;
import sanguine.strategy.PlayerStrategy;

/**
 * Represents a machine (AI) player in the Sanguine game.
 * Machine players use a strategy to compute their next move and then
 * publish that move as player action events.
 * 
 * <p>Design Rationale: By publishing the same events as human players
 * (card selected, cell selected, move confirmed, or pass requested),
 * machine players can be controlled by the same controller implementation.
 * The controller doesn't need to know whether it's controlling a human or AI.</p>
 * 
 * <p>When notified of their turn, machine players immediately compute their
 * next action using their strategy and publish the appropriate events.</p>
 */
// Machine Player Class: This class implements the AI player using strategies (BasicAI, MaximizeRowScore, etc.).
// When notifyTurn() is called, it computes an action via strategy.computeAction(), then publishes
// onCardSelected, onCellSelected, onMoveConfirmed (or onPassRequested) to all registered listeners.
public class MachinePlayer implements Player {

  private final PlayerColor color;
  private final SanguineModel model;
  private final PlayerStrategy strategy;
  private final List<PlayerActionListener> listeners;

  /**
   * Constructs a machine player with the given color and strategy.
   *
   * @param color the player's color (RED or BLUE)
   * @param model the model for computing strategy decisions
   * @param strategy the strategy used to decide actions
   */
  public MachinePlayer(PlayerColor color, SanguineModel model, PlayerStrategy strategy) {
    if (color == null) {
      throw new IllegalArgumentException("Player color cannot be null");
    }
    if (model == null) {
      throw new IllegalArgumentException("Model cannot be null");
    }
    if (strategy == null) {
      throw new IllegalArgumentException("Strategy cannot be null");
    }

    this.color = color;
    this.model = model;
    this.strategy = strategy;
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

    javax.swing.SwingUtilities.invokeLater(() -> {
      // Machine player computes its action using strategy
      Action action = strategy.decideAction(model);

      // Publish the action to all listeners
      if (action.getActionType() == Action.ActionType.PLACE_CARD) {
        notifyCardSelected(action.getHandIndex());
        notifyCellSelected(action.getRow(), action.getCol());
        notifyMoveConfirmed();
      } else {
        notifyPassRequested();
      }
    });
  }

  // Helper method to notify listeners of card selection
  private void notifyCardSelected(int handIndex) {
    List<PlayerActionListener> listenersCopy = new ArrayList<>(listeners);
    for (PlayerActionListener listener : listenersCopy) {
      listener.onCardSelected(handIndex);
    }
  }

  // Helper method to notify listeners of cell selection
  private void notifyCellSelected(int row, int col) {
    List<PlayerActionListener> listenersCopy = new ArrayList<>(listeners);
    for (PlayerActionListener listener : listenersCopy) {
      listener.onCellSelected(row, col);
    }
  }

  // Helper method to notify listeners of move confirmation
  private void notifyMoveConfirmed() {
    List<PlayerActionListener> listenersCopy = new ArrayList<>(listeners);
    for (PlayerActionListener listener : listenersCopy) {
      listener.onMoveConfirmed();
    }
  }

  // Helper method to notify listeners of pass request
  private void notifyPassRequested() {
    List<PlayerActionListener> listenersCopy = new ArrayList<>(listeners);
    for (PlayerActionListener listener : listenersCopy) {
      listener.onPassRequested();
    }
  }

}
