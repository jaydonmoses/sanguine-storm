package sanguine.reader;

import java.io.BufferedReader;
import java.io.IOException;
import sanguine.model.Card;

/**
 * Parses individual card definitions.
 */
public class CardParser {

  private final InfluenceGridParser gridParser;

  /**
   * Constructs a new CardParser, along with its grid parser.
   * Package-private constructor to restrict creation to reader package.
   */
  CardParser() {
    this.gridParser = new InfluenceGridParser();
  }

  /**
   * Parses a card, from a header line and subsequent grid lines.
   * Package-private to allow DeckReader to parse individual cards.
   *
   * @param headerLine the line containing name, cost, and value
   * @param reader the reader
   * @return the parsed card
   * @throws IOException if reading fails, for some reason
   * @throws IllegalArgumentException if format is not valid
   */
  Card parseCard(String headerLine, BufferedReader reader) throws IOException {
    CardHeader header = parseHeader(headerLine);
    boolean[][] influence = gridParser.parse(reader);
    return new Card(header.name, header.cost, header.value, influence);
  }

  //parses the card header line
  private CardHeader parseHeader(String line) {
    String[] parts = line.split("\\s+"); //splits at whitespaces, in header
    if (parts.length != 3) {
      throw new IllegalArgumentException(
          "Card header must be in format: (NAME COST VALUE)."
              + "Got: " + line);
    }

    try {
      String name = parts[0];
      int cost = Integer.parseInt(parts[1]);
      int value = Integer.parseInt(parts[2]);
      return new CardHeader(name, cost, value);
    } catch (NumberFormatException ex) {
      throw new IllegalArgumentException(ex);
    }
  }

  //parsed card header info
  private static class CardHeader {
    final String name;
    final int cost;
    final int value;

    CardHeader(String name, int cost, int value) {
      this.name = name;
      this.cost = cost;
      this.value = value;
    }
  }

}
