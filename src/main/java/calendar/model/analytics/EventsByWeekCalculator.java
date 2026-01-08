package calendar.model.analytics;

import calendar.model.Event;
import java.time.temporal.WeekFields;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Calculator that counts the number of events per week.
 */
public class EventsByWeekCalculator implements MetricCalculator {

  private final Map<String, Integer> countByWeek;
  private final WeekFields weekFields;

  /**
   * Constructs a new EventsByWeekCalculator.
   */
  public EventsByWeekCalculator() {
    this.countByWeek = new HashMap<>();
    this.weekFields = WeekFields.of(Locale.getDefault());
  }


  @Override
  public void visit(Event event) {
    int year = event.getStart().get(weekFields.weekBasedYear());
    int week = event.getStart().get(weekFields.weekOfWeekBasedYear());
    String key = year + "-W" + String.format("%02d", week);
    countByWeek.merge(key, 1, Integer::sum);
  }

  @Override
  public Map<String, Integer> getResult() {
    return new HashMap<>(countByWeek);
  }

  @Override
  public MetricType getMetricType() {
    return MetricType.EVENTS_BY_WEEK;
  }

}
