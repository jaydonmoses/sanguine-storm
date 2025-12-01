package sanguine.view.handler;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import sanguine.view.Features;
import sanguine.view.SelectionModel;

/**
 * Handles keyboard input for the Sanguine game.
 * Translates key presses into game actions (place card, pass, etc.).
 * Implements KeyListener to respond to user keyboard events.
 */
public class KeyboardHandler implements KeyListener {

  private final Features features;
  private final SelectionModel selections;
  private final Runnable refreshCallback;

  /**
   * Creates a new KeyboardHandler for processing keyboard input.
   *
   * @param features the high-level feature handler (controller)
   * @param selections the selection state manager
   * @param refreshCallback callback to refresh the view after changes
   */
  public KeyboardHandler(
      Features features,
      SelectionModel selections,
      Runnable refreshCallback) {

    this.features = features;
    this.selections = selections;
    this.refreshCallback = refreshCallback;

  }

  @Override
  public void keyTyped(KeyEvent e) {}

  @Override
  public void keyPressed(KeyEvent e) {

    if (features == null) {
      return;
    }

    switch (e.getKeyCode()) {
      case KeyEvent.VK_P:
        System.out.println("Key pressed: P - Action: Pass");
        features.pass();
        break;
      case KeyEvent.VK_SPACE:
      case KeyEvent.VK_ENTER:
        System.out.println("Key pressed: Enter/Space - Action: Confirm move");
        if (selections.hasCompleteSelection()) {
          features.placeCard(
              selections.getSelectedRow(),
              selections.getSelectedCol(),
              selections.getSelectedHandIndex()
          );
        }
        break;
      case KeyEvent.VK_ESCAPE:
        System.out.println("Key pressed: Escape - Action: Clear selection");
        selections.clearSelection();
        refreshCallback.run();
        break;
      default:
        break;
    }
  }

  @Override
  public void keyReleased(KeyEvent e) {}

}
