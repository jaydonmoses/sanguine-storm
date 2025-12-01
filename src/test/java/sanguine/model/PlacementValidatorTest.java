package sanguine.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

/**
 * Test class for PlacementValidator.
 * Tests card placement validation logic including ownership, pawn requirements, and costs.
 * Critical for ensuring game rules are properly enforced.
 */
public class PlacementValidatorTest {

  private PlacementValidator validator;
  private Board board;
  private Player redPlayer;
  private Player bluePlayer;
  private Card cheapCard;
  private Card expensiveCard;

  /**
   * Set up test fixtures before each test method.
   */
  @Before
  public void setUp() {
    validator = new PlacementValidator();
    board = new Board(3, 5);
    
    // Create test cards with different costs
    boolean[][] basicInfluence = new boolean[5][5];
    basicInfluence[2][2] = false; // Center
    
    cheapCard = new Card("Cheap", 1, 1, basicInfluence);
    expensiveCard = new Card("Expensive", 3, 5, basicInfluence);
    
    // Create players (assuming constructor exists)
    redPlayer = new Player(PlayerColor.RED, java.util.Arrays.asList(cheapCard, expensiveCard));
    bluePlayer = new Player(PlayerColor.BLUE, java.util.Arrays.asList(cheapCard, expensiveCard));
  }

  @Test
  public void testValidPlacement() {
    BoardPosition redPosition = new BoardPosition(0, 0); // Red starting position
    
    boolean canPlace = validator.canPlace(board, redPosition, redPlayer, cheapCard);
    
    assertTrue("Red should be able to place cheap card on own pawn", canPlace);
  }

  @Test
  public void testCannotPlaceOnOpponentPawns() {
    BoardPosition bluePosition = new BoardPosition(0, 4); // Blue starting position
    
    boolean canPlace = validator.canPlace(board, bluePosition, redPlayer, cheapCard);
    
    assertFalse("Red should not be able to place card on blue pawns", canPlace);
  }

  @Test
  public void testCannotPlaceOnEmptyCell() {
    BoardPosition emptyPosition = new BoardPosition(1, 2); // Empty middle cell
    
    boolean canPlace = validator.canPlace(board, emptyPosition, redPlayer, cheapCard);
    
    assertFalse("Cannot place card on empty cell", canPlace);
  }

  @Test
  public void testInsufficientPawns() {
    BoardPosition redPosition = new BoardPosition(0, 0); // Has 1 red pawn
    
    boolean canPlace = validator.canPlace(board, redPosition, redPlayer, expensiveCard);
    
    assertFalse("Cannot place expensive card (cost 3) with only 1 pawn", canPlace);
  }

  @Test
  public void testSufficientPawns() {
    BoardPosition redPosition = new BoardPosition(0, 0);
    
    // Add more pawns to make placement valid for expensive card
    board.getCellAt(redPosition).placePawns(2, PlayerColor.RED); // Now has 3 total pawns
    
    boolean canPlace = validator.canPlace(board, redPosition, redPlayer, expensiveCard);
    
    assertTrue("Should be able to place expensive card with 3 pawns", canPlace);
  }

  @Test
  public void testOutOfBoundsPosition() {
    BoardPosition invalidPosition = new BoardPosition(-1, 0); // Negative row
    
    boolean canPlace = validator.canPlace(board, invalidPosition, redPlayer, cheapCard);
    
    assertFalse("Cannot place card at invalid position", canPlace);
  }

  @Test
  public void testOutOfBoundsColumn() {
    BoardPosition invalidPosition = new BoardPosition(0, 5); // Column out of bounds
    
    boolean canPlace = validator.canPlace(board, invalidPosition, redPlayer, cheapCard);
    
    assertFalse("Cannot place card at invalid column position", canPlace);
  }

  @Test
  public void testOutOfBoundsRow() {
    BoardPosition invalidPosition = new BoardPosition(3, 0); // Row out of bounds (0-indexed)
    
    boolean canPlace = validator.canPlace(board, invalidPosition, redPlayer, cheapCard);
    
    assertFalse("Cannot place card at invalid row position", canPlace);
  }

  @Test
  public void testBluePlayerValidPlacement() {
    BoardPosition bluePosition = new BoardPosition(1, 4); // Blue starting position
    
    boolean canPlace = validator.canPlace(board, bluePosition, bluePlayer, cheapCard);
    
    assertTrue("Blue should be able to place card on own pawns", canPlace);
  }

  @Test
  public void testBluePlayerCannotPlaceOnRedPawns() {
    BoardPosition redPosition = new BoardPosition(1, 0); // Red starting position
    
    boolean canPlace = validator.canPlace(board, redPosition, bluePlayer, cheapCard);
    
    assertFalse("Blue should not be able to place card on red pawns", canPlace);
  }

  @Test
  public void testCardPlacementAfterInfluence() {
    // Simulate scenario where red influence created pawns in middle
    BoardPosition middlePos = new BoardPosition(1, 2);
    board.getCellAt(middlePos).placePawns(2, PlayerColor.RED);
    
    boolean canPlace = validator.canPlace(board, middlePos, redPlayer, cheapCard);
    
    assertTrue("Should be able to place card on influenced pawns", canPlace);
  }

  @Test
  public void testCannotPlaceOnCardCell() {
    BoardPosition cardPosition = new BoardPosition(0, 0);
    
    // Place a card first
    board.getCellAt(cardPosition).placeCard(cheapCard, PlayerColor.RED);
    
    boolean canPlace = validator.canPlace(board, cardPosition, redPlayer, cheapCard);
    
    assertFalse("Cannot place card on cell that already has a card", canPlace);
  }

  @Test
  public void testMultiplePawnCounts() {
    BoardPosition position = new BoardPosition(0, 0); // Start with 1 red pawn
    
    // Test with 1 pawn (initial state)
    assertTrue("Can place cost-1 card with 1 pawn", 
               validator.canPlace(board, position, redPlayer, cheapCard));
    assertFalse("Cannot place cost-3 card with 1 pawn", 
                validator.canPlace(board, position, redPlayer, expensiveCard));
    
    // Add pawn to make 2 total
    board.getCellAt(position).placePawns(1, PlayerColor.RED);
    Card mediumCard = new Card("Medium", 2, 2, new boolean[5][5]);
    assertTrue("Can place cost-2 card with 2 pawns", 
               validator.canPlace(board, position, redPlayer, mediumCard));
    assertFalse("Cannot place cost-3 card with 2 pawns", 
                validator.canPlace(board, position, redPlayer, expensiveCard));
    
    // Add another pawn to make 3 total
    board.getCellAt(position).placePawns(1, PlayerColor.RED);
    assertTrue("Can place cost-3 card with 3 pawns", 
               validator.canPlace(board, position, redPlayer, expensiveCard));
  }

  @Test
  public void testEdgeCasePositions() {
    // Test all corner positions
    BoardPosition topLeft = new BoardPosition(0, 0);
    BoardPosition topRight = new BoardPosition(0, 4);
    BoardPosition bottomLeft = new BoardPosition(2, 0);
    final BoardPosition bottomRight = new BoardPosition(2, 4);
    
    // Red corners
    assertTrue("Top-left should be valid for red", 
               validator.canPlace(board, topLeft, redPlayer, cheapCard));
    assertTrue("Bottom-left should be valid for red", 
               validator.canPlace(board, bottomLeft, redPlayer, cheapCard));
    
    // Blue corners
    assertTrue("Top-right should be valid for blue", 
               validator.canPlace(board, topRight, bluePlayer, cheapCard));
    assertTrue("Bottom-right should be valid for blue", 
               validator.canPlace(board, bottomRight, bluePlayer, cheapCard));
    
    // Cross-ownership should fail
    assertFalse("Top-right should not be valid for red", 
                validator.canPlace(board, topRight, redPlayer, cheapCard));
    assertFalse("Top-left should not be valid for blue", 
                validator.canPlace(board, topLeft, bluePlayer, cheapCard));
  }

  @Test
  public void testLargerBoard() {
    Board largeBoard = new Board(5, 7);
    
    // Test positions on larger board
    BoardPosition redPos = new BoardPosition(2, 0);
    BoardPosition bluePos = new BoardPosition(2, 6);
    
    assertTrue("Red should place on large board first column", 
               validator.canPlace(largeBoard, redPos, redPlayer, cheapCard));
    assertTrue("Blue should place on large board last column", 
               validator.canPlace(largeBoard, bluePos, bluePlayer, cheapCard));
    
    // Test middle position (should be empty)
    BoardPosition middlePos = new BoardPosition(2, 3);
    assertFalse("Middle position should be invalid on large board", 
                validator.canPlace(largeBoard, middlePos, redPlayer, cheapCard));
  }

  @Test
  public void testConsistentValidation() {
    BoardPosition position = new BoardPosition(1, 0);
    
    // Test multiple times - should be consistent
    boolean result1 = validator.canPlace(board, position, redPlayer, cheapCard);
    boolean result2 = validator.canPlace(board, position, redPlayer, cheapCard);
    boolean result3 = validator.canPlace(board, position, redPlayer, cheapCard);
    
    assertEquals("Validation should be consistent", result1, result2);
    assertEquals("Validation should be consistent", result2, result3);
  }

  @Test
  public void testAfterPawnConversion() {
    BoardPosition position = new BoardPosition(1, 4); // Start as blue
    
    // Initially blue should be able to place, red should not
    assertTrue("Blue should initially place on blue pawns", 
               validator.canPlace(board, position, bluePlayer, cheapCard));
    assertFalse("Red should not initially place on blue pawns", 
                validator.canPlace(board, position, redPlayer, cheapCard));
    
    // Convert pawns to red ownership
    board.getCellAt(position).placePawns(1, PlayerColor.RED);
    
    // Now ownership should be reversed
    assertTrue("Red should place after pawn conversion", 
               validator.canPlace(board, position, redPlayer, cheapCard));
    assertFalse("Blue should not place after losing ownership", 
                validator.canPlace(board, position, bluePlayer, cheapCard));
  }
}
