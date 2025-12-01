package sanguine.model;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;


/**
 * Test class for the Card class.
 * Tests constructor validation, getters, equals/hashCode, and class invariants.
 */
public class CardTest {

  private boolean[][] validInfluenceGrid;
  private boolean[][] invalidGridNullCenter;
  private boolean[][] invalidGridMultipleCenters;
  private boolean[][] invalidGridWrongSize;

  /**
   * Sets up multiple influence grids that will be used later on for tests.
   */
  @Before
  public void setUp() {
    // Valid influence grid - cross pattern with center at [2][2]
    validInfluenceGrid = new boolean[5][5];
    validInfluenceGrid[1][2] = true; // North
    validInfluenceGrid[3][2] = true; // South
    validInfluenceGrid[2][1] = true; // West
    validInfluenceGrid[2][3] = true; // East
    validInfluenceGrid[2][2] = false; // Center (card position)

    // Invalid - no center defined (all false)
    invalidGridNullCenter = new boolean[5][5];
    
    // Invalid - multiple centers
    invalidGridMultipleCenters = new boolean[5][5];
    invalidGridMultipleCenters[2][2] = false; // Valid center
    invalidGridMultipleCenters[1][1] = false; // Invalid additional "center"

    // Invalid - wrong size (4x4 instead of 5x5)
    invalidGridWrongSize = new boolean[4][4];
  }

  @Test
  public void testValidCardCreation() {
    Card card = new Card("TestCard", 2, 3, validInfluenceGrid);
    
    assertEquals("Name should match", "TestCard", card.getName());
    assertEquals("Cost should match", 2, card.getCost());
    assertEquals("Value should match", 3, card.getValue());
    
    // Test influence grid
    boolean[][] returnedGrid = card.getInfluenceGrid();
    assertNotNull("Influence grid should not be null", returnedGrid);
    assertEquals("Grid should be 5x5", 5, returnedGrid.length);
    assertEquals("Grid should be 5x5", 5, returnedGrid[0].length);
    
    // Verify influence pattern
    assertTrue("North should have influence", returnedGrid[1][2]);
    assertTrue("South should have influence", returnedGrid[3][2]);
    assertTrue("West should have influence", returnedGrid[2][1]);
    assertTrue("East should have influence", returnedGrid[2][3]);
    assertFalse("Center should not have influence (card position)", returnedGrid[2][2]);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testNullName() {
    new Card(null, 1, 1, validInfluenceGrid);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEmptyName() {
    new Card("", 1, 1, validInfluenceGrid);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testWhitespaceName() {
    new Card("   ", 1, 1, validInfluenceGrid);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCostTooLow() {
    new Card("TestCard", 0, 1, validInfluenceGrid);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCostTooHigh() {
    new Card("TestCard", 4, 1, validInfluenceGrid);
  }

  @Test
  public void testValidCosts() {
    // Test all valid cost values
    new Card("Cost1", 1, 1, validInfluenceGrid);
    new Card("Cost2", 2, 1, validInfluenceGrid);
    new Card("Cost3", 3, 1, validInfluenceGrid);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testValueZero() {
    new Card("TestCard", 1, 0, validInfluenceGrid);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testNegativeValue() {
    new Card("TestCard", 1, -1, validInfluenceGrid);
  }

  @Test
  public void testValidValues() {
    new Card("Value1", 1, 1, validInfluenceGrid);
    new Card("Value100", 1, 100, validInfluenceGrid);
    new Card("ValueMax", 1, Integer.MAX_VALUE, validInfluenceGrid);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testNullInfluenceGrid() {
    new Card("TestCard", 1, 1, null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testWrongSizeInfluenceGrid() {
    new Card("TestCard", 1, 1, invalidGridWrongSize);
  }

  @Test
  public void testInfluenceGridImmutability() {
    boolean[][] originalGrid = new boolean[5][5];
    originalGrid[1][2] = true;
    originalGrid[2][2] = false; // Center
    
    Card card = new Card("TestCard", 1, 1, originalGrid);
    
    // Modify original grid
    originalGrid[1][2] = false;
    
    // Card's grid should be unchanged
    assertTrue("Card's influence grid should be immutable", 
               card.getInfluenceGrid()[1][2]);
    
    // Modify returned grid
    boolean[][] returnedGrid = card.getInfluenceGrid();
    returnedGrid[1][2] = false;
    
    // Card's internal grid should still be unchanged
    assertTrue("Card's influence grid should be protected from external modification", 
               card.getInfluenceGrid()[1][2]);
  }

  @Test
  public void testEquals() {
    Card card1 = new Card("TestCard", 2, 3, validInfluenceGrid);
    Card card2 = new Card("TestCard", 2, 3, validInfluenceGrid);
    
    assertEquals("Cards with same parameters should be equal", card1, card2);
    
    // Test different names
    Card differentName = new Card("DifferentCard", 2, 3, validInfluenceGrid);
    assertNotEquals("Cards with different names should not be equal", card1, differentName);
    
    // Test different costs
    Card differentCost = new Card("TestCard", 1, 3, validInfluenceGrid);
    assertNotEquals("Cards with different costs should not be equal", card1, differentCost);
    
    // Test different values
    Card differentValue = new Card("TestCard", 2, 1, validInfluenceGrid);
    assertNotEquals("Cards with different values should not be equal", card1, differentValue);
  }

  @Test
  public void testHashCode() {
    Card card1 = new Card("TestCard", 2, 3, validInfluenceGrid);
    Card card2 = new Card("TestCard", 2, 3, validInfluenceGrid);
    
    assertEquals("Equal cards should have equal hash codes", 
                 card1.hashCode(), card2.hashCode());
  }

  @Test
  public void testToString() {
    Card card = new Card("TestCard", 2, 3, validInfluenceGrid);
    String toString = card.toString();
    
    assertNotNull("toString should not return null", toString);
    assertTrue("toString should contain card name", toString.contains("TestCard"));
    assertTrue("toString should contain cost", toString.contains("2"));
    assertTrue("toString should contain value", toString.contains("3"));
  }

  @Test
  public void testInfluenceGridValidation() {
    // Test grid with no influence at all (only center)
    boolean[][] noInfluence = new boolean[5][5];
    noInfluence[2][2] = false; // Just center
    
    Card card = new Card("NoInfluence", 1, 1, noInfluence);
    assertNotNull("Card with no influence should be valid", card);
    
    // Test grid with all positions having influence (except center)
    boolean[][] allInfluence = new boolean[5][5];
    for (int i = 0; i < 5; i++) {
      for (int j = 0; j < 5; j++) {
        allInfluence[i][j] = !(i == 2 && j == 2); // All true except center
      }
    }
    
    Card cardAll = new Card("AllInfluence", 3, 5, allInfluence);
    assertNotNull("Card with maximum influence should be valid", cardAll);
  }

  @Test
  public void testInfluenceGridCopy() {
    Card card = new Card("TestCard", 1, 1, validInfluenceGrid);
    
    boolean[][] grid1 = card.getInfluenceGrid();
    boolean[][] grid2 = card.getInfluenceGrid();
    
    // Should be different array instances but same content
    assertNotSame("Should return different array instances", grid1, grid2);
    assertArrayEquals("Content should be the same", grid1[0], grid2[0]);
    assertArrayEquals("Content should be the same", grid1[1], grid2[1]);
    assertArrayEquals("Content should be the same", grid1[2], grid2[2]);
    assertArrayEquals("Content should be the same", grid1[3], grid2[3]);
    assertArrayEquals("Content should be the same", grid1[4], grid2[4]);
  }

  @Test
  public void testInfluenceGridBoundaryValues() {
    // Test corners and edges
    boolean[][] cornerInfluence = new boolean[5][5];
    cornerInfluence[0][0] = true; // Top-left
    cornerInfluence[0][4] = true; // Top-right
    cornerInfluence[4][0] = true; // Bottom-left
    cornerInfluence[4][4] = true; // Bottom-right
    cornerInfluence[2][2] = false; // Center
    
    Card card = new Card("Corners", 2, 2, cornerInfluence);
    
    boolean[][] retrieved = card.getInfluenceGrid();
    assertTrue("Top-left corner should have influence", retrieved[0][0]);
    assertTrue("Top-right corner should have influence", retrieved[0][4]);
    assertTrue("Bottom-left corner should have influence", retrieved[4][0]);
    assertTrue("Bottom-right corner should have influence", retrieved[4][4]);
    assertFalse("Center should not have influence", retrieved[2][2]);
  }

  @Test
  public void testClassInvariants() {
    Card card = new Card("InvariantTest", 2, 5, validInfluenceGrid);
    
    // Test that invariants are maintained
    assertTrue("Cost should be in valid range", 
               card.getCost() >= 1 && card.getCost() <= 3);
    assertTrue("Value should be positive", card.getValue() > 0);
    assertNotNull("Name should not be null", card.getName());
    assertFalse("Name should not be empty", card.getName().trim().isEmpty());
    
    boolean[][] grid = card.getInfluenceGrid();
    assertNotNull("Influence grid should not be null", grid);
    assertEquals("Grid should be 5x5", 5, grid.length);
    for (int i = 0; i < 5; i++) {
      assertEquals("Each row should have 5 elements", 5, grid[i].length);
    }
    assertFalse("Center position should be false (card position)", grid[2][2]);
  }
}