package sanguine.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

/**
 * Test class for Deck - validates card collection management.
 * Note: Simplified to avoid constructor issues with actual Deck implementation.
 */
public class DeckTest {

  // Create a valid 5x5 grid with one center (true at 2,2)
  private boolean[][] createValidGrid() {
    boolean[][] grid = new boolean[5][5];
    grid[2][2] = true; // Center position
    return grid;
  }

  @Test
  public void testDeckCreationWithCards() {
    // Create valid cards with proper constructor parameters (name, cost, value, grid)
    boolean[][] grid1 = createValidGrid();
    boolean[][] grid2 = createValidGrid();

    Card card1 = new Card("TestCard1", 1, 5, grid1);
    Card card2 = new Card("TestCard2", 2, 10, grid2);

    List<Card> cardList = new ArrayList<>();
    cardList.add(card1);
    cardList.add(card2);

    Deck deck = new Deck(cardList);

    assertNotNull("Deck should be created successfully", deck);
    assertEquals("Deck should have correct size", 2, deck.size());
    assertFalse("Deck with cards should not be empty", deck.isEmpty());
  }

  @Test
  public void testEmptyDeckCreation() {
    Deck emptyDeck = new Deck(new ArrayList<>());
    assertTrue("Empty deck should be empty", emptyDeck.isEmpty());
    assertEquals("Empty deck should have size 0", 0, emptyDeck.size());
  }

  @Test
  public void testDeckBasicFunctionality() {
    boolean[][] grid1 = createValidGrid();
    boolean[][] grid2 = createValidGrid();

    Card card1 = new Card("TestCard1", 1, 5, grid1);
    Card card2 = new Card("TestCard2", 2, 10, grid2);

    List<Card> cardList = new ArrayList<>();
    cardList.add(card1);
    cardList.add(card2);

    Deck deck = new Deck(cardList);

    // Test addCard
    boolean[][] grid3 = createValidGrid();
    Card newCard = new Card("NewCard", 3, 15, grid3);
    deck.addCard(newCard);
    assertEquals("Size should increase after adding card", 3, deck.size());

    // Test drawCard
    Card drawnCard = deck.drawCard();
    assertNotNull("Drawn card should not be null", drawnCard);
    assertEquals("Size should decrease after drawing", 2, deck.size());
  }

  @Test
  public void testGetCards() {
    boolean[][] grid1 = createValidGrid();
    boolean[][] grid2 = createValidGrid();

    Card card1 = new Card("TestCard1", 1, 5, grid1);
    Card card2 = new Card("TestCard2", 2, 10, grid2);

    List<Card> cardList = new ArrayList<>();
    cardList.add(card1);
    cardList.add(card2);

    Deck deck = new Deck(cardList);
    List<Card> cards = deck.getCards();

    assertNotNull("getCards should not return null", cards);
    assertEquals("getCards should return correct number of cards", 2, cards.size());

    // Verify immutability - modifying returned list shouldn't affect deck
    int originalDeckSize = deck.size();
    try {
      boolean[][] grid = createValidGrid();
      cards.add(new Card("ExtraCard", 1, 5, grid));
      assertEquals("Original deck should not be modified", originalDeckSize, deck.size());
    } catch (UnsupportedOperationException e) {
      // Nothing needed to be caught
    }
  }

  @Test
  public void testShuffle() {
    List<Card> cardList = new ArrayList<>();

    // Add multiple cards to make shuffle meaningful
    for (int i = 0; i < 10; i++) {
      boolean[][] grid = createValidGrid();
      cardList.add(new Card("Card" + i, 1, 5, grid));
    }

    Deck deck = new Deck(cardList);
    int sizeBefore = deck.size();
    deck.shuffle();

    assertEquals("Shuffle should not change deck size", sizeBefore, deck.size());
    assertFalse("Deck should still not be empty after shuffle", deck.isEmpty());
  }

  @Test
  public void testCopy() {
    boolean[][] grid1 = createValidGrid();
    boolean[][] grid2 = createValidGrid();

    Card card1 = new Card("TestCard1", 1, 5, grid1);
    Card card2 = new Card("TestCard2", 2, 10, grid2);

    List<Card> cardList = new ArrayList<>();
    cardList.add(card1);
    cardList.add(card2);

    Deck deck = new Deck(cardList);
    Deck copiedDeck = deck.copy();

    assertNotNull("Copied deck should not be null", copiedDeck);
    assertEquals("Copied deck should have same size", deck.size(), copiedDeck.size());
    assertNotSame("Copied deck should be different object", deck, copiedDeck);

    // Verify independence
    boolean[][] grid3 = createValidGrid();
    deck.addCard(new Card("OnlyInOriginal", 1, 5, grid3));

    assertNotEquals("Decks should have different sizes after independent modification",
        deck.size(), copiedDeck.size());
  }

  @Test
  public void testDrawCards() {
    boolean[][] grid1 = createValidGrid();
    boolean[][] grid2 = createValidGrid();

    Card card1 = new Card("TestCard1", 1, 5, grid1);
    Card card2 = new Card("TestCard2", 2, 10, grid2);

    List<Card> cardList = new ArrayList<>();
    cardList.add(card1);
    cardList.add(card2);

    Deck deck = new Deck(cardList);
    List<Card> drawnCards = deck.drawCards(2);

    assertNotNull("Drawn cards should not be null", drawnCards);
    assertEquals("Should draw correct number of cards", 2, drawnCards.size());
    assertTrue("Deck should be empty after drawing all cards", deck.isEmpty());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testDrawCardsMoreThanAvailable() {
    boolean[][] grid = createValidGrid();
    Card card = new Card("TestCard", 1, 5, grid);
    List<Card> cardList = new ArrayList<>();
    cardList.add(card);

    Deck deck = new Deck(cardList);
    deck.drawCards(3); // Only 1 card available
  }

  @Test(expected = IllegalArgumentException.class)
  public void testNullCardListInConstructor() {
    new Deck(null);
  }
}