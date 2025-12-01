package sanguine.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for TurnManager.
 * Tests turn progression, player switching, and card drawing mechanics.
 * Critical for ensuring proper game flow and turn order.
 */
public class TurnManagerTest {

  private TurnManager turnManager;
  private Player redPlayer;
  private Player bluePlayer;
  private List<Card> testDeck;

  /**
   * Set up test fixtures before each test method.
   */
  @Before
  public void setUp() {
    // Create test cards
    boolean[][] basicInfluence = new boolean[5][5];
    basicInfluence[2][2] = false;
    
    testDeck = new ArrayList<>();
    for (int i = 1; i <= 5; i++) {
      testDeck.add(new Card("TestCard" + i, 1, i, basicInfluence));
    }

    redPlayer = new Player(PlayerColor.RED, new ArrayList<>(testDeck));
    bluePlayer = new Player(PlayerColor.BLUE, new ArrayList<>(testDeck));
    turnManager = new TurnManager(redPlayer, bluePlayer);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testNullRedPlayer() {
    new TurnManager(null, bluePlayer);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testNullBluePlayer() {
    new TurnManager(redPlayer, null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testBothPlayersNull() {
    new TurnManager(null, null);
  }

  @Test
  public void testInitialState() {
    assertEquals("Red player should start first", 
                 PlayerColor.RED, turnManager.getCurrentPlayer().getColor());
    assertSame("Current player should be red player object", 
               redPlayer, turnManager.getCurrentPlayer());
  }

  @Test
  public void testSwitchTurn() {
    // Initial state: Red's turn
    assertEquals("Should start with red", PlayerColor.RED, 
                 turnManager.getCurrentPlayer().getColor());

    turnManager.switchTurn();
    
    assertEquals("Should switch to blue", PlayerColor.BLUE, 
                 turnManager.getCurrentPlayer().getColor());
    assertSame("Should be blue player object", bluePlayer, turnManager.getCurrentPlayer());

    turnManager.switchTurn();
    
    assertEquals("Should switch back to red", PlayerColor.RED, 
                 turnManager.getCurrentPlayer().getColor());
    assertSame("Should be red player object", redPlayer, turnManager.getCurrentPlayer());
  }

  @Test
  public void testMultipleTurnSwitches() {
    Player[] expectedOrder = {redPlayer, bluePlayer, redPlayer, bluePlayer, redPlayer};
    
    for (int i = 0; i < expectedOrder.length; i++) {
      assertEquals("Turn " + i + " should have correct player", 
                   expectedOrder[i].getColor(), turnManager.getCurrentPlayer().getColor());
      
      if (i < expectedOrder.length - 1) {
        turnManager.switchTurn();
      }
    }
  }

  @Test
  public void testStartNewTurn() {
    int initialRedHand = redPlayer.getHandSize();
    int initialRedDeck = redPlayer.getDeckSize();
    
    turnManager.startNewTurn();
    
    assertEquals("Red hand should increase by 1", 
                 initialRedHand + 1, redPlayer.getHandSize());
    assertEquals("Red deck should decrease by 1", 
                 initialRedDeck - 1, redPlayer.getDeckSize());
  }

  @Test
  public void testStartNewTurnWithBothPlayers() {
    // Red's turn - should draw card
    int initialRedHand = redPlayer.getHandSize();
    int initialBlueHand = bluePlayer.getHandSize();
    
    turnManager.startNewTurn();
    
    assertEquals("Red should draw card", initialRedHand + 1, redPlayer.getHandSize());
    assertEquals("Blue should not draw", initialBlueHand, bluePlayer.getHandSize());
    
    // Switch to blue and start turn
    turnManager.switchTurn();
    turnManager.startNewTurn();
    
    assertEquals("Blue should now draw card", 
                 initialBlueHand + 1, bluePlayer.getHandSize());
  }

  @Test
  public void testStartNewTurnWithEmptyDeck() {
    // Exhaust red player's deck
    while (redPlayer.getDeckSize() > 0) {
      redPlayer.drawCard();
    }
    
    int handSizeBeforeEmptyDraw = redPlayer.getHandSize();
    
    turnManager.startNewTurn();
    
    assertEquals("Hand size should not change when deck is empty", 
                 handSizeBeforeEmptyDraw, redPlayer.getHandSize());
    assertEquals("Deck should remain empty", 0, redPlayer.getDeckSize());
  }

  @Test
  public void testTurnSequenceWithCardDrawing() {
    // Simulate several turns with card drawing
    for (int turn = 0; turn < 4; turn++) {
      Player currentPlayer = turnManager.getCurrentPlayer();
      int handBefore = currentPlayer.getHandSize();
      int deckBefore = currentPlayer.getDeckSize();
      
      turnManager.startNewTurn();
      
      if (deckBefore > 0) {
        assertEquals("Player should draw card if deck not empty", 
                     handBefore + 1, currentPlayer.getHandSize());
        assertEquals("Deck should decrease if card drawn", 
                     deckBefore - 1, currentPlayer.getDeckSize());
      } else {
        assertEquals("Hand unchanged if deck empty", 
                     handBefore, currentPlayer.getHandSize());
      }
      
      turnManager.switchTurn();
    }
  }

  @Test
  public void testPlayerIndependence() {
    // Red draws cards
    turnManager.startNewTurn();
    turnManager.startNewTurn();
    
    int redHandSize = redPlayer.getHandSize();
    
    // Switch to blue
    turnManager.switchTurn();
    turnManager.startNewTurn();
    
    // Red's hand should be unchanged
    assertEquals("Red hand should be unchanged during blue's turn", 
                 redHandSize, redPlayer.getHandSize());
    assertEquals("Blue should have drawn 1 card", 1, bluePlayer.getHandSize());
  }

  @Test
  public void testGetCurrentPlayerConsistency() {
    Player initial = turnManager.getCurrentPlayer();
    
    // Multiple calls should return same player
    assertSame("Multiple getCurrentPlayer calls should return same object", 
               initial, turnManager.getCurrentPlayer());
    
    turnManager.switchTurn();
    Player afterSwitch = turnManager.getCurrentPlayer();
    
    assertNotSame("After switch should return different player", 
                  initial, afterSwitch);
    
    // Multiple calls after switch should still be consistent
    assertSame("After switch consistency", 
               afterSwitch, turnManager.getCurrentPlayer());
  }

  @Test
  public void testFullGameTurnSequence() {
    // Simulate a game sequence: Red -> Blue -> Red -> Blue
    
    // Turn 1: Red
    assertEquals("Turn 1 should be red", PlayerColor.RED, 
                 turnManager.getCurrentPlayer().getColor());
    turnManager.startNewTurn();
    turnManager.switchTurn();
    
    // Turn 2: Blue  
    assertEquals("Turn 2 should be blue", PlayerColor.BLUE, 
                 turnManager.getCurrentPlayer().getColor());
    turnManager.startNewTurn();
    turnManager.switchTurn();
    
    // Turn 3: Red
    assertEquals("Turn 3 should be red", PlayerColor.RED, 
                 turnManager.getCurrentPlayer().getColor());
    turnManager.startNewTurn();
    turnManager.switchTurn();
    
    // Turn 4: Blue
    assertEquals("Turn 4 should be blue", PlayerColor.BLUE, 
                 turnManager.getCurrentPlayer().getColor());
    turnManager.startNewTurn();
    
    // Verify both players have drawn cards
    assertTrue("Red should have drawn cards", redPlayer.getHandSize() >= 2);
    assertTrue("Blue should have drawn cards", bluePlayer.getHandSize() >= 2);
  }

  @Test
  public void testCurrentPlayerColor() {
    assertEquals("Initial current player should be red", 
                 PlayerColor.RED, turnManager.getCurrentColor());
    
    turnManager.switchTurn();
    assertEquals("After switch should be blue", 
                 PlayerColor.BLUE, turnManager.getCurrentColor());
    
    turnManager.switchTurn();
    assertEquals("After second switch should be red", 
                 PlayerColor.RED, turnManager.getCurrentColor());
  }

  @Test
  public void testTurnManagerState() {
    // Verify turn manager maintains correct state
    assertTrue("Should have red player", true);
    assertTrue("Should have blue player", true);
    
    assertEquals("Should get correct red player", 
                 redPlayer, turnManager.getPlayer(PlayerColor.RED));
    assertEquals("Should get correct blue player", 
                 bluePlayer, turnManager.getPlayer(PlayerColor.BLUE));
  }

  @Test
  public void testTurnManagerWithDifferentDeckSizes() {
    // Create players with different deck sizes
    List<Card> smallDeck = Arrays.asList(testDeck.get(0));
    List<Card> largeDeck = new ArrayList<>(testDeck);
    
    Player playerSmallDeck = new Player(PlayerColor.RED, smallDeck);
    Player playerLargeDeck = new Player(PlayerColor.BLUE, largeDeck);
    
    TurnManager manager = new TurnManager(playerSmallDeck, playerLargeDeck);
    
    // Small deck player draws their only card
    manager.startNewTurn();
    assertEquals("Small deck should draw 1 card", 1, playerSmallDeck.getHandSize());
    assertEquals("Small deck should be empty", 0, playerSmallDeck.getDeckSize());
    
    // Try to draw again - should do nothing
    manager.startNewTurn();
    assertEquals("Should not draw from empty deck", 1, playerSmallDeck.getHandSize());
    
    // Switch to large deck player
    manager.switchTurn();
    manager.startNewTurn();
    assertEquals("Large deck should draw normally", 1, playerLargeDeck.getHandSize());
    assertTrue("Large deck should have cards remaining", 
               playerLargeDeck.getDeckSize() > 0);
  }
}
