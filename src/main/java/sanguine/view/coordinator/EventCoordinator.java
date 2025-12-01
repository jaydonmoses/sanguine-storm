package sanguine.view.coordinator;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import javax.swing.JPanel;
import sanguine.model.PlayerColor;
import sanguine.model.ReadonlySanguineModel;
import sanguine.view.Features;
import sanguine.view.SelectionModel;
import sanguine.view.component.BoardPanel;
import sanguine.view.theme.SanguineTheme;

/**
 * Coordinates events between individual UI components.
 * Handles both ActionEvents (buttons) and MouseEvents (clicks on cards/cells).
 * Translates low-level GUI events into high-level feature requests.
 */
public class EventCoordinator implements ActionListener, MouseListener {

  private final SelectionModel selections;
  private final ReadonlySanguineModel model;
  private Features features;
  private final Runnable refreshCallback;
  private ActionListener externalListener;

  /**
   * Creates a new EventCoordinator for managing UI events.
   *
   * @param selections the selection state manager
   * @param model the read-only model for accessing game state
   * @param features the high-level feature handler (controller)
   * @param refreshCallback callback to refresh the view after changes
   */
  public EventCoordinator(
      SelectionModel selections,
      ReadonlySanguineModel model,
      Features features,
      Runnable refreshCallback) {

    this.selections = selections;
    this.model = model;
    this.features = features;
    this.refreshCallback = refreshCallback;

  }

  /**
   * Sets an external action listener for delegating events.
   *
   * @param listener the external action listener
   */
  public void setActionListener(ActionListener listener) {
    this.externalListener = listener;
  }

  /**
   * Sets the features interface for handling user actions.
   *
   * @param features the features interface
   */
  public void setFeatures(Features features) {
    this.features = features;
  }

  @Override
  public void actionPerformed(ActionEvent e) {

    if (externalListener != null) {
      externalListener.actionPerformed(e);
      return;
    }

    if (features == null) {
      return;
    }

    String command = e.getActionCommand();

    switch (command) {
      case "Pass":
        features.pass();
        break;
      case "Place Card":
        if (selections.hasCompleteSelection()) {
          features.placeCard(
              selections.getSelectedRow(),
              selections.getSelectedCol(),
              selections.getSelectedHandIndex()
          );
        }

        break;
      default:
        System.out.println("Command, " + command + ", not supported.");
        break;
    }
  }

  @Override
  public void mouseClicked(MouseEvent e) {

    Object source = e.getSource();

    if (source instanceof JPanel) {
      JPanel panel = (JPanel) source;

      Integer cardIdx = (Integer) panel.getClientProperty("cardIdx");
      if (cardIdx != null) {
        selections.selectCard(cardIdx);
        PlayerColor currentPlayer = model.getCurrentPlayer();
        System.out.println("Card selected. Index: " + cardIdx 
            + ", Player: " + currentPlayer);
        refreshCallback.run();
        return;
      }
    }

    if (source instanceof BoardPanel) {
      int col = e.getX() / SanguineTheme.CELL_SIZE;
      int row = e.getY() / SanguineTheme.CELL_SIZE;
      selections.selectCell(row, col);
      System.out.println("Cell selected. Row: " + row + ", Col: " + col);
      refreshCallback.run();
    }

  }

  @Override
  public void mousePressed(MouseEvent e) {}

  @Override
  public void mouseReleased(MouseEvent e) {}

  @Override
  public void mouseEntered(MouseEvent e) {}

  @Override
  public void mouseExited(MouseEvent e) {}

}
