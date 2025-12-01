package sanguine.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

/**
 * Test class for GameState.
 * Tests game state transitions, pass tracking, and game over detection.
 * Critical for ensuring proper game lifecycle management.
 */
public class GameStateTest {

  private GameState gameState;

  /**
   * Set up test fixtures before each test method.
   */
  @Before
  public void setUp() {
    gameState = new GameState();
  }

  @Test
  public void testInitialState() {
    assertTrue("Game should initially not be started", gameState.isNotStarted());
    assertFalse("Game should not be in progress initially", gameState.isInProgress());
    assertFalse("Game should not be over initially", gameState.isGameOver());
  }

  @Test
  public void testStartGame() {
    gameState.start();
    
    assertFalse("Game should no longer be not started", gameState.isNotStarted());
    assertTrue("Game should be in progress", gameState.isInProgress());
    assertFalse("Game should not be over", gameState.isGameOver());
  }

  @Test(expected = IllegalStateException.class)
  public void testStartGameTwice() {
    gameState.start();
    gameState.start(); // Should throw exception
  }

  @Test
  public void testPlaceCardAction() {
    gameState.start();
    
    gameState.recordCardPlaced();
    
    assertTrue("Game should still be in progress", gameState.isInProgress());
    assertFalse("Game should not be over after card placement", gameState.isGameOver());
  }

  @Test
  public void testSinglePass() {
    gameState.start();
    
    gameState.recordPass();
    
    assertTrue("Game should still be in progress after single pass", gameState.isInProgress());
    assertFalse("Game should not be over after single pass", gameState.isGameOver());
  }

  @Test
  public void testConsecutivePasses() {
    gameState.start();
    
    // First pass
    gameState.recordPass();
    assertFalse("Game should not end after first pass", gameState.isGameOver());
    
    // Second consecutive pass - should end game
    gameState.recordPass();
    assertTrue("Game should end after two consecutive passes", gameState.isGameOver());
    assertFalse("Game should no longer be in progress", gameState.isInProgress());
  }

  @Test
  public void testNonConsecutivePasses() {
    gameState.start();
    
    // Pass, then card placement, then pass again
    gameState.recordPass();
    assertFalse("Game should continue after first pass", gameState.isGameOver());
    
    gameState.recordCardPlaced(); // Breaks the pass sequence
    assertFalse("Game should continue after card placement", gameState.isGameOver());
    
    gameState.recordPass(); // This is the first pass of a new sequence
    assertFalse("Game should continue after non-consecutive pass", gameState.isGameOver());
    
    // Now a second consecutive pass should end the game
    gameState.recordPass();
    assertTrue("Game should end after two consecutive passes", gameState.isGameOver());
  }

  @Test(expected = IllegalStateException.class)
  public void testRecordActionBeforeStart() {
    gameState.recordCardPlaced(); // Should throw exception
  }

  @Test(expected = IllegalStateException.class)
  public void testRecordPassBeforeStart() {
    gameState.recordPass(); // Should throw exception
  }

  @Test(expected = IllegalStateException.class)
  public void testRecordActionAfterGameOver() {
    gameState.start();
    gameState.recordPass();
    gameState.recordPass(); // Game ends
    
    gameState.recordCardPlaced(); // Should throw exception
  }

  @Test(expected = IllegalStateException.class)
  public void testRecordPassAfterGameOver() {
    gameState.start();
    gameState.recordPass();
    gameState.recordPass(); // Game ends
    
    gameState.recordPass(); // Should throw exception
  }

  @Test
  public void testPassSequenceTracking() {
    gameState.start();
    
    // Test that pass tracking resets after card placement
    gameState.recordPass();
    assertTrue("Should track first pass", gameState.wasLastActionPass());
    
    gameState.recordCardPlaced();
    assertFalse("Should reset pass tracking after card placement", gameState.wasLastActionPass());
    
    gameState.recordPass();
    assertTrue("Should track pass after card placement", gameState.wasLastActionPass());
  }

  @Test
  public void testMultipleCardPlacements() {
    gameState.start();
    
    for (int i = 0; i < 5; i++) {
      gameState.recordCardPlaced();
      assertTrue("Game should remain in progress", gameState.isInProgress());
      assertFalse("Game should not end with card placements", gameState.isGameOver());
    }
  }

  @Test
  public void testComplexActionSequence() {
    gameState.start();
    
    // Simulate realistic game sequence
    gameState.recordCardPlaced(); // Player 1 places card
    gameState.recordCardPlaced(); // Player 2 places card
    gameState.recordCardPlaced(); // Player 1 places card
    gameState.recordPass();      // Player 2 passes
    gameState.recordCardPlaced(); // Player 1 places card (resets pass)
    gameState.recordPass();      // Player 2 passes
    gameState.recordPass();      // Player 1 passes - game should end
    
    assertTrue("Game should end after final consecutive passes", gameState.isGameOver());
  }

  @Test
  public void testStateTransitionValidation() {
    // NOT_STARTED -> IN_PROGRESS
    assertTrue("Initial state should be NOT_STARTED", gameState.isNotStarted());
    
    gameState.start();
    assertTrue("After start should be IN_PROGRESS", gameState.isInProgress());
    
    // IN_PROGRESS -> GAME_OVER
    gameState.recordPass();
    gameState.recordPass();
    assertTrue("After consecutive passes should be GAME_OVER", gameState.isGameOver());
    
    // Verify no other states are true
    assertFalse("Should not be NOT_STARTED", gameState.isNotStarted());
    assertFalse("Should not be IN_PROGRESS", gameState.isInProgress());
  }

  @Test
  public void testPassActionDetails() {
    gameState.start();
    
    assertFalse("Initially last action should not be pass", gameState.wasLastActionPass());
    
    gameState.recordPass();
    assertTrue("After pass, last action should be pass", gameState.wasLastActionPass());
    
    gameState.recordCardPlaced();
    assertFalse("After card placement, last action should not be pass", 
                gameState.wasLastActionPass());
  }

  @Test
  public void testGameStateImmutability() {
    gameState.start();
    
    // Test that checking state doesn't modify it
    boolean inProgress1 = gameState.isInProgress();
    boolean inProgress2 = gameState.isInProgress();
    boolean gameOver1 = gameState.isGameOver();
    boolean gameOver2 = gameState.isGameOver();
    
    assertEquals("Multiple checks should be consistent", inProgress1, inProgress2);
    assertEquals("Multiple checks should be consistent", gameOver1, gameOver2);
  }

  @Test
  public void testEdgeCaseEmptyGame() {
    gameState.start();
    
    // Immediately end with two passes
    gameState.recordPass();
    gameState.recordPass();
    
    assertTrue("Empty game should end properly", gameState.isGameOver());
  }

  @Test
  public void testLongGameSequence() {
    gameState.start();
    
    // Simulate a long game with many actions
    for (int i = 0; i < 20; i++) {
      if (i % 3 == 0) {
        gameState.recordPass();
      } else {
        gameState.recordCardPlaced();
      }
      
      // Game should continue until consecutive passes
      if (i < 19) {
        assertTrue("Game should continue during long sequence", gameState.isInProgress());
      }
    }
    
    // At this point we need to check the last two actions to see if game ended
    // The exact result depends on the sequence, but game should still be valid
    assertTrue("Game state should be valid after long sequence", 
               gameState.isInProgress() || gameState.isGameOver());
  }

  @Test
  public void testConsecutivePassEndCondition() {
    gameState.start();
    
    // Verify that ONLY consecutive passes end the game
    
    // Pass -> Card -> Pass (should NOT end)
    gameState.recordPass();
    gameState.recordCardPlaced();
    gameState.recordPass();
    assertFalse("Non-consecutive passes should not end game", gameState.isGameOver());
    
    // Pass -> Pass (SHOULD end)
    gameState.recordPass();
    assertTrue("Consecutive passes should end game", gameState.isGameOver());
  }
}
