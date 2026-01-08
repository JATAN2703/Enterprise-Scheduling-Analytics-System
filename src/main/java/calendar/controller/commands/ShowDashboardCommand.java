package calendar.controller.commands;

import calendar.controller.CalendarController;
import calendar.model.Calendar;
import calendar.model.Event;
import calendar.model.analytics.AverageEventsPerDayCalculator;
import calendar.model.analytics.BusiestDayCalculator;
import calendar.model.analytics.DashboardResult;
import calendar.model.analytics.EventsByMonthCalculator;
import calendar.model.analytics.EventsBySubjectCalculator;
import calendar.model.analytics.EventsByWeekCalculator;
import calendar.model.analytics.EventsByWeekdayCalculator;
import calendar.model.analytics.LeastBusyDayCalculator;
import calendar.model.analytics.MetricCalculator;
import calendar.model.analytics.OnlineVsPhysicalCalculator;
import calendar.model.analytics.TotalEventsCalculator;
import calendar.view.TextualView;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Command to display the calendar analytics dashboard for a date range.
 * Command: show calendar dashboard from YYYY-MM-DD to YYYY-MM-DD
 */
public class ShowDashboardCommand implements CalendarCommand {

  private final LocalDate startDate;
  private final LocalDate endDate;

  /**
   * Constructs a ShowDashboardCommand with the specified date range.
   *
   * @param startDate the start date of the range (inclusive)
   * @param endDate   the end date of the range (inclusive)
   */
  public ShowDashboardCommand(LocalDate startDate, LocalDate endDate) {
    if (startDate == null || endDate == null) {
      throw new IllegalArgumentException("Start and end dates cannot be null.");
    }
    if (endDate.isBefore(startDate)) {
      throw new IllegalArgumentException("End date cannot be before start date.");
    }
    this.startDate = startDate;
    this.endDate = endDate;
  }

  @Override
  public void execute(CalendarController controller, TextualView view) throws IOException {
    Calendar activeCal = controller.getActiveCalendar();
    ZoneId zone = activeCal.getZoneId();

    ZonedDateTime startRange = startDate.atStartOfDay(zone);
    ZonedDateTime endRange = endDate.atTime(LocalTime.MAX).atZone(zone);


    TotalEventsCalculator totalCalc = new TotalEventsCalculator();
    EventsBySubjectCalculator subjectCalc = new EventsBySubjectCalculator();
    EventsByWeekdayCalculator weekdayCalc = new EventsByWeekdayCalculator();
    EventsByWeekCalculator weekCalc = new EventsByWeekCalculator();
    EventsByMonthCalculator monthCalc = new EventsByMonthCalculator();
    AverageEventsPerDayCalculator avgCalc = new AverageEventsPerDayCalculator(startDate, endDate);
    BusiestDayCalculator busiestCalc = new BusiestDayCalculator();
    LeastBusyDayCalculator leastBusyCalc = new LeastBusyDayCalculator();
    OnlineVsPhysicalCalculator onlineCalc = new OnlineVsPhysicalCalculator();

    List<MetricCalculator> calculators = new ArrayList<>();
    calculators.add(totalCalc);
    calculators.add(subjectCalc);
    calculators.add(weekdayCalc);
    calculators.add(weekCalc);
    calculators.add(monthCalc);
    calculators.add(avgCalc);
    calculators.add(busiestCalc);
    calculators.add(leastBusyCalc);
    calculators.add(onlineCalc);

    List<Event> events = activeCal.getEventsInRange(startRange, endRange);

    events.forEach(event -> calculators.forEach(calc -> calc.visit(event)));


    DashboardResult result = DashboardResult.newBuilder().startDate(startDate).endDate(endDate)
        .totalEvents(totalCalc.getResult()).eventsBySubject(subjectCalc.getResult())
        .eventsByWeekday(weekdayCalc.getResult()).eventsByWeek(weekCalc.getResult())
        .eventsByMonth(monthCalc.getResult()).averageEventsPerDay(avgCalc.getResult())
        .busiestDay(busiestCalc.getResult()).leastBusyDay(leastBusyCalc.getResult())
        .onlineVsPhysicalPercentage(onlineCalc.getResult()).build();

    displayDashboard(result, view);
  }

  /**
   * Formats and displays the dashboard result to the view.
   *
   * @param result the dashboard result
   * @param view   the textual view
   * @throws IOException if writing fails
   */
  private void displayDashboard(DashboardResult result, TextualView view) throws IOException {
    view.displayLine("Dashboard for " + result.getStartDate() + " to " + result.getEndDate());
    view.displayLine(System.lineSeparator());
    view.displayLine("Total events: " + result.getTotalEvents());
    displayBySubject(result, view);
    displayByWeekday(result, view);
    displayByWeek(result, view);
    displayByMonth(result, view);
    displayAverageAndBusyDays(result, view);
    displayOnlinePercentage(result, view);
  }

  private void displayBySubject(DashboardResult result, TextualView view) throws IOException {
    view.displayLine("Events by subject:");
    for (Map.Entry<String, Integer> entry : result.getEventsBySubject().entrySet()) {
      view.displayLine("  " + entry.getKey() + ": " + entry.getValue());
    }
  }

  private void displayByWeekday(DashboardResult result, TextualView view) throws IOException {
    view.displayLine("Events by weekday:");
    for (DayOfWeek day : DayOfWeek.values()) {
      view.displayLine("  " + day + ": " + result.getEventsByWeekday().getOrDefault(day, 0));
    }
  }

  private void displayByWeek(DashboardResult result, TextualView view) throws IOException {
    view.displayLine("Events by week:");
    result.getEventsByWeek().entrySet().stream().sorted(Map.Entry.comparingByKey())
        .forEach(entry -> {
          try {
            view.displayLine("  " + entry.getKey() + ": " + entry.getValue());
          } catch (IOException e) {
            throw new RuntimeException(e);
          }
        });
  }

  private void displayByMonth(DashboardResult result, TextualView view) throws IOException {
    view.displayLine("Events by month:");
    for (Map.Entry<YearMonth, Integer> entry : result.getEventsByMonth().entrySet()) {
      view.displayLine("  " + entry.getKey() + ": " + entry.getValue());
    }
  }

  private void displayAverageAndBusyDays(DashboardResult result, TextualView view)
      throws IOException {
    view.displayLine(
        String.format("Average events per day: %.2f", result.getAverageEventsPerDay()));

    Map.Entry<LocalDate, Integer> busiest = result.getBusiestDay();
    view.displayLine("Busiest day: "
        + (busiest != null ? busiest.getKey() + " (" + busiest.getValue() + " events)" : "none"));

    Map.Entry<LocalDate, Integer> leastBusy = result.getLeastBusyDay();
    view.displayLine("Least busy day: "
        + (leastBusy != null ? leastBusy.getKey() + " (" + leastBusy.getValue() + " events)" :
        "none"));
  }

  private void displayOnlinePercentage(DashboardResult result, TextualView view)
      throws IOException {
    Map<String, Double> online = result.getOnlineVsPhysicalPercentage();
    view.displayLine(String.format("Online: %.1f%%, Physical: %.1f%%", online.get("online"),
        online.get("physical")));
  }
}