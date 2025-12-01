package sanguine.controller;

import sanguine.model.SanguineModel;
import sanguine.view.Features;
import sanguine.view.IView;

/**
 * A controller that prints all actions for debugging purposes.
 */
public class StubController implements Features {

  private final SanguineModel model;
  private final IView view;

  /**
   * Constructs a stub controller for debugging.
   *
   * @param model the game model
   * @param view the game view
   */
  public StubController(SanguineModel model, IView view) {
    this.model = model;
    this.view = view;

    System.out.println("Created view.");

    view.addFeatures(this);
    System.out.println("Features added to view.");
  }

  @Override
  public void placeCard(int row, int col, int handIndex) {
    System.out.println("placeCard called.");
    System.out.println("row: " + row + " col: " + col + " handIndex: " + handIndex);

    try {
      System.out.println("Trying model.placeCard()");
      model.placeCard(row, col, handIndex);
      System.out.println("Successfully placed card.");
    } catch (IllegalStateException ex) {
      System.out.println("failed, ISE: " + ex.getMessage());
    } catch (IllegalArgumentException ex) {
      System.out.println("failed, IAE: " + ex.getMessage());
    }

  }

  @Override
  public void pass() {
    System.out.println("pass called.");

    try {
      System.out.println("Trying model.pass()");
      model.pass();
      System.out.println("Successfully passed.");
    } catch (IllegalStateException ex) {
      System.out.println("failed, ISE: " + ex.getMessage());
    }

  }

  @Override
  public void newGame() {
    System.out.println("newGame called.");
  }

  @Override
  public void exitGame() {
    System.out.println("exitGame called.");
    System.exit(0);
  }

}
