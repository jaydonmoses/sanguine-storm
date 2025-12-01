package sanguine.view.component;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseListener;
import javax.swing.JPanel;
import sanguine.model.ReadonlySanguineModel;
import sanguine.view.SelectionModel;
import sanguine.view.renderer.CellRenderer;
import sanguine.view.theme.SanguineTheme;

/**
 * Displays the Sanguine game board with all cells, cards, and pawns.
 * Handles mouse clicks for cell selection and renders the board state.
 */
public class BoardPanel extends JPanel {

  private final ReadonlySanguineModel model;
  private final SelectionModel selections;
  private final CellRenderer renderer;

  /**
   * Creates a new BoardPanel for displaying the game board.
   *
   * @param model the read-only model to observe game state
   * @param selections the selection state manager for tracking selected cells
   * @param renderer the cell rendering component for visual display
   * @param clickHandler the mouse event handler for cell selection
   */
  public BoardPanel(
      ReadonlySanguineModel model,
      SelectionModel selections,
      CellRenderer renderer,
      MouseListener clickHandler) {

    this.model = model;
    this.selections = selections;
    this.renderer = renderer;

    int width = model.getNumCols() * SanguineTheme.CELL_SIZE;
    int height = model.getNumRows() * SanguineTheme.CELL_SIZE;
    setPreferredSize(new Dimension(width, height));

    addMouseListener(clickHandler);

  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2d = (Graphics2D) g;

    for (int row = 0; row < model.getNumRows(); row++) {
      for (int col = 0; col < model.getNumCols(); col++) {
        boolean isSelected = selections.isCellSelected(row, col);
        renderer.renderCell(g2d, model, row, col, isSelected);
      }
    }
  }

}
