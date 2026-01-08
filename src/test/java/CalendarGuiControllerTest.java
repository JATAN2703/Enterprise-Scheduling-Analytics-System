import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import calendar.controller.CalendarGuiController;
import calendar.controller.Features;
import calendar.model.Calendar;
import calendar.model.CalendarApplication;
import calendar.model.Event;
import calendar.model.EventStatus;
import calendar.model.LocationType;
import calendar.model.analytics.DashboardResult;
import calendar.view.CalendarGuiView;
import java.io.File;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for CalendarGuiController using Manual Mocks.
 */
public class CalendarGuiControllerTest {

  private StringBuilder log;
  private MockModel mockModel;
  private MockView mockView;
  private CalendarGuiController controller;
  private File tempFile;

  /**
   * Sets up the test environment and mocks.
   */
  @Before
  public void setUp() {
    log = new StringBuilder();
    mockModel = new MockModel(log);
    mockView = new MockView(log);
    controller = new CalendarGuiController(mockModel, mockView);
  }

  /**
   * After test.
   */
  @After
  public void tearDown() {
    if (tempFile != null && tempFile.exists()) {
      tempFile.delete();
    }
  }

  @Test
  public void testInitialization() {
    String output = log.toString();
    assertTrue("Should retrieve Home calendar", output.contains("getCalendar: Home"));
    assertTrue("Should refresh view", output.contains("view.refresh"));
  }

  @Test
  public void testInitializationCreatesHomeIfMissing() {
    log.setLength(0);
    mockModel.throwOnGet = true;

    new CalendarGuiController(mockModel, mockView);

    String output = log.toString();
    assertTrue("Should create Home if missing", output.contains("createCalendar: Home"));
    assertTrue(output.contains("getCalendar: Home"));
  }

  @Test
  public void testCreateNewCalendarSuccess() {
    log.setLength(0);
    controller.createNewCalendar("Work", "America/New_York");

    String output = log.toString();
    assertTrue(output.contains("createCalendar: Work"));
    assertTrue(output.contains("view.refresh: Work"));
  }

  @Test
  public void testCreateNewCalendarFail() {
    log.setLength(0);
    mockModel.throwOnCreate = true;
    controller.createNewCalendar("Work", "Invalid/Zone");

    String output = log.toString();
    assertTrue(output.contains("Error creating calendar"));
  }

  @Test
  public void testSwitchCalendarSuccess() {
    log.setLength(0);
    controller.switchCalendar("Other");
    assertTrue(log.toString().contains("getCalendar: Other"));
    assertTrue(log.toString().contains("view.refresh: Other"));
  }

  @Test
  public void testSwitchCalendarFail() {
    log.setLength(0);
    mockModel.throwOnGet = true;
    controller.switchCalendar("Missing");
    assertTrue(log.toString().contains("Calendar not found"));
  }

  @Test
  public void testNavigation() {
    log.setLength(0);
    controller.nextMonth();
    assertTrue(log.toString().contains("view.refresh"));

    log.setLength(0);
    controller.previousMonth();
    assertTrue(log.toString().contains("view.refresh"));
  }

  @Test
  public void testSelectDay() {
    log.setLength(0);
    LocalDate date = LocalDate.of(2025, 1, 1);
    controller.selectDay(date);
    assertTrue(log.toString().contains("view.showDayDetails: 2025-01-01"));
  }

  @Test
  public void testCreateEvent() {
    log.setLength(0);
    controller.createEvent("Test", LocalDate.now(), LocalDate.now(), LocalTime.NOON,
        LocalTime.NOON.plusHours(1), LocationType.PHYSICAL, "Loc", "Desc", EventStatus.PUBLIC);
    assertTrue(log.toString().contains("addEvent: Test"));
    assertTrue(log.toString().contains("view.refresh"));
  }

  @Test
  public void testCreateEventFail() {
    log.setLength(0);
    controller.createEvent(null, LocalDate.now(), LocalDate.now(), LocalTime.NOON,
        LocalTime.NOON.plusHours(1), LocationType.PHYSICAL, null, null, EventStatus.PUBLIC);
    assertTrue(log.toString().contains("Failed to create event"));
  }

  @Test
  public void testCreateRecurringEventCount() {
    log.setLength(0);
    List<DayOfWeek> days = List.of(DayOfWeek.MONDAY);
    LocalDate start = LocalDate.of(2025, 1, 6);

    controller.createRecurringEvent("Recur", start, LocalTime.NOON, LocalTime.NOON.plusHours(1),
        days, 2, null, LocationType.ONLINE, "Loc", "Desc", EventStatus.PUBLIC);

    String output = log.toString();
    int count = output.split("addEvent: Recur").length - 1;
    assertEquals(2, count);
  }

  @Test
  public void testCreateRecurringEventUntil() {
    log.setLength(0);
    List<DayOfWeek> days = List.of(DayOfWeek.MONDAY);
    LocalDate start = LocalDate.of(2025, 1, 6);
    LocalDate until = LocalDate.of(2025, 1, 14);

    controller.createRecurringEvent("Recur", start, LocalTime.NOON, LocalTime.NOON.plusHours(1),
        days, null, until, LocationType.PHYSICAL, "Loc", "Desc", EventStatus.PUBLIC);

    String output = log.toString();
    int count = output.split("addEvent: Recur").length - 1;
    assertEquals(2, count);
  }

  @Test
  public void testCreateRecurringEventFailLoop() {
    log.setLength(0);
    List<DayOfWeek> days = List.of(DayOfWeek.TUESDAY);
    LocalDate start = LocalDate.of(2025, 1, 6);
    controller.createRecurringEvent("Fail", start, LocalTime.NOON, LocalTime.NOON.plusHours(1),
        days, null, start.minusDays(1), LocationType.PHYSICAL, "Loc", "Desc", EventStatus.PUBLIC);

    assertTrue(log.toString().contains("Failed to create series"));
  }

  @Test
  public void testUpdateEventSingle() {
    log.setLength(0);
    Event e = Event.newBuilder().subject("Old").start(ZonedDateTime.now())
        .end(ZonedDateTime.now().plusHours(1)).build();

    controller.updateEvent(e, "New", LocalDate.now(), LocalDate.now(), LocalTime.NOON,
        LocalTime.NOON.plusHours(1), LocationType.PHYSICAL, "Loc", "Desc",
        EventStatus.PUBLIC, false);

    assertTrue(log.toString().contains("updateEvent called"));
    assertTrue(log.toString().contains("New"));
  }

  @Test
  public void testUpdateEventSeries() {
    log.setLength(0);
    Event e = Event.newBuilder().subject("S1").start(ZonedDateTime.now())
        .end(ZonedDateTime.now().plusHours(1)).seriesId("SID").build();


    controller.updateEvent(e, "SeriesUp", LocalDate.now(), LocalDate.now(), LocalTime.NOON,
        LocalTime.NOON.plusHours(1), LocationType.ONLINE, "Loc", "Desc", EventStatus.PUBLIC, true);

    assertTrue(log.toString().contains("updateEvent called"));
    int count = log.toString().split("updateEvent called").length - 1;
    assertEquals(2, count);
  }



  @Test
  public void testExportCsv() throws IOException {
    log.setLength(0);
    tempFile = File.createTempFile("test", ".csv");
    controller.exportCalendar(tempFile.getAbsolutePath());
    assertTrue(log.toString().contains("Success: Exported"));
  }

  @Test
  public void testExportIcal() throws IOException {
    log.setLength(0);
    tempFile = File.createTempFile("test", ".ical");
    controller.exportCalendar(tempFile.getAbsolutePath());
    assertTrue(log.toString().contains("Success: Exported"));
  }

  @Test
  public void testExportInvalid() {
    log.setLength(0);
    controller.exportCalendar("invalid.txt");
    assertTrue(log.toString().contains("Export failed"));
  }

  @Test
  public void testCopyEvent() {
    log.setLength(0);
    Event e = Event.newBuilder().subject("CopyMe").start(ZonedDateTime.now())
        .end(ZonedDateTime.now().plusHours(1)).build();

    controller.copyEvent(e, "Home", LocalDate.now().plusDays(1));
    assertTrue(log.toString().contains("addEvent: CopyMe"));
    assertTrue(log.toString().contains("Event copied successfully"));
  }

  @Test
  public void testCheckAvailabilityBusy() {
    log.setLength(0);
    controller.checkAvailability(LocalDate.now(), LocalTime.of(12, 0));
    assertTrue(log.toString().contains("Status: BUSY"));
  }

  @Test
  public void testCheckAvailabilityFree() {
    log.setLength(0);
    controller.checkAvailability(LocalDate.now(), LocalTime.of(10, 0));
    assertTrue(log.toString().contains("Status: AVAILABLE"));
  }

  @Test
  public void testSearchEvents() {
    log.setLength(0);
    controller.searchEvents("Lunch");
    assertTrue(log.toString().contains("Found events"));
    assertTrue(log.toString().contains("Team Lunch"));
  }

  @Test
  public void testSearchEventsEmpty() {
    log.setLength(0);
    controller.searchEvents("NotThere");
    assertTrue(log.toString().contains("No events found matching"));
  }

  @Test
  public void testShowDashboardSuccess() {
    log.setLength(0);
    LocalDate start = LocalDate.of(2025, 1, 1);
    LocalDate end = LocalDate.of(2025, 1, 31);

    controller.showDashboard(start, end);

    String output = log.toString();
    System.out.println("DEBUG OUTPUT: " + output);
    assertTrue(output.contains("getEventsInRange called"));
    assertTrue(output.contains("view.displayDashboard"));
  }

  @Test
  public void testShowDashboardSingleDay() {
    log.setLength(0);
    LocalDate date = LocalDate.of(2025, 6, 15);

    controller.showDashboard(date, date);

    String output = log.toString();
    assertTrue(output.contains("getEventsInRange called"));
    assertTrue(output.contains("view.displayDashboard"));
    assertTrue(output.contains("2025-06-15 to 2025-06-15"));
  }

  @Test
  public void testShowDashboardCallsModel() {
    log.setLength(0);
    LocalDate start = LocalDate.of(2025, 3, 1);
    LocalDate end = LocalDate.of(2025, 3, 31);

    controller.showDashboard(start, end);

    String output = log.toString();
    assertTrue(output.contains("getEventsInRange called"));
  }


  @Test
  public void testShowDashboardCallsView() {
    log.setLength(0);
    LocalDate start = LocalDate.of(2025, 1, 1);
    LocalDate end = LocalDate.of(2025, 12, 31);

    controller.showDashboard(start, end);

    String output = log.toString();
    assertTrue(output.contains("view.displayDashboard"));
  }

  @Test
  public void testShowDashboardNullStartDate() {
    log.setLength(0);

    controller.showDashboard(null, LocalDate.of(2025, 1, 31));

    String output = log.toString();
    assertTrue(output.contains("Failed to generate dashboard"));
  }

  @Test
  public void testShowDashboardTotalEventsCalculated() {
    log.setLength(0);
    controller.showDashboard(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));
    String output = log.toString();
    assertTrue(output.contains("totalEvents=3"));
  }

  @Test
  public void testShowDashboardSubjectsCalculated() {
    log.setLength(0);
    controller.showDashboard(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));
    String output = log.toString();
    assertTrue(output.contains("subjects=3"));
  }

  @Test
  public void testShowDashboardWeekdaysCalculated() {
    log.setLength(0);
    controller.showDashboard(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));
    String output = log.toString();
    assertTrue(output.contains("weekdays=3"));
  }

  @Test
  public void testShowDashboardWeeksCalculated() {
    log.setLength(0);
    controller.showDashboard(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));
    String output = log.toString();
    assertTrue(output.contains("weeks=1"));
  }

  @Test
  public void testShowDashboardMonthsCalculated() {
    log.setLength(0);
    controller.showDashboard(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));
    String output = log.toString();
    assertTrue(output.contains("months=1"));
  }

  @Test
  public void testShowDashboardAverageCalculated() {
    log.setLength(0);
    controller.showDashboard(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));
    String output = log.toString();
    assertFalse(output.contains(", avgPerDay=0.0,"));
  }

  @Test
  public void testShowDashboardBusiestDayNotNull() {
    log.setLength(0);
    controller.showDashboard(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));
    String output = log.toString();
    assertFalse(output.contains("busiestDay=null"));
  }

  @Test
  public void testShowDashboardLeastBusyDayNotNull() {
    log.setLength(0);
    controller.showDashboard(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));
    String output = log.toString();
    assertFalse(output.contains("leastBusyDay=null"));
  }

  @Test
  public void testShowDashboardOnlinePercentageNotZero() {
    log.setLength(0);
    controller.showDashboard(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));
    String output = log.toString();
    assertFalse(output.contains("online=0.0"));
  }

  @Test
  public void testShowDashboardPhysicalPercentageNotZero() {
    log.setLength(0);
    controller.showDashboard(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));
    String output = log.toString();
    assertFalse(output.contains("physical=0.0"));
  }

  @Test
  public void testShowDashboardNullEndDate() {
    log.setLength(0);

    controller.showDashboard(LocalDate.of(2025, 1, 1), null);

    String output = log.toString();
    assertTrue(output.contains("Failed to generate dashboard"));
  }

  @Test
  public void testShowDashboardMetricsCalculated() {
    log.setLength(0);
    LocalDate start = LocalDate.of(2025, 1, 1);
    LocalDate end = LocalDate.of(2025, 1, 31);

    controller.showDashboard(start, end);

    String output = log.toString();
    System.out.println("DEBUG: " + output);
    assertTrue(output.contains("view.displayDashboard"));
  }


  @Test
  public void testShowDashboardNullDate() {
    log.setLength(0);

    controller.showDashboard(null, LocalDate.of(2025, 1, 31));

    String output = log.toString();
    assertTrue(output.contains("Failed to generate dashboard"));
  }
  // MANUAL MOCKS

  private static class MockView implements CalendarGuiView {
    private final StringBuilder log;

    public MockView(StringBuilder log) {
      this.log = log;
    }

    @Override
    public void addFeatures(Features features) {
      log.append("view.addFeatures\n");
    }

    @Override
    public void display() {
      log.append("view.display\n");
    }

    @Override
    public void refresh(LocalDate m, List<Event> e, String n) {
      log.append("view.refresh: ").append(n).append("\n");
    }

    @Override
    public void setAvailableCalendars(List<String> c, String s) {
      log.append("view.setAvailableCalendars\n");
    }

    @Override
    public void showDayDetails(LocalDate d, List<Event> e) {
      log.append("view.showDayDetails: ").append(d).append("\n");
    }

    @Override
    public void showCreateEventForm(LocalDate d) {
      // Mock method
    }

    @Override
    public void displayDashboard(DashboardResult result) {
      log.append("view.displayDashboard: ").append(result.getStartDate()).append(" to ")
          .append(result.getEndDate())
          .append(", totalEvents=").append(result.getTotalEvents())
          .append(", avgPerDay=").append(result.getAverageEventsPerDay())
          .append(", subjects=").append(result.getEventsBySubject().size())
          .append(", weekdays=").append(result.getEventsByWeekday().values().stream()
              .mapToInt(Integer::intValue).sum())
          .append(", weeks=").append(result.getEventsByWeek().size())
          .append(", months=").append(result.getEventsByMonth().size())
          .append(", busiestDay=").append(result.getBusiestDay())
          .append(", leastBusyDay=").append(result.getLeastBusyDay())
          .append(", online=").append(result.getOnlineVsPhysicalPercentage().get("online"))
          .append(", physical=").append(result.getOnlineVsPhysicalPercentage().get("physical"))
          .append(System.lineSeparator());
    }

    @Override
    public void showEditEventForm(Event e) {
      // Mock method
    }

    @Override
    public void showErrorMessage(String m) {
      log.append("showErrorMessage: ").append(m).append("\n");
    }
  }

  private static class MockModel implements CalendarApplication {
    private final StringBuilder log;
    private final MockCalendar mockCalendar;
    public boolean throwOnCreate = false;
    public boolean throwOnGet = false;

    public MockModel(StringBuilder log) {
      this.log = log;
      this.mockCalendar = new MockCalendar(log);
    }

    @Override
    public void createCalendar(String name, ZoneId zone) {
      if (throwOnCreate) {
        throw new IllegalArgumentException("Simulated Create Error");
      }
      log.append("createCalendar: ").append(name).append(", ").append(zone).append("\n");
      this.throwOnGet = false;
    }

    @Override
    public Calendar getCalendar(String name) {
      if (throwOnGet) {
        throw new IllegalArgumentException("Simulated Get Error");
      }
      log.append("getCalendar: ").append(name).append("\n");
      mockCalendar.setName(name);
      return mockCalendar;
    }

    @Override
    public void updateCalendarName(String o, String n) {
      // Mock method
    }

    @Override
    public Set<String> getCalendarNames() {
      return Collections.emptySet();
    }
  }

  private static class MockCalendar implements Calendar {
    private final StringBuilder log;
    private String name = "MockCal";

    public MockCalendar(StringBuilder log) {
      this.log = log;
    }

    @Override
    public void addEvent(Event event) {
      log.append("addEvent: ").append(event.getSubject()).append("\n");
    }

    @Override
    public void updateEvent(Event oldEvent, Event newEvent) {
      log.append("updateEvent called. New Subject: ").append(newEvent.getSubject()).append("\n");
    }

    @Override
    public List<Event> findEventsBySeries(String seriesId) {
      Event e1 = Event.newBuilder().subject("S1").start(ZonedDateTime.now())
          .end(ZonedDateTime.now().plusHours(1)).build();
      Event e2 = Event.newBuilder().subject("S2").start(ZonedDateTime.now().plusDays(1))
          .end(ZonedDateTime.now().plusDays(1).plusHours(1)).build();
      return List.of(e1, e2);
    }

    @Override
    public List<Event> getAllEvents() {
      Event e = Event.newBuilder().subject("Team Lunch").start(ZonedDateTime.now())
          .end(ZonedDateTime.now().plusHours(1)).build();
      return List.of(e);
    }

    @Override
    public boolean isBusy(ZonedDateTime dt) {
      return dt.getHour() == 12;
    }

    @Override
    public ZoneId getZoneId() {
      return ZoneId.of("America/New_York");
    }

    @Override
    public String getName() {
      return this.name;
    }

    @Override
    public List<Event> getEventsOn(LocalDate d) {
      return new ArrayList<>();
    }

    @Override
    public List<Event> findEvents(String s, ZonedDateTime st) {
      return null;
    }

    @Override
    public List<Event> getEventsInRange(ZonedDateTime s, ZonedDateTime e) {
      log.append("getEventsInRange called").append(System.lineSeparator());
      List<Event> events = new ArrayList<>();
      LocalDate day1 = LocalDate.of(2025, 1, 6);
      LocalDate day2 = LocalDate.of(2025, 1, 7);
      events.add(Event.newBuilder()
          .subject("Meeting")
          .start(day1.atTime(9, 0).atZone(ZoneId.of("America/New_York")))
          .end(day1.atTime(10, 0).atZone(ZoneId.of("America/New_York")))
          .locationType(LocationType.PHYSICAL)
          .build());
      events.add(Event.newBuilder()
          .subject("Meeting2")
          .start(day1.atTime(11, 0).atZone(ZoneId.of("America/New_York")))
          .end(day1.atTime(12, 0).atZone(ZoneId.of("America/New_York")))
          .locationType(LocationType.PHYSICAL)
          .build());
      events.add(Event.newBuilder()
          .subject("Standup")
          .start(day2.atTime(9, 0).atZone(ZoneId.of("America/New_York")))
          .end(day2.atTime(10, 0).atZone(ZoneId.of("America/New_York")))
          .locationType(LocationType.ONLINE)
          .build());
      return events;
    }

    @Override
    public void setName(String n) {
      this.name = n;
    }

    @Override
    public void setZoneId(ZoneId z) {
      // Mock method
    }
  }
}