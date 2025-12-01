package sanguine.strategy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

/**
 * Test class for Action class.
 * Tests action creation, types, and parameter handling for game moves.
 */
public class ActionTest {

  @Test
  public void testPlaceCardAction() {
    Action action = new Action(2, 3, 1);
    
    assertEquals("Action type should be PLACE_CARD", 
                 Action.ActionType.PLACE_CARD, action.getActionType());
    assertEquals("Row should be 2", 2, action.getRow());
    assertEquals("Column should be 3", 3, action.getCol());
    assertEquals("Hand index should be 1", 1, action.getHandIndex());
    assertFalse("PLACE_CARD action should not be pass",
        action.getActionType() == Action.ActionType.PASS);
    assertTrue("PLACE_CARD action should be place card",
        action.getActionType() == Action.ActionType.PLACE_CARD);
  }

  @Test
  public void testPassAction() {
    Action action = new Action();
    
    assertEquals("Action type should be PASS", 
                 Action.ActionType.PASS, action.getActionType());
    assertTrue("Pass action should be pass", action.getActionType() == Action.ActionType.PASS);
    assertFalse("Pass action should not be place card",
        action.getActionType() == Action.ActionType.PLACE_CARD);
  }

  @Test
  public void testPlaceCardActionBoundaryValues() {
    // Test with minimum values
    Action minAction = new Action(0, 0, 0);
    assertEquals("Min row should work", 0, minAction.getRow());
    assertEquals("Min col should work", 0, minAction.getCol());
    assertEquals("Min hand index should work", 0, minAction.getHandIndex());
    
    // Test with larger values
    Action maxAction = new Action(10, 15, 5);
    assertEquals("Large row should work", 10, maxAction.getRow());
    assertEquals("Large col should work", 15, maxAction.getCol());
    assertEquals("Large hand index should work", 5, maxAction.getHandIndex());
  }

  @Test
  public void testActionEquality() {
    Action action1 = new Action(1, 2, 3);
    Action action2 = new Action(1, 2, 3);
    Action action3 = new Action(1, 2, 4); // Different hand index
    Action pass1 = new Action();
    Action pass2 = new Action();
    
    assertEquals("Identical place card actions should be equal", action1, action2);
    assertNotEquals("Different place card actions should not be equal", action1, action3);
    assertEquals("Pass actions should be equal", pass1, pass2);
    assertNotEquals("Pass and place card actions should not be equal", action1, pass1);
  }

  @Test
  public void testActionHashCode() {
    Action action1 = new Action(1, 2, 3);
    Action action2 = new Action(1, 2, 3);
    
    assertEquals("Equal actions should have equal hash codes", 
                 action1.hashCode(), action2.hashCode());
  }

  @Test
  public void testActionToString() {
    Action placeAction = new Action(1, 2, 3);
    Action passAction = new Action();
    
    String placeString = placeAction.toString();
    String passString = passAction.toString();
    
    assertNotNull("Place action toString should not be null", placeString);
    assertNotNull("Pass action toString should not be null", passString);
    
    assertTrue("Place action string should contain position info", 
               placeString.contains("1") && placeString.contains("2"));
    assertTrue("Pass action string should indicate pass", 
               passString.toLowerCase().contains("pass"));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testNegativeRow() {
    new Action(-1, 2, 1);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testNegativeColumn() {
    new Action(1, -1, 1);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testNegativeHandIndex() {
    new Action(1, 2, -1);
  }

  @Test
  public void testPassActionAccessors() {
    Action passAction = new Action();
    
    // Pass actions should have invalid/default values for position/hand
    // The exact behavior depends on implementation, but should be consistent
    assertEquals("Pass action should return -1 for row",
        -1, passAction.getRow());
    assertEquals("Pass action should return -1 for column",
        -1, passAction.getCol());
    assertEquals("Pass action should return -1 for hand index",
                 -1, passAction.getHandIndex());
  }

  @Test
  public void testActionTypeEnum() {
    assertEquals("Should have PLACE_CARD type", 
                 Action.ActionType.PLACE_CARD, Action.ActionType.valueOf("PLACE_CARD"));
    assertEquals("Should have PASS type", 
                 Action.ActionType.PASS, Action.ActionType.valueOf("PASS"));
    
    // Test enum values
    Action.ActionType[] values = Action.ActionType.values();
    assertEquals("Should have exactly 2 action types", 2, values.length);
    assertTrue("Should contain PLACE_CARD", 
               java.util.Arrays.asList(values).contains(Action.ActionType.PLACE_CARD));
    assertTrue("Should contain PASS", 
               java.util.Arrays.asList(values).contains(Action.ActionType.PASS));
  }

  @Test
  public void testActionImmutability() {
    Action action = new Action(1, 2, 3);
    
    // Verify that action properties cannot be changed
    int originalRow = action.getRow();
    int originalCol = action.getCol();
    int originalHandIndex = action.getHandIndex();
    final Action.ActionType originalType = action.getActionType();
    
    // After multiple accesses, values should remain the same
    assertEquals("Row should remain immutable", originalRow, action.getRow());
    assertEquals("Col should remain immutable", originalCol, action.getCol());
    assertEquals("Hand index should remain immutable", originalHandIndex, action.getHandIndex());
    assertEquals("Action type should remain immutable", originalType, action.getActionType());
  }

  @Test
  public void testGameScenarioActions() {
    // Test actions that might occur in actual gameplay
    
    // Early game: place cheap cards
    Action earlyGame = new Action(0, 0, 0); // First card in first position
    assertTrue("Early game action should be place card",
        earlyGame.getActionType() == Action.ActionType.PLACE_CARD);
    
    // Mid game: strategic placement
    Action midGame = new Action(1, 2, 3); // Middle position, specific card
    assertEquals("Mid game action should have correct position", 1, midGame.getRow());
    assertEquals("Mid game action should have correct position", 2, midGame.getCol());
    
    // End game: might pass
    Action endGame = new Action();
    assertTrue("End game might involve passing",
        endGame.getActionType() == Action.ActionType.PASS);
  }

  @Test
  public void testBoardPositionCompatibility() {
    Action action = new Action(2, 4, 1);
    
    // Verify action coordinates can be used to create BoardPosition
    sanguine.model.BoardPosition pos = new sanguine.model.BoardPosition(action.getRow(),
        action.getCol());
    assertEquals("Should create compatible BoardPosition", 2, pos.getRow());
    assertEquals("Should create compatible BoardPosition", 4, pos.getCol());
  }

  // Helper method for exception testing
  private static void assertThrows(String message, Class<? extends Exception> expectedException,
      Runnable runnable) {
    try {
      runnable.run();
      fail(message + " - Expected exception was not thrown");
    } catch (Exception e) {
      if (!expectedException.isInstance(e)) {
        fail(message + " - Expected " + expectedException.getName() + " but got "
            + e.getClass().getName());
      }
    }
  }
}
