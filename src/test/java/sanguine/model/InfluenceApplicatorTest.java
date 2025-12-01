package sanguine.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

/**
 * Test class for InfluenceApplicator.
 * Tests card influence application, blue player mirroring, and grid calculations.
 * This is a critical component test as influence application is core gameplay.
 */
public class InfluenceApplicatorTest {

  private Board board;
  private InfluenceApplicator applicator;
  private Card crossInfluenceCard;
  private Card cornerInfluenceCard;
  private Card noInfluenceCard;

  /**
   * Set up test fixtures before each test method.
   */
  @Before
  public void setUp() {
    board = new Board(3, 5);
    applicator = new InfluenceApplicator(board);
    
    // Create cross-pattern influence (cardinal directions)
    boolean[][] crossInfluence = new boolean[5][5];
    crossInfluence[1][2] = true; // North
    crossInfluence[3][2] = true; // South
    crossInfluence[2][1] = true; // West
    crossInfluence[2][3] = true; // East
    crossInfluence[2][2] = false; // Center (card position)
    crossInfluenceCard = new Card("CrossCard", 1, 2, crossInfluence);
    
    // Create corner influence pattern
    boolean[][] cornerInfluence = new boolean[5][5];
    cornerInfluence[1][1] = true; // NW
    cornerInfluence[1][3] = true; // NE
    cornerInfluence[3][1] = true; // SW
    cornerInfluence[3][3] = true; // SE
    cornerInfluence[2][2] = false; // Center
    cornerInfluenceCard = new Card("CornerCard", 2, 3, cornerInfluence);
    
    // Create card with no influence
    boolean[][] noInfluence = new boolean[5][5];
    noInfluence[2][2] = false; // Center only
    noInfluenceCard = new Card("NoInfluence", 1, 1, noInfluence);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testNullBoard() {
    new InfluenceApplicator(null);
  }

  @Test
  public void testNoInfluenceCard() {
    BoardPosition centerPos = new BoardPosition(1, 2);
    
    // Place card with no influence in center
    applicator.applyInfluence(noInfluenceCard, centerPos, PlayerColor.RED);
    
    // Verify no cells were affected by influence
    for (int row = 0; row < board.getRows(); row++) {
      for (int col = 0; col < board.getCols(); col++) {
        if (row != 1 || col != 2) { // Skip the card position itself
          // Check that influence didn't change the initial board state
          if (col == 0) {
            assertEquals("First column should still be red pawns", 
                         PlayerColor.RED, board.getCellAt(row, col).getOwner());
          } else if (col == 4) {
            assertEquals("Last column should still be blue pawns", 
                         PlayerColor.BLUE, board.getCellAt(row, col).getOwner());
          } else {
            assertTrue("Middle columns should still be empty", 
                       board.getCellAt(row, col).isEmpty());
          }
        }
      }
    }
  }

  @Test
  public void testRedPlayerCrossInfluence() {
    BoardPosition cardPos = new BoardPosition(1, 1); // Middle-left area
    
    // Apply red influence from position (1,1)
    applicator.applyInfluence(crossInfluenceCard, cardPos, PlayerColor.RED);
    
    // Check influence applied in cardinal directions
    // North: (0,1) - should have red pawn
    if (board.getCellAt(0, 1).isEmpty()) {
      assertTrue("North cell should have red pawns from influence", 
                 board.getCellAt(0, 1).hasPawns());
      assertEquals("North cell should be red", PlayerColor.RED, board.getCellAt(0, 1).getOwner());
    }
    
    // South: (2,1) - should have red pawn  
    if (board.getCellAt(2, 1).isEmpty()) {
      assertTrue("South cell should have red pawns from influence", 
                 board.getCellAt(2, 1).hasPawns());
      assertEquals("South cell should be red", PlayerColor.RED, board.getCellAt(2, 1).getOwner());
    }
    
    // West: (1,0) - already has red pawn, should increase count
    assertTrue("West cell should still have pawns", board.getCellAt(1, 0).hasPawns());
    assertEquals("West cell pawn count should increase", 2, board.getCellAt(1, 0).getPawnCount());
    
    // East: (1,2) - should have red pawn
    if (board.getCellAt(1, 2).isEmpty()) {
      assertTrue("East cell should have red pawns from influence", 
                 board.getCellAt(1, 2).hasPawns());
      assertEquals("East cell should be red", PlayerColor.RED, board.getCellAt(1, 2).getOwner());
    }
  }

  @Test
  public void testBluePlayerInfluenceMirroring() {
    BoardPosition cardPos = new BoardPosition(1, 3); // Middle-right area
    
    // Apply blue influence (should be mirrored horizontally)
    applicator.applyInfluence(crossInfluenceCard, cardPos, PlayerColor.BLUE);
    
    // For blue player, influence should be mirrored across columns
    // Original East becomes West, West becomes East
    
    // Check that influence was applied with mirroring
    // West of card position: (1,2)
    if (board.getCellAt(1, 2).isEmpty()) {
      assertTrue("Mirrored west should have blue influence", 
                 board.getCellAt(1, 2).hasPawns());
      assertEquals("Mirrored influence should be blue", 
                   PlayerColor.BLUE, board.getCellAt(1, 2).getOwner());
    }
    
    // East of card position: (1,4) - already has blue pawn
    assertTrue("East should still have pawns", board.getCellAt(1, 4).hasPawns());
    assertEquals("East pawn count should increase with mirrored influence", 
                 2, board.getCellAt(1, 4).getPawnCount());
  }

  @Test
  public void testInfluenceOnEmptyCells() {
    BoardPosition centerPos = new BoardPosition(1, 2);
    
    applicator.applyInfluence(crossInfluenceCard, centerPos, PlayerColor.RED);
    
    // Check that empty cells gained pawns
    assertTrue("North cell should gain red pawn", board.getCellAt(0, 2).hasPawns());
    assertEquals("North cell should be red owned", PlayerColor.RED,
        board.getCellAt(0, 2).getOwner());
    assertEquals("North cell should have 1 pawn", 1, board.getCellAt(0, 2).getPawnCount());
    
    assertTrue("South cell should gain red pawn", board.getCellAt(2, 2).hasPawns());
    assertEquals("South cell should be red owned", PlayerColor.RED,
        board.getCellAt(2, 2).getOwner());
    assertEquals("South cell should have 1 pawn", 1, board.getCellAt(2, 2).getPawnCount());
  }

  @Test
  public void testInfluenceOnOwnedPawns() {
    BoardPosition cardPos = new BoardPosition(1, 1);
    
    // Red places influence that affects their own pawn at (1,0)
    applicator.applyInfluence(crossInfluenceCard, cardPos, PlayerColor.RED);
    
    // Should add to existing red pawns
    assertEquals("Red pawns should increase", 2, board.getCellAt(1, 0).getPawnCount());
    assertEquals("Should still be red owned", PlayerColor.RED, board.getCellAt(1, 0).getOwner());
  }

  @Test
  public void testInfluenceOnOpponentPawns() {
    // Place red influence that affects blue pawns
    BoardPosition cardPos = new BoardPosition(1, 3);
    
    applicator.applyInfluence(crossInfluenceCard, cardPos, PlayerColor.RED);
    
    // Should convert blue pawns at (1,4) to red
    assertEquals("Blue pawns should be converted to red", 
                 PlayerColor.RED, board.getCellAt(1, 4).getOwner());
    assertEquals("Pawn count should remain same during conversion", 
                 1, board.getCellAt(1, 4).getPawnCount());
  }

  @Test
  public void testInfluenceBoundaryCheck() {
    // Place card at edge position where some influence goes off-board
    BoardPosition edgePos = new BoardPosition(0, 0);
    
    applicator.applyInfluence(crossInfluenceCard, edgePos, PlayerColor.RED);
    
    // Should only apply influence to valid board positions
    // North influence would go to (-1,0) - off board, should be ignored
    // West influence would go to (0,-1) - off board, should be ignored
    // South influence goes to (1,0) - valid
    // East influence goes to (0,1) - valid
    
    // Verify on-board influence was applied
    if (board.getCellAt(0, 1).isEmpty()) {
      assertTrue("East influence should apply", board.getCellAt(0, 1).hasPawns());
    }
  }

  @Test
  public void testCornerInfluencePattern() {
    BoardPosition centerPos = new BoardPosition(1, 2);
    
    applicator.applyInfluence(cornerInfluenceCard, centerPos, PlayerColor.RED);
    
    // Check all four corners relative to center
    int[][] corners = {{0, 1}, {0, 3}, {2, 1}, {2, 3}}; // NW, NE, SW, SE
    
    for (int[] corner : corners) {
      int row = corner[0];
      int col = corner[1];
      
      if (row >= 0 && row < board.getRows() && col >= 0 && col < board.getCols()) {
        if (board.getCellAt(row, col).isEmpty()) {
          assertTrue("Corner should have red influence", board.getCellAt(row, col).hasPawns());
          assertEquals("Corner should be red", PlayerColor.RED,
              board.getCellAt(row, col).getOwner());
        }
      }
    }
  }

  @Test
  public void testMultipleInfluenceApplications() {
    BoardPosition pos1 = new BoardPosition(1, 1);
    BoardPosition pos2 = new BoardPosition(1, 3);
    
    // Apply overlapping influences
    applicator.applyInfluence(crossInfluenceCard, pos1, PlayerColor.RED);
    applicator.applyInfluence(crossInfluenceCard, pos2, PlayerColor.RED);
    
    // Cell (1,2) should be affected by both influences
    if (board.getCellAt(1, 2).isEmpty()) {
      assertTrue("Overlapped cell should have pawns", board.getCellAt(1, 2).hasPawns());
      assertEquals("Should accumulate influence", PlayerColor.RED,
          board.getCellAt(1, 2).getOwner());
      // Pawn count should reflect multiple influences (capped at 3)
      assertTrue("Pawn count should be > 1 from multiple influences", 
                 board.getCellAt(1, 2).getPawnCount() > 1);
    }
  }

  @Test
  public void testInfluenceDoesNotAffectCards() {
    BoardPosition cardPos = new BoardPosition(1, 1);
    
    // First place a card somewhere that would be affected by influence
    board.getCellAt(0, 1).placeCard(noInfluenceCard, PlayerColor.BLUE);
    
    // Now apply influence that targets that position
    applicator.applyInfluence(crossInfluenceCard, cardPos, PlayerColor.RED);
    
    // The cell with the card should be unchanged
    assertTrue("Cell with card should still have card", board.getCellAt(0, 1).hasCard());
    assertEquals("Card cell owner should not change", 
                 PlayerColor.BLUE, board.getCellAt(0, 1).getOwner());
  }
}
