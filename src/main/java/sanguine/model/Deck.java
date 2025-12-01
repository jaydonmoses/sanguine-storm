package sanguine.model;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a deck of cards that can be used by model to manipulate and utilize the decks
 * that will be used by model and others.
 */
public class Deck {

  //Package-private to allow model classes direct access for more efficient deck operation.
  List<Card> cards;

  /**
   * Represents a base card pile tht will be created.
   *
   * @param cards represents a list of cards that make up the deck.
   */
  public Deck(List<Card> cards) {
    if (cards == null) {
      throw new IllegalArgumentException("Invalid deck");
    }
    this.cards = cards;
  }

  /**
   * Add a card to the deck.
   *
   * @param c represents a card.
   */
  public void addCard(Card c) {
    cards.add(c);
  }

  /**
   * Takes the first card, removes it from the deck, and returns it.
   *
   * @return the first card and mutilates the arrayList.
   */
  public Card drawCard() {
    Card topCard = cards.getFirst();
    cards.remove(topCard);
    return topCard;
  }

  /**
   * Returns size.
   *
   * @return size
   */
  public int size() {
    return cards.size();
  }

  /**
   * Randomizes the deck and the List cards is changed permanently.
   */
  public void shuffle() {
    Collections.shuffle(cards);
  }

  /**
   * Creates a copy of this deck.
   *
   * @return a new deck with the same cards
   */
  public Deck copy() {
    return new Deck(new ArrayList<>(this.cards));
  }

  /**
   * Checks if the deck is empty.
   *
   * @return true if the deck has no cards, false otherwise
   */
  public boolean isEmpty() {
    return cards.isEmpty();
  }

  /**
   * Draws a specified number of cards from the deck.
   *
   * @param handSize the number of cards to draw
   * @return a list of cards drawn from the deck
   */
  public List<Card> drawCards(int handSize) {
    if (handSize > cards.size()) {
      throw new IllegalArgumentException("Not enough cards in deck");
    }
    List<Card> drawnCards = new ArrayList<>();
    for (int i = 0; i < handSize; i++) {
      drawnCards.add(drawCard());
    }
    return drawnCards;
  }

  public List<Card> getCards() {
    return new ArrayList<>(cards);
  }

}
