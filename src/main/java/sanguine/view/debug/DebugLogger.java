package sanguine.view.debug;

/**
 * Logs debug messages to console for development and troubleshooting.
 * Provides methods for logging different types of events (selections, placements, errors).
 * Can be enabled or disabled to control debug output.
 */
public class DebugLogger {

  private static boolean enabled = true;

  /**
   * Logs a card selection event.
   *
   * @param index the index of the selected card in the hand
   * @param player the player who selected the card
   */
  public static void logCardSelection(int index, String player) {
    if (enabled) {
      System.out.println("Card selected. Index: " + index + ", Player: " + player);
    }
  }

  /**
   * Logs a cell selection event.
   *
   * @param row the row index of the selected cell
   * @param col the column index of the selected cell
   */
  public static void logCellSelection(int row, int col) {
    if (enabled) {
      System.out.println("Cell selected. Row: " + row + ", Col: " + col);
    }
  }

  /**
   * Logs a key press event to the console.
   *
   * @param key the key that was pressed
   * @param action the action associated with the key
   */
  public static void logKeyPress(String key, String action) {
    if (enabled) {
      System.out.println("Key pressed. Key: " + key + ", Action: " + action);
    }
  }

  /**
   * Logs a general action to the console.
   *
   * @param action the action that occurred
   */
  public static void logAction(String action) {
    if (enabled) {
      System.out.println("Action: " + action);
    }
  }

  /**
   * Enables or disables debug logging.
   *
   * @param enabled if true, enables logging. Otherwise, is disabled.
   */
  public static void setEnabled(boolean enabled) {
    DebugLogger.enabled = enabled;
  }

}
