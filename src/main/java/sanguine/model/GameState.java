package sanguine.model;

/**
 * Manages the transitions between game states, tracks game state.
 * Ensures validity in state transitions.
 * Tracks consecutive passes.
 */
public class GameState {

  enum State {
    NOT_STARTED,
    IN_PROGRESS,
    GAME_OVER
  }

  private State state;
  private boolean lastActionWasPass;

  //creates a new game state, initially not started
  GameState() {
    this.state = State.NOT_STARTED;
    this.lastActionWasPass = false;
  }

  /**
   * Checks whether or not the game hasn't yet started.
   * Package-private: Used by SanguineModelImplementation to validate operations.
   * Public interface uses SanguineModel methods that check game state internally.
   *
   * @return true, if the game has not started. Otherwise, false
   */
  boolean isNotStarted() {
    return state == State.NOT_STARTED;
  }

  /**
   * Checks whether or not the game is in progress.
   * Package-private: Used by model classes to validate state before operations.
   * Public interface exposes game state via SanguineModel.isGameOver().
   *
   * @return true, if the game is in progress. Otherwise, false
   */
  boolean isInProgress() {
    return state == State.IN_PROGRESS;
  }

  /**
   * Checks whether or not the game is over.
   * Package-private: Used internally by model for state validation.
   * Public interface exposes this via SanguineModel.isGameOver().
   *
   * @return true, if the game is over. Otherwise, false
   */
  boolean isGameOver() {
    return state == State.GAME_OVER;
  }

  /**
   * Transitions the game to an in-progress state.
   * Package-private: Only called by SanguineModelImplementation.startGame().
   * Not exposed in public interface to prevent external state manipulation.
   *
   * @throws IllegalStateException if the game has already started
   */
  void start() {
    if (!isNotStarted()) {
      throw new IllegalStateException("The game has already started.");
    }
    state = State.IN_PROGRESS;
    lastActionWasPass = false;
  }

  /**
   * Ends the game. Just like that.
   * Package-private: Only called when both players pass consecutively.
   * Game ending is automatic based on game rules, not externally controllable.
   *
   * @throws IllegalStateException if the game is not in progress
   */
  void end() {
    if (!isInProgress()) {
      throw new IllegalStateException("The game has already ended.");
    }
    state = State.GAME_OVER;
  }

  /**
   * Records that a given action was a pass.
   * Package-private: Called by TurnManager when player passes.
   * Automatically ends game if two consecutive passes occur.
   */
  void recordPass() {
    if (!isInProgress()) {
      throw new IllegalStateException("Many not record pass if game not in progress.");
    }
    if (lastActionWasPass) {
      end();
    } else {
      lastActionWasPass = true;
    }
  }

  /**
   * Records that a given action was a card placement.
   * Package-private: Called by TurnManager after successful card placement.
   * Resets consecutive pass counter.
   */
  void recordCardPlaced() {
    if (!isInProgress()) {
      throw new IllegalStateException("May not record card placement if game not in progress.");
    }
    lastActionWasPass = false;

  }

  /**
   * Checks whether or not the last action was a pass.
   * Package-private: Used internally to track consecutive passes.
   * Not exposed in public interface.
   *
   * @return true, if the last action was a pass. Otherwise, false
   */
  boolean wasLastActionPass() {
    return lastActionWasPass;
  }

  /**
   * Gets the current state of the game.
   * Package-private: Used by model classes for state checking.
   * Public interface provides semantic methods (isGameOver) instead of raw state.
   *
   * @return the current state of the game
   */
  State getState() {
    return state;
  }
}
