package sanguine.model;

/**
 * Location of all game constants.
 * Contains all magic numbers and config values used throughout game.
 */
public final class GameConsts {

  //Should prevent instantiation
  private GameConsts() {
    throw new AssertionError("Can't instantiate the constants class.");
  }

  //Minimum number of rows allowed on board
  public static final int MIN_ROWS = 1;

  //Minimum number of columns allowed on board (must be odd!)
  public static final int MIN_COLS = 3;

  //Minimum cost, in pawns, to play a given card
  public static final int MIN_COST = 1;

  //Maximum cost, in paws, to play a given card
  public static final int MAX_COST = 3;

  //Minimum scoring value for a given card
  public static final int MIN_VALUE = 1;

  //Maximum number of pawns that can occupy any given single cell
  public static final int MAX_PAWNS = 3;

  //Minimum number of pawns (used for validation purposes)
  public static final int MIN_PAWNS = 0;

  //Size of the influence grid (default of 5x5)
  public static final int INFLUENCE_GRID_SIZE = 5;

  //Center position of the influence grid
  public static final int INFLUENCE_CENTER = 2;

  //Maximum ratio of hand size : deck size
  //(default: hand must be <= deck/3)
  public static final int MAX_HAND_SIZE_RATIO = 3;

  //Character to represent an empty cell
  public static final char EMPTY_CELL = '_';

  //Character to represent a Red player's card
  public static final char RED_CARD = 'R';

  //Character to represent a Blue player's card
  public static final char BLUE_CARD = 'B';

  //Character to represent influence in a deck/grid file
  public static final char INFLUENCE_CHAR = 'I';

  //Character to represent no influence in a deck/grid file
  public static final char NO_INFLUENCE_CHAR = 'X';

  //Character to represent the card center in a deck/grid file
  public static final char CENTER_CHAR = 'C';

  //Maximum number of turns before game is forced to end
  //Arbitrary value, default of 100
  public static final int MAX_TURNS = 100;

  //Number of consecutive passes needed to end game
  public static final int PASSES_TO_END = 2;

}
