package sanguine.model;

/**
 * The listener interface for receiving model events.
 * Views are subscribers, implementing this interface.
 * The model is the publisher, notifying subscribers.
 */
public interface ModelListener {

  /**
   * Is called when the model's state is changed.
   */
  void stateChanged();

}
