package sanguine.reader;


import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import sanguine.model.Card;

/**
 * Reads deck config files.
 * Coordinates the parsing of card definitions.
 */
public class DeckReader {

  private final CardParser cardParser;

  /**
   * Constructs a new reader, with its card parser.
   */
  public DeckReader() {
    this.cardParser = new CardParser();
  }

  /**
   * Reads a deck configuration file, returning a list of cards.
   *
   * @param filepath path to the deck config file
   * @return list of cards, defined in the file
   * @throws IOException if file can't be read
   * @throws IllegalArgumentException if file format is not valid
   */
  public List<Card> readDeck(String filepath) throws IOException {
    validateFilepath(filepath);
    try (BufferedReader reader = new BufferedReader(new FileReader(filepath))) {
      return readAllCards(reader);
    } catch (NumberFormatException ex) {
      throw new IllegalArgumentException(ex);
    }
  }

  //validates filepath is not null or empty
  //helper method for readDeck()
  private void validateFilepath(String filepath) {
    if (filepath == null || filepath.trim().isEmpty()) {
      throw new IllegalArgumentException("Filepath may not be null or empty.");
    }
  }

  //reads all cards from the reader
  //helper method for readDeck()
  private List<Card> readAllCards(BufferedReader reader) throws IOException {
    List<Card> cards = new ArrayList<>();

    String line;
    while ((line = reader.readLine()) != null) {
      if (!isEmptyLine(line)) {
        Card card = cardParser.parseCard(line, reader);
        cards.add(card);
      }
    }

    return cards;
  }

  //checks whether or not a line is empty
  //helper method for readAllCards()
  private boolean isEmptyLine(String line) {
    return line.trim().isEmpty();
  }

}
