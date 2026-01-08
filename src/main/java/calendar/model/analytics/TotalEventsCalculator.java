package calendar.model.analytics;

import calendar.model.Event;

/**
 * Calculator for the total number of events.
 */
public class TotalEventsCalculator implements MetricCalculator {

  private int count;

  /**
   * Constructs a new TotalEventsCalculator with count initialized to zero.
   */
  public TotalEventsCalculator() {
    this.count = 0;
  }


  @Override
  public void visit(Event event) {
    ++this.count;
  }

  @Override
  public Integer getResult() {
    return count;
  }

  @Override
  public MetricType getMetricType() {
    return MetricType.TOTAL_EVENTS;
  }
}
