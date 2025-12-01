package sanguine.view.theme;

import java.awt.Color;
import java.awt.Font;
import sanguine.model.PlayerColor;

/**
 * Defines the visual theme constants for the Sanguine game UI.
 * Contains colors, sizes, fonts, and styling for all visual components.
 * Centralizes theme configuration for consistent appearance across the view.
 */
public class SanguineTheme {

  public static final Color RED_PLAYER_COLOR = Color.RED;
  public static final Color BLUE_PLAYER_COLOR = Color.BLUE;

  public static final Color RED_CARD_BG = new Color(255, 200, 200);
  public static final Color BLUE_CARD_BG = new Color(125, 200, 255);
  public static final Color RED_CARD_BOARD = new Color(255, 150, 150);
  public static final Color BLUE_CARD_BOARD = new Color(75, 150, 255);

  public static final Color SELECT_COLOR = Color.CYAN;

  public static final Color INFLUENCE_YES = Color.CYAN;
  public static final Color INFLUENCE_NO = Color.GRAY;
  public static final Color INFLUENCE_CENTER = Color.YELLOW;

  public static final Color BORDER_COLOR = Color.BLACK;
  public static final Color TEXT_COLOR = Color.BLACK;

  //some educated guesses, will need to check back when actually viewing GUI!!!
  public static final Font CARD_TITLE_FONT = new Font("Arial", Font.BOLD, 12);
  public static final Font CARD_INFO_FONT = new Font("Arial", Font.PLAIN, 10);
  public static final Font GRID_FONT = new Font("Arial", Font.PLAIN, 10);
  public static final Font PAWN_FONT = new Font("Arial", Font.BOLD, 40);
  public static final Font SCORE_FONT = new Font("Arial", Font.BOLD, 20);
  public static final Font STATUS_FONT = new Font("Arial", Font.BOLD, 16);

  public static final int CELL_SIZE = 100;
  public static final int CARD_WIDTH = 120;
  public static final int CARD_HEIGHT = 180;
  public static final int GRID_CELL_SIZE = 15;
  public static final int BORDER_WIDTH = 2;



  private SanguineTheme() {}

  /**
   * Gets the color associated with a given player.
   *
   * @param player the player whose color is to be retrieved
   * @return the color of the given player
   */
  public static Color getPlayerColor(PlayerColor player) {
    return player == PlayerColor.RED ? RED_PLAYER_COLOR : BLUE_PLAYER_COLOR;
  }

  /**
   * Gets the background color for a card.
   *
   * @param owner the owner of the card
   * @param isSelected true, if the card is selected. Otherwise, false.
   * @return the background color for the card
   */
  public static Color getCardBackground(PlayerColor owner, boolean isSelected) {
    if (isSelected) {
      return SELECT_COLOR;
    }

    return owner == PlayerColor.RED ? RED_CARD_BG : BLUE_CARD_BG;

  }

  /**
   * Gets the color for the card displayed on the board.
   *
   * @param owner the owner of the card
   * @return the board display color for the card
   */
  public static Color getBoardCardColor(PlayerColor owner) {
    return owner == PlayerColor.RED ? RED_CARD_BOARD : BLUE_CARD_BOARD;
  }

}
