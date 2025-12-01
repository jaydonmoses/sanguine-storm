package sanguine.view.component;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseListener;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import sanguine.model.Card;
import sanguine.model.PlayerColor;
import sanguine.model.ReadonlySanguineModel;
import sanguine.view.SelectionModel;
import sanguine.view.renderer.CardRenderer;
import sanguine.view.theme.SanguineTheme;

/**
 * Displays the current player's hand of cards.
 * Creates individual card panels for each card with click handlers for selection.
 * Updates automatically when the model changes or when explicitly refreshed.
 */
public class HandPanel extends JPanel {

  private final ReadonlySanguineModel model;
  private final SelectionModel selections;
  private final CardRenderer renderer;
  private final MouseListener clickHandler;

  /**
   * Creates a new HandPanel for displaying the current player's cards.
   *
   * @param model the read-only model to observe game state
   * @param selections the selection state manager for tracking selected cards
   * @param renderer the card rendering component for visual display
   * @param clickHandler the mouse event handler for card selection
   */
  public HandPanel(
      ReadonlySanguineModel model,
      SelectionModel selections,
      CardRenderer renderer,
      MouseListener clickHandler) {

    this.model = model;
    this.selections = selections;
    this.renderer = renderer;
    this.clickHandler = clickHandler;

    setLayout(new FlowLayout());
    setBorder(BorderFactory.createTitledBorder("Your Hand"));
    updateHand();

  }

  /**
   * Updates the hand display to reflect the current player's cards.
   * Removes all existing card panels and creates new ones for the current hand.
   * Should be called when the model state changes or after a turn.
   */
  public void updateHand() {

    removeAll();

    List<Card> hand = model.getCurrentPlayerHand();
    PlayerColor player = model.getCurrentPlayer();

    for (int cardIdx = 0; cardIdx < hand.size(); cardIdx++) {
      add(createCardComponent(hand.get(cardIdx), player, cardIdx));
    }

    revalidate();
    repaint();

  }

  //helper method for updateHand()
  private JComponent createCardComponent(Card card, PlayerColor owner, int cardIdx) {
    JPanel cardPanel = new CardPanel(card, owner, cardIdx);
    cardPanel.addMouseListener(clickHandler);
    return cardPanel;
  }

  private class CardPanel extends JPanel {

    private final Card card;
    private final PlayerColor owner;
    private final int cardIdx;

    CardPanel(Card card, PlayerColor owner, int cardIdx) {
      this.card = card;
      this.owner = owner;
      this.cardIdx = cardIdx;

      setPreferredSize(new Dimension(SanguineTheme.CARD_WIDTH, SanguineTheme.CARD_HEIGHT));

      putClientProperty("cardIdx", cardIdx);

    }

    @Override
    protected void paintComponent(Graphics g) {
      super.paintComponent(g);

      boolean isSelected = selections.isCardSelected(cardIdx);
      renderer.renderCard(
          (Graphics2D) g, card, owner,
          0, 0, getWidth(), getHeight(),
          isSelected);

    }
  }

}
