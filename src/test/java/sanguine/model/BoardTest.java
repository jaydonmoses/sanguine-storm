package sanguine.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Test class for the Board class.
 * Tests board initialization, dimension validation, and cell access using available methods.
 */
public class BoardTest {

  @Test
  public void testValidBoardCreation() {
    Board board = new Board(3, 5);
    
    assertEquals("Board should have 3 rows", 3, board.getRows());
    assertEquals("Board should have 5 columns", 5, board.getCols());
  }

  @Test
  public void testMinimumValidBoard() {
    Board board = new Board(1, 3);
    
    assertEquals("Minimum board should have 1 row", 1, board.getRows());
    assertEquals("Minimum board should have 3 columns", 3, board.getCols());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testInvalidRowsZero() {
    new Board(0, 5);
  }

  @Test(expected = IllegalArgumentException.class)  
  public void testInvalidRowsNegative() {
    new Board(-1, 5);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testInvalidColumnsEven() {
    new Board(3, 4); // Even number of columns should fail
  }

  @Test(expected = IllegalArgumentException.class)
  public void testInvalidColumnsOne() {
    new Board(3, 1); // Too few columns should fail
  }

  @Test(expected = IllegalArgumentException.class)
  public void testInvalidColumnsZero() {
    new Board(3, 0);
  }

  @Test
  public void testCellAccess() {
    Board board = new Board(3, 5);
    
    // Test all valid positions can be accessed
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 5; col++) {
        Cell cell = board.getCellAt(row, col);
        assertNotNull("Cell should not be null at position (" + row + "," + col + ")", cell);
        
        // First column has Red pawns, last column has Blue pawns
        if (col == 0 || col == 4) {
          assertFalse("Edge cells should not be empty (have starting pawns)", cell.isEmpty());
        } else {
          assertTrue("Middle cells should start empty", cell.isEmpty());
        }
        
        assertFalse("All cells should not have cards initially", cell.hasCard());
      }
    }
  }

  @Test(expected = IndexOutOfBoundsException.class)
  public void testInvalidRowAccess() {
    Board board = new Board(3, 5);
    board.getCellAt(-1, 0); // Invalid row
  }

  @Test(expected = IndexOutOfBoundsException.class)
  public void testInvalidColumnAccess() {
    Board board = new Board(3, 5);
    board.getCellAt(0, -1); // Invalid column
  }

  @Test(expected = IndexOutOfBoundsException.class)
  public void testRowOutOfBounds() {
    Board board = new Board(3, 5);
    board.getCellAt(3, 0); // Row 3 doesn't exist (0-2 are valid)
  }

  @Test(expected = IndexOutOfBoundsException.class)
  public void testColumnOutOfBounds() {
    Board board = new Board(3, 5);
    board.getCellAt(0, 5); // Column 5 doesn't exist (0-4 are valid)
  }

  @Test
  public void testBoardDimensions() {
    // Test various valid board sizes
    Board small = new Board(1, 3);
    assertEquals("Small board rows", 1, small.getRows());
    assertEquals("Small board cols", 3, small.getCols());

    Board medium = new Board(5, 7);
    assertEquals("Medium board rows", 5, medium.getRows());
    assertEquals("Medium board cols", 7, medium.getCols());

    Board large = new Board(10, 15);
    assertEquals("Large board rows", 10, large.getRows());
    assertEquals("Large board cols", 15, large.getCols());
  }

  @Test
  public void testBoardConsistency() {
    Board board = new Board(4, 7);
    
    // Verify that getCellAt returns consistent results
    Cell cell1 = board.getCellAt(2, 3);
    Cell cell2 = board.getCellAt(2, 3);
    
    assertSame("Same position should return same cell reference", cell1, cell2);
  }

  @Test
  public void testBoardBoundaryPositions() {
    Board board = new Board(3, 5);
    
    // Test corner positions
    assertNotNull("Top-left corner", board.getCellAt(0, 0));
    assertNotNull("Top-right corner", board.getCellAt(0, 4));
    assertNotNull("Bottom-left corner", board.getCellAt(2, 0));
    assertNotNull("Bottom-right corner", board.getCellAt(2, 4));
    
    // Test middle position
    assertNotNull("Center position", board.getCellAt(1, 2));
  }

  @Test
  public void testCellIndependence() {
    Board board = new Board(3, 3);
    
    // Get different cells
    Cell cell1 = board.getCellAt(0, 0);
    Cell cell2 = board.getCellAt(0, 1);
    Cell cell3 = board.getCellAt(1, 1);
    
    // Verify they are different objects
    assertNotSame("Different positions should have different cells", cell1, cell2);
    assertNotSame("Different positions should have different cells", cell1, cell3);
    assertNotSame("Different positions should have different cells", cell2, cell3);
  }
}