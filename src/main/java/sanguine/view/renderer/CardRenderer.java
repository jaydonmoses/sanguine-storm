package sanguine.view.renderer;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import sanguine.model.Card;
import sanguine.model.PlayerColor;
import sanguine.view.theme.SanguineTheme;

/**
 * Renders Card objects using Graphics2D drawing operations.
 * Draws cards with proper styling, colors, influence indicators, and selection highlighting.
 * Used by view components to visually display cards in hand and on the board.
 */
public class CardRenderer {

  /**
   * Renders a card at the specified location using Graphics2D.
   * Draws the card background, info (name), and influence grid.
   *
   * @param g2d the graphics context to draw into
   * @param card the card to render
   * @param owner the player who owns this card (affects coloring)
   * @param x the x-coordinate of the top-left corner
   * @param y the y-coordinate of the top-left corner
   * @param width the width of the card rendering
   * @param height the height of the card rendering
   * @param isSelected whether this card should be displayed as selected
   */
  public void renderCard(
      Graphics2D g2d, Card card, PlayerColor owner,
      int x, int y, int width, int height,
      boolean isSelected) {

    drawCardBackground(g2d, owner, x, y, width, height, isSelected);
    drawCardInfo(g2d, card, x, y);
    drawInfluenceGrid(g2d, card, owner, x + 10, y + 70);

  }

  //helper method for renderCard()
  private void drawCardBackground(
      Graphics2D g2d, PlayerColor owner,
      int x, int y, int width, int height,
      boolean isSelected) {

    Color bgColor = SanguineTheme.getCardBackground(owner, isSelected);
    g2d.setColor(bgColor);
    g2d.fillRect(x, y, width, height);

    g2d.setColor(SanguineTheme.BORDER_COLOR);
    g2d.setStroke(new BasicStroke(SanguineTheme.BORDER_WIDTH));
    g2d.drawRect(x, y, width, height);

  }

  //helper method for renderCard()
  private void drawCardInfo(
      Graphics2D g2d, Card card,
      int x, int y) {

    g2d.setColor(SanguineTheme.TEXT_COLOR);
    g2d.setFont(SanguineTheme.CARD_TITLE_FONT);
    g2d.drawString(card.getName(), x + 5, y + 20);

    g2d.setFont(SanguineTheme.CARD_INFO_FONT);
    g2d.drawString("Cost: " + card.getCost(), x + 5, y + 40);
    g2d.drawString("Value: " + card.getValue(), x + 5, y + 60);

  }

  //helper method for renderCard()
  private void drawInfluenceGrid(
      Graphics2D g2d, Card card, PlayerColor owner,
      int x, int y) {

    boolean[][] grid =
        (owner == PlayerColor.BLUE)
            ? card.getMirroredGrid()
            : card.getInfluenceGrid();

    g2d.setFont(SanguineTheme.GRID_FONT);

    for (int row = 0; row < 5; row++) {
      for (int col = 0; col < 5; col++) {
        drawGridCell(
            g2d,
            x + col * SanguineTheme.GRID_CELL_SIZE,
            y + row * SanguineTheme.GRID_CELL_SIZE,
            row, col, grid[row][col]
        );
      }
    }
  }

  //helper method for drawInfluenceGrid()
  private void drawGridCell(
      Graphics2D g2d,
      int x,
      int y,
      int row, int col, boolean hasInfluence) {

    Color cellColor;

    if (row == 2 && col == 2) {
      cellColor = SanguineTheme.INFLUENCE_CENTER;
    } else if (hasInfluence) {
      cellColor = SanguineTheme.INFLUENCE_YES;
    } else {
      cellColor = SanguineTheme.INFLUENCE_NO;
    }

    g2d.setColor(cellColor);
    g2d.fillRect(x, y, SanguineTheme.GRID_CELL_SIZE, SanguineTheme.GRID_CELL_SIZE);

    g2d.setColor(SanguineTheme.BORDER_COLOR);
    g2d.drawRect(x, y, SanguineTheme.GRID_CELL_SIZE, SanguineTheme.GRID_CELL_SIZE);

    String text =
        (row == 2 && col == 2)
        ? "C"
            : (hasInfluence ? "I" : "X");
    g2d.drawString(text, x + 3, y + 12);
  }

}
