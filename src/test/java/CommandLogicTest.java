import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import calendar.controller.CalendarController;
import calendar.controller.CalendarControllerImpl;
import calendar.controller.commands.CopyEventsBetweenCommand;
import calendar.controller.commands.CreateEventSeriesCommand;
import calendar.controller.commands.EditEventCommand;
import calendar.controller.commands.EditEventsCommand;
import calendar.controller.commands.ExportCalendarCommand;
import calendar.controller.commands.ShowDashboardCommand;
import calendar.model.Calendar;
import calendar.model.CalendarApplication;
import calendar.model.CalendarApplicationImpl;
import calendar.model.Event;
import calendar.model.LocationType;
import calendar.view.TextualView;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Comprehensive tests class for individual command logic  in command classes.
 */
public class CommandLogicTest {

  private CalendarApplication model;
  private Calendar calendar;
  private StringBuilder log;
  private TextualView view;
  private CalendarController controller;
  private File tempFile;

  /**
   * before test.
   */
  @Before
  public void setUp() {
    model = new CalendarApplicationImpl();
    model.createCalendar("Home", ZoneId.of("America/New_York"));
    calendar = model.getCalendar("Home");
    log = new StringBuilder();
    view = new TextualView(log);
    controller = new CalendarControllerImpl(model, new StringReader(""), view);
    controller.setActiveCalendar("Home");
  }

  /**
   * after test.
   */
  @After
  public void tearDown() {
    if (tempFile != null && tempFile.exists()) {
      tempFile.delete();
    }
  }


  @Test
  public void testCopyEventsBetweenSuccess() throws IOException {
    LocalDate d1 = LocalDate.of(2023, 1, 1);
    Event e1 = Event.newBuilder().subject("E1")
        .start(d1.atTime(10, 0).atZone(calendar.getZoneId()))
        .end(d1.atTime(11, 0).atZone(calendar.getZoneId()))
        .build();
    calendar.addEvent(e1);

    LocalDate targetStart = LocalDate.of(2023, 2, 1);
    CopyEventsBetweenCommand cmd = new CopyEventsBetweenCommand(
        d1, d1.plusDays(4), "Home", targetStart);

    cmd.execute(controller, view);
    assertEquals(2, calendar.getAllEvents().size());
    assertTrue(log.toString().contains("Copied 1 events"));

    Event copy = calendar.getAllEvents().stream()
        .filter(e -> e.getStart().toLocalDate().equals(targetStart))
        .findFirst().orElse(null);
    assertNotNull(copy);
    assertEquals("E1", copy.getSubject());
  }

  @Test
  public void testCopyEventsBetweenNoEventsInRange() throws IOException {
    CopyEventsBetweenCommand cmd = new CopyEventsBetweenCommand(
        LocalDate.of(2023, 1, 1), LocalDate.of(2023, 1, 2), "Home", LocalDate.of(2023, 2, 1));

    cmd.execute(controller, view);

    assertTrue(log.toString().contains("No events found"));
  }

  @Test
  public void testEditEventsCommandSeries() throws IOException {
    createSeries();

    LocalDateTime event2Start = LocalDateTime.of(2023, 1, 3, 10, 0);

    EditEventsCommand cmd = new EditEventsCommand("Series", event2Start, "subject", "Updated");
    cmd.execute(controller, view);

    List<Event> events = calendar.getAllEvents();
    int updatedCount = (int) events.stream().filter(e -> e.getSubject().equals("Updated")).count();
    assertEquals(2, updatedCount);
    assertTrue(log.toString().contains("Updated 2 events"));
  }

  @Test
  public void testEditEventsCommandSingleInSeries() throws IOException {
    createSeries();
    LocalDateTime event1Start = LocalDateTime.of(2023, 1, 2, 10, 0);

    EditEventCommand cmd = new EditEventCommand("Series", event1Start, "description", "NewDesc");
    cmd.execute(controller, view);

    List<Event> events = calendar.getAllEvents();
    boolean modified = events.stream().anyMatch(e -> "NewDesc".equals(e.getDescription()));
    assertTrue(modified);
  }


  @Test
  public void testExportCsv() throws IOException {
    tempFile = File.createTempFile("test", ".csv");
    ExportCalendarCommand cmd = new ExportCalendarCommand(tempFile.getAbsolutePath());
    cmd.execute(controller, view);
    assertTrue(log.toString().contains("Successfully exported"));
    assertTrue(tempFile.exists());
  }

  @Test
  public void testExportIcal() throws IOException {
    tempFile = File.createTempFile("test", ".ical");
    ExportCalendarCommand cmd = new ExportCalendarCommand(tempFile.getAbsolutePath());
    cmd.execute(controller, view);
    assertTrue(log.toString().contains("Successfully exported"));
    assertTrue(tempFile.exists());
  }

  @Test
  public void testShowDashboardCommandEmpty() throws IOException {
    ShowDashboardCommand cmd = new ShowDashboardCommand(
        LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));

    cmd.execute(controller, view);

    String output = log.toString();
    assertTrue(output.contains("Dashboard for 2025-01-01 to 2025-01-31"));
    assertTrue(output.contains("Total events: 0"));
    assertTrue(output.contains("Average events per day: 0.00"));
    assertTrue(output.contains("Busiest day: none"));
    assertTrue(output.contains("Least busy day: none"));
    assertTrue(output.contains("Online: 0.0%, Physical: 0.0%"));
  }

  @Test
  public void testShowDashboardCommandWithEvents() throws IOException {
    LocalDate date1 = LocalDate.of(2025, 1, 6);
    LocalDate date2 = LocalDate.of(2025, 1, 7);

    Event e1 = Event.newBuilder()
        .subject("Meeting")
        .start(date1.atTime(9, 0).atZone(calendar.getZoneId()))
        .end(date1.atTime(10, 0).atZone(calendar.getZoneId()))
        .locationType(LocationType.PHYSICAL)
        .build();
    Event e2 = Event.newBuilder()
        .subject("Standup")
        .start(date1.atTime(11, 0).atZone(calendar.getZoneId()))
        .end(date1.atTime(11, 30).atZone(calendar.getZoneId()))
        .locationType(LocationType.ONLINE)
        .build();
    Event e3 = Event.newBuilder()
        .subject("Lunch")
        .start(date2.atTime(12, 0).atZone(calendar.getZoneId()))
        .end(date2.atTime(13, 0).atZone(calendar.getZoneId()))
        .locationType(LocationType.PHYSICAL)
        .build();

    calendar.addEvent(e1);
    calendar.addEvent(e2);
    calendar.addEvent(e3);

    ShowDashboardCommand cmd = new ShowDashboardCommand(
        LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));

    cmd.execute(controller, view);

    String output = log.toString();
    assertTrue(output.contains("Total events: 3"));
    assertTrue(output.contains("Events by subject:"));
    assertTrue(output.contains("Meeting: 1"));
    assertTrue(output.contains("Standup: 1"));
    assertTrue(output.contains("Lunch: 1"));
    assertTrue(output.contains("Events by weekday:"));
    assertTrue(output.contains("MONDAY: 2"));
    assertTrue(output.contains("TUESDAY: 1"));
    assertTrue(output.contains("Events by week:"));
    assertTrue(output.contains("Events by month:"));
    assertTrue(output.contains("Busiest day: 2025-01-06 (2 events)"));
    assertTrue(output.contains("Least busy day: 2025-01-07 (1 events)"));
    assertTrue(output.contains("Online:"));
    assertTrue(output.contains("Physical:"));
  }

  @Test
  public void testShowDashboardCommandSingleDay() throws IOException {
    LocalDate date = LocalDate.of(2025, 1, 15);

    Event e1 = Event.newBuilder()
        .subject("Only Event")
        .start(date.atTime(9, 0).atZone(calendar.getZoneId()))
        .end(date.atTime(10, 0).atZone(calendar.getZoneId()))
        .locationType(LocationType.PHYSICAL)
        .build();

    calendar.addEvent(e1);

    ShowDashboardCommand cmd = new ShowDashboardCommand(date, date);

    cmd.execute(controller, view);

    String output = log.toString();
    assertTrue(output.contains("Dashboard for 2025-01-15 to 2025-01-15"));
    assertTrue(output.contains("Total events: 1"));
    assertTrue(output.contains("Average events per day: 1.00"));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testShowDashboardCommandNullStartDate() {
    new ShowDashboardCommand(null, LocalDate.of(2025, 1, 31));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testShowDashboardCommandNullEndDate() {
    new ShowDashboardCommand(LocalDate.of(2025, 1, 1), null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testShowDashboardCommandEndBeforeStart() {
    new ShowDashboardCommand(LocalDate.of(2025, 1, 31), LocalDate.of(2025, 1, 1));
  }

  @Test
  public void testShowDashboardCommandMultipleWeeks() throws IOException {
    LocalDate week1 = LocalDate.of(2025, 1, 6);
    LocalDate week2 = LocalDate.of(2025, 1, 13);

    Event e1 = Event.newBuilder()
        .subject("Week1 Event")
        .start(week1.atTime(9, 0).atZone(calendar.getZoneId()))
        .end(week1.atTime(10, 0).atZone(calendar.getZoneId()))
        .locationType(LocationType.ONLINE)
        .build();
    Event e2 = Event.newBuilder()
        .subject("Week2 Event")
        .start(week2.atTime(9, 0).atZone(calendar.getZoneId()))
        .end(week2.atTime(10, 0).atZone(calendar.getZoneId()))
        .locationType(LocationType.ONLINE)
        .build();

    calendar.addEvent(e1);
    calendar.addEvent(e2);

    ShowDashboardCommand cmd = new ShowDashboardCommand(
        LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));

    cmd.execute(controller, view);

    String output = log.toString();
    assertTrue(output.contains("Events by week:"));
    assertTrue(output.contains("2025-W02"));
    assertTrue(output.contains("2025-W03"));
  }

  @Test
  public void testShowDashboardCommandAllOnline() throws IOException {
    LocalDate date = LocalDate.of(2025, 1, 6);

    Event e1 = Event.newBuilder()
        .subject("Online1")
        .start(date.atTime(9, 0).atZone(calendar.getZoneId()))
        .end(date.atTime(10, 0).atZone(calendar.getZoneId()))
        .locationType(LocationType.ONLINE)
        .build();
    Event e2 = Event.newBuilder()
        .subject("Online2")
        .start(date.atTime(11, 0).atZone(calendar.getZoneId()))
        .end(date.atTime(12, 0).atZone(calendar.getZoneId()))
        .locationType(LocationType.ONLINE)
        .build();

    calendar.addEvent(e1);
    calendar.addEvent(e2);

    ShowDashboardCommand cmd = new ShowDashboardCommand(
        LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));

    cmd.execute(controller, view);

    String output = log.toString();
    assertTrue(output.contains("Online: 100.0%, Physical: 0.0%"));
  }

  @Test
  public void testShowDashboardCommandAllPhysical() throws IOException {
    LocalDate date = LocalDate.of(2025, 1, 6);

    Event e1 = Event.newBuilder()
        .subject("Physical1")
        .start(date.atTime(9, 0).atZone(calendar.getZoneId()))
        .end(date.atTime(10, 0).atZone(calendar.getZoneId()))
        .locationType(LocationType.PHYSICAL)
        .build();
    Event e2 = Event.newBuilder()
        .subject("Physical2")
        .start(date.atTime(11, 0).atZone(calendar.getZoneId()))
        .end(date.atTime(12, 0).atZone(calendar.getZoneId()))
        .locationType(LocationType.PHYSICAL)
        .build();

    calendar.addEvent(e1);
    calendar.addEvent(e2);

    ShowDashboardCommand cmd = new ShowDashboardCommand(
        LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));

    cmd.execute(controller, view);

    String output = log.toString();
    assertTrue(output.contains("Online: 0.0%, Physical: 100.0%"));
  }

  @Test
  public void testShowDashboardCommandHasBlankLine() throws IOException {
    ShowDashboardCommand cmd = new ShowDashboardCommand(
        LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));

    cmd.execute(controller, view);

    String output = log.toString();
    assertTrue(output.contains("Dashboard for 2025-01-01 to 2025-01-31"));
    assertTrue(output.contains(System.lineSeparator() + System.lineSeparator()));
  }

  @Test
  public void testShowDashboardCommandMonthEntryDisplayed() throws IOException {
    LocalDate date = LocalDate.of(2025, 1, 15);

    Event e1 = Event.newBuilder()
        .subject("January Event")
        .start(date.atTime(9, 0).atZone(calendar.getZoneId()))
        .end(date.atTime(10, 0).atZone(calendar.getZoneId()))
        .locationType(LocationType.PHYSICAL)
        .build();

    calendar.addEvent(e1);

    ShowDashboardCommand cmd = new ShowDashboardCommand(
        LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));

    cmd.execute(controller, view);

    String output = log.toString();
    assertTrue(output.contains("2025-01: 1"));
  }

  @Test
  public void testShowDashboardCommandMultipleMonthsDisplayed() throws IOException {
    LocalDate jan = LocalDate.of(2025, 1, 15);
    LocalDate feb = LocalDate.of(2025, 2, 15);

    Event e1 = Event.newBuilder()
        .subject("January Event")
        .start(jan.atTime(9, 0).atZone(calendar.getZoneId()))
        .end(jan.atTime(10, 0).atZone(calendar.getZoneId()))
        .locationType(LocationType.PHYSICAL)
        .build();

    Event e2 = Event.newBuilder()
        .subject("February Event")
        .start(feb.atTime(9, 0).atZone(calendar.getZoneId()))
        .end(feb.atTime(10, 0).atZone(calendar.getZoneId()))
        .locationType(LocationType.PHYSICAL)
        .build();

    calendar.addEvent(e1);
    calendar.addEvent(e2);

    ShowDashboardCommand cmd = new ShowDashboardCommand(
        LocalDate.of(2025, 1, 1), LocalDate.of(2025, 2, 28));

    cmd.execute(controller, view);

    String output = log.toString();
    assertTrue(output.contains("2025-01: 1"));
    assertTrue(output.contains("2025-02: 1"));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testExportInvalidExtension() {
    new ExportCalendarCommand("invalid.txt");
  }


  private void createSeries() throws IOException {
    LocalDate start = LocalDate.of(2023, 1, 2); // Monday
    List<DayOfWeek> days = List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY);
    CreateEventSeriesCommand cmd = new CreateEventSeriesCommand(
        "Series", start, LocalTime.of(10, 0), LocalTime.of(11, 0), days, 3, null);
    cmd.execute(controller, view);
  }

  @Test(expected = RuntimeException.class)
  public void testShowDashboardCommandDisplayByWeekIoException() throws IOException {
    LocalDate date = LocalDate.of(2025, 1, 6);

    Event e1 = Event.newBuilder()
        .subject("Event")
        .start(date.atTime(9, 0).atZone(calendar.getZoneId()))
        .end(date.atTime(10, 0).atZone(calendar.getZoneId()))
        .locationType(LocationType.PHYSICAL)
        .build();

    calendar.addEvent(e1);

    ShowDashboardCommand cmd = new ShowDashboardCommand(
        LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));

    TextualView throwingView = new ThrowingTextualView();
    cmd.execute(controller, throwingView);
  }

  private static class ThrowingTextualView extends TextualView {
    private int callCount = 0;

    public ThrowingTextualView() {
      super(new StringBuilder());
    }

    @Override
    public void displayLine(String line) throws IOException {
      callCount++;
      if (line.contains("2025-W")) {
        throw new IOException("Simulated IO error");
      }
    }
  }
}