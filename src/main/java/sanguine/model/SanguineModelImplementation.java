package sanguine.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of the Sanguine model.
 * 
 * <p>Class Invariants:
 * <ul>
 *   <li>If game has not started (gameState.isNotStarted()): board, turnManager, 
 *       scoreCalculator, placementValidator, and influenceApplicator are all null</li>
 *   <li>If game is in progress or over: all components (board, turnManager, gameState, 
 *       scoreCalculator, placementValidator, influenceApplicator) are non-null</li>
 *   <li>gameState is never null (initialized in constructor)</li>
 *   <li>gameInitializer is never null (initialized in constructor)</li>
 *   <li>subscribers list is never null (initialized in constructor)</li>
 *   <li>Board dimensions remain constant after game starts</li>
 *   <li>Player hands always contain valid Card objects (no nulls)</li>
 *   <li>Current player alternates between RED and BLUE during game</li>
 * </ul>
 * </p>
 */
public class SanguineModelImplementation implements SanguineModel {

  private Board board;
  private TurnManager turnManager;
  private GameState gameState;
  private ScoreCalculator scoreCalculator;
  private PlacementValidator placementValidator;
  private InfluenceApplicator influenceApplicator;
  private final GameInitializer gameInitializer;
  private final List<ModelListener> subscribers = new ArrayList<>();
  private final List<TurnListener> turnListeners = new ArrayList<>();

  /**
   * Constructs a new Sanguine model.
   */
  public SanguineModelImplementation() {
    this.gameState = new GameState();
    this.gameInitializer = new GameInitializer();
  }

  @Override
  public void addModelListener(ModelListener listener) {
    if (listener != null && !subscribers.contains(listener)) {
      subscribers.add(listener);
    }
  }

  @Override
  public void removeModelListener(ModelListener listener) {
    subscribers.remove(listener);
  }

  @Override
  public void addTurnListener(TurnListener listener) {
    if (listener != null && !turnListeners.contains(listener)) {
      turnListeners.add(listener);
    }
  }

  @Override
  public void removeTurnListener(TurnListener listener) {
    turnListeners.remove(listener);
  }

  @Override
  public void startGame(List<Card> redDeck,
                        List<Card> blueDeck,
                        int rows, int cols,
                        int handSize) {

    gameState.start();

    GameInitializer.GameComponents components
        = gameInitializer.initialize(redDeck, blueDeck, rows, cols, handSize);

    this.board = components.board;
    this.turnManager = components.turnManager;
    this.scoreCalculator = components.scoreCalculator;
    this.placementValidator = components.placementValidator;
    this.influenceApplicator = components.influenceApplicator;

    announceStateChanged();
    announceTurnChanged();

  }

  //helper method for startGame()
  private void announceStateChanged() {
    List<ModelListener> copySubs = new ArrayList<>(subscribers);
    for (ModelListener subscriber : copySubs) {
      subscriber.stateChanged();
    }
  }

  //notifies turn listeners of turn change
  private void announceTurnChanged() {
    PlayerColor currentPlayer = turnManager != null ? turnManager.getCurrentColor() : null;
    boolean gameOver = isGameOver();
    
    List<TurnListener> copyListeners = new ArrayList<>(turnListeners);
    for (TurnListener listener : copyListeners) {
      listener.onTurnChanged(currentPlayer, gameOver);
    }
  }

  @Override
  public void placeCard(int row, int col, int handIndex) {
    placeCard(new BoardPosition(row, col), handIndex);
  }

  @Override
  public void placeCard(BoardPosition position, int handIndex) {

    validateGameInProgress();
    validatePlacement(position, handIndex);
    executeCardPlacement(position, handIndex);
    gameState.recordCardPlaced();
    endTurn();
    announceStateChanged();
    announceTurnChanged();

  }

  //validates game is currently in progess
  //helper method for placeCard()
  private void validateGameInProgress() {
    if (!gameState.isInProgress()) {
      throw new IllegalStateException("Game is not currently in progress.");
    }
  }

  //validates card placement is valid/legal
  //helper method for placeCard()
  private void validatePlacement(BoardPosition position, int handIndex) {
    if (!canPlaceCard(position, handIndex)) {
      throw new IllegalArgumentException(
          "Illegal placement at " + position + " with the card index " + handIndex);
    }
  }

  //executes a card placement, applying the card influence
  //helper method for placeCard()
  private void executeCardPlacement(BoardPosition position, int handIndex) {
    Player currentPlayer = turnManager.getCurrentPlayer();
    Card card = currentPlayer.playCard(handIndex);
    Cell cell = board.getCellAt(position);
    cell.placeCard(card, currentPlayer.getColor());
    influenceApplicator.applyInfluence(card, position, currentPlayer.getColor());
  }

  @Override
  public void pass() {
    validateGameInProgress();
    if (gameState.wasLastActionPass()) {
      gameState.end();
    } else {
      gameState.recordPass();
      endTurn();
    }

    announceStateChanged();
    announceTurnChanged();

  }

  //ends the current turn, starts the next turn
  //helper method for pass()
  private void endTurn() {
    turnManager.switchTurn();
    turnManager.startNewTurn();
  }

  @Override
  public boolean isGameOver() {
    return gameState.isGameOver();
  }

  @Override
  public PlayerColor getWinner() {
    return (isGameOver()) ? scoreCalculator.determineWinner() : null;
  }

  @Override
  public PlayerColor getCurrentPlayer() {
    if (gameState.isGameOver()) {
      return null;
    }
    if (!gameState.isInProgress()) {
      throw new IllegalStateException("Game has not started yet");
    }
    return turnManager.getCurrentColor();
  }

  @Override
  public int getNumRows() {
    return (board != null) ? board.getRows() : 0;
  }

  @Override
  public int getNumCols() {
    return (board != null) ? board.getCols() : 0;
  }

  @Override
  public boolean hasCard(int row, int col) {
    return isCellAccessible(row, col)
        && board.getCellAt(row, col).hasCard();
  }

  @Override
  public boolean hasCard(BoardPosition position) {
    return hasCard(position.getRow(), position.getCol());
  }

  //checks whether or not a cell position is accessible
  private boolean isCellAccessible(int row, int col) {
    return board != null && board.isInBounds(row, col);
  }

  @Override
  public boolean hasPawns(int row, int col) {
    return isCellAccessible(row, col)
        && board.getCellAt(row, col).hasPawns();
  }

  @Override
  public boolean hasPawns(BoardPosition position) {
    return hasPawns(position.getRow(), position.getCol());
  }

  @Override
  public int getPawnCount(int row, int col) {
    if (!isCellAccessible(row, col)) {
      return 0;
    }
    return board.getCellAt(row, col).getPawnCount();
  }

  @Override
  public int getPawnCount(BoardPosition position) {
    return getPawnCount(position.getRow(), position.getCol());
  }

  @Override
  public PlayerColor getCellOwner(int row, int col) {
    if (!isCellAccessible(row, col)) {
      return null;
    }
    return board.getCellAt(row, col).getOwner();
  }

  @Override
  public PlayerColor getCellOwner(BoardPosition position) {
    return getCellOwner(position.getRow(), position.getCol());
  }

  @Override
  public int getRowScore(int rowIndex, PlayerColor player) {
    if (board == null || rowIndex < 0 || rowIndex >= board.getRows()) {
      return 0;
    }
    return board.calculateRowScore(rowIndex, player);
  }

  @Override
  public int getTotalScore(PlayerColor player) {
    if (scoreCalculator == null) {
      return 0;
    }
    return scoreCalculator.calculateTotalScore(player);
  }

  @Override
  public List<Card> getCurrentPlayerHand() {
    if (turnManager == null || !gameState.isInProgress()) {
      return List.of();
    }
    return turnManager.getCurrentPlayer().getHand();
  }

  @Override
  public int getRemainingDeckSize(PlayerColor player) {
    if (turnManager == null) {
      return 0;
    }
    Player p = turnManager.getPlayer(player);
    return p.getDeckSize();
  }

  @Override
  public boolean canPlaceCard(BoardPosition position, int handIndex) {
    if (!gameState.isInProgress()) {
      return false;
    }
    if (!board.isInBounds(position)) {
      return false;
    }

    Player currentPlayer = turnManager.getCurrentPlayer();
    if (!currentPlayer.isValidHandIndex(handIndex)) {
      return false;
    }

    Card card = currentPlayer.getCardFromHand(handIndex);
    return placementValidator.canPlace(board, position, currentPlayer, card);
  }

  @Override
  public boolean canPlaceCard(int row, int col, int handIndex) {

    return canPlaceCard(new BoardPosition(row, col), handIndex);

  }

  @Override
  public Card getCardAt(int row, int col) {
    if (!isCellAccessible(row, col)) {
      return null;
    }

    return board.getCellAt(row, col).getCard();

  }

}
