package calendar.model.analytics;

import calendar.model.Event;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Calculator that finds the day with the fewest events.
 * Only considers days that have at least one event.
 */
public class LeastBusyDayCalculator implements MetricCalculator {

  private final Map<LocalDate, Integer> countByDay;

  /**
   * Constructs a new LeastBusyDayCalculator.
   */
  public LeastBusyDayCalculator() {
    this.countByDay = new HashMap<>();
  }

  @Override
  public void visit(Event event) {
    LocalDate date = event.getStart().toLocalDate();
    countByDay.merge(date, 1, Integer::sum);
  }

  @Override
  public Map.Entry<LocalDate, Integer> getResult() {
    if (countByDay.isEmpty()) {
      return null;
    }
    return countByDay.entrySet().stream()
        .min(Map.Entry.comparingByValue())
        .orElse(null);
  }

  @Override
  public MetricType getMetricType() {
    return MetricType.LEAST_BUSY_DAY;
  }

}