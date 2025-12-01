package sanguine.model;

/**
 * Influence represents how a card being put onto the board will affect other cards
 * on the board.
 */
public enum Influence {
  X, // no effect
  I, // influence
  C  // card center
}