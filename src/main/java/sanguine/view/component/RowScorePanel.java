package sanguine.view.component;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;
import sanguine.model.PlayerColor;
import sanguine.model.ReadonlySanguineModel;
import sanguine.view.theme.SanguineTheme;

/**
 * Displays row scores for a specific player.
 * Shows the score for each row vertically aligned with the board rows.
 */
public class RowScorePanel extends JPanel {

  private final ReadonlySanguineModel model;
  private final PlayerColor player;

  /**
   * Creates a new RowScorePanel for displaying a player's row scores.
   *
   * @param model the read-only model to observe game state
   * @param player the player whose scores should be displayed
   */
  public RowScorePanel(ReadonlySanguineModel model, PlayerColor player) {
    this.model = model;
    this.player = player;

    setPreferredSize(
        new Dimension(50, model.getNumRows() * SanguineTheme.CELL_SIZE));

    setBackground(Color.WHITE);

  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2d = (Graphics2D) g;

    g2d.setFont(SanguineTheme.SCORE_FONT);
    g2d.setColor(SanguineTheme.getPlayerColor(player));

    for (int row = 0; row < model.getNumRows(); row++) {
      int score = model.getRowScore(row, player);
      int y = row * SanguineTheme.CELL_SIZE + SanguineTheme.CELL_SIZE / 2;

      FontMetrics fm = g2d.getFontMetrics();
      String text = String.valueOf(score);
      int x = (getWidth() - fm.stringWidth(text)) / 2;

      g2d.drawString(text, x, y);

    }
  }

}
