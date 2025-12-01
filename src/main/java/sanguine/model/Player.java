package sanguine.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a player in the game. Has a deck and a hand of cards.
 * Manages the drawing of cards from deck to hand, as well as playing
 * cards from a hand.
 */
public class Player implements IPlayer {
  private final PlayerColor color;
  private final List<Card> deck;
  private final List<Card> hand;

  /**
   * Constructs a new player with the given color and deck.
   * The deck gets copied, disallows modifications.
   *
   * @param color the player's color
   * @param deck the initial deck of cards
   * @throws IllegalArgumentException if either color or deck is null
   */
  public Player(PlayerColor color, List<Card> deck) {
    if (color == null) {
      throw new IllegalArgumentException("Color may not be null.");
    }
    if (deck == null) {
      throw new IllegalArgumentException("Deck may not be null.");
    }

    this.color = color;
    this.deck = new ArrayList<>(deck);
    this.hand = new ArrayList<>();

  }

  /**
   * Draws a card from the top of the deck (if possible). Adds card to hand.
   * Package-private: Only called by TurnManager during turn transitions.
   * Public interface doesn't expose direct card drawing to prevent cheating.
   *
   * @return true, if a card was drawn. Otherwise, false, if deck was empty
   */
  @Override
  public boolean drawCard() {
    if (deck.isEmpty()) {
      return false;
    }
    hand.add(deck.remove(0));
    return true;
  }

  /**
   * Removes and returns a card from the hand, at the given index.
   * Package-private: Only called by model when executing a valid move.
   * Public interface uses SanguineModel.placeCard() which validates first.
   *
   * @param handIdx the index of the card to play
   * @return the card that was played
   * @throws IllegalArgumentException if index is invalid
   */
  @Override
  public Card playCard(int handIdx) {
    validateHandIndex(handIdx);
    return hand.remove(handIdx);
  }

  //validates that hand index is within bounds
  //helper method for playCard()
  private void validateHandIndex(int handIdx) {
    if (handIdx < 0 || handIdx >= hand.size()) {
      throw new IllegalArgumentException(
          "The provided hand index is invalid."
              + "Size of hand: " + hand.size()
              + ". Got: " + handIdx + ".");
    }
  }

  /**
   * Deals the initial cards from the deck to hand.
   * Draws the given count of cards, or until the deck is empty.
   * Package-private: Only called by GameInitializer during game setup.
   * Not part of IPlayer interface as it's a one-time initialization.
   *
   * @param count the number of cards to deal
   */
  void dealInitialHand(int count) {
    if (count < 0) {
      throw new IllegalArgumentException("Count may not be negative.");
    }
    if (count > deck.size()) {
      throw new IllegalArgumentException("Count may not be greater than deck size.");
    }

    for (int cardIdx = 0; cardIdx < count; cardIdx++) {
      drawCard();
    }
  }

  /**
   * Checks whether or not a hand index is valid.
   * Package-private: Used by PlacementValidator for move validation.
   * Public interface uses SanguineModel.canPlaceCard() instead.
   *
   * @param handIdx the index to check
   * @return true, if the index is valid. Otherwise, false
   */
  @Override
  public boolean isValidHandIndex(int handIdx) {
    return handIdx >= 0 && handIdx < hand.size();
  }

  /**
   * Gets the card at the given hand index; doesn't remove card.
   * Package-private: Used by PlacementValidator to check card details.
   * Public interface accesses hand via SanguineModel.getCurrentPlayerHand().
   *
   * @param handIdx the index in the hand
   * @return the card at the given index
   * @throws IllegalArgumentException if the index is invalid
   */
  @Override
  public Card getCardFromHand(int handIdx) {
    validateHandIndex(handIdx);
    return hand.get(handIdx);
  }

  /**
   * Gets the player's color.
   * Package-private: Used by TurnManager and other model classes.
   * Public interface uses SanguineModel.getCurrentPlayer().
   *
   * @return the player's color
   */
  @Override
  public PlayerColor getColor() {
    return color;
  }

  /**
   * Gets a copy of the player's current hand.
   * Package-private: Used by model to expose hand via public interface.
   * Public interface uses SanguineModel.getCurrentPlayerHand().
   *
   * @return list of cards in the player's hand
   */
  @Override
  public List<Card> getHand() {
    return new ArrayList<>(hand);
  }

  /**
   * Gets the number of cards that remain in the deck.
   * Package-private: Used by model classes for game state tracking.
   * Public interface exposes via SanguineModel.getRemainingDeckSize().
   *
   * @return the deck size
   */
  @Override
  public int getDeckSize() {
    return deck.size();
  }

  /**
   * Gets the number of cards in the player's hand.
   * Package-private: Used internally by model for validation and state tracking.
   * Public interface can calculate this from getCurrentPlayerHand().size().
   *
   * @return the size of the player's hand
   */
  @Override
  public int getHandSize() {
    return hand.size();
  }

}
