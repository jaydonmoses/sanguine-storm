package sanguine.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;


/**
 * Test class for the BoardPosition class.
 * Tests constructor, getters, offsetTo method, equals, and hashCode.
 */
public class BoardPositionTest {

  @Test
  public void testConstructorAndGetters() {
    BoardPosition pos = new BoardPosition(3, 5);
    
    assertEquals("Row should be 3", 3, pos.getRow());
    assertEquals("Column should be 5", 5, pos.getCol());
  }

  @Test
  public void testConstructorWithZero() {
    BoardPosition pos = new BoardPosition(0, 0);
    
    assertEquals("Row should be 0", 0, pos.getRow());
    assertEquals("Column should be 0", 0, pos.getCol());
  }

  @Test
  public void testConstructorWithNegative() {
    BoardPosition pos = new BoardPosition(-1, -2);
    
    assertEquals("Row should be -1", -1, pos.getRow());
    assertEquals("Column should be -2", -2, pos.getCol());
  }

  @Test
  public void testOffsetToSamePosition() {
    BoardPosition pos1 = new BoardPosition(2, 3);
    BoardPosition pos2 = new BoardPosition(2, 3);
    
    BoardPosition offset = pos1.offsetTo(pos2);
    
    assertEquals("Offset row should be 0", 0, offset.getRow());
    assertEquals("Offset col should be 0", 0, offset.getCol());
  }

  @Test
  public void testOffsetToPositive() {
    BoardPosition pos1 = new BoardPosition(1, 2);
    BoardPosition pos2 = new BoardPosition(4, 6);
    
    BoardPosition offset = pos1.offsetTo(pos2);
    
    assertEquals("Offset row should be 3", 3, offset.getRow());
    assertEquals("Offset col should be 4", 4, offset.getCol());
  }

  @Test
  public void testOffsetToNegative() {
    BoardPosition pos1 = new BoardPosition(5, 7);
    BoardPosition pos2 = new BoardPosition(2, 3);
    
    BoardPosition offset = pos1.offsetTo(pos2);
    
    assertEquals("Offset row should be -3", -3, offset.getRow());
    assertEquals("Offset col should be -4", -4, offset.getCol());
  }

  @Test
  public void testOffsetToMixed() {
    BoardPosition pos1 = new BoardPosition(3, 1);
    BoardPosition pos2 = new BoardPosition(1, 5);
    
    BoardPosition offset = pos1.offsetTo(pos2);
    
    assertEquals("Offset row should be -2", -2, offset.getRow());
    assertEquals("Offset col should be 4", 4, offset.getCol());
  }

  @Test
  public void testEquals() {
    BoardPosition pos1 = new BoardPosition(2, 3);
    BoardPosition pos2 = new BoardPosition(2, 3);

    // Test reflexivity
    assertEquals("Position should equal itself", pos1, pos1);

    // Test symmetry
    assertEquals("Positions with same coordinates should be equal", pos1, pos2);
    assertEquals("Positions with same coordinates should be equal", pos2, pos1);

    // Test inequality
    BoardPosition pos3 = new BoardPosition(3, 2);
    BoardPosition pos4 = new BoardPosition(2, 4);
    assertNotEquals("Positions with different rows should not be equal", pos1, pos3);
    assertNotEquals("Positions with different columns should not be equal", pos1, pos4);
    
    // Test with null
    assertNotEquals("Position should not equal null", pos1, null);
    
    // Test with different class
    assertNotEquals("Position should not equal different class", pos1, "not a position");
  }

  @Test
  public void testHashCode() {
    BoardPosition pos1 = new BoardPosition(2, 3);
    BoardPosition pos2 = new BoardPosition(2, 3);
    BoardPosition pos3 = new BoardPosition(3, 2);
    
    // Equal objects should have equal hash codes
    assertEquals("Equal positions should have equal hash codes", 
                 pos1.hashCode(), pos2.hashCode());
    
    // Different objects should ideally have different hash codes (not guaranteed, but likely)
    assertNotEquals("Different positions should likely have different hash codes", 
                    pos1.hashCode(), pos3.hashCode());
  }

  @Test
  public void testToString() {
    BoardPosition pos = new BoardPosition(2, 3);
    String toString = pos.toString();
    
    assertNotNull("toString should not return null", toString);
    assertTrue("toString should contain row value", toString.contains("2"));
    assertTrue("toString should contain column value", toString.contains("3"));
  }

  @Test
  public void testImmutability() {
    BoardPosition pos = new BoardPosition(2, 3);
    
    int originalRow = pos.getRow();
    int originalCol = pos.getCol();
    
    // Create offset - this should not modify the original position
    BoardPosition other = new BoardPosition(5, 7);
    pos.offsetTo(other);
    
    // Original position should be unchanged
    assertEquals("Row should remain unchanged", originalRow, pos.getRow());
    assertEquals("Column should remain unchanged", originalCol, pos.getCol());
  }

  @Test
  public void testOffsetChaining() {
    BoardPosition origin = new BoardPosition(0, 0);
    BoardPosition pos1 = new BoardPosition(2, 3);
    BoardPosition pos2 = new BoardPosition(5, 1);
    
    // Test that offset calculation is consistent
    BoardPosition offset1 = origin.offsetTo(pos1); // (2, 3)
    BoardPosition totalOffset = origin.offsetTo(pos2); // (5, 1)

    assertEquals("Total offset row should match direct calculation",
                 5, totalOffset.getRow());
    assertEquals("Total offset col should match direct calculation",
                 1, totalOffset.getCol());

    BoardPosition offset2 = pos1.offsetTo(pos2);   // (3, -2)
    // Verify individual offsets
    assertEquals("First offset should be (2, 3)", 2, offset1.getRow());
    assertEquals("First offset should be (2, 3)", 3, offset1.getCol());
    assertEquals("Second offset should be (3, -2)", 3, offset2.getRow());
    assertEquals("Second offset should be (3, -2)", -2, offset2.getCol());
  }

  @Test
  public void testBoundaryValues() {
    // Test with Integer.MAX_VALUE and Integer.MIN_VALUE
    BoardPosition maxPos = new BoardPosition(Integer.MAX_VALUE, Integer.MAX_VALUE);
    BoardPosition minPos = new BoardPosition(Integer.MIN_VALUE, Integer.MIN_VALUE);
    
    assertEquals("Max position row should be MAX_VALUE", Integer.MAX_VALUE, maxPos.getRow());
    assertEquals("Max position col should be MAX_VALUE", Integer.MAX_VALUE, maxPos.getCol());
    assertEquals("Min position row should be MIN_VALUE", Integer.MIN_VALUE, minPos.getRow());
    assertEquals("Min position col should be MIN_VALUE", Integer.MIN_VALUE, minPos.getCol());
  }

  @Test
  public void testOffsetSymmetry() {
    BoardPosition pos1 = new BoardPosition(3, 4);
    BoardPosition pos2 = new BoardPosition(7, 2);
    
    BoardPosition offset1to2 = pos1.offsetTo(pos2);
    BoardPosition offset2to1 = pos2.offsetTo(pos1);
    
    // Offsets should be negatives of each other
    assertEquals("Reverse offset row should be negative", 
                 -offset1to2.getRow(), offset2to1.getRow());
    assertEquals("Reverse offset col should be negative", 
                 -offset1to2.getCol(), offset2to1.getCol());
  }

  @Test
  public void testGameScenarios() {
    // Test typical board positions for a 3x5 game
    BoardPosition topLeft = new BoardPosition(0, 0);
    BoardPosition topRight = new BoardPosition(0, 4);
    BoardPosition bottomLeft = new BoardPosition(2, 0);
    BoardPosition bottomRight = new BoardPosition(2, 4);

    // Test offsets between corners
    BoardPosition topOffset = topLeft.offsetTo(topRight);
    assertEquals("Top offset should be (0, 4)", 0, topOffset.getRow());
    assertEquals("Top offset should be (0, 4)", 4, topOffset.getCol());

    BoardPosition center = new BoardPosition(1, 2);
    BoardPosition diagonalOffset = topLeft.offsetTo(bottomRight);
    assertEquals("Diagonal offset should be (2, 4)", 2, diagonalOffset.getRow());
    assertEquals("Diagonal offset should be (2, 4)", 4, diagonalOffset.getCol());
    
    // Test offset to center from corner
    BoardPosition centerOffset = topLeft.offsetTo(center);
    assertEquals("Center offset should be (1, 2)", 1, centerOffset.getRow());
    assertEquals("Center offset should be (1, 2)", 2, centerOffset.getCol());
  }
}