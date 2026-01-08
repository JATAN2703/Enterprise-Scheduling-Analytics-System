package calendar.model.analytics;

import static calendar.model.analytics.MetricType.EVENTS_BY_MONTH;

import calendar.model.Event;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

/**
 * Calculator that counts the number of events per month.
 */
public class EventsByMonthCalculator implements MetricCalculator {

  private final Map<YearMonth, Integer> countByMonth;

  /**
   * Constructs a new EventsByMonthCalculator.
   */
  public EventsByMonthCalculator() {
    this.countByMonth = new HashMap<>();
  }

  @Override
  public void visit(Event event) {
    YearMonth yearMonth = YearMonth.from(event.getStart());
    countByMonth.merge(yearMonth, 1, Integer::sum);

  }

  @Override
  public Map<YearMonth, Integer> getResult() {
    return new HashMap<>(countByMonth);
  }

  @Override
  public MetricType getMetricType() {
    return EVENTS_BY_MONTH;
  }

}
