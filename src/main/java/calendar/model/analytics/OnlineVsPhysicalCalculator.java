package calendar.model.analytics;

import calendar.model.Event;
import calendar.model.LocationType;
import java.util.HashMap;
import java.util.Map;

/**
 * Calculator that computes the percentage of online vs physical events.
 */
public class OnlineVsPhysicalCalculator implements MetricCalculator {

  private int onlineCount;
  private int physicalCount;

  /**
   * Constructs a new OnlineVsPhysicalCalculator.
   */
  public OnlineVsPhysicalCalculator() {
    this.onlineCount = 0;
    this.physicalCount = 0;
  }

  @Override
  public void visit(Event event) {
    if (event.getLocationType() == LocationType.ONLINE) {
      onlineCount++;
    } else {
      physicalCount++;
    }
  }

  @Override
  public Map<String, Double> getResult() {
    Map<String, Double> result = new HashMap<>();
    int total = onlineCount + physicalCount;

    if (total == 0) {
      result.put("online", 0.0);
      result.put("physical", 0.0);
    } else {
      result.put("online", (onlineCount * 100.0) / total);
      result.put("physical", (physicalCount * 100.0) / total);
    }
    return result;
  }

  @Override
  public MetricType getMetricType() {
    return MetricType.ONLINE_VS_PHYSICAL_PERCENTAGE;
  }
}