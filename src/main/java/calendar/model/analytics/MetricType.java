package calendar.model.analytics;

/**
 * Enum representing different types of metrics that can be calculated
 * for calendar events.
 */
public enum MetricType {
  TOTAL_EVENTS,
  EVENTS_BY_SUBJECT,
  EVENTS_BY_WEEKDAY,
  EVENTS_BY_WEEK,
  EVENTS_BY_MONTH,
  AVERAGE_EVENTS_PER_DAY,
  BUSIEST_DAY,
  LEAST_BUSY_DAY,
  ONLINE_VS_PHYSICAL_PERCENTAGE
}
