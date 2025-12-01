package sanguine.model;

import java.util.List;

/**
 * Interface representing a player in the Sanguine game.
 * A player manages their deck of cards and hand, and can draw and play cards.
 * 
 * <p>Design Rationale: This interface exists to support potential future
 * player implementations (e.g., AI players with different strategies,
 * remote network players, or players with special abilities). By programming
 * to this interface, the model can work with any player implementation
 * without knowing specific details. Currently, only one concrete implementation
 * exists (Player), but the interface provides flexibility for extension.</p>
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public interface IPlayer {
  
  /**
   * Draws a card from the top of the deck (if possible). Adds card to hand.
   *
   * @return true, if a card was drawn. Otherwise, false, if deck was empty
   */
  boolean drawCard();
  
  /**
   * Removes and returns a card from the hand, at the given index.
   *
   * @param handIdx the index of the card to play
   * @return the card that was played
   * @throws IllegalArgumentException if index is invalid
   */
  Card playCard(int handIdx);
  
  /**
   * Checks whether or not a hand index is valid.
   *
   * @param handIdx the index to check
   * @return true, if the index is valid. Otherwise, false
   */
  boolean isValidHandIndex(int handIdx);
  
  /**
   * Gets the card at the given hand index; doesn't remove card.
   *
   * @param handIdx the index in the hand
   * @return the card at the given index
   * @throws IllegalArgumentException if the index is invalid
   */
  Card getCardFromHand(int handIdx);
  
  /**
   * Gets the player's color.
   *
   * @return the player's color
   */
  PlayerColor getColor();
  
  /**
   * Gets a copy of the player's current hand.
   *
   * @return list of cards in the player's hand
   */
  List<Card> getHand();
  
  /**
   * Gets the number of cards that remain in the deck.
   *
   * @return the deck size
   */
  int getDeckSize();
  
  /**
   * Gets the number of cards in the player's hand.
   *
   * @return the size of the player's hand
   */
  int getHandSize();
}
