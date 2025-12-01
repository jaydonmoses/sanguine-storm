package sanguine.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for the Player class.
 * Tests player initialization, deck management, hand management, and card operations.
 */
public class PlayerTest {

  private List<Card> testDeck;
  private Player redPlayer;
  private Player bluePlayer;

  /**
   * Set up test fixtures before each test method.
   */
  @Before
  public void setUp() {
    // Create test cards with different values
    boolean[][] basicInfluence = new boolean[5][5];
    basicInfluence[2][2] = false; // Center
    basicInfluence[1][2] = true;  // North
    basicInfluence[3][2] = true;  // South
    
    testDeck = new ArrayList<>();
    for (int i = 1; i <= 10; i++) {
      testDeck.add(new Card("Card" + i, 1, i, basicInfluence));
    }

    redPlayer = new Player(PlayerColor.RED, testDeck);
    bluePlayer = new Player(PlayerColor.BLUE, new ArrayList<>(testDeck));
  }

  @Test
  public void testPlayerCreation() {
    assertEquals("Red player should be red", PlayerColor.RED, redPlayer.getColor());
    assertEquals("Blue player should be blue", PlayerColor.BLUE, bluePlayer.getColor());
    assertEquals("Initial hand should be empty", 0, redPlayer.getHandSize());
    assertEquals("Initial deck should have 10 cards", 10, redPlayer.getDeckSize());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testNullColor() {
    new Player(null, testDeck);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testNullDeck() {
    new Player(PlayerColor.RED, null);
  }

  @Test
  public void testDeckIsCopied() {
    List<Card> originalDeck = new ArrayList<>(testDeck);
    Player player = new Player(PlayerColor.RED, testDeck);
    
    // Modify original deck
    testDeck.clear();
    
    // Player's deck should be unaffected
    assertEquals("Player's deck should be copied, not referenced", 
                 10, player.getDeckSize());
  }

  @Test
  public void testDrawCard() {
    assertTrue("Should be able to draw card from full deck", redPlayer.drawCard());
    assertEquals("Hand size should increase", 1, redPlayer.getHandSize());
    assertEquals("Deck size should decrease", 9, redPlayer.getDeckSize());
  }

  @Test
  public void testDrawMultipleCards() {
    for (int i = 0; i < 5; i++) {
      assertTrue("Should be able to draw card " + i, redPlayer.drawCard());
    }
    
    assertEquals("Hand should have 5 cards", 5, redPlayer.getHandSize());
    assertEquals("Deck should have 5 cards left", 5, redPlayer.getDeckSize());
  }

  @Test
  public void testDrawFromEmptyDeck() {
    // Draw all cards first
    while (redPlayer.getDeckSize() > 0) {
      redPlayer.drawCard();
    }
    
    assertFalse("Should not be able to draw from empty deck", redPlayer.drawCard());
    assertEquals("Hand size should remain same", 10, redPlayer.getHandSize());
    assertEquals("Deck should remain empty", 0, redPlayer.getDeckSize());
  }

  @Test
  public void testGetHand() {
    redPlayer.drawCard();
    redPlayer.drawCard();
    
    List<Card> hand = redPlayer.getHand();
    assertNotNull("Hand should not be null", hand);
    assertEquals("Hand should have 2 cards", 2, hand.size());
  }

  @Test
  public void testHandImmutability() {
    redPlayer.drawCard();
    List<Card> hand = redPlayer.getHand();
    
    // Try to modify returned hand
    int originalSize = hand.size();
    try {
      hand.clear(); // This might throw UnsupportedOperationException
    } catch (UnsupportedOperationException e) {
      // Expected behavior for immutable list
    }
    
    // Verify player's actual hand is unchanged
    assertEquals("Player's hand should be protected from external modification", 
                 originalSize, redPlayer.getHandSize());
  }

  @Test
  public void testPlayCardFromHand() {
    redPlayer.drawCard();
    redPlayer.drawCard();
    
    Card playedCard = redPlayer.playCard(0);
    assertNotNull("Played card should not be null", playedCard);
    assertEquals("Hand size should decrease", 1, redPlayer.getHandSize());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testPlayCardInvalidIndex() {
    redPlayer.drawCard();
    redPlayer.playCard(1); // Index 1 doesn't exist (only 0)
  }

  @Test(expected = IllegalArgumentException.class)
  public void testPlayCardNegativeIndex() {
    redPlayer.drawCard();
    redPlayer.playCard(-1);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testPlayCardFromEmptyHand() {
    redPlayer.playCard(0); // No cards in hand
  }

  @Test
  public void testCanPlayCard() {
    assertFalse("Cannot play card from empty hand", redPlayer.isValidHandIndex(0));
    
    redPlayer.drawCard();
    assertTrue("Should be able to play card at index 0", redPlayer.isValidHandIndex(0));
    assertFalse("Should not be able to play card at index 1", redPlayer.isValidHandIndex(1));
  }

  @Test
  public void testDealCards() {
    redPlayer.dealInitialHand(5);
    
    assertEquals("Should have dealt 5 cards to hand", 5, redPlayer.getHandSize());
    assertEquals("Deck should have 5 cards remaining", 5, redPlayer.getDeckSize());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testDealMoreCardsThanInDeck() {
    redPlayer.dealInitialHand(15); // Only 10 cards in deck
  }

  @Test(expected = IllegalArgumentException.class)
  public void testDealNegativeCards() {
    redPlayer.dealInitialHand(-1);
  }

  @Test
  public void testDealZeroCards() {
    redPlayer.dealInitialHand(0);
    
    assertEquals("Hand should remain empty", 0, redPlayer.getHandSize());
    assertEquals("Deck should remain full", 10, redPlayer.getDeckSize());
  }

  @Test
  public void testPlayerIndependence() {
    // Test that two players don't affect each other
    redPlayer.drawCard();
    bluePlayer.drawCard();
    
    assertEquals("Red player should have 1 card", 1, redPlayer.getHandSize());
    assertEquals("Blue player should have 1 card", 1, bluePlayer.getHandSize());
    assertEquals("Red deck should have 9 cards", 9, redPlayer.getDeckSize());
    assertEquals("Blue deck should have 9 cards", 9, bluePlayer.getDeckSize());
  }

  @Test
  public void testCardOrder() {
    redPlayer.dealInitialHand(3);
    List<Card> hand = redPlayer.getHand();
    
    // First three cards should be Card1, Card2, Card3 (in order)
    assertEquals("First card should be Card1", "Card1", hand.get(0).getName());
    assertEquals("Second card should be Card2", "Card2", hand.get(1).getName());
    assertEquals("Third card should be Card3", "Card3", hand.get(2).getName());
  }

  @Test
  public void testPlaySpecificCard() {
    redPlayer.dealInitialHand(3);
    
    // Play the middle card
    Card middleCard = redPlayer.playCard(1);
    assertEquals("Should play Card2", "Card2", middleCard.getName());
    
    List<Card> remainingHand = redPlayer.getHand();
    assertEquals("Should have 2 cards left", 2, remainingHand.size());
    assertEquals("First remaining should be Card1", "Card1", remainingHand.get(0).getName());
    assertEquals("Second remaining should be Card3", "Card3", remainingHand.get(1).getName());
  }

  @Test
  public void testEmptyDeckBehavior() {
    // Draw all cards
    while (redPlayer.drawCard()) {
      // Keep drawing until deck is empty
    }
    
    assertEquals("Deck should be empty", 0, redPlayer.getDeckSize());
    assertEquals("Hand should have all 10 cards", 10, redPlayer.getHandSize());
    assertFalse("Should not be able to draw more cards", redPlayer.drawCard());
  }

  @Test
  public void testPlayerWithEmptyInitialDeck() {
    List<Card> emptyDeck = new ArrayList<>();
    Player player = new Player(PlayerColor.RED, emptyDeck);
    
    assertEquals("Empty deck should have size 0", 0, player.getDeckSize());
    assertEquals("Hand should be empty", 0, player.getHandSize());
    assertFalse("Cannot draw from empty deck", player.drawCard());
  }

  @Test
  public void testPlayerStateConsistency() {
    // Perform various operations and verify state remains consistent
    redPlayer.dealInitialHand(4);
    redPlayer.playCard(1);
    redPlayer.drawCard();
    redPlayer.playCard(0);
    
    // Verify total cards are conserved (in hand + in deck + played = original total)
    int totalCards = redPlayer.getHandSize() + redPlayer.getDeckSize() + 2; // 2 played
    assertEquals("Total cards should be conserved", 10, totalCards);
  }
}
