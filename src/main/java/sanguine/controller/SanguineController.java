package sanguine.controller;

import javax.swing.JOptionPane;
import sanguine.model.PlayerColor;
import sanguine.model.SanguineModel;
import sanguine.model.TurnListener;
import sanguine.player.Player;
import sanguine.view.Features;
import sanguine.view.IView;

/**
 * Controller for the Sanguine game that manages one player.
 * Each player has their own dedicated controller that mediates between
 * the model, view, and player implementation.
 * 
 * <p>Design Rationale: In multi-player games with asynchronous input,
 * it makes sense for each player to have their own controller. This controller
 * subscribes to both player actions (from view or AI) and model events (turn changes).</p>
 * 
 * <p>Responsibilities:</p>
 * <ul>
 *   <li>Enforce turn-taking: only allow actions when it's this player's turn</li>
 *   <li>Validate selections: ensure card and cell are selected before confirming move</li>
 *   <li>Handle exceptions from model and display error messages</li>
 *   <li>Keep view updated even for machine players</li>
 *   <li>Display game-over messages with winner and score</li>
 * </ul>
 */
// Controller Class: This is the main controller for HW7. It implements Features (view callbacks),
// PlayerActionListener (reacts to player actions), and TurnListener (reacts to turn changes).
// Each player has their own controller instance for proper turn-based coordination.
public class SanguineController implements Features, PlayerActionListener, TurnListener {

  private final SanguineModel model;
  private final Player player;
  private final IView view;
  private final PlayerColor playerColor;

  // Track selections
  private Integer selectedHandIndex;
  private Integer selectedRow;
  private Integer selectedCol;

  // Track whether it's this player's turn
  private boolean isMyTurn;

  private boolean gameOverDisplayed = false;

  /**
   * Constructs a controller for a specific player.
   *
   * @param model the game model
   * @param player the player this controller manages
   * @param view the view for this player
   */
  public SanguineController(SanguineModel model, Player player, IView view) {
    if (model == null) {
      throw new IllegalArgumentException("Model cannot be null");
    }
    if (player == null) {
      throw new IllegalArgumentException("Player cannot be null");
    }
    if (view == null) {
      throw new IllegalArgumentException("View cannot be null");
    }

    this.model = model;
    this.player = player;
    this.view = view;
    this.playerColor = player.getColor();

    // Initialize selections as empty
    this.selectedHandIndex = null;
    this.selectedRow = null;
    this.selectedCol = null;
    this.isMyTurn = false;

    // Register as listener for player actions (from view or AI)
    player.addActionListener(this);

    // Register as listener for turn changes from model
    model.addTurnListener(this);

    // Register as features handler for the view
    view.addFeatures(this);
  }

  // ===== Features interface (from view) =====

  @Override
  public void placeCard(int row, int col, int handIndex) {
    if (!isMyTurn) {
      return; // Ignore if not this player's turn
    }

    // This is the high-level "place card" command from Features interface
    // We'll treat this as: select card, select cell, and confirm
    selectedHandIndex = handIndex;
    selectedRow = row;
    selectedCol = col;
    onMoveConfirmed();
  }

  @Override
  public void pass() {
    onPassRequested();
  }

  @Override
  public void newGame() {
    // Not implemented for this assignment
    view.showErrorMessage("New game functionality not yet implemented");
  }

  @Override
  public void exitGame() {
    System.exit(0);
  }

  // ===== PlayerActionListener interface (from player/view events) =====

  @Override
  public void onCardSelected(int handIndex) {
    if (!isMyTurn) {
      return; // Ignore if not this player's turn
    }

    selectedHandIndex = handIndex;
    view.refresh();
  }

  @Override
  public void onCellSelected(int row, int col) {
    if (!isMyTurn) {
      return; // Ignore if not this player's turn
    }

    selectedRow = row;
    selectedCol = col;
    view.refresh();
  }

  @Override
  public void onMoveConfirmed() {
    if (!isMyTurn) {
      return; // Ignore if not this player's turn
    }

    // Validate that both card and cell are selected
    if (selectedHandIndex == null || selectedRow == null || selectedCol == null) {
      view.showErrorMessage("Please select both a card and a cell before confirming.");
      return;
    }

    // Attempt to place the card
    try {
      model.placeCard(selectedRow, selectedCol, selectedHandIndex);
      
      // Clear selections after successful move
      clearSelections();
      view.refresh();

      // Check if game is over
      if (model.isGameOver()) {
        displayGameOver();
      }

    } catch (IllegalArgumentException e) {
      view.showErrorMessage("Invalid move: " + e.getMessage());
      clearSelections();
      view.refresh();
    } catch (IllegalStateException e) {
      view.showErrorMessage("Cannot place card: " + e.getMessage());
      clearSelections();
      view.refresh();
    }
  }

  @Override
  public void onPassRequested() {
    if (!isMyTurn) {
      return; // Ignore if not this player's turn
    }

    // Clear any pending selections before passing
    clearSelections();

    try {
      model.pass();
      view.refresh();

      // Check if game is over
      if (model.isGameOver()) {
        displayGameOver();
      }

    } catch (IllegalStateException e) {
      view.showErrorMessage("Cannot pass: " + e.getMessage());
      view.refresh();
    }
  }

  // ===== TurnListener interface (from model) =====

  @Override
  public void onTurnChanged(PlayerColor newPlayer, boolean isGameOver) {

    // Update whether it's this player's turn
    isMyTurn = (newPlayer == playerColor) && !isGameOver;

    // Update view title to show turn status
    updateViewTitle(isGameOver);

    // Update the view
    view.refresh();

    // If it's now this player's turn and game is not over, notify the player
    if (isMyTurn) {
      player.notifyTurn();
    }

    // If game is over, display results
    if (isGameOver) {
      displayGameOver();
    }
  }

  // ===== Helper methods =====

  /**
   * Updates the view's title to show player and turn status.
   *
   * @param isGameOver whether the game has ended
   */
  private void updateViewTitle(boolean isGameOver) {
    String title = "Sanguine Storm - " + playerColor + " Player";
    
    if (isGameOver) {
      title += " (Game Over)";
    } else if (isMyTurn) {
      title += " (Your Turn)";
    } else {
      title += " (Waiting)";
    }
    
    view.setTitle(title);
  }

  /**
   * Clears all pending selections.
   */
  private void clearSelections() {
    selectedHandIndex = null;
    selectedRow = null;
    selectedCol = null;
  }

  /**
   * Displays the game over message with winner and scores.
   */
  private void displayGameOver() {

    if (gameOverDisplayed) {
      return;
    }
    gameOverDisplayed = true;

    PlayerColor winner = model.getWinner();
    int redScore = model.getTotalScore(PlayerColor.RED);
    int blueScore = model.getTotalScore(PlayerColor.BLUE);

    StringBuilder message = new StringBuilder("Game Over!\n\n");
    message.append("Red Score: ").append(redScore).append("\n");
    message.append("Blue Score: ").append(blueScore).append("\n\n");

    if (winner == null) {
      message.append("It's a tie!");
    } else {
      message.append("Winner: ").append(winner);
    }

    JOptionPane.showMessageDialog(
        null,
        message.toString(),
        "Game Over",
        JOptionPane.INFORMATION_MESSAGE
    );
  }

}
