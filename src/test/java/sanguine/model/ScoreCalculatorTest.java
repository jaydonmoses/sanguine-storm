package sanguine.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

/**
 * Test class for ScoreCalculator.
 * Tests row scoring, total scoring, and winner determination logic.
 */
public class ScoreCalculatorTest {

  private Board board;
  private ScoreCalculator calculator;
  private Card lowValueCard;
  private Card highValueCard;

  /**
   * Set up test fixtures before each test method.
   */
  @Before
  public void setUp() {
    board = new Board(3, 5);
    calculator = new ScoreCalculator(board);
    
    // Create test cards with different values
    boolean[][] basicInfluence = new boolean[5][5];
    basicInfluence[2][2] = false; // Center
    
    lowValueCard = new Card("LowCard", 1, 2, basicInfluence);
    highValueCard = new Card("HighCard", 1, 5, basicInfluence);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testNullBoard() {
    new ScoreCalculator(null);
  }

  @Test
  public void testInitialScores() {
    // Initially, all scores should be 0
    assertEquals("Initial red total score should be 0", 
                 0, calculator.calculateTotalScore(PlayerColor.RED));
    assertEquals("Initial blue total score should be 0", 
                 0, calculator.calculateTotalScore(PlayerColor.BLUE));
    
    // All rows should have 0 scores
    for (int row = 0; row < board.getRows(); row++) {
      assertEquals("Initial red row score should be 0", 
                   0, board.calculateRowScore(row, PlayerColor.RED));
      assertEquals("Initial blue row score should be 0", 
                   0, board.calculateRowScore(row, PlayerColor.BLUE));
    }
  }

  @Test
  public void testRowWinnerWithSingleCard() {
    // Place a red card in first row
    board.getCellAt(0, 0).placeCard(lowValueCard, PlayerColor.RED);
    
    // Red should win row 0, blue should get 0 points for that row
    int redTotal = calculator.calculateTotalScore(PlayerColor.RED);
    int blueTotal = calculator.calculateTotalScore(PlayerColor.BLUE);
    
    assertTrue("Red should have positive score", redTotal > 0);
    assertEquals("Blue should have 0 score", 0, blueTotal);
    assertEquals("Red total should equal their row score", 
                 board.calculateRowScore(0, PlayerColor.RED), redTotal);
  }

  @Test
  public void testTiedRowScore() {
    // Place equal value cards for both players in same row
    board.getCellAt(0, 0).placeCard(lowValueCard, PlayerColor.RED);
    board.getCellAt(0, 4).placeCard(lowValueCard, PlayerColor.BLUE);
    
    // Both should get 0 points for tied row
    int redTotal = calculator.calculateTotalScore(PlayerColor.RED);
    int blueTotal = calculator.calculateTotalScore(PlayerColor.BLUE);
    
    assertEquals("Red should get 0 for tied row", 0, redTotal);
    assertEquals("Blue should get 0 for tied row", 0, blueTotal);
  }

  @Test
  public void testMultipleRowsWithDifferentWinners() {
    // Red wins row 0 with high value card
    board.getCellAt(0, 0).placeCard(highValueCard, PlayerColor.RED);
    
    // Blue wins row 1 with high value card  
    board.getCellAt(1, 4).placeCard(highValueCard, PlayerColor.BLUE);
    
    // Row 2 remains scoreless
    
    int redTotal = calculator.calculateTotalScore(PlayerColor.RED);
    int blueTotal = calculator.calculateTotalScore(PlayerColor.BLUE);
    
    assertEquals("Red should get points from row 0", 
                 highValueCard.getValue(), redTotal);
    assertEquals("Blue should get points from row 1", 
                 highValueCard.getValue(), blueTotal);
  }

  @Test
  public void testMultipleCardsInSameRow() {
    // Red places two cards in row 0
    board.getCellAt(0, 0).placeCard(lowValueCard, PlayerColor.RED);
    // Simulate placing another red card (would need valid game state)
    // For this test, we'll assume the board allows multiple cards per player per row
    
    // Blue places one high value card in same row
    board.getCellAt(0, 4).placeCard(highValueCard, PlayerColor.BLUE);
    
    int redRowScore = board.calculateRowScore(0, PlayerColor.RED);
    int blueRowScore = board.calculateRowScore(0, PlayerColor.BLUE);
    
    // Verify scoring logic
    if (blueRowScore > redRowScore) {
      assertEquals("Blue should win with higher total", 
                   blueRowScore, calculator.calculateTotalScore(PlayerColor.BLUE));
      assertEquals("Red should get 0 for losing row", 
                   0, calculator.calculateTotalScore(PlayerColor.RED));
    } else if (redRowScore > blueRowScore) {
      assertEquals("Red should win with higher total", 
                   redRowScore, calculator.calculateTotalScore(PlayerColor.RED));
      assertEquals("Blue should get 0 for losing row", 
                   0, calculator.calculateTotalScore(PlayerColor.BLUE));
    } else {
      assertEquals("Both should get 0 for tied row", 
                   0, calculator.calculateTotalScore(PlayerColor.RED));
      assertEquals("Both should get 0 for tied row", 
                   0, calculator.calculateTotalScore(PlayerColor.BLUE));
    }
  }

  @Test
  public void testScoreConsistency() {
    // Place some cards and verify scores are consistent
    board.getCellAt(0, 0).placeCard(lowValueCard, PlayerColor.RED);
    board.getCellAt(1, 4).placeCard(highValueCard, PlayerColor.BLUE);
    
    // Calculate multiple times - should be same
    int redScore1 = calculator.calculateTotalScore(PlayerColor.RED);
    int redScore2 = calculator.calculateTotalScore(PlayerColor.RED);
    int blueScore1 = calculator.calculateTotalScore(PlayerColor.BLUE);
    int blueScore2 = calculator.calculateTotalScore(PlayerColor.BLUE);
    
    assertEquals("Red scores should be consistent", redScore1, redScore2);
    assertEquals("Blue scores should be consistent", blueScore1, blueScore2);
  }

  @Test
  public void testLargerBoard() {
    Board largeBoard = new Board(5, 7);
    ScoreCalculator largeCalculator = new ScoreCalculator(largeBoard);
    
    // Initially all scores should be 0
    assertEquals("Large board initial red score should be 0", 
                 0, largeCalculator.calculateTotalScore(PlayerColor.RED));
    assertEquals("Large board initial blue score should be 0", 
                 0, largeCalculator.calculateTotalScore(PlayerColor.BLUE));
    
    // Place a card and verify scoring works
    largeBoard.getCellAt(2, 0).placeCard(highValueCard, PlayerColor.RED);
    
    int redScore = largeCalculator.calculateTotalScore(PlayerColor.RED);
    assertTrue("Red should have positive score on large board", redScore > 0);
  }

  @Test
  public void testRowScoreCalculation() {
    // This test verifies the board's row score calculation works with the calculator
    board.getCellAt(0, 0).placeCard(lowValueCard, PlayerColor.RED);
    
    int directRowScore = board.calculateRowScore(0, PlayerColor.RED);
    int calculatorTotalScore = calculator.calculateTotalScore(PlayerColor.RED);
    
    assertEquals("Direct row score should match calculator total for single row", 
                 directRowScore, calculatorTotalScore);
  }

  @Test
  public void testNoCardsScenario() {
    // Board with only pawns, no cards - all scores should be 0
    assertEquals("No cards should mean 0 red score", 
                 0, calculator.calculateTotalScore(PlayerColor.RED));
    assertEquals("No cards should mean 0 blue score", 
                 0, calculator.calculateTotalScore(PlayerColor.BLUE));
  }

  @Test
  public void testWinnerDetermination() {
    // Red gets higher score
    board.getCellAt(0, 0).placeCard(highValueCard, PlayerColor.RED);
    board.getCellAt(1, 4).placeCard(lowValueCard, PlayerColor.BLUE);
    
    int redScore = calculator.calculateTotalScore(PlayerColor.RED);
    int blueScore = calculator.calculateTotalScore(PlayerColor.BLUE);
    
    assertTrue("Red should have higher score", redScore > blueScore);
    
    // Verify the winner would be red
    PlayerColor winner = (redScore > blueScore) ? PlayerColor.RED : 
                        (blueScore > redScore) ? PlayerColor.BLUE : null;
    assertEquals("Winner should be red", PlayerColor.RED, winner);
  }
}
