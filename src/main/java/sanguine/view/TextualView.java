package sanguine.view;

import javax.swing.plaf.synth.SynthLookAndFeel;
import sanguine.model.Board;
import sanguine.model.GameConsts;
import sanguine.model.Player;
import sanguine.model.PlayerColor;
import sanguine.model.SanguineModel;

/**
 * Represents a textual view of the Sanguine board.
 * Follow the format: rowScore_red [cells] rowScore_blue
 * As for Cells,
 *  - _ == empty
 *  - 1,2,3 == number of pawns
 *  - R == red card
 *  - B == blue card
 */
public class TextualView {

  /**
   * Renders the current game as a string.
   * Each row displays the red score, cells, and the blue score.
   *
   * @param model the model to render
   * @return string representation of the board
   */
  public String render(SanguineModel model) {
    if (model == null) {
      return "";
    }

    StringBuilder out = new StringBuilder();

    for (int row = 0; row < model.getNumRows(); row++) {
      appendRow(out, model, row);

      if (row < model.getNumRows() - 1) {
        out.append("\n");
      }
    }

    return out.toString();

  }

  //appends a single row to the output
  //helper method of render()
  private void appendRow(StringBuilder out, SanguineModel model, int row) {
    appendRedScore(out, model, row);
    appendCells(out, model, row);
    appendBlueScore(out, model, row);
  }

  //appends the Red player's row score
  //helper method of appendRow()
  private void appendRedScore(StringBuilder out, SanguineModel model, int row) {
    int redScore = model.getRowScore(row, PlayerColor.RED);
    out.append(redScore).append(" ");
  }

  //appends all cells in the given row
  //helper method of appendRow()
  private void appendCells(StringBuilder out, SanguineModel model, int row) {
    for (int col = 0; col < model.getNumCols(); col++) {
      out.append(getCellRepresentation(model, row, col));
    }
  }

  //appends the Blue player's row score
  //helper method of appendRow()
  private void appendBlueScore(StringBuilder out, SanguineModel model, int row) {
    out.append(" ");
    int blueScore = model.getRowScore(row, PlayerColor.BLUE);
    out.append(blueScore);
  }

  /**
   * Gets the single character representation of a given cell.
   *
   * @param model the model
   * @param row the row position
   * @param col the column position
   * @return the character representing the contents of the cell
   */
  private String getCellRepresentation(SanguineModel model, int row, int col) {
    if (model.hasCard(row, col)) {
      return getCardRepresentation(model, row, col);
    } else if (model.hasPawns(row, col)) {
      return getPawnRepresentation(model, row, col);
    } else {
      return String.valueOf(GameConsts.EMPTY_CELL);
    }
  }

  //gets the representation for a cell that contains a card
  //helper method of getCellRepresentation()
  private String getCardRepresentation(SanguineModel model, int row, int col) {
    PlayerColor owner = model.getCellOwner(row, col);
    return owner == PlayerColor.RED
        ? String.valueOf(GameConsts.RED_CARD) : String.valueOf(GameConsts.BLUE_CARD);
  }

  //gets the representation for a cell that contains pawns
  //helper method of getCellRepresentation()
  private String getPawnRepresentation(SanguineModel model, int row, int col) {
    return String.valueOf(model.getPawnCount(row, col));
  }

  /**
   * Prints the board to system output, at console.
   *
   * @param model the model to print
   */
  public void printBoard(SanguineModel model) {
    System.out.println(render(model));
  }

  /**
   * Displays the scores for both players.
   *
   * @param model the model
   */
  public void showScores(SanguineModel model) {

    System.out.println("Red's Score: " + model.getTotalScore(PlayerColor.RED));
    System.out.println("Blue's Score: " + model.getTotalScore(PlayerColor.BLUE));

  }

  /**
   * Shows the current game status.
   *
   * @param model the model
   */
  public void showStatus(SanguineModel model) {
    if (model.isGameOver()) {
      showGameOver(model);
    } else {
      showCurrentTurn(model);
    }
  }

  //shows the gave over message
  //helper method to showStatus()
  private void showGameOver(SanguineModel model) {
    System.out.println("Game Over");

    PlayerColor winner = model.getWinner();
    if (winner != null) {
      System.out.println("Winner is: " + winner);
    } else {
      System.out.println("Tied game");
    }
  }

  //displays whose turn it is
  //helper method of showStatus()
  private void showCurrentTurn(SanguineModel model) {
    PlayerColor currentPlayer = model.getCurrentPlayer();
    if (currentPlayer != null) {
      System.out.println("Current player: " + currentPlayer);
    }
  }

}
