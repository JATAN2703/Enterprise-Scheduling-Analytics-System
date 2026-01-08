package calendar.model.analytics;

import java.time.DayOfWeek;
import java.util.EnumMap;
import java.util.Map;

/**
 * Calculator that counts the number of events per weekday.
 */
public class EventsByWeekdayCalculator implements MetricCalculator {
  private final Map<DayOfWeek, Integer> countByWeekday;

  /**
   * Constructs a new EventsByWeekdayCalculator.
   */
  public EventsByWeekdayCalculator() {
    this.countByWeekday = new EnumMap<>(DayOfWeek.class);
    initializeWeekdays();
  }


  @Override
  public void visit(calendar.model.Event event) {
    DayOfWeek day = event.getStart().getDayOfWeek();
    countByWeekday.merge(day, 1, Integer::sum);
  }

  @Override
  public Map<DayOfWeek, Integer> getResult() {
    return new EnumMap<>(countByWeekday);
  }


  @Override
  public MetricType getMetricType() {
    return MetricType.EVENTS_BY_WEEKDAY;
  }

  private void initializeWeekdays() {
    for (DayOfWeek day : DayOfWeek.values()) {
      countByWeekday.put(day, 0);
    }
  }
}
