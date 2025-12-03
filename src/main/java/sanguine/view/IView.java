package sanguine.view;

import java.awt.event.ActionListener;
import sanguine.model.ModelListener;

/**
 * The view interface.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public interface IView extends ModelListener {

  /**
   * Makes the view visible to the user.
   * Should be called after all initialization is complete.
   */
  void makeVisible();

  /**
   * Sets the listener for any actions.
   */
  void setListener(ActionListener actionEvent);

  /**
   * Adds a feature handler for high-level user interactions.
   * The Features interface defines application-specific events (place card, pass)
   * rather than low-level GUI events (button clicks).
   *
   * @param features the feature handler (typically the controller)
   */
  void addFeatures(Features features);

  /**
   * Displays this view.
   */
  void display();

  /**
   * Signals to the view to draw itself in its current state.
   * Refreshes the view to reflect current model state.
   * Called automatically when model changes (via ModelListener.onModelChanged())
   * or manually when view components need updating.
   */
  void refresh();

  /**
   * Shows an error message to the user.
   * Implementation should use appropriate GUI dialog for the view type.
   *
   * @param error the error message to display
   */
  void showErrorMessage(String error);

  /**
   * Sets the title of the view window.
   *
   * @param title the new title for the window
   */
  void setTitle(String title);
}
