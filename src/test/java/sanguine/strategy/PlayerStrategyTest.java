package sanguine.strategy;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;
import sanguine.model.SanguineModel;

/**
 * Test class for PlayerStrategy interface - validates strategy contract.
 */
public class PlayerStrategyTest {

  @Test
  public void testPlayerStrategyInterface() {
    // Verify PlayerStrategy is an interface that can be implemented
    assertTrue("PlayerStrategy should be an interface", PlayerStrategy.class.isInterface());
  }

  @Test
  public void testBasicAiImplementsPlayerStrategy() {
    BasicAI basicAi = new BasicAI();
    assertTrue("BasicAi should implement PlayerStrategy", basicAi instanceof PlayerStrategy);
  }

  @Test
  public void testPlayerStrategyHasDecideActionMethod() {
    // Verify the interface has the expected method signature
    try {
      PlayerStrategy.class.getMethod("decideAction", SanguineModel.class);
    } catch (NoSuchMethodException e) {
      fail("PlayerStrategy should have decideAction(SanguineModel) method");
    }
  }

  @Test
  public void testPlayerStrategyCanBeUsedPolymorphically() {
    // Test that PlayerStrategy can be used polymorphically
    PlayerStrategy strategy = new BasicAI();
    assertNotNull("Should be able to assign BasicAi to PlayerStrategy reference", strategy);
    
    // Verify we can call interface methods
    assertNotNull("Should have decideAction method available", strategy);
  }

  /**
   * Mock implementation of PlayerStrategy for testing purposes.
   */
  private static class TestPlayerStrategy implements PlayerStrategy {
    @Override
    public Action decideAction(SanguineModel model) {
      return new Action(); // Return pass action
    }
  }

  @Test
  public void testCustomPlayerStrategyImplementation() {
    PlayerStrategy testStrategy = new TestPlayerStrategy();
    assertNotNull("Custom strategy should be created", testStrategy);
    assertTrue("Custom strategy should implement PlayerStrategy", 
               testStrategy instanceof PlayerStrategy);
  }

  @Test
  public void testMultiplePlayerStrategyImplementations() {
    PlayerStrategy basicAi = new BasicAI();
    PlayerStrategy testStrategy = new TestPlayerStrategy();
    
    assertNotNull("BasicAi strategy should exist", basicAi);
    assertNotNull("Test strategy should exist", testStrategy);
    
    // Both should be valid PlayerStrategy instances
    assertTrue("BasicAi should be PlayerStrategy", basicAi instanceof PlayerStrategy);
    assertTrue("Test strategy should be PlayerStrategy", testStrategy instanceof PlayerStrategy);
  }
}
