package calendar.model.analytics;

import calendar.model.Event;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Calculator that finds the day with the most events.
 */
public class BusiestDayCalculator implements MetricCalculator {

  private final Map<LocalDate, Integer> countByDay;

  /**
   * Constructs a new BusiestDayCalculator.
   */
  public BusiestDayCalculator() {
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
        .max(Map.Entry.comparingByValue())
        .orElse(null);
  }

  @Override
  public MetricType getMetricType() {
    return MetricType.BUSIEST_DAY;
  }

}