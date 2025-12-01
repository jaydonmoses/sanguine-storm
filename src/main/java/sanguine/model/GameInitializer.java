package sanguine.model;

import java.util.List;

/**
 * Handles game initialization and setup.
 * Creates/configures all game components.
 */
public class GameInitializer {

  /**
   * Immutable access to all of the core game objects.
   * Package-private to provide structured access to game components within model package.
   */
  static class GameComponents {
    final Board board;
    final TurnManager turnManager;
    final ScoreCalculator scoreCalculator;
    final InfluenceApplicator influenceApplicator;
    final PlacementValidator placementValidator;

    //Package-private constructor to allow GameInitializer to create component bundles.
    GameComponents(
        Board board,
        TurnManager turnManager,
        ScoreCalculator scoreCalculator,
        InfluenceApplicator influenceApplicator,
        PlacementValidator placementValidator) {

      this.board = board;
      this.turnManager = turnManager;
      this.scoreCalculator = scoreCalculator;
      this.influenceApplicator = influenceApplicator;
      this.placementValidator = placementValidator;
    }
  }

  private final GameParameterValidator validator;

  /**
   * Constructs a new initializer.
   * Package-private constructor to restrict initialization to model package.
   */
  GameInitializer() {
    this.validator = new GameParameterValidator();
  }

  /**
   * Initializes all game components.
   * Package-private to allow SanguineModel to initialize game components.
   *
   * @param redDeck the Red player's deck
   * @param blueDeck the Blue player's deck
   * @param rows number of board rows
   * @param cols number of board columns
   * @param handSize starting hand size
   * @return all initialized components
   * @throws IllegalArgumentException if parameters are invalid
   */
  GameComponents initialize(
      List<Card> redDeck,
      List<Card> blueDeck,
      int rows, int cols,
      int handSize) {

    validator.validate(redDeck, blueDeck, rows, cols, handSize); //validates all params
    Board board = createBoard(rows, cols); //creates a new board
    ScoreCalculator scoreCalculator = new ScoreCalculator(board);
    InfluenceApplicator influenceApplicator = new InfluenceApplicator(board);
    PlacementValidator placementValidator = new PlacementValidator();

    //creates and initializes players
    TurnManager turnManager = createTurnManager(redDeck, blueDeck, handSize);

    return new GameComponents(
        board,
        turnManager,
        scoreCalculator,
        influenceApplicator,
        placementValidator);
  }

  //creates and initializes game board
  //helper method for initialize()
  private Board createBoard(int rows, int cols) {
    return new Board(rows, cols);
  }

  //creates the turn manager with initialized players
  //helper method for initialize()
  private TurnManager createTurnManager(List<Card> redDeck, List<Card> blueDeck, int handSize) {
    Player redPlayer = createPlayer(PlayerColor.RED, redDeck, handSize);
    Player bluePlayer = createPlayer(PlayerColor.BLUE, blueDeck, handSize);
    return new TurnManager(redPlayer, bluePlayer);
  }

  //creates and initializes a player
  //helper method for initialize()
  private Player createPlayer(PlayerColor playerColor, List<Card> deck, int handSize) {
    Player player = new Player(playerColor, deck);
    player.dealInitialHand(handSize);
    return player;
  }

}
