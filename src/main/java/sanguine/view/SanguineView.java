package sanguine.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import sanguine.model.PlayerColor;
import sanguine.model.ReadonlySanguineModel;
import sanguine.view.component.BoardPanel;
import sanguine.view.component.HandPanel;
import sanguine.view.component.RowScorePanel;
import sanguine.view.coordinator.EventCoordinator;
import sanguine.view.handler.KeyboardHandler;
import sanguine.view.renderer.CardRenderer;
import sanguine.view.renderer.CellRenderer;
import sanguine.view.theme.SanguineTheme;

/**
 * Main GUI view for the Sanguine game.
 * Displays the game board, player hands, row scores, and handles user interactions.
 * Implements IView interface and uses MVC Stage 5 pattern with Features interface.
 */
public class SanguineView extends JFrame implements IView {

  private final ReadonlySanguineModel model;
  private final SelectionModel selections;
  private final EventCoordinator coordinator;
  
  private HandPanel handPanel;
  private BoardPanel boardPanel;
  private RowScorePanel redScorePanel;
  private RowScorePanel blueScorePanel;
  private JLabel currentPlayerLabel;

  /**
   * Creates a new SanguineView for displaying the game.
   *
   * @param model the read-only model to observe game state
   */
  public SanguineView(ReadonlySanguineModel model) {
    super("Sanguine Storm");
    
    this.model = model;
    this.selections = new SelectionModel();
    this.coordinator = new EventCoordinator(selections, model, null, this::refresh);
    
    setupFrame();
    createComponents();
    layoutComponents();
    
    model.addModelListener(this);
  }

  //sets up the JFrame configuration
  private void setupFrame() {
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());
  }

  //creates all view components
  private void createComponents() {
    CardRenderer cardRenderer = new CardRenderer();
    CellRenderer cellRenderer = new CellRenderer();
    
    handPanel = new HandPanel(model, selections, cardRenderer, coordinator);
    boardPanel = new BoardPanel(model, selections, cellRenderer, coordinator);
    redScorePanel = new RowScorePanel(model, PlayerColor.RED);
    blueScorePanel = new RowScorePanel(model, PlayerColor.BLUE);
    
    currentPlayerLabel = new JLabel();
    updateCurrentPlayerLabel();
  }

  //arranges components in the frame
  private void layoutComponents() {
    JPanel centerPanel = new JPanel();
    centerPanel.setLayout(new BorderLayout());
    
    JPanel boardWithScores = new JPanel();
    boardWithScores.setLayout(new BorderLayout());
    boardWithScores.add(redScorePanel, BorderLayout.WEST);
    boardWithScores.add(boardPanel, BorderLayout.CENTER);
    boardWithScores.add(blueScorePanel, BorderLayout.EAST);
    
    centerPanel.add(boardWithScores, BorderLayout.CENTER);
    
    JPanel topPanel = new JPanel(new FlowLayout());
    topPanel.add(currentPlayerLabel);
    
    add(topPanel, BorderLayout.NORTH);
    add(centerPanel, BorderLayout.CENTER);
    add(handPanel, BorderLayout.SOUTH);
    add(createButtonPanel(), BorderLayout.EAST);
    
    pack();
  }

  //creates the button panel for actions
  private JPanel createButtonPanel() {
    JPanel buttonPanel = new JPanel();
    buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
    
    JButton placeButton = new JButton("Place Card");
    placeButton.setActionCommand("Place Card");
    placeButton.addActionListener(coordinator);
    
    JButton passButton = new JButton("Pass");
    passButton.setActionCommand("Pass");
    passButton.addActionListener(coordinator);
    
    buttonPanel.add(placeButton);
    buttonPanel.add(passButton);
    
    return buttonPanel;
  }

  //updates the current player label
  private void updateCurrentPlayerLabel() {
    PlayerColor current = model.getCurrentPlayer();
    if (current != null) {
      currentPlayerLabel.setText("Current Player: " + current);
    } else {
      currentPlayerLabel.setText("Game Over");
    }
  }

  @Override
  public void makeVisible() {
    setVisible(true);
  }

  @Override
  public void setListener(java.awt.event.ActionListener actionEvent) {
    coordinator.setActionListener(actionEvent);
  }

  @Override
  public void addFeatures(Features features) {
    coordinator.setFeatures(features);
    
    KeyboardHandler keyHandler = new KeyboardHandler(
        features, selections, this::refresh);
    addKeyListener(keyHandler);
    setFocusable(true);
  }

  @Override
  public void refresh() {
    if (handPanel != null) {
      handPanel.updateHand();
    }
    if (boardPanel != null) {
      boardPanel.repaint();
    }
    if (redScorePanel != null) {
      redScorePanel.repaint();
    }
    if (blueScorePanel != null) {
      blueScorePanel.repaint();
    }
    updateCurrentPlayerLabel();
    repaint();
  }

  @Override
  public void showErrorMessage(String error) {
    JOptionPane.showMessageDialog(
        this, error, "Error", JOptionPane.ERROR_MESSAGE);
  }

  @Override
  public void setTitle(String title) {
    super.setTitle(title);
  }

  @Override
  public void display() {
    refresh();
  }

  @Override
  public void stateChanged() {
    refresh();
  }
}
