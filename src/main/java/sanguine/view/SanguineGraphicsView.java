package sanguine.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import sanguine.model.PlayerColor;
import sanguine.model.ReadonlySanguineModel;
import sanguine.view.component.HandPanel;
import sanguine.view.component.RowScorePanel;
import sanguine.view.coordinator.EventCoordinator;
import sanguine.view.factory.PanelFactory;
import sanguine.view.handler.KeyboardHandler;
import sanguine.view.renderer.CardRenderer;
import sanguine.view.renderer.CellRenderer;
import sanguine.view.theme.SanguineTheme;

/**
 * Draws the results of the Sanguine game.
 */
public class SanguineGraphicsView extends JFrame implements IView {

  private final ReadonlySanguineModel model;
  private final SelectionModel selections;
  private EventCoordinator coordinator;
  private final PanelFactory panelFactory;
  private HandPanel handPanel;
  private JLabel statusLabel;
  private JLabel playerLabel;

  /**
   * Constructs a graphical view for the Sanguine game.
   *
   * @param model the read-only game model to be displayed
   */
  public SanguineGraphicsView(ReadonlySanguineModel model) {
    super("Sanguine Game");
    this.model = model;
    this.selections = new SelectionModel();

    CardRenderer cardRenderer = new CardRenderer();
    CellRenderer cellRenderer = new CellRenderer();
    this.panelFactory = new PanelFactory(model, selections, cardRenderer, cellRenderer);

    model.addModelListener(this);

    setSize(900, 700);
    setLocation(200, 200);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    initializeUi();
    pack();

  }

  //helper method for SanguineGraphicsView constructor
  private void initializeUi() {

    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());

    this.coordinator = new EventCoordinator(selections, model, null, this::refresh);

    JPanel topPanel = panelFactory.createTopPanel();
    this.playerLabel = findPlayerLabel(topPanel);
    add(topPanel, BorderLayout.NORTH);

    add(createCenterPanel(), BorderLayout.CENTER);
    add(createBottomPanel(), BorderLayout.SOUTH);

    pack();
    setLocationRelativeTo(null);

  }

  //helper method for initializeUi()
  private JLabel findPlayerLabel(JPanel panel) {
    for (Component component : panel.getComponents()) {
      if (component instanceof JLabel) {
        return (JLabel) component;
      }
    }
    return null;
  }

  //helper method for initializeUi()
  private JPanel createCenterPanel() {

    JPanel center = new JPanel(new BorderLayout());

    JPanel board = panelFactory.createBoardPanel(coordinator);
    RowScorePanel leftScores = new RowScorePanel(model, PlayerColor.RED);
    RowScorePanel rightScores = new RowScorePanel(model, PlayerColor.BLUE);

    center.add(leftScores, BorderLayout.WEST);
    center.add(board, BorderLayout.CENTER);
    center.add(rightScores, BorderLayout.EAST);

    return center;

  }

  //helper method for initializeUi()
  private JPanel createBottomPanel() {

    JPanel bottom = new JPanel(new BorderLayout());

    handPanel = (HandPanel) panelFactory.createHandPanel(coordinator);

    JPanel buttons = panelFactory.createButtonPanel(coordinator, coordinator);

    bottom.add(handPanel, BorderLayout.CENTER);
    bottom.add(buttons, BorderLayout.SOUTH);

    return bottom;

  }

  @Override
  public void setListener(ActionListener listener) {

    coordinator.setActionListener(listener);

  }

  @Override
  public void addFeatures(Features features) {

    this.coordinator.setFeatures(features);

    KeyboardHandler keyHandler = new KeyboardHandler(features, selections, this::refresh);
    this.addKeyListener(keyHandler);
    this.setFocusable(true);
    this.requestFocusInWindow();
    this.setFocusTraversalKeysEnabled(false);

    refresh();

  }

  @Override
  public void stateChanged() {

    SwingUtilities.invokeLater(() -> {
      selections.clearSelection();
      if (handPanel != null) {
        handPanel.updateHand();
      }
      if (playerLabel != null) {
        PlayerColor current = model.getCurrentPlayer();
        if (current != null) {
          playerLabel.setText("Current Player: " + current);
          playerLabel.setForeground(SanguineTheme.getPlayerColor(current));
        } else if (model.isGameOver()) {
          PlayerColor winner = model.getWinner();
          if (winner != null) {
            playerLabel.setText("Winner: " + winner);
            playerLabel.setForeground(SanguineTheme.getPlayerColor(winner));
          } else {
            playerLabel.setText("Draw!");
            playerLabel.setForeground(Color.BLACK);
          }
        }
      }
      refresh();
    });

  }

  @Override
  public void display() {
    setVisible(true);
  }

  @Override
  public void makeVisible() {
    setVisible(true);
  }

  @Override
  public void refresh() {
    repaint();
  }

  @Override
  public void showErrorMessage(String error) {
    JOptionPane.showMessageDialog(this, error, "Error", JOptionPane.ERROR_MESSAGE);
  }

  @Override
  public void setTitle(String title) {
    super.setTitle(title);
  }

}
