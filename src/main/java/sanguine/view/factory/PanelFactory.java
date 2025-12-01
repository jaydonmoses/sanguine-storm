package sanguine.view.factory;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import java.awt.event.MouseListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import sanguine.model.PlayerColor;
import sanguine.model.ReadonlySanguineModel;
import sanguine.view.SelectionModel;
import sanguine.view.component.BoardPanel;
import sanguine.view.component.HandPanel;
import sanguine.view.renderer.CardRenderer;
import sanguine.view.renderer.CellRenderer;
import sanguine.view.theme.SanguineTheme;

/**
 * Factory class for creating and configuring UI panels.
 * Centralizes panel creation logic to promote consistency and reusability.
 * All panels are configured with appropriate models, renderers, and event handlers.
 */
public class PanelFactory {

  private final ReadonlySanguineModel model;
  private final SelectionModel selections;
  private final CardRenderer cardRenderer;
  private final CellRenderer cellRenderer;

  /**
   * Creates a new PanelFactory with the required dependencies.
   *
   * @param model the read-only model for observing game state
   * @param selections the selection state manager
   * @param cardRenderer the renderer for drawing cards
   * @param cellRenderer the renderer for drawing board cells
   */
  public PanelFactory(
      ReadonlySanguineModel model,
      SelectionModel selections,
      CardRenderer cardRenderer,
      CellRenderer cellRenderer) {

    this.model = model;
    this.selections = selections;
    this.cardRenderer = cardRenderer;
    this.cellRenderer = cellRenderer;

  }

  /**
   * Creates the top panel displaying the current player status.
   *
   * @return the configured top panel
   */
  public JPanel createTopPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    JLabel playerLabel = new JLabel("", JLabel.CENTER);
    playerLabel.setFont(SanguineTheme.STATUS_FONT);
    updatePlayerLabel(playerLabel);

    panel.add(playerLabel, BorderLayout.CENTER);
    return panel;
  }

  //helper method for createTopPanel()
  private void updatePlayerLabel(JLabel label) {
    PlayerColor current = model.getCurrentPlayer();
    if (current != null) {
      label.setText("Current Player: " + current);
      label.setForeground(SanguineTheme.getPlayerColor(current));
    } else {
      label.setText("Game not yet started.");
    }
  }

  /**
   * Creates the board panel for displaying the game board.
   *
   * @param cellClickHandler the mouse listener for cell clicks
   * @return the configured board panel
   */
  public JPanel createBoardPanel(MouseListener cellClickHandler) {
    return new BoardPanel(model, selections, cellRenderer, cellClickHandler);
  }

  /**
   * Creates the hand panel for displaying the current player's cards.
   *
   * @param cardClickHandler the mouse listener for card clicks
   * @return the configured hand panel
   */
  public JPanel createHandPanel(MouseListener cardClickHandler) {
    return new HandPanel(model, selections, cardRenderer, cardClickHandler);
  }

  /**
   * Creates the button panel with game control buttons.
   *
   * @param passListener the action listener for the pass button
   * @param placeCardListener the action listener for the place card button
   * @return the configured button panel
   */
  public JPanel createButtonPanel(
      ActionListener passListener,
      ActionListener placeCardListener) {

    JButton passButton = new JButton("Pass");
    passButton.setActionCommand("Pass");
    passButton.addActionListener(passListener);
    passButton.setFocusable(false);

    JButton placeCardButton = new JButton("Place Card");
    placeCardButton.setActionCommand("Place Card");
    placeCardButton.addActionListener(placeCardListener);
    placeCardButton.setFocusable(false);

    JPanel panel = new JPanel(new FlowLayout());

    panel.add(placeCardButton);
    panel.add(passButton);

    return panel;

  }

}
