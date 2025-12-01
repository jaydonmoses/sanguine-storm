package sanguine.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Test class for Influence enum - validates influence type functionality.
 */
public class InfluenceTest {

  @Test
  public void testAllInfluenceTypesExist() {
    // Test that all expected influence types exist
    assertNotNull("X should exist", Influence.X);
    assertNotNull("I should exist", Influence.I);
    assertNotNull("C should exist", Influence.C);
  }

  @Test
  public void testInfluenceValues() {
    // Test that influences have expected number of values
    Influence[] influences = Influence.values();
    assertEquals("Should have 3 influence types", 3, influences.length);
    
    // Verify specific influences are present
    boolean hasX = false;
    boolean hasI = false;
    boolean hasC = false;
    
    for (Influence inf : influences) {
      switch (inf) {
        case X:
          hasX = true;
          break;
        case I:
          hasI = true;
          break;
        case C:
          hasC = true;
          break;
        default:
          // No additional influence types expected
          break;
      }
    }
    
    assertTrue("X should be present", hasX);
    assertTrue("I should be present", hasI);
    assertTrue("C should be present", hasC);
  }

  @Test
  public void testInfluenceEquality() {
    // Test that influences can be compared correctly
    assertEquals("Same influence should be equal", Influence.X, Influence.X);
    assertNotEquals("Different influences should not be equal", Influence.X, Influence.I);
    
    // Test ordinal consistency
    assertTrue("Ordinals should be non-negative", Influence.X.ordinal() >= 0);
    assertTrue("Ordinals should be non-negative", Influence.I.ordinal() >= 0);
    assertTrue("Ordinals should be non-negative", Influence.C.ordinal() >= 0);
  }

  @Test
  public void testInfluenceStringRepresentation() {
    // Test that influences have string representations
    assertNotNull("X should have string representation", Influence.X.toString());
    assertNotNull("I should have string representation", Influence.I.toString());
    assertNotNull("C should have string representation", Influence.C.toString());
    
    // Verify string representations are not empty
    assertFalse("X string should not be empty", Influence.X.toString().isEmpty());
    assertFalse("I string should not be empty", Influence.I.toString().isEmpty());
    assertFalse("C string should not be empty", Influence.C.toString().isEmpty());
  }

  @Test
  public void testInfluenceValueOf() {
    // Test valueOf functionality
    assertEquals("Should parse X", Influence.X, Influence.valueOf("X"));
    assertEquals("Should parse I", Influence.I, Influence.valueOf("I"));
    assertEquals("Should parse C", Influence.C, Influence.valueOf("C"));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testInvalidInfluenceValueOf() {
    Influence.valueOf("INVALID");
  }

  @Test
  public void testInfluenceInSwitchStatement() {
    // Test that influences work properly in switch statements
    for (Influence influence : Influence.values()) {
      String result = getInfluenceDescription(influence);
      assertNotNull("Switch should handle all influences", result);
      assertFalse("Description should not be empty", result.isEmpty());
    }
  }

  private String getInfluenceDescription(Influence influence) {
    switch (influence) {
      case X:
        return "No effect influence";
      case I:
        return "Influence effect";
      case C:
        return "Card center influence";
      default:
        return "Unknown influence";
    }
  }

  @Test
  public void testInfluenceHashCode() {
    // Test hashCode consistency
    Influence x1 = Influence.X;
    Influence x2 = Influence.X;
    
    assertEquals("Equal objects should have same hashCode", x1.hashCode(), x2.hashCode());
    
    // Test that different enums have different hash codes (usually)
    assertNotEquals("Different enums usually have different hash codes", 
                    Influence.X.hashCode(), Influence.I.hashCode());
  }

  @Test
  public void testInfluenceEnumContract() {
    // Test basic enum contract
    for (Influence influence : Influence.values()) {
      assertNotNull("Influence should not be null", influence);
      assertEquals("valueOf(toString()) should return same object", 
                   influence, Influence.valueOf(influence.toString()));
    }
  }
}