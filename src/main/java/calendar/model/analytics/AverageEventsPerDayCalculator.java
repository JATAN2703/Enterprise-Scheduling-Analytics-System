package calendar.model.analytics;

import calendar.model.Event;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Calculator that computes the average number of events per day.
 */
public class AverageEventsPerDayCalculator implements MetricCalculator {

  private int totalEvents;
  private final LocalDate startDate;
  private final LocalDate endDate;

  /**
   * Constructs a new AverageEventsPerDayCalculator with the specified date range.
   *
   * @param startDate the start date of the range (inclusive)
   * @param endDate   the end date of the range (inclusive)
   */
  public AverageEventsPerDayCalculator(LocalDate startDate, LocalDate endDate) {
    if (startDate == null || endDate == null) {
      throw new IllegalArgumentException("Start and end dates cannot be null.");
    }
    this.startDate = startDate;
    this.endDate = endDate;
    this.totalEvents = 0;
  }

  @Override
  public void visit(Event event) {
    totalEvents++;
  }

  @Override
  public Double getResult() {
    long totalDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;
    if (totalDays <= 0) {
      return 0.0;
    }
    return (double) totalEvents / totalDays;
  }

  @Override
  public MetricType getMetricType() {
    return MetricType.AVERAGE_EVENTS_PER_DAY;
  }
}