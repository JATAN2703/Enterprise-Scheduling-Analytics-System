package calendar.model.analytics;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;

/**
 * Represents the result of a dashboard analytics computation over a date range.
 */

public class DashboardResult {

  private final LocalDate startDate;
  private final LocalDate endDate;
  private final int totalEvents;
  private final Map<String, Integer> eventsBySubject;
  private final Map<DayOfWeek, Integer> eventsByWeekday;
  private final Map<String, Integer> eventsByWeek;
  private final Map<YearMonth, Integer> eventsByMonth;
  private final double averageEventsPerDay;
  private final Map.Entry<LocalDate, Integer> busiestDay;
  private final Map.Entry<LocalDate, Integer> leastBusyDay;
  private final Map<String, Double> onlineVsPhysicalPercentage;

  /**
   * Private constructor. Use Builder to create instances.
   *
   * @param builder the builder containing all values
   */
  private DashboardResult(Builder builder) {
    this.startDate = builder.startDate;
    this.endDate = builder.endDate;
    this.totalEvents = builder.totalEvents;
    this.eventsBySubject = builder.eventsBySubject;
    this.eventsByWeekday = builder.eventsByWeekday;
    this.eventsByWeek = builder.eventsByWeek;
    this.eventsByMonth = builder.eventsByMonth;
    this.averageEventsPerDay = builder.averageEventsPerDay;
    this.busiestDay = builder.busiestDay;
    this.leastBusyDay = builder.leastBusyDay;
    this.onlineVsPhysicalPercentage = builder.onlineVsPhysicalPercentage;
  }

  /**
   * Creates a new Builder instance.
   *
   * @return a new Builder
   */
  public static Builder newBuilder() {
    return new Builder();
  }

  public LocalDate getStartDate() {
    return startDate;
  }

  public LocalDate getEndDate() {
    return endDate;
  }

  public int getTotalEvents() {
    return totalEvents;
  }

  public Map<String, Integer> getEventsBySubject() {
    return eventsBySubject;
  }

  public Map<DayOfWeek, Integer> getEventsByWeekday() {
    return eventsByWeekday;
  }

  public Map<String, Integer> getEventsByWeek() {
    return eventsByWeek;
  }

  public Map<YearMonth, Integer> getEventsByMonth() {
    return eventsByMonth;
  }

  public double getAverageEventsPerDay() {
    return averageEventsPerDay;
  }

  public Map.Entry<LocalDate, Integer> getBusiestDay() {
    return busiestDay;
  }

  public Map.Entry<LocalDate, Integer> getLeastBusyDay() {
    return leastBusyDay;
  }

  public Map<String, Double> getOnlineVsPhysicalPercentage() {
    return onlineVsPhysicalPercentage;
  }

  /**
   * Builder class for constructing DashboardResult instances.
   */
  public static class Builder {

    private LocalDate startDate;
    private LocalDate endDate;
    private int totalEvents;
    private Map<String, Integer> eventsBySubject;
    private Map<DayOfWeek, Integer> eventsByWeekday;
    private Map<String, Integer> eventsByWeek;
    private Map<YearMonth, Integer> eventsByMonth;
    private double averageEventsPerDay;
    private Map.Entry<LocalDate, Integer> busiestDay;
    private Map.Entry<LocalDate, Integer> leastBusyDay;
    private Map<String, Double> onlineVsPhysicalPercentage;

    /**
     * Default constructor for Builder.
     */
    public Builder() {
      // Default constructor
    }

    /**
     * Sets the start date of the range.
     *
     * @param startDate the start date
     * @return this builder
     */
    public Builder startDate(LocalDate startDate) {
      this.startDate = startDate;
      return this;
    }

    /**
     * Sets the end date of the range.
     *
     * @param endDate the end date
     * @return this builder
     */
    public Builder endDate(LocalDate endDate) {
      this.endDate = endDate;
      return this;
    }

    /**
     * Sets the total number of events.
     *
     * @param totalEvents the total count
     * @return this builder
     */
    public Builder totalEvents(int totalEvents) {
      this.totalEvents = totalEvents;
      return this;
    }

    /**
     * Sets the events grouped by subject.
     *
     * @param eventsBySubject map of subject to count
     * @return this builder
     */
    public Builder eventsBySubject(Map<String, Integer> eventsBySubject) {
      this.eventsBySubject = eventsBySubject;
      return this;
    }

    /**
     * Sets the events grouped by weekday.
     *
     * @param eventsByWeekday map of weekday to count
     * @return this builder
     */
    public Builder eventsByWeekday(Map<DayOfWeek, Integer> eventsByWeekday) {
      this.eventsByWeekday = eventsByWeekday;
      return this;
    }

    /**
     * Sets the events grouped by week.
     *
     * @param eventsByWeek map of week to count
     * @return this builder
     */
    public Builder eventsByWeek(Map<String, Integer> eventsByWeek) {
      this.eventsByWeek = eventsByWeek;
      return this;
    }

    /**
     * Sets the events grouped by month.
     *
     * @param eventsByMonth map of month to count
     * @return this builder
     */
    public Builder eventsByMonth(Map<YearMonth, Integer> eventsByMonth) {
      this.eventsByMonth = eventsByMonth;
      return this;
    }

    /**
     * Sets the average events per day.
     *
     * @param averageEventsPerDay the average
     * @return this builder
     */
    public Builder averageEventsPerDay(double averageEventsPerDay) {
      this.averageEventsPerDay = averageEventsPerDay;
      return this;
    }

    /**
     * Sets the busiest day.
     *
     * @param busiestDay entry with date and count
     * @return this builder
     */
    public Builder busiestDay(Map.Entry<LocalDate, Integer> busiestDay) {
      this.busiestDay = busiestDay;
      return this;
    }

    /**
     * Sets the least busy day.
     *
     * @param leastBusyDay entry with date and count
     * @return this builder
     */
    public Builder leastBusyDay(Map.Entry<LocalDate, Integer> leastBusyDay) {
      this.leastBusyDay = leastBusyDay;
      return this;
    }

    /**
     * Sets the online vs physical percentage.
     *
     * @param onlineVsPhysicalPercentage map with percentages
     * @return this builder
     */
    public Builder onlineVsPhysicalPercentage(Map<String, Double> onlineVsPhysicalPercentage) {
      this.onlineVsPhysicalPercentage = onlineVsPhysicalPercentage;
      return this;
    }

    /**
     * Builds the DashboardResult instance.
     *
     * @return a new DashboardResult
     */
    public DashboardResult build() {
      if (startDate == null || endDate == null) {
        throw new IllegalStateException("Start date and end date are required.");
      }
      return new DashboardResult(this);
    }
  }
}