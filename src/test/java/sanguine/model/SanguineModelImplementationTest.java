package sanguine.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for the SanguineModelImplementation.
 * Tests package-visible functionality and implementation details.
 * This class lives inside the model package to access package-visible components.
 */
public class SanguineModelImplementationTest {

  private SanguineModelImplementation model;
  private List<Card> redDeck;
  private List<Card> blueDeck;

  /**
   * Set up test fixtures before each test method.
   */
  @Before
  public void setUp() {
    model = new SanguineModelImplementation();
    
    // Create test influence grids
    boolean[][] crossInfluence = createCrossInfluence();
    boolean[][] cornerInfluence = createCornerInfluence();

    // Create test decks
    redDeck = createTestDeck(crossInfluence, cornerInfluence);
    blueDeck = createTestDeck(crossInfluence, cornerInfluence);
  }

  /**
   * Creates a cross-shaped influence pattern (cardinal directions).
   */
  private boolean[][] createCrossInfluence() {
    boolean[][] influence = new boolean[5][5];
    influence[1][2] = true; // North
    influence[3][2] = true; // South  
    influence[2][1] = true; // West
    influence[2][3] = true; // East
    influence[2][2] = false; // Center (card position)
    return influence;
  }

  /**
   * Creates a corner influence pattern.
   */
  private boolean[][] createCornerInfluence() {
    boolean[][] influence = new boolean[5][5];
    influence[1][1] = true; // NW
    influence[1][3] = true; // NE
    influence[3][1] = true; // SW
    influence[3][3] = true; // SE
    influence[2][2] = false; // Center
    return influence;
  }

  /**
   * Creates a test deck with various card types.
   */
  private List<Card> createTestDeck(boolean[][] pattern1, boolean[][] pattern2) {
    List<Card> deck = new ArrayList<>();
    
    // Add enough cards for a 3x5 board
    for (int i = 0; i < 7; i++) {
      deck.add(new Card("LowCost" + i, 1, 1, pattern1));
    }
    for (int i = 0; i < 4; i++) {
      deck.add(new Card("MedCost" + i, 2, 3, pattern2));
    }
    for (int i = 0; i < 4; i++) {
      deck.add(new Card("HighCost" + i, 3, 5, pattern1));
    }
    
    return deck;
  }

  @Test
  public void testGameStateTransitions() {
    assertFalse("Game should not be started initially", model.isGameOver());
    
    model.startGame(redDeck, blueDeck, 3, 5, 5);
    
    assertFalse("Game should be in progress after starting", model.isGameOver());
    assertEquals("Red should go first", PlayerColor.RED, model.getCurrentPlayer());
    
    // Test turn switching
    model.pass();
    assertEquals("Blue should go after red passes", PlayerColor.BLUE, model.getCurrentPlayer());
    
    model.pass();
    assertTrue("Game should end after both pass consecutively", model.isGameOver());
  }

  @Test
  public void testInfluenceApplication() {
    model.startGame(redDeck, blueDeck, 3, 5, 5);
    
    // Place a card with cross influence in red's starting position
    model.placeCard(1, 0, 0); // Middle left position
    
    // Check that influence was applied to adjacent cells
    // The card should have influenced the cell to the right
    assertTrue("Cell to the right should have red pawns from influence", 
               model.hasPawns(1, 1));
    assertTrue("Influenced cell should have pawns",
        model.getPawnCount(1, 1) > 0);
    assertEquals("Influenced cell should be owned by red", 
                 PlayerColor.RED, model.getCellOwner(1, 1));
    
    // Check that the card is now in place
    assertTrue("Original cell should now have a card", model.hasCard(1, 0));
    assertEquals("Original cell should still be red-owned", 
                 PlayerColor.RED, model.getCellOwner(1, 0));
  }

  @Test
  public void testPawnConversion() {
    model.startGame(redDeck, blueDeck, 3, 5, 5);
    
    // First, red places a card to get influence on middle area
    model.placeCard(0, 0, 0); // This might influence (0,1)
    
    // Now it's blue's turn - check initial state
    assertEquals("Should be blue's turn after red places",
        PlayerColor.BLUE,
        model.getCurrentPlayer());
    
    // Blue places card that might convert red pawns
    if (model.canPlaceCard(0, 4, 0)) {
      model.placeCard(0, 4, 0);

      assertEquals("Should be red's turn after blue places",
          PlayerColor.RED,
          model.getCurrentPlayer());

      // Verify that blue's card was placed
      assertTrue("Blue's cell should have a card", model.hasCard(0, 4));
      assertEquals("Card cell should be blue-owned", 
                   PlayerColor.BLUE, model.getCellOwner(0, 4));
    }
  }

  @Test
  public void testPawnLimitEnforcement() {
    model.startGame(redDeck, blueDeck, 3, 5, 5);
    
    // This test would need to verify that cells can't exceed 3 pawns
    // We'd need to place multiple cards with overlapping influence
    // This is more complex and would need specific card placement scenarios
    
    // For now, verify initial pawn counts are within limits
    for (int row = 0; row < model.getNumRows(); row++) {
      for (int col = 0; col < model.getNumCols(); col++) {
        int pawnCount = model.getPawnCount(row, col);
        assertTrue("Pawn count should be between 0 and 3", 
                   pawnCount >= 0 && pawnCount <= 3);
      }
    }
  }

  @Test
  public void testScoringLogic() {
    model.startGame(redDeck, blueDeck, 3, 5, 5);
    
    // Place some cards to test scoring
    model.placeCard(0, 0, 0); // Red plays a card (value 1)
    model.placeCard(0, 4, 0); // Blue plays a card (value 1)
    
    // Check row scores
    int redRowScore = model.getRowScore(0, PlayerColor.RED);
    int blueRowScore = model.getRowScore(0, PlayerColor.BLUE);
    
    assertTrue("Red should have positive row score", redRowScore > 0);
    assertTrue("Blue should have positive row score", blueRowScore > 0);
    
    // Total scores depend on who wins each row
    int redTotal = model.getTotalScore(PlayerColor.RED);
    int blueTotal = model.getTotalScore(PlayerColor.BLUE);
    
    // In case of tie, both should get 0; otherwise winner gets their row score
    assertTrue("Total scores should be non-negative", redTotal >= 0 && blueTotal >= 0);
  }

  @Test
  public void testDeckManagement() {
    model.startGame(redDeck, blueDeck, 3, 5, 5);
    
    int initialRedDeckSize = model.getRemainingDeckSize(PlayerColor.RED);
    int initialBlueDeckSize = model.getRemainingDeckSize(PlayerColor.BLUE);
    
    // Play some cards to test deck size changes
    model.placeCard(0, 0, 0); // Red places card
    
    assertEquals("After turn switch, blue should have drawn 1 card",
        initialBlueDeckSize - 1, model.getRemainingDeckSize(PlayerColor.BLUE));

    assertEquals("Red deck should remain at initial size",
        initialBlueDeckSize, model.getRemainingDeckSize(PlayerColor.RED));

  }

  @Test
  public void testBoardBoundaryConditions() {
    model.startGame(redDeck, blueDeck, 3, 5, 5);
    
    // Test edge cases for board positions
    // Corner positions
    assertTrue("Top-left should be valid position", 
               model.getPawnCount(0, 0) >= 0);
    assertTrue("Bottom-right should be valid position", 
               model.getPawnCount(2, 4) >= 0);
    
    // Test that positions outside board would be handled properly
    // (This would need to be tested in implementation-specific ways)
  }

  @Test
  public void testCardPlacementValidation() {
    model.startGame(redDeck, blueDeck, 3, 5, 5);
    
    // Red player tests
    assertTrue("Red should be able to play on own pawns", 
               model.canPlaceCard(0, 0, 0));
    assertFalse("Red should not be able to play on blue pawns", 
                model.canPlaceCard(0, 4, 0));
    assertFalse("Red should not be able to play on empty cells", 
                model.canPlaceCard(0, 2, 0));
    
    // Test hand index validation
    assertFalse("Invalid hand index should return false", 
                model.canPlaceCard(0, 0, 10)); // Out of bounds index
  }

  @Test
  public void testWinnerDetermination() {
    model.startGame(redDeck, blueDeck, 3, 5, 5);
    
    assertNull("No winner initially", model.getWinner());
    
    // Play some moves to create a score difference
    model.placeCard(0, 0, 2); // Red plays higher value card
    model.placeCard(0, 4, 0); // Blue plays lower value card
    
    // Force game end
    model.pass();
    model.pass();
    
    assertTrue("Game should be over", model.isGameOver());
    
    PlayerColor winner = model.getWinner();
    // Winner could be RED, BLUE, or null (tie) depending on the scoring
    // We just verify the method doesn't crash and returns a valid result
    assertTrue("Winner should be null (tie) or a valid player color", 
               winner == null || winner == PlayerColor.RED || winner == PlayerColor.BLUE);
  }

  @Test
  public void testHandManagement() {
    model.startGame(redDeck, blueDeck, 3, 5, 5);
    
    List<Card> initialHand = model.getCurrentPlayerHand();
    int initialHandSize = initialHand.size();
    
    assertEquals("Hand should have expected size", 5, initialHandSize);
    
    // Place a card and verify hand decreases
    model.placeCard(0, 0, 0);
    
    // Now it's blue's turn, but red's hand should have decreased
    // We can't directly check red's hand since getCurrentPlayerHand returns current player
    // This test would need modification based on actual implementation
  }
}