package sanguine.model;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

/**
 * Test class for the Cell class.
 * Tests cell state transitions using only available public methods.
 */
public class CellTest {

  private Cell cell;
  private Card testCard;

  /**
   * Setting up for future tests.
   */
  @Before
  public void setUp() {
    cell = new Cell();
    
    // Create a test card for card placement tests
    boolean[][] basicInfluence = new boolean[5][5];
    basicInfluence[2][2] = true; // Center must be true for valid card
    testCard = new Card("TestCard", 2, 3, basicInfluence);
  }

  @Test
  public void testEmptyCell() {
    // Test initial empty state using only available public methods
    assertTrue("New cell should be empty", cell.isEmpty());
    assertFalse("New cell should not have card", cell.hasCard());
  }

  @Test
  public void testPlaceCard() {
    // Test card placement
    cell.placeCard(testCard, PlayerColor.RED);
    
    assertFalse("Cell should no longer be empty", cell.isEmpty());
    assertTrue("Cell should have card", cell.hasCard());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testPlaceCardNull() {
    cell.placeCard(null, PlayerColor.RED);
  }

  @Test(expected = IllegalStateException.class) 
  public void testPlaceCardOnOccupiedCell() {
    // First place a card
    cell.placeCard(testCard, PlayerColor.RED);
    
    // Try to place another card - should fail
    boolean[][] anotherInfluence = new boolean[5][5];
    anotherInfluence[1][1] = true;
    Card anotherCard = new Card("AnotherCard", 1, 2, anotherInfluence);
    cell.placeCard(anotherCard, PlayerColor.BLUE);
  }

  @Test
  public void testCellStateInvariants() {
    // Test empty state invariants
    assertTrue("Empty cell should be empty and have no card", 
               cell.isEmpty() && !cell.hasCard());

    // Test card state invariants
    cell.placeCard(testCard, PlayerColor.RED);
    assertTrue("Card cell should not be empty and should have card", 
               !cell.isEmpty() && cell.hasCard());
  }

  @Test
  public void testMultipleCardsValidation() {
    // Create different valid cards
    boolean[][] influence1 = new boolean[5][5];
    influence1[0][0] = true;
    Card card1 = new Card("Card1", 1, 1, influence1);

    boolean[][] influence2 = new boolean[5][5]; 
    influence2[4][4] = true;

    // Test first card placement
    cell.placeCard(card1, PlayerColor.RED);
    assertTrue("Should have card after placement", cell.hasCard());
    assertFalse("Should not be empty after placement", cell.isEmpty());

    Card card2 = new Card("Card2", 2, 2, influence2);

    // Create new cell for second card test
    Cell cell2 = new Cell();
    cell2.placeCard(card2, PlayerColor.BLUE);
    assertTrue("Second cell should have card", cell2.hasCard());
    assertFalse("Second cell should not be empty", cell2.isEmpty());
  }
}