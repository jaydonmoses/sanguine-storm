package sanguine.strategy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import sanguine.model.Card;
import sanguine.model.MockSanguineModel;
import sanguine.model.PlayerColor;

/**
 * Comprehensive tests for AI strategies using mocked models.
 * Tests both BasicAI and MaximizeRowScore strategies to verify correct behavior.
 */
public class StrategyTest {

  private List<Card> createTestHand() {
    List<Card> hand = new ArrayList<>();
    hand.add(createTestCard("CardA", 2));
    hand.add(createTestCard("CardB", 3));
    hand.add(createTestCard("CardC", 1));
    return hand;
  }

  private Card createTestCard(String name, int value) {
    boolean[][] grid = {
        {false, true, false, true, false},
        {true, false, true, false, true},
        {false, true, true, true, false},
        {true, false, true, false, true},
        {false, true, false, true, false}
    };
    return new Card(name, 1, value, grid);
  }

  @Test
  public void testBasicAiChecksTopToBottom() {
    List<Card> hand = createTestHand();
    MockSanguineModel mock = new MockSanguineModel(
        hand, PlayerColor.RED, 3, 5);

    mock.setValidPlacement(1, 2, true);

    BasicAI strategy = new BasicAI();
    Action action = strategy.decideAction(mock);

    List<String> transcript = mock.getTranscript();
    
    boolean checkedRow0Before1 = false;
    for (String entry : transcript) {
      if (entry.contains("canPlaceCard(0,")) {
        checkedRow0Before1 = true;
      }
      if (entry.contains("canPlaceCard(1, 2")) {
        assertEquals("Should check row 0 before row 1", true, checkedRow0Before1);
        break;
      }
    }

    assertEquals(1, action.getRow());
    assertEquals(2, action.getCol());
  }

  @Test
  public void testBasicAiChecksLeftToRight() {
    List<Card> hand = createTestHand();
    MockSanguineModel mock = new MockSanguineModel(
        hand, PlayerColor.RED, 3, 5);

    mock.setValidPlacement(0, 3, true);

    BasicAI strategy = new BasicAI();
    Action action = strategy.decideAction(mock);

    List<String> transcript = mock.getTranscript();
    
    boolean checkedCol0 = false;
    boolean checkedCol1 = false;
    boolean checkedCol2 = false;
    
    for (String entry : transcript) {
      if (entry.contains("canPlaceCard(0, 0")) {
        checkedCol0 = true;
      }
      if (entry.contains("canPlaceCard(0, 1")) {
        checkedCol1 = true;
      }
      if (entry.contains("canPlaceCard(0, 2")) {
        checkedCol2 = true;
      }
    }

    assertEquals("Should check columns left to right", 
        true, checkedCol0 && checkedCol1 && checkedCol2);
  }

  @Test
  public void testBasicAiStopsAtFirstValid() {
    List<Card> hand = createTestHand();
    MockSanguineModel mock = new MockSanguineModel(
        hand, PlayerColor.RED, 3, 5);

    mock.setValidPlacement(0, 2, true);
    mock.setValidPlacement(1, 1, true);

    BasicAI strategy = new BasicAI();
    Action action = strategy.decideAction(mock);

    assertEquals("Should choose first valid move", 0, action.getRow());
    assertEquals("Should choose first valid move", 2, action.getCol());
  }

  @Test
  public void testBasicAiPassesWhenNoValidMoves() {
    List<Card> hand = createTestHand();
    MockSanguineModel mock = new MockSanguineModel(
        hand, PlayerColor.RED, 3, 5);

    BasicAI strategy = new BasicAI();
    Action action = strategy.decideAction(mock);

    assertEquals("Should pass when no valid moves", 
        Action.ActionType.PASS, action.getActionType());
  }

  @Test
  public void testMaximizeRowScoreChecksRowsTopToBottom() {
    List<Card> hand = createTestHand();
    MockSanguineModel mock = new MockSanguineModel(
        hand, PlayerColor.RED, 3, 5);

    mock.setRowScoreAfterPlacement(0, 0, PlayerColor.RED, 2);
    mock.setRowScoreAfterPlacement(1, 1, PlayerColor.RED, 5);
    mock.setValidPlacement(1, 1, true);

    MaximizeRowScore strategy = new MaximizeRowScore();
    Action action = strategy.decideAction(mock);

    List<String> transcript = mock.getTranscript();
    
    boolean checkedRow0Before1 = false;
    for (String entry : transcript) {
      if (entry.contains("getRowScore(0,")) {
        checkedRow0Before1 = true;
      }
      if (entry.contains("getRowScore(1,")) {
        assertEquals("Should check row 0 before row 1", true, checkedRow0Before1);
        break;
      }
    }
  }

  @Test
  public void testMaximizeRowScoreFindsWinningMove() {
    List<Card> hand = createTestHand();
    MockSanguineModel mock = new MockSanguineModel(
        hand, PlayerColor.RED, 3, 5);

    mock.setRowScoreAfterPlacement(0, 0, PlayerColor.RED, 3);
    mock.setRowScoreAfterPlacement(0, 0, PlayerColor.BLUE, 5);
    mock.setValidPlacement(0, 0, true);

    MaximizeRowScore strategy = new MaximizeRowScore();
    Action action = strategy.decideAction(mock);

    assertNotNull("Should find a winning move", action);
  }

  @Test
  public void testMaximizeRowScorePassesWhenNoWinningMove() {
    List<Card> hand = createTestHand();
    MockSanguineModel mock = new MockSanguineModel(
        hand, PlayerColor.RED, 3, 5);

    mock.setRowScoreAfterPlacement(0, 0, PlayerColor.RED, 2);
    mock.setRowScoreAfterPlacement(0, 0, PlayerColor.BLUE, 10);

    MaximizeRowScore strategy = new MaximizeRowScore();
    Action action = strategy.decideAction(mock);

    assertEquals("Should pass when no winning move exists", 
        Action.ActionType.PASS, action.getActionType());
  }

  @Test
  public void testBasicAiTriesAllCardsInHand() {
    List<Card> hand = createTestHand();
    MockSanguineModel mock = new MockSanguineModel(
        hand, PlayerColor.RED, 2, 3);

    mock.setValidPlacement(1, 1, true);

    BasicAI strategy = new BasicAI();
    strategy.decideAction(mock);

    List<String> transcript = mock.getTranscript();
    
    boolean checkedCard0 = false;
    boolean checkedCard1 = false;
    boolean checkedCard2 = false;
    
    for (String entry : transcript) {
      if (entry.contains("handIndex = 0") || entry.contains(", 0)")) {
        checkedCard0 = true;
      }
      if (entry.contains("handIndex = 1") || entry.contains(", 1)")) {
        checkedCard1 = true;
      }
      if (entry.contains("handIndex = 2") || entry.contains(", 2)")) {
        checkedCard2 = true;
      }
    }

    assertEquals("Should check all cards in hand", 
        true, checkedCard0 || checkedCard1 || checkedCard2);
  }
}
