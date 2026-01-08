package calendar.model.analytics;

import calendar.model.Event;

/**
 * Interface for calculating various metrics based on calendar events.
 * Implementations of this interface will define specific metric calculations.
 */
public interface MetricCalculator {

  /**
   * Processes a single event to update the metric calculation.
   *
   * @param event the event to process
   */
  void visit(Event event);

  /**
   * Returns the final result of the metric calculation.
   *
   * @return the calculated metric result
   */
  Object getResult();

  /**
   * Returns the type of metric being calculated.
   *
   * @return the metric type
   */
  MetricType getMetricType();
}
