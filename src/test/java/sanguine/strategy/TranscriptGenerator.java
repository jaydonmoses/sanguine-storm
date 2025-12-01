package sanguine.strategy;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import sanguine.model.Card;
import sanguine.model.MockSanguineModel;
import sanguine.model.PlayerColor;

/**
 * Generates transcript files for strategy testing.
 * Creates transcripts showing how each strategy inspects the model
 * when choosing a move on a starting 3x5 board configuration.
 */
public class TranscriptGenerator {

  /**
   * Main method to generate strategy transcripts.
   *
   * @param args command line arguments (not used)
   */
  public static void main(String[] args) {
    try {
      generateBasicAiTranscript();
      generateMaximizeRowScoreTranscript();
      System.out.println("Transcripts generated successfully!");
    } catch (IOException ex) {
      System.err.println("Error generating transcripts: " + ex.getMessage());
    }
  }

  private static void generateBasicAiTranscript() throws IOException {
    List<Card> hand = createStartingHand();
    MockSanguineModel mock = new MockSanguineModel(
        hand, PlayerColor.RED, 3, 5);

    setupStartingBoard(mock);

    BasicAI strategy = new BasicAI();
    Action action = strategy.decideAction(mock);

    List<String> transcript = mock.getTranscript();
    
    try (FileWriter writer = new FileWriter("strategy-transcript-first.txt")) {
      writer.write("BasicAI Strategy Transcript\n");
      writer.write("Starting Board: 3 rows x 5 columns\n");
      writer.write("Current Player: RED\n");
      writer.write("Hand Size: " + hand.size() + " cards\n");
      writer.write("\n");
      writer.write("Method Call Transcript:\n");
      writer.write("======================\n");
      
      for (String entry : transcript) {
        writer.write(entry + "\n");
      }
      
      writer.write("\n");
      writer.write("Final Decision:\n");
      writer.write("==============\n");
      writer.write("Action Type: " + action.getActionType() + "\n");
      if (action.getActionType() == Action.ActionType.PLACE_CARD) {
        writer.write("Row: " + action.getRow() + "\n");
        writer.write("Column: " + action.getCol() + "\n");
        writer.write("Hand Index: " + action.getHandIndex() + "\n");
      }
    }
  }

  private static void generateMaximizeRowScoreTranscript() throws IOException {
    List<Card> hand = createStartingHand();
    MockSanguineModel mock = new MockSanguineModel(
        hand, PlayerColor.RED, 3, 5);

    setupStartingBoardWithScores(mock);

    MaximizeRowScore strategy = new MaximizeRowScore();
    Action action = strategy.decideAction(mock);

    List<String> transcript = mock.getTranscript();
    
    try (FileWriter writer = new FileWriter("strategy-transcript-score.txt")) {
      writer.write("MaximizeRowScore Strategy Transcript\n");
      writer.write("Starting Board: 3 rows x 5 columns\n");
      writer.write("Current Player: RED\n");
      writer.write("Hand Size: " + hand.size() + " cards\n");
      writer.write("\n");
      writer.write("Method Call Transcript:\n");
      writer.write("======================\n");
      
      for (String entry : transcript) {
        writer.write(entry + "\n");
      }
      
      writer.write("\n");
      writer.write("Final Decision:\n");
      writer.write("==============\n");
      writer.write("Action Type: " + action.getActionType() + "\n");
      if (action.getActionType() == Action.ActionType.PLACE_CARD) {
        writer.write("Row: " + action.getRow() + "\n");
        writer.write("Column: " + action.getCol() + "\n");
        writer.write("Hand Index: " + action.getHandIndex() + "\n");
      }
    }
  }

  private static List<Card> createStartingHand() {
    List<Card> hand = new ArrayList<>();
    
    boolean[][] grid1 = {
        {false, true, false, true, false},
        {true, false, true, false, true},
        {false, true, true, true, false},
        {true, false, true, false, true},
        {false, true, false, true, false}
    };
    hand.add(new Card("Archer", 2, 3, grid1));
    
    boolean[][] grid2 = {
        {true, true, true, true, true},
        {true, false, true, false, true},
        {true, true, true, true, true},
        {true, false, true, false, true},
        {true, true, true, true, true}
    };
    hand.add(new Card("Knight", 3, 4, grid2));
    
    boolean[][] grid3 = {
        {false, false, false, false, false},
        {true, false, true, false, true},
        {false, false, true, false, false},
        {true, false, true, false, true},
        {false, false, false, false, false}
    };
    hand.add(new Card("Mage", 1, 2, grid3));
    
    boolean[][] grid4 = {
        {true, false, true, false, true},
        {false, false, false, false, false},
        {true, false, true, false, true},
        {false, false, false, false, false},
        {true, false, true, false, true}
    };
    hand.add(new Card("Rogue", 2, 3, grid4));
    
    boolean[][] grid5 = {
        {true, true, false, true, true},
        {true, false, true, false, true},
        {false, true, true, true, false},
        {true, false, true, false, true},
        {true, true, false, true, true}
    };
    hand.add(new Card("Cleric", 3, 5, grid5));
    
    return hand;
  }

  private static void setupStartingBoard(MockSanguineModel mock) {
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 5; col++) {
        mock.setValidPlacement(row, col, col >= 1 && col <= 3);
      }
    }
  }

  private static void setupStartingBoardWithScores(MockSanguineModel mock) {
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 5; col++) {
        mock.setValidPlacement(row, col, col >= 1 && col <= 3);
        mock.setRowScoreAfterPlacement(row, col, PlayerColor.RED, 3);
        mock.setRowScoreAfterPlacement(row, col, PlayerColor.BLUE, 2);
      }
    }
  }
}
