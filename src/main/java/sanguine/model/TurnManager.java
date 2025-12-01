package sanguine.model;

/**
 * Manages progression of turns, as well as player switching in the game.
 * Also handles drawing cards at start of turn.
 */
public class TurnManager {

  private Player currentPlayer;
  private final Player redPlayer;
  private final Player bluePlayer;

  /**
   * Constructs a new manager with the given players.
   * Red always starts.
   * Package-private constructor to restrict creation to GameInitializer.
   *
   * @param redPlayer the red player
   * @param bluePlayer the blue player
   * @throws IllegalArgumentException if either player is null
   */
  TurnManager(Player redPlayer, Player bluePlayer) {
    if (redPlayer == null || bluePlayer == null) {
      throw new IllegalArgumentException("A player may not be null.");
    }

    this.redPlayer = redPlayer;
    this.bluePlayer = bluePlayer;
    this.currentPlayer = redPlayer; //since Red always starts

  }

  /**
   * Alternates the turn to the other player.
   * Package-private to allow SanguineModel to manage turn progression.
   */
  void switchTurn() {
    currentPlayer = (currentPlayer == redPlayer) ? bluePlayer : redPlayer;
  }

  /**
   * Starts a new turn.
   * Has the current player draw a card.
   * If player's deck is empty, does nothing.
   * Package-private to allow SanguineModel to handle turn initialization.
   */
  void startNewTurn() {
    currentPlayer.drawCard();
  }

  /**
   * Gets the current player.
   * Package-private to allow model classes to access current player.
   *
   * @return the player whose turn it currently is
   */
  Player getCurrentPlayer() {
    return currentPlayer;
  }

  /**
   * Gets the current player's color.
   * Package-private to allow model classes to query current player color.
   *
   * @return the color of the player whose turn it currently is
   */
  PlayerColor getCurrentColor() {
    return currentPlayer.getColor();
  }

  /**
   * Gets a player by their given color.
   * Package-private to allow model classes to access specific players.
   *
   * @param color the color of the player
   * @return the player with the given color
   * @throws IllegalArgumentException if the color is null
   */
  Player getPlayer(PlayerColor color) {
    if (color == null) {
      throw new IllegalArgumentException("The color may not be null.");
    }
    return (color == PlayerColor.RED) ? redPlayer : bluePlayer;
  }

  /**
   * Gets the opponent of the current player. The 'other' player.
   * Package-private to allow model classes to access opponent player.
   *
   * @return the player whose turn it currently is not
   */
  Player getOpponent() {
    return (currentPlayer == redPlayer) ? bluePlayer : redPlayer;
  }

}
