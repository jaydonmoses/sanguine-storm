package sanguine.reader;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import sanguine.model.Card;

/**
 * Test class for DeckReader, CardParser, and InfluenceGridParser.
 * Tests file reading functionality with valid and invalid files.
 */
public class DeckReaderTest {

  private DeckReader deckReader;
  private String testResourcesPath;

  /**
   * Set up test fixtures before each test method.
   */
  @Before
  public void setUp() {
    deckReader = new DeckReader();
    // Get the path to test resources
    testResourcesPath = "src" + File.separator + "test" + File.separator + "resources"
        + File.separator;
  }

  @Test
  public void testReadValidDeck() throws IOException {
    String validDeckPath = testResourcesPath + "valid_deck.txt";
    
    List<Card> cards = deckReader.readDeck(validDeckPath);
    
    assertNotNull("Cards list should not be null", cards);
    assertEquals("Should have 2 cards", 2, cards.size());
    
    // Test first card
    Card firstCard = cards.get(0);
    assertEquals("First card name should be Security", "Security", firstCard.getName());
    assertEquals("First card cost should be 1", 1, firstCard.getCost());
    assertEquals("First card value should be 2", 2, firstCard.getValue());
    
    // Test first card's influence grid
    boolean[][] firstGrid = firstCard.getInfluenceGrid();
    assertFalse("Center should be false", firstGrid[2][2]);
    assertTrue("Should have influence above center", firstGrid[1][2]);
    assertTrue("Should have influence below center", firstGrid[3][2]);
    assertTrue("Should have influence left of center", firstGrid[2][1]);
    assertTrue("Should have influence right of center", firstGrid[2][3]);
    
    // Test second card
    Card secondCard = cards.get(1);
    assertEquals("Second card name should be TestCard", "TestCard", secondCard.getName());
    assertEquals("Second card cost should be 2", 2, secondCard.getCost());
    assertEquals("Second card value should be 3", 3, secondCard.getValue());
    
    // Test second card's influence grid (should be mostly influence)
    boolean[][] secondGrid = secondCard.getInfluenceGrid();
    assertFalse("Center should be false", secondGrid[2][2]);
    // Check that most other positions have influence
    assertTrue("Should have influence in corner", secondGrid[0][0]);
    assertTrue("Should have influence in another corner", secondGrid[4][4]);
  }

  @Test(expected = IOException.class)
  public void testReadNonExistentFile() throws IOException {
    deckReader.readDeck("nonexistent_file.txt");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testReadNullFilepath() throws IOException {
    deckReader.readDeck(null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testReadEmptyFilepath() throws IOException {
    deckReader.readDeck("");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testReadWhitespaceFilepath() throws IOException {
    deckReader.readDeck("   ");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testReadInvalidDeck() throws IOException {
    String invalidDeckPath = testResourcesPath + "invalid_deck.txt";
    deckReader.readDeck(invalidDeckPath);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testReadWrongFormatDeck() throws IOException {
    String wrongFormatPath = testResourcesPath + "wrong_format.txt";
    deckReader.readDeck(wrongFormatPath);
  }

  @Test
  public void testReadExampleDeck() throws IOException {
    // Test with the provided example deck
    String exampleDeckPath = "docs" + File.separator + "example.deck";
    
    List<Card> cards = deckReader.readDeck(exampleDeckPath);
    
    assertNotNull("Cards list should not be null", cards);
    assertTrue("Should have multiple cards", cards.size() > 0);
    
    // Verify first few cards from example.deck
    Card firstCard = cards.get(0);
    assertEquals("First card should be Security", "Security", firstCard.getName());
    assertEquals("First card cost should be 1", 1, firstCard.getCost());
    assertEquals("First card value should be 1", 1, firstCard.getValue());
  }

  @Test
  public void testCardValidation() throws IOException {
    String validDeckPath = testResourcesPath + "valid_deck.txt";
    List<Card> cards = deckReader.readDeck(validDeckPath);
    
    // Verify that all cards are properly constructed
    for (Card card : cards) {
      assertNotNull("Card should not be null", card);
      assertNotNull("Card name should not be null", card.getName());
      assertFalse("Card name should not be empty", card.getName().trim().isEmpty());
      assertTrue("Card cost should be valid", 
                 card.getCost() >= 1 && card.getCost() <= 3);
      assertTrue("Card value should be positive", card.getValue() > 0);
      
      boolean[][] grid = card.getInfluenceGrid();
      assertNotNull("Influence grid should not be null", grid);
      assertEquals("Grid should be 5x5", 5, grid.length);
      for (int i = 0; i < 5; i++) {
        assertEquals("Each row should have 5 elements", 5, grid[i].length);
      }
      assertFalse("Center should be false (card position)", grid[2][2]);
    }
  }
}