package sanguine.view.renderer;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import sanguine.model.Card;
import sanguine.model.PlayerColor;
import sanguine.model.ReadonlySanguineModel;
import sanguine.view.theme.SanguineTheme;

/**
 * Renders Cell objects using Graphics2D drawing operations.
 * Draws cells showing their card (if any), pawns, ownership, and selection state.
 * Used by BoardPanel to visually display the game board state.
 */
public class CellRenderer {

  /**
   * Renders a cell at its grid position using Graphics2D.
   * Draws the cell background, card or pawns (if present), and border.
   *
   * @param g2d the graphics context to draw into
   * @param model the read-only model for accessing cell data
   * @param row the row index of the cell to render
   * @param col the column index of the cell to render
   * @param isSelected whether this cell should be displayed as selected
   */
  public void renderCell(
      Graphics2D g2d, ReadonlySanguineModel model,
      int row, int col,
      boolean isSelected) {

    int x = col * SanguineTheme.CELL_SIZE;
    int y = row * SanguineTheme.CELL_SIZE;

    drawCellBackground(g2d, x, y, isSelected);

    if (model.hasCard(row, col)) {
      drawCellCard(
          g2d,
          x, y,
          model.getCellOwner(row, col),
          model,
          row, col);
    } else if (model.hasPawns(row, col)) {
      drawCellPawns(
          g2d,
          x, y,
          model.getPawnCount(row, col),
          model.getCellOwner(row, col));
    }

    drawCellBorder(g2d, x, y);

  }

  //helper method for renderCell()
  private void drawCellBackground(
      Graphics2D g2d,
      int x, int y,
      boolean isSelected) {

    if (isSelected) {
      g2d.setColor(SanguineTheme.SELECT_COLOR);
      g2d.fillRect(x, y, SanguineTheme.CELL_SIZE, SanguineTheme.CELL_SIZE);
    }
  }

  //helper method for renderCell()
  private void drawCellCard(
      Graphics2D g2d,
      int x, int y,
      PlayerColor owner,
      ReadonlySanguineModel model,
      int row, int col) {

    Color cardColor = SanguineTheme.getBoardCardColor(owner);
    g2d.setColor(cardColor);
    g2d.fillRect(
        x + 10, y + 10,
        SanguineTheme.CELL_SIZE - 20, SanguineTheme.CELL_SIZE - 20);
    g2d.setColor(SanguineTheme.TEXT_COLOR);
    g2d.setFont(SanguineTheme.CARD_INFO_FONT);

    Card card = model.getCardAt(row, col);
    String cardValue =
        (card != null) ? String.valueOf(card.getValue()) : "";
    FontMetrics fm = g2d.getFontMetrics();
    int textX = x + (SanguineTheme.CELL_SIZE - fm.stringWidth(cardValue)) / 2;
    int textY = y + ((SanguineTheme.CELL_SIZE - fm.getHeight()) / 2) + fm.getAscent();
    g2d.drawString(cardValue, textX, textY);

  }

  //helper method for renderCell()
  private void drawCellPawns(
      Graphics2D g2d,
      int x, int y,
      int count, PlayerColor owner) {

    g2d.setColor(SanguineTheme.getPlayerColor(owner));
    g2d.setFont(SanguineTheme.PAWN_FONT);

    //OVERKILL.
    FontMetrics fm = g2d.getFontMetrics();
    String text = String.valueOf(count);
    int textX = x + (SanguineTheme.CELL_SIZE - fm.stringWidth(text)) / 2;
    int textY = y + ((SanguineTheme.CELL_SIZE - fm.getHeight()) / 2) + fm.getAscent();

    g2d.drawString(text, textX, textY);

  }

  //helper method for renderCell()
  private void drawCellBorder(
      Graphics2D g2d,
      int x, int y) {

    g2d.setColor(SanguineTheme.BORDER_COLOR);
    g2d.setStroke(new BasicStroke(SanguineTheme.BORDER_WIDTH));
    g2d.drawRect(x, y, SanguineTheme.CELL_SIZE, SanguineTheme.CELL_SIZE);
    
  }

}
