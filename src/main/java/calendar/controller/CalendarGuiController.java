package calendar.controller;

import calendar.model.Calendar;
import calendar.model.CalendarApplication;
import calendar.model.Event;
import calendar.model.EventStatus;
import calendar.model.LocationType;
import calendar.model.analytics.AverageEventsPerDayCalculator;
import calendar.model.analytics.BusiestDayCalculator;
import calendar.model.analytics.DashboardResult;
import calendar.model.analytics.EventsByMonthCalculator;
import calendar.model.analytics.EventsBySubjectCalculator;
import calendar.model.analytics.EventsByWeekCalculator;
import calendar.model.analytics.EventsByWeekdayCalculator;
import calendar.model.analytics.LeastBusyDayCalculator;
import calendar.model.analytics.OnlineVsPhysicalCalculator;
import calendar.model.analytics.TotalEventsCalculator;
import calendar.util.CalendarExporter;
import calendar.util.IcsExporter;
import calendar.view.CalendarGuiView;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * The Controller for the GUI version of the Calendar Application.
 * It implements the Features interface to handle callbacks from the View.
 */
public class CalendarGuiController implements Features {

  private final CalendarApplication model;
  private final CalendarGuiView view;

  private Calendar activeCalendar;
  private LocalDate currentMonthView;

  /**
   * Constructs the GUI Controller.
   * Initializes the model with a default calendar if none exists.
   *
   * @param model The application model.
   * @param view  The GUI view.
   */
  public CalendarGuiController(CalendarApplication model, CalendarGuiView view) {
    this.model = model;
    this.view = view;
    this.currentMonthView = LocalDate.now();
    this.view.addFeatures(this);
    initializeDefaultCalendar();
  }

  private void initializeDefaultCalendar() {
    String defaultName = "Home";
    try {
      model.getCalendar(defaultName);
    } catch (IllegalArgumentException e) {
      model.createCalendar(defaultName, ZoneId.systemDefault());
    }
    this.activeCalendar = model.getCalendar(defaultName);
    updateView();
  }

  private void updateView() {
    if (activeCalendar != null) {
      List<String> allNames = new ArrayList<>(model.getCalendarNames());
      view.setAvailableCalendars(allNames, activeCalendar.getName());
      List<Event> events = activeCalendar.getAllEvents();
      view.refresh(currentMonthView, events, activeCalendar.getName());
    }
  }

  @Override
  public void createNewCalendar(String name, String timezone) {
    try {
      ZoneId zone = ZoneId.of(timezone);
      model.createCalendar(name, zone);
      switchCalendar(name);
    } catch (Exception e) {
      view.showErrorMessage("Error creating calendar: " + e.getMessage());
    }
  }

  @Override
  public void switchCalendar(String name) {
    try {
      this.activeCalendar = model.getCalendar(name);
      updateView();
    } catch (IllegalArgumentException e) {
      view.showErrorMessage("Calendar not found: " + name);
    }
  }

  @Override
  public void nextMonth() {
    this.currentMonthView = this.currentMonthView.plusMonths(1);
    updateView();
  }

  @Override
  public void previousMonth() {
    this.currentMonthView = this.currentMonthView.minusMonths(1);
    updateView();
  }

  @Override
  public void selectDay(LocalDate date) {
    if (activeCalendar == null) {
      return;
    }
    List<Event> events = activeCalendar.getEventsOn(date);
    view.showDayDetails(date, events);
  }

  @Override
  public void createEvent(String subject, LocalDate startDate, LocalDate endDate,
                          LocalTime start, LocalTime end, LocationType type, String location,
                          String description, EventStatus status) {
    try {
      validateActiveCalendar();
      ZoneId zone = activeCalendar.getZoneId();

      ZonedDateTime startDateTime = startDate.atTime(start).atZone(zone);
      ZonedDateTime endDateTime = endDate.atTime(end).atZone(zone);

      Event event = Event.newBuilder()
          .subject(subject)
          .start(startDateTime)
          .end(endDateTime)
          .locationType(type)
          .location(location)
          .description(description)
          .status(status)
          .build();

      activeCalendar.addEvent(event);
      updateView();
    } catch (Exception e) {
      view.showErrorMessage("Failed to create event: " + e.getMessage());
    }
  }

  @Override
  public void createRecurringEvent(String subject, LocalDate startRecur, LocalTime start,
                                   LocalTime end, List<DayOfWeek> days, Integer occurrences,
                                   LocalDate until, LocationType type, String location,
                                   String description, EventStatus status) {
    try {
      validateActiveCalendar();
      ZoneId zone = activeCalendar.getZoneId();
      String seriesId = UUID.randomUUID().toString();

      LocalDate current = startRecur;
      int count = 0;

      while (true) {
        if (occurrences != null && count >= occurrences) {
          break;
        }
        if (until != null && current.isAfter(until)) {
          break;
        }
        if (count > 1000) {
          throw new IllegalStateException("Too many events generated.");
        }

        if (days.contains(current.getDayOfWeek())) {
          ZonedDateTime startDateTime = current.atTime(start).atZone(zone);
          ZonedDateTime endDateTime = current.atTime(end).atZone(zone);

          Event event = Event.newBuilder()
              .subject(subject)
              .start(startDateTime)
              .end(endDateTime)
              .seriesId(seriesId)
              .locationType(type)
              .location(location)
              .description(description)
              .status(status)
              .build();

          activeCalendar.addEvent(event);
          count++;
        }
        current = current.plusDays(1);
      }

      if (count == 0) {
        throw new IllegalArgumentException("No events were created based on"
            +
            " the selected criteria.");
      }
      updateView();

    } catch (Exception e) {
      view.showErrorMessage("Failed to create series: " + e.getMessage());
    }
  }

  @Override
  public void updateEvent(Event original, String subject, LocalDate startDate, LocalDate endDate,
                          LocalTime start, LocalTime end, LocationType type, String location,
                          String description, EventStatus status, boolean applyToSeries) {
    try {
      validateActiveCalendar();
      ZoneId zone = activeCalendar.getZoneId();

      if (applyToSeries && original.getSeriesId() != null) {
        String seriesId = original.getSeriesId();
        List<Event> seriesEvents = activeCalendar.findEventsBySeries(seriesId);

        for (Event e : seriesEvents) {
          LocalDate instanceDate = e.getStart().toLocalDate();
          ZonedDateTime startDateTime = instanceDate.atTime(start).atZone(zone);
          ZonedDateTime endDateTime = instanceDate.atTime(end).atZone(zone);

          Event updated = Event.newBuilder(e)
              .subject(subject)
              .start(startDateTime)
              .end(endDateTime)
              .locationType(type)
              .location(location)
              .description(description)
              .status(status)
              .build();

          activeCalendar.updateEvent(e, updated);
        }
      } else {
        ZonedDateTime startDateTime = startDate.atTime(start).atZone(zone);
        ZonedDateTime endDateTime = endDate.atTime(end).atZone(zone);

        Event newEvent = Event.newBuilder(original)
            .subject(subject)
            .start(startDateTime)
            .end(endDateTime)
            .locationType(type)
            .location(location)
            .description(description)
            .status(status)
            .build();

        activeCalendar.updateEvent(original, newEvent);
      }
      updateView();
    } catch (Exception e) {
      view.showErrorMessage("Failed to update event: " + e.getMessage());
    }
  }

  @Override
  public void exportCalendar(String filename) {
    try {
      validateActiveCalendar();
      if (filename.endsWith(".csv")) {
        new CalendarExporter().exportToCsv(activeCalendar.getAllEvents(), filename);
        view.showErrorMessage("Success: Exported to " + filename);
      } else if (filename.endsWith(".ical")) {
        new IcsExporter().exportToIcs(activeCalendar, filename);
        view.showErrorMessage("Success: Exported to " + filename);
      } else {
        throw new IllegalArgumentException("File must end in .csv or .ical");
      }
    } catch (IOException | IllegalArgumentException e) {
      view.showErrorMessage("Export failed: " + e.getMessage());
    }
  }

  @Override
  public void copyEvent(Event event, String targetCalendarName, LocalDate targetDate) {
    try {
      Calendar targetCal = model.getCalendar(targetCalendarName);
      ZoneId targetZone = targetCal.getZoneId();

      LocalTime startTime = event.getStart().toLocalTime();
      LocalTime endTime = event.getEnd().toLocalTime();

      ZonedDateTime newStart = targetDate.atTime(startTime).atZone(targetZone);
      ZonedDateTime newEnd = targetDate.atTime(endTime).atZone(targetZone);

      Event copy = Event.newBuilder(event)
          .start(newStart)
          .end(newEnd)
          .seriesId(UUID.randomUUID().toString())
          .build();

      targetCal.addEvent(copy);
      view.showErrorMessage("Event copied successfully to " + targetCalendarName);

      if (activeCalendar.getName().equals(targetCalendarName)) {
        updateView();
      }
    } catch (Exception e) {
      view.showErrorMessage("Copy failed: " + e.getMessage());
    }
  }

  @Override
  public void checkAvailability(LocalDate date, LocalTime time) {
    try {
      validateActiveCalendar();
      ZoneId zone = activeCalendar.getZoneId();
      ZonedDateTime checkTime = date.atTime(time).atZone(zone);

      if (activeCalendar.isBusy(checkTime)) {
        view.showErrorMessage("Status: BUSY at " + checkTime);
      } else {
        view.showErrorMessage("Status: AVAILABLE at " + checkTime);
      }
    } catch (Exception e) {
      view.showErrorMessage("Check failed: " + e.getMessage());
    }
  }

  @Override
  public void searchEvents(String query) {
    try {
      validateActiveCalendar();
      String lowerQuery = query.toLowerCase();
      List<Event> matches = activeCalendar.getAllEvents().stream()
          .filter(e -> e.getSubject().toLowerCase().contains(lowerQuery))
          .collect(Collectors.toList());

      if (matches.isEmpty()) {
        view.showErrorMessage("No events found matching: " + query);
      } else {
        StringBuilder sb = new StringBuilder("Found events:\n");
        for (Event e : matches) {
          sb.append("- ").append(e.getSubject())
              .append(" (").append(e.getStart().toLocalDate()).append(")\n");
        }
        view.showErrorMessage(sb.toString());
      }
    } catch (Exception e) {
      view.showErrorMessage("Search error: " + e.getMessage());
    }
  }

  @Override
  public void deleteEvent(Event event) {
    view.showErrorMessage("Delete not fully implemented: Model interface update required.");
  }

  private void validateActiveCalendar() {
    if (activeCalendar == null) {
      throw new IllegalStateException("No calendar selected.");
    }
  }

  @Override
  public void showDashboard(LocalDate startDate, LocalDate endDate) {
    try {
      validateActiveCalendar();
      ZoneId zone = activeCalendar.getZoneId();

      ZonedDateTime startRange = startDate.atStartOfDay(zone);
      ZonedDateTime endRange = endDate.atTime(LocalTime.MAX).atZone(zone);
      List<Event> events = activeCalendar.getEventsInRange(startRange, endRange);

      DashboardResult result = calculateMetrics(events, startDate, endDate);
      view.displayDashboard(result);

    } catch (Exception e) {
      view.showErrorMessage("Failed to generate dashboard: " + e.getMessage());
    }
  }

  private DashboardResult calculateMetrics(List<Event> events, LocalDate startDate,
                                           LocalDate endDate) {
    TotalEventsCalculator totalCalc = new TotalEventsCalculator();
    EventsBySubjectCalculator subjectCalc = new EventsBySubjectCalculator();
    EventsByWeekdayCalculator weekdayCalc = new EventsByWeekdayCalculator();
    EventsByWeekCalculator weekCalc = new EventsByWeekCalculator();
    EventsByMonthCalculator monthCalc = new EventsByMonthCalculator();
    AverageEventsPerDayCalculator avgCalc = new AverageEventsPerDayCalculator(startDate, endDate);
    BusiestDayCalculator busiestCalc = new BusiestDayCalculator();
    LeastBusyDayCalculator leastBusyCalc = new LeastBusyDayCalculator();
    OnlineVsPhysicalCalculator onlineCalc = new OnlineVsPhysicalCalculator();

    for (Event event : events) {
      totalCalc.visit(event);
      subjectCalc.visit(event);
      weekdayCalc.visit(event);
      weekCalc.visit(event);
      monthCalc.visit(event);
      avgCalc.visit(event);
      busiestCalc.visit(event);
      leastBusyCalc.visit(event);
      onlineCalc.visit(event);
    }

    return DashboardResult.newBuilder().startDate(startDate).endDate(endDate)
        .totalEvents(totalCalc.getResult()).eventsBySubject(subjectCalc.getResult())
        .eventsByWeekday(weekdayCalc.getResult()).eventsByWeek(weekCalc.getResult())
        .eventsByMonth(monthCalc.getResult()).averageEventsPerDay(avgCalc.getResult())
        .busiestDay(busiestCalc.getResult()).leastBusyDay(leastBusyCalc.getResult())
        .onlineVsPhysicalPercentage(onlineCalc.getResult()).build();
  }
}