package sanguine.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import sanguine.model.Card;
import sanguine.model.Influence;
import sanguine.model.PlayerColor;
import sanguine.model.SanguineModel;
import sanguine.model.SanguineModelImplementation;

/**
 * Test class for TextualView.
 * Tests rendering of various game states according to the specification.
 */
public class TextualViewTest {

  private TextualView view;
  private SanguineModel model;
  private List<Card> testDeck;

  /**
   * Set up test fixtures before each test method.
   */
  @Before
  public void setUp() {
    view = new TextualView();
    model = new SanguineModelImplementation();
    
    // Create a simple test deck
    boolean[][] basicInfluence = new boolean[5][5];
    basicInfluence[1][2] = true;  // North
    basicInfluence[3][2] = true;  // South
    basicInfluence[2][1] = true;  // West
    basicInfluence[2][3] = true;  // East
    basicInfluence[2][2] = false; // Center
    
    testDeck = new ArrayList<>();
    for (int i = 0; i < 15; i++) {
      testDeck.add(new Card("TestCard" + i, 1, i + 1, basicInfluence));
    }
  }

  @Test
  public void testRenderNull() {
    String result = view.render(null);
    assertEquals("Rendering null should return empty string", "", result);
  }

  @Test
  public void testRenderInitialBoard() {
    model.startGame(testDeck, testDeck, 3, 5, 5);
    
    String result = view.render(model);
    assertNotNull("Result should not be null", result);
    
    // Split into lines for analysis
    String[] lines = result.split("\n");
    assertEquals("Should have 3 lines for 3 rows", 3, lines.length);
    
    // Each line should follow pattern: redScore [cells] blueScore
    for (String line : lines) {
      assertTrue("Each line should contain spaces", line.contains(" "));
      
      // Should start with red score (initially 0)
      assertTrue("Should start with red score", line.startsWith("0 "));
      
      // Should end with blue score (initially 0)
      assertTrue("Should end with blue score", line.endsWith(" 0"));
    }
  }

  @Test
  public void testRenderInitialBoardCells() {
    model.startGame(testDeck, testDeck, 3, 5, 5);
    
    String result = view.render(model);
    String[] lines = result.split("\n");
    
    for (String line : lines) {
      // Extract the cell part (between the two scores)
      String[] parts = line.split(" ");
      assertTrue("Should have at least 3 parts (redScore, cells, blueScore)", 
                 parts.length >= 3);
      
      // The middle part should be the cells representation
      String cells = parts[1];
      assertEquals("Cells should be 5 characters long", 5, cells.length());
      
      // First character should be '1' (red pawn)
      assertEquals("First cell should have 1 red pawn", '1', cells.charAt(0));
      
      // Middle characters should be '_' (empty)
      assertEquals("Second cell should be empty", '_', cells.charAt(1));
      assertEquals("Third cell should be empty", '_', cells.charAt(2));
      assertEquals("Fourth cell should be empty", '_', cells.charAt(3));
      
      // Last character should be '1' (blue pawn)
      assertEquals("Last cell should have 1 blue pawn", '1', cells.charAt(4));
    }
  }

  @Test
  public void testRenderAfterCardPlacement() {
    model.startGame(testDeck, testDeck, 3, 5, 5);
    
    // Red places a card in the first cell
    model.placeCard(0, 0, 0);
    
    String result = view.render(model);
    String[] lines = result.split("\n");
    
    // Check first row - red should have a score now and 'R' should appear
    String firstLine = lines[0];
    String[] parts = firstLine.split(" ");
    
    // Red should have positive score
    int redScore = Integer.parseInt(parts[0]);
    assertTrue("Red should have positive score after placing card", redScore > 0);
    
    // First cell should now be 'R' (red card)
    String cells = parts[1];
    assertEquals("First cell should have red card", 'R', cells.charAt(0));
  }

  @Test
  public void testRenderDifferentBoardSizes() {
    // Test with minimum board size
    List<Card> smallDeck = new ArrayList<>();
    boolean[][] noInfluence = new boolean[5][5];
    noInfluence[2][2] = false;
    
    for (int i = 0; i < 3; i++) {
      smallDeck.add(new Card("Small" + i, 1, 1, noInfluence));
    }
    
    model.startGame(smallDeck, smallDeck, 1, 3, 1);
    
    String result = view.render(model);
    String[] lines = result.split("\n");
    
    assertEquals("Should have 1 line for 1 row", 1, lines.length);
    
    String line = lines[0];
    String[] parts = line.split(" ");
    String cells = parts[1];
    assertEquals("Should have 3 cells", 3, cells.length());
  }

  @Test
  public void testRenderMultiplePawns() {
    model.startGame(testDeck, testDeck, 3, 5, 5);
    
    // This test assumes we can create a scenario with multiple pawns
    // In practice, you'd need to place cards with influence to create this
    // For now, we test the initial state and verify the format
    
    String result = view.render(model);
    assertNotNull("Result should not be null", result);
    assertTrue("Result should contain cell representations", result.contains("1___1"));
  }

  @Test
  public void testRenderEmptyCells() {
    model.startGame(testDeck, testDeck, 3, 5, 5);
    
    String result = view.render(model);
    
    // Check that middle cells are represented as empty ('_')
    assertTrue("Should contain empty cells", result.contains("_"));
    
    // Count underscores - should have 9 (3 rows × 3 middle cells each)
    long underscoreCount = result.chars().filter(ch -> ch == '_').count();
    assertEquals("Should have 9 empty cells", 9, underscoreCount);
  }

  @Test
  public void testRenderScores() {
    model.startGame(testDeck, testDeck, 3, 5, 5);
    
    String result = view.render(model);
    String[] lines = result.split("\n");
    
    for (String line : lines) {
      // Each line should start and end with scores
      assertTrue("Line should start with digit (red score)", 
                 Character.isDigit(line.charAt(0)));
      assertTrue("Line should end with digit (blue score)", 
                 Character.isDigit(line.charAt(line.length() - 1)));
    }
  }

  @Test
  public void testRenderFormat() {
    model.startGame(testDeck, testDeck, 3, 5, 5);
    
    String result = view.render(model);
    
    // Test the expected format from assignment: "2 RR__3 0"
    // Initial state should be: "0 1___1 0" for each row
    String[] lines = result.split("\n");
    
    for (String line : lines) {
      // Should match pattern: digit space cells space digit
      assertTrue("Should match expected format", 
                 line.matches("\\d+ .{5} \\d+"));
    }
  }

  @Test
  public void testRenderConsistency() {
    model.startGame(testDeck, testDeck, 3, 5, 5);
    
    // Render multiple times - should be identical
    String result1 = view.render(model);
    String result2 = view.render(model);
    
    assertEquals("Multiple renders of same state should be identical", 
                 result1, result2);
  }

  @Test
  public void testRenderAfterGameEnd() {
    model.startGame(testDeck, testDeck, 3, 5, 5);
    
    // End the game by having both players pass
    model.pass();
    model.pass();
    
    assertTrue("Game should be over", model.isGameOver());
    
    String result = view.render(model);
    assertNotNull("Should still render after game ends", result);
    
    // Should still show the final board state
    String[] lines = result.split("\n");
    assertEquals("Should still have 3 lines", 3, lines.length);
  }

  @Test
  public void testRenderWithBothPlayerCards() {
    model.startGame(testDeck, testDeck, 3, 5, 5);
    
    // Red places a card
    model.placeCard(0, 0, 0);
    
    // Blue places a card
    model.placeCard(0, 4, 0);
    
    String result = view.render(model);
    String[] lines = result.split("\n");
    String firstLine = lines[0];
    String[] parts = firstLine.split(" ");
    String cells = parts[1];
    
    // Should have both R and B cards
    assertEquals("Should have red card", 'R', cells.charAt(0));
    assertEquals("Should have blue card", 'B', cells.charAt(4));
    
    // Both players should have positive scores
    int redScore = Integer.parseInt(parts[0]);
    int blueScore = Integer.parseInt(parts[2]);
    assertTrue("Red should have positive score", redScore > 0);
    assertTrue("Blue should have positive score", blueScore > 0);
  }
}