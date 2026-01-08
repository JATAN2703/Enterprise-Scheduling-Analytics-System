package calendar.model.analytics;

import java.util.HashMap;
import java.util.Map;

/**
 * Calculator that counts the number of events per subject.
 */
public class EventsBySubjectCalculator implements MetricCalculator {

  private final Map<String, Integer> countBySubject;

  /**
   * Constructs a new EventsBySubjectCalculator.
   */
  public EventsBySubjectCalculator() {
    this.countBySubject = new HashMap<>();
  }


  @Override
  public void visit(calendar.model.Event event) {
    String subject = event.getSubject();
    countBySubject.merge(subject, 1, Integer::sum);
  }

  @Override
  public Map<String, Integer> getResult() {
    return new HashMap<>(countBySubject);
  }

  @Override
  public MetricType getMetricType() {
    return MetricType.EVENTS_BY_SUBJECT;
  }

}
