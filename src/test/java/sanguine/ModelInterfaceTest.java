package sanguine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import sanguine.model.BoardPosition;
import sanguine.model.Card;
import sanguine.model.Influence;
import sanguine.model.PlayerColor;
import sanguine.model.SanguineModel;
import sanguine.model.SanguineModelImplementation;

/**
 * Test class for the SanguineModel interface.
 * Tests only the publicly visible signatures of the model interface.
 * This class lives outside the model package to ensure proper encapsulation testing.
 */
public class ModelInterfaceTest {

  private SanguineModel model;
  private List<Card> redDeck;
  private List<Card> blueDeck;

  /**
   * Set up test fixtures before each test method.
   */
  @Before
  public void setUp() {
    model = new SanguineModelImplementation();
    
    // Create sample influence grids for testing
    boolean[][] basicInfluence = new boolean[5][5];
    basicInfluence[2][2] = false; // Center (card position)
    basicInfluence[1][2] = true;  // Above
    basicInfluence[3][2] = true;  // Below
    basicInfluence[2][1] = true;  // Left
    basicInfluence[2][3] = true;  // Right

    boolean[][] noInfluence = new boolean[5][5];
    noInfluence[2][2] = false; // Center only

    // Create sample decks with enough cards for a 3x5 board (15 cells)
    redDeck = new ArrayList<>();
    blueDeck = new ArrayList<>();
    
    // Add cards to reach minimum deck size (15 cards each)
    for (int i = 0; i < 8; i++) {
      redDeck.add(new Card("TestCard" + i, 1, 1, basicInfluence));
      blueDeck.add(new Card("TestCard" + i, 1, 1, basicInfluence));
    }
    for (int i = 8; i < 15; i++) {
      redDeck.add(new Card("TestCard" + i, 2, 2, noInfluence));
      blueDeck.add(new Card("TestCard" + i, 2, 2, noInfluence));
    }
  }

  @Test
  public void testStartGameValid() {
    assertFalse("Game should not be over initially", model.isGameOver());
    
    model.startGame(redDeck, blueDeck, 3, 5, 5);
    
    assertEquals("Should have 3 rows", 3, model.getNumRows());
    assertEquals("Should have 5 columns", 5, model.getNumCols());
    assertEquals("Red player should go first", PlayerColor.RED, model.getCurrentPlayer());
    assertFalse("Game should not be over after starting", model.isGameOver());
    assertNull("No winner yet", model.getWinner());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testStartGameInvalidRows() {
    model.startGame(redDeck, blueDeck, 0, 5, 5); // Invalid rows (must be > 0)
  }

  @Test(expected = IllegalArgumentException.class)
  public void testStartGameInvalidColumns() {
    model.startGame(redDeck, blueDeck, 3, 4, 5); // Invalid columns (must be odd)
  }

  @Test(expected = IllegalArgumentException.class)
  public void testStartGameInvalidHandSize() {
    model.startGame(redDeck, blueDeck, 3, 5, 10); // Invalid hand size (> 1/3 of deck)
  }

  @Test(expected = IllegalStateException.class)
  public void testStartGameTwice() {
    model.startGame(redDeck, blueDeck, 3, 5, 5);
    model.startGame(redDeck, blueDeck, 3, 5, 5); // Should throw exception
  }

  @Test
  public void testInitialBoardState() {
    model.startGame(redDeck, blueDeck, 3, 5, 5);

    // Check initial pawn setup
    for (int row = 0; row < 3; row++) {
      // First column should have red pawns
      assertTrue("First column should have red pawns", model.hasPawns(row, 0));
      assertEquals("First column should have 1 red pawn", 1, model.getPawnCount(row, 0));
      assertEquals("First column should be owned by red", PlayerColor.RED,
          model.getCellOwner(row, 0));

      // Last column should have blue pawns
      assertTrue("Last column should have blue pawns", model.hasPawns(row, 4));
      assertEquals("Last column should have 1 blue pawn", 1, model.getPawnCount(row, 4));
      assertEquals("Last column should be owned by blue", PlayerColor.BLUE,
          model.getCellOwner(row, 4));

      // Middle columns should be empty
      for (int col = 1; col < 4; col++) {
        assertFalse("Middle columns should have no pawns", model.hasPawns(row, col));
        assertEquals("Middle columns should have 0 pawns", 0, model.getPawnCount(row, col));
        assertNull("Middle columns should have no owner", model.getCellOwner(row, col));
      }
    }
  }

  @Test
  public void testPlayerHands() {
    model.startGame(redDeck, blueDeck, 3, 5, 5);
    
    List<Card> currentHand = model.getCurrentPlayerHand();
    assertNotNull("Current player should have a hand", currentHand);
    assertEquals("Hand should have 5 cards", 5, currentHand.size());
    
    // Deck sizes should be reduced by hand size
    assertEquals("Red deck should have 10 cards remaining", 10,
        model.getRemainingDeckSize(PlayerColor.RED));
    assertEquals("Blue deck should have 10 cards remaining", 10,
        model.getRemainingDeckSize(PlayerColor.BLUE));
  }

  @Test
  public void testPass() {
    model.startGame(redDeck, blueDeck, 3, 5, 5);
    
    assertEquals("Should be red's turn", PlayerColor.RED, model.getCurrentPlayer());
    
    model.pass();
    assertEquals("Should be blue's turn after red passes", PlayerColor.BLUE,
        model.getCurrentPlayer());
    assertFalse("Game should not be over after one pass", model.isGameOver());
    
    model.pass();
    assertTrue("Game should be over after both players pass", model.isGameOver());
  }

  @Test
  public void testCanPlaceCard() {
    model.startGame(redDeck, blueDeck, 3, 5, 5);
    
    // Red player should be able to place cards on first column (they have red pawns)
    assertTrue("Red should be able to place card in first column", 
               model.canPlaceCard(0, 0, 0));
    
    // Red player should NOT be able to place cards on last column (blue pawns)
    assertFalse("Red should not be able to place card in last column", 
                model.canPlaceCard(0, 4, 0));
    
    // Red player should NOT be able to place cards in empty middle
    assertFalse("Red should not be able to place card in empty cell", 
                model.canPlaceCard(0, 2, 0));
  }

  @Test
  public void testPlaceCard() {
    model.startGame(redDeck, blueDeck, 3, 5, 5);
    
    // Red places a card
    model.placeCard(0, 0, 0);
    
    // Check that card was placed
    assertTrue("Cell should now have a card", model.hasCard(0, 0));
    assertFalse("Cell should no longer have pawns", model.hasPawns(0, 0));
    assertEquals("Cell should still be owned by red", PlayerColor.RED, model.getCellOwner(0, 0));
    
    // Turn should switch to blue
    assertEquals("Should be blue's turn", PlayerColor.BLUE, model.getCurrentPlayer());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testPlaceCardInvalid() {
    model.startGame(redDeck, blueDeck, 3, 5, 5);
    
    // Try to place card where red player has no pawns
    model.placeCard(0, 4, 0); // Blue's column
  }

  @Test(expected = IllegalStateException.class)
  public void testPlaceCardGameNotStarted() {
    model.placeCard(0, 0, 0); // Game not started yet
  }

  @Test
  public void testScoring() {
    model.startGame(redDeck, blueDeck, 3, 5, 5);
    
    // Initially all scores should be 0
    for (int row = 0; row < 3; row++) {
      assertEquals("Initial row score for red should be 0", 0, 
                   model.getRowScore(row, PlayerColor.RED));
      assertEquals("Initial row score for blue should be 0", 0, 
                   model.getRowScore(row, PlayerColor.BLUE));
    }
    
    assertEquals("Initial total score for red should be 0", 0, 
                 model.getTotalScore(PlayerColor.RED));
    assertEquals("Initial total score for blue should be 0", 0, 
                 model.getTotalScore(PlayerColor.BLUE));
  }

  @Test
  public void testBoardPositionOverloads() {
    model.startGame(redDeck, blueDeck, 3, 5, 5);
    
    BoardPosition pos = new BoardPosition(0, 0);
    
    // Test that both overloaded methods work the same
    assertEquals("Both methods should return same result for hasCard", 
                 model.hasCard(0, 0), model.hasCard(pos));
    assertEquals("Both methods should return same result for hasPawns", 
                 model.hasPawns(0, 0), model.hasPawns(pos));
    assertEquals("Both methods should return same result for getPawnCount", 
                 model.getPawnCount(0, 0), model.getPawnCount(pos));
    assertEquals("Both methods should return same result for getCellOwner", 
                 model.getCellOwner(0, 0), model.getCellOwner(pos));
    assertEquals("Both methods should return same result for canPlaceCard", 
                 model.canPlaceCard(0, 0, 0), model.canPlaceCard(pos, 0));
  }

  @Test(expected = IllegalStateException.class)
  public void testGetCurrentPlayerBeforeGameStart() {
    model.getCurrentPlayer(); // Should throw exception
  }

  @Test(expected = IllegalStateException.class)
  public void testPassBeforeGameStart() {
    model.pass(); // Should throw exception
  }
  // Controller Tests: No controller-specific tests exist. The controller was tested manually through
  // integration testing by running the game with various configurations (human vs human, human vs AI,
  // AI vs AI). We verified turn enforcement, move confirmation, error handling, and game-over dialogs
  // worked correctly through manual gameplay. Future work should include unit tests with mock objects
  // to test controller behavior in isolation, particularly:
  // 1. Testing that onMoveConfirmed() validates selections and calls model.placeCard() correctly
  // 2. Testing that onTurnChanged() properly enables/disables player input based on turn
  // 3. Testing error handling when model throws exceptions during invalid moves
}