

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import calendar.controller.CalendarController;
import calendar.controller.CalendarControllerImpl;
import calendar.model.Calendar;
import calendar.model.CalendarApplication;
import calendar.model.CalendarApplicationImpl;
import calendar.model.Event;
import calendar.view.TextualView;
import java.io.IOException;
import java.io.StringReader;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * This test file is now an INTEGRATION TEST for the controller.
 * It uses the REAL CalendarApplication model to verify features work end-to-end.
 */
public class CalendarControllerImplTest {

  private Readable in;
  private StringBuffer out;
  private TextualView view;
  private CalendarApplication appModel;
  private Calendar model;
  private CalendarController controller;
  private ZoneId testZone;
  private StringBuilder log;

  /**
   * Set up the components before each test.
   */
  @Before
  public void setUp() {
    this.appModel = new CalendarApplicationImpl();
    this.out = new StringBuffer();
    this.view = new TextualView(this.out);
    this.testZone = ZoneId.of("America/New_York");

    this.appModel.createCalendar("TestCal", this.testZone);
    this.model = this.appModel.getCalendar("TestCal");

    this.log = new StringBuilder();
  }

  private void runScript(String script) throws IOException {
    this.in = new StringReader(script);
    this.controller = new CalendarControllerImpl(this.appModel, this.in, this.view);
    this.controller.run();
  }

  private void runController(String input) throws IOException {
    Readable r = new StringReader(input);
    TextualView v = new TextualView(log);

    try {
      appModel.getCalendar("Home");
    } catch (IllegalArgumentException e) {
      appModel.createCalendar("Home", testZone);
    }

    CalendarController c = new CalendarControllerImpl(appModel, r, v);
    c.setActiveCalendar("Home");

    try {
      c.run();
    } catch (IllegalStateException e) {
      if (!e.getMessage().contains("without an 'exit' command")) {
        throw e;
      }
    }
  }

  private ZonedDateTime zdt(String s) {
    return LocalDateTime.parse(s).atZone(testZone);
  }

  // CONSTRUCTOR TESTS

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorNullModel() {
    new CalendarControllerImpl(null, new StringReader(""), view);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorNullInput() {
    new CalendarControllerImpl(appModel, null, view);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorNullView() {
    new CalendarControllerImpl(appModel, new StringReader(""), null);
  }



  @Test
  public void testCreateEventCommandTc3() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "create event \"Test Event\" from 2025-10-29T18:00 to 2025-10-29T19:00\n"
        + "exit\n";
    runScript(input);

    assertEquals(1, this.model.getAllEvents().size());
    assertEquals("Test Event", this.model.getAllEvents().get(0).getSubject());
    assertTrue(this.out.toString().contains("Event created successfully."));
  }

  @Test
  public void testCreateEventSeriesCommandTc8Tc10() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "create event \"Series\" from 2025-11-01T10:00 to 2025-11-01T11:00 "
        + "repeats M for 2 times\n"
        + "exit\n";
    runScript(input);

    List<Event> events = this.model.getAllEvents();
    assertEquals(2, events.size());
    assertTrue(events.get(0).getStart().isEqual(zdt("2025-11-03T10:00")));
    assertTrue(events.get(1).getStart().isEqual(zdt("2025-11-10T10:00")));
    assertTrue(this.out.toString().contains("Event series created successfully (2 events)"));
  }

  @Test
  public void testParseCreateEventSeriesUntilTc9() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "create event \"Series Until\" from 2025-11-01T10:00 to 2025-11-01T11:00 "
        + "repeats F until 2025-11-21\n"
        + "exit\n";
    runScript(input);

    assertEquals(3, this.model.getAllEvents().size());
    assertTrue(this.out.toString().contains("Event series created successfully (3 events)"));
  }

  @Test
  public void testCreateSeriesSpansMultipleDaysTc7() throws IOException {
    String input = "use-calendar --name TestCal\n"
        + "create event \"Multi-day Series\" "
        + "from 2025-11-03T10:00 to 2025-11-04T11:00 "
        + "repeats M for 2 times\n"
        + "exit\n";
    runScript(input);

    assertEquals(0, this.model.getAllEvents().size());
    assertTrue(this.out.toString().contains(
        "Error: A single event in a series cannot span one day."));
  }

  @Test
  public void testEditSeriesCommandTc16() throws IOException {
    String seriesId = "series1";
    this.model.addEvent(Event.newBuilder().subject("Old")
        .start(zdt("2025-11-03T10:00"))
        .end(zdt("2025-11-03T11:00")).seriesId(seriesId).build());
    this.model.addEvent(Event.newBuilder().subject("Old")
        .start(zdt("2025-11-10T10:00"))
        .end(zdt("2025-11-10T11:00")).seriesId(seriesId).build());

    String input = "use calendar --name TestCal\n"
        + "edit series subject \"Old\" "
        + "from 2025-11-03T10:00\n"
        + "with \"New\"\n"
        + "exit\n";
    runScript(input);

    assertEquals(2, this.model.getAllEvents().size());
    assertEquals("New", this.model.getAllEvents().get(0).getSubject());
    assertEquals("New", this.model.getAllEvents().get(1).getSubject());
    assertTrue(this.out.toString().contains("Updated all 2 events in the series."));
  }

  @Test
  public void testParseAndExecuteEditEventsTc15b() throws IOException {
    String seriesId = "series1";
    this.model.addEvent(Event.newBuilder().subject("Old")
        .start(zdt("2025-11-03T10:00"))
        .end(zdt("2025-11-03T11:00")).seriesId(seriesId).build());
    this.model.addEvent(Event.newBuilder().subject("Old")
        .start(zdt("2025-11-10T10:00"))
        .end(zdt("2025-11-10T11:00")).seriesId(seriesId).build());

    String input = "use calendar --name TestCal\n"
        + "edit events subject \"Old\" "
        + "from 2025-11-10T10:00\n"
        + "with \"New\"\n"
        + "exit\n";
    runScript(input);

    assertEquals(2, this.model.getAllEvents().size());
    Event event1 = this.model.findEvents("Old", zdt("2025-11-03T10:00")).get(0);
    Event event2 = this.model.findEvents("New", zdt("2025-11-10T10:00")).get(0);

    assertEquals("Old", event1.getSubject());
    assertEquals("New", event2.getSubject());
    assertTrue(this.out.toString().contains("Updated 1 events in the series"));
  }

  @Test
  public void testParseAndExecutePrintEventsInRangeTc23() throws IOException {
    Event event = Event.newBuilder()
        .subject("Test Event")
        .start(zdt("2025-11-01T10:00"))
        .end(zdt("2025-11-01T11:00"))
        .build();
    this.model.addEvent(event);

    String input = "use calendar --name TestCal\n"
        + "print events from 2025-11-01T09:00 to 2025-11-01T12:00\nexit\n";
    runScript(input);

    String output = this.out.toString();
    assertTrue(output.contains("- Test Event starting on 2025-11-01 at 10:00, "
        + "ending on 2025-11-01 at 11:00"));
  }

  @Test
  public void testPrintEventsOnCommandTc22() throws IOException {
    Event event = Event.newBuilder()
        .subject("Test Event")
        .start(zdt("2025-10-29T10:00"))
        .end(zdt("2025-10-29T11:00"))
        .location("Test Location")
        .build();
    this.model.addEvent(event);

    String input = "use calendar --name TestCal\n"
        + "print events on 2025-10-29\n" + "exit\n";
    runScript(input);

    assertTrue(this.out.toString().contains("- Test Event from 10:00 to 11:00 at Test Location"));
  }

  @Test
  public void testInvalidCommand() throws IOException {
    String input = "fly to the moon\n" + "exit\n";
    runScript(input);

    assertEquals(0, this.model.getAllEvents().size());
    String expectedOutput = "Error: Unknown command 'fly'\nExiting calendar app.\n";
    assertEquals(expectedOutput, this.out.toString());
  }

  @Test
  public void testInvalidArguments() throws IOException {
    String input = "use-calendar --name TestCal\n"
        + "create event \"Bad Event\" from 2025-10-29T18:00\n" + "exit\n";
    runScript(input);

    assertEquals(0, this.model.getAllEvents().size());
    assertTrue(this.out.toString().contains("Error: Expected 'to'."));
  }

  @Test
  public void testShowStatusCommandAvailable() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "show status on 2025-10-29T12:00\n" + "exit\n";
    runScript(input);

    assertTrue(this.out.toString().contains("available"));
  }

  @Test
  public void testShowStatusBusy() throws IOException {
    Event event = Event.newBuilder()
        .subject("Busy")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    this.model.addEvent(event);

    String input = "use calendar --name TestCal\n"
        + "show status on 2025-10-30T10:30\n" + "exit\n";
    runScript(input);

    assertTrue(this.out.toString().contains("busy"));
  }

  @Test
  public void testEditSeriesCommandOnSingleEvent() throws IOException {
    Event event = Event.newBuilder()
        .subject("Single Event")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    this.model.addEvent(event);

    String input = "use calendar --name TestCal\n"
        + "edit series subject \"Single Event\" "
        + "from 2025-10-30T10:00\n"
        + "with \"New Subject\"\n"
        + "exit\n";
    runScript(input);

    assertEquals(1, this.model.getAllEvents().size());
    assertEquals("New Subject", this.model.getAllEvents().get(0).getSubject());
    assertTrue(this.out.toString().contains("Updated all 1 events in the series."));
  }

  @Test
  public void testPrintEventsInRangeNoEvents() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "print events from 2099-01-01T10:00 to 2099-01-01T11:00\nexit\n";
    runScript(input);

    assertTrue(this.out.toString().contains("No events found in this range."));
  }

  @Test
  public void testEditEventsOnSingleEventTc5b() throws IOException {
    Event event = Event.newBuilder()
        .subject("Single Event")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    this.model.addEvent(event);

    String input = "use calendar --name TestCal\n"
        + "edit events subject \"Single Event\" "
        + "from 2025-10-30T10:00\n"
        + "with \"New Subject\"\n"
        + "exit\n";
    runScript(input);

    assertEquals(1, this.model.getAllEvents().size());
    assertEquals("New Subject", this.model.getAllEvents().get(0).getSubject());
    assertTrue(this.out.toString().contains("Updated 1 events in the series"));
  }

  @Test
  public void testEditEventsOnSingleEventChangeStart() throws IOException {
    Event event = Event.newBuilder()
        .subject("Single Event")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    this.model.addEvent(event);

    String input = "use calendar --name TestCal\n"
        + "edit events start \"Single Event\" "
        + "from 2025-10-30T10:00\n"
        + "with 2025-10-30T09:00\n"
        + "exit\n";
    runScript(input);

    assertEquals(1, this.model.getAllEvents().size());
    assertEquals(zdt("2025-10-30T09:00"),
        this.model.getAllEvents().get(0).getStart());
    assertTrue(this.out.toString().contains("Updated 1 events in the series"));
  }

  @Test
  public void testExportCommandInvalidName() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "export cal my_file.txt\nexit\n";
    runScript(input);

    assertTrue(this.out.toString().contains("Error: Invalid file name. "
        + "Must end with .csv or .ical"));
  }

  @Test
  public void testParsePrintCommandBadKeyword() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "print events neither\nexit\n";
    runScript(input);

    assertTrue(this.out.toString().contains("Error: Expected 'on' or 'from'"));
  }

  @Test
  public void testParseNewPropertyValueBadStatus() throws IOException {
    Event event = Event.newBuilder()
        .subject("Test Event")
        .start(zdt("2025-10-29T18:00"))
        .end(zdt("2025-10-29T19:00"))
        .build();
    this.model.addEvent(event);

    String input = "use calendar --name TestCal\n"
        + "edit event status \"Test Event\" from 2025-10-29T18:00 with bad_status\nexit\n";
    runScript(input);

    assertTrue(this.out.toString().contains("Error: Status must be 'public' or 'private'."));
  }

  @Test
  public void testParseCreateIncomplete() throws IOException {
    String input = "use-calendar --name TestCal\n"
        + "create event \"Test\"\nexit\n";
    runScript(input);

    assertTrue(this.out.toString().contains("Error: Expected 'from' or 'on' after subject."));
    assertEquals(0, this.model.getAllEvents().size());
  }

  @Test
  public void testParseEditMissingFrom() throws IOException {
    String input = "use-calendar --name TestCal\n"
        + "edit event subject \"Test\"\nexit\n";
    runScript(input);
    assertTrue(this.out.toString().contains("Error: Expected 'from'."));
  }

  @Test
  public void testCreateAndUseCalendarCommand() throws IOException {
    String input = "create calendar --name Personal --timezone America/New_York\n"
        + "use calendar --name Personal\n"
        + "exit\n";
    runScript(input);

    assertTrue(this.out.toString().contains("Calendar 'Personal' created."));
    assertTrue(this.out.toString().contains("Now using calendar: Personal"));

    assertNotNull(this.controller.getActiveCalendar());
    assertEquals("Personal", this.controller.getActiveCalendar().getName());
  }

  @Test
  public void testUseCalendarFailsIfNotFound() throws IOException {
    String input = "use calendar --name Nonexistent\nexit\n";
    runScript(input);
    assertTrue(this.out.toString().contains("Error: No calendar found with name: Nonexistent"));
  }

  @Test
  public void testA4CommandsFailWithoutActiveCalendar() throws IOException {
    String input = "create event \"Test\" from 2025-10-29T18:00 to 2025-10-29T19:00\nexit\n";
    runScript(input);
    assertTrue(this.out.toString().contains("Error: No calendar is in use."));
  }

  @Test
  public void testEditCalendarName() throws IOException {
    String input = "create calendar --name OldName --timezone America/New_York\n"
        + "edit calendar --name OldName --property name \"New Name\"\n"
        + "use calendar --name \"New Name\"\n"
        + "exit\n";
    runScript(input);

    assertTrue(this.out.toString().contains("Calendar name updated to 'New Name'."));
    assertTrue(this.out.toString().contains("Now using calendar: New Name"));
    assertNotNull(this.appModel.getCalendar("New Name"));
  }

  @Test
  public void testEditCalendarTimezone() throws IOException {
    String input = "create calendar --name MyCal --timezone America/New_York\n"
        + "edit calendar --name MyCal --property timezone Europe/London\n"
        + "use calendar --name MyCal\n"
        + "exit\n";
    runScript(input);

    Calendar cal = this.appModel.getCalendar("MyCal");
    assertEquals(ZoneId.of("Europe/London"), cal.getZoneId());
    assertTrue(this.out.toString().contains("Calendar timezone updated to 'Europe/London'."));
  }

  @Test
  public void testCreateCalendarFailsOnDuplicate() throws IOException {
    String input = "create calendar --name Work --timezone America/New_York\n"
        + "create calendar --name Work --timezone Europe/London\n" // Fails
        + "exit\n";
    runScript(input);
    assertTrue(this.out.toString().contains("Error: A calendar with this "
        + "name already exists: Work"));
  }

  @Test
  public void testCreateCalendarFailsOnBadTimezone() throws IOException {
    String input = "create calendar --name Work --timezone Fake/Zone\nexit\n";
    runScript(input);
    assertTrue(this.out.toString().contains("Error: Invalid or unsupported timezone: Fake/Zone"));
  }

  @Test
  public void testCopyEventCommand() throws IOException {
    appModel.createCalendar("SourceCal", ZoneId.of("America/New_York"));
    Calendar sourceCal = appModel.getCalendar("SourceCal");
    Event event1 = Event.newBuilder()
        .subject("Copy Me")
        .start(LocalDateTime.parse("2025-11-20T14:00").atZone(sourceCal.getZoneId()))
        .end(LocalDateTime.parse("2025-11-20T15:00").atZone(sourceCal.getZoneId()))
        .build();
    sourceCal.addEvent(event1);

    appModel.createCalendar("TargetCal", ZoneId.of("America/Los_Angeles")); // PST

    String input = "use calendar --name SourceCal\n"
        + "copy event \"Copy Me\" on 2025-11-20T14:00 --target TargetCal to 2025-12-01T10:00\n"
        + "exit\n";
    runScript(input);

    Calendar targetCal = appModel.getCalendar("TargetCal");
    assertEquals(1, targetCal.getAllEvents().size());
    Event copiedEvent = targetCal.getAllEvents().get(0);

    assertEquals("Copy Me", copiedEvent.getSubject());

    ZonedDateTime expectedStart = LocalDateTime.parse("2025-12-01T10:00")
        .atZone(ZoneId.of("America/Los_Angeles"));
    assertTrue(copiedEvent.getStart().isEqual(expectedStart));

    ZonedDateTime expectedEnd = expectedStart.plusHours(1);
    assertTrue(copiedEvent.getEnd().isEqual(expectedEnd));

    assertNotEquals(event1.getSeriesId(), copiedEvent.getSeriesId());
  }

  @Test
  public void testCopyEventsOnDayCommand() throws IOException {
    appModel.createCalendar("SourceEST", ZoneId.of("America/New_York"));
    Calendar sourceCal = appModel.getCalendar("SourceEST");
    sourceCal.addEvent(Event.newBuilder()
        .subject("2PM Meeting")
        .start(LocalDateTime.parse("2025-11-20T14:00").atZone(sourceCal.getZoneId()))
        .end(LocalDateTime.parse("2025-11-20T15:00").atZone(sourceCal.getZoneId()))
        .build());

    appModel.createCalendar("TargetPST", ZoneId.of("America/Los_Angeles"));

    String input = "use calendar --name SourceEST\n"
        + "copy events on 2025-11-20 --target TargetPST to 2025-12-25\n"
        + "exit\n";
    runScript(input);

    Calendar targetCal = appModel.getCalendar("TargetPST");
    assertEquals(1, targetCal.getAllEvents().size());
    Event copiedEvent = targetCal.getAllEvents().get(0);

    ZonedDateTime expectedStart = LocalDateTime.parse("2025-12-25T14:00")
        .atZone(ZoneId.of("America/Los_Angeles"));
    assertTrue(copiedEvent.getStart().isEqual(expectedStart));
  }

  @Test
  public void testEditSeriesOnSingleEventWithCmd() throws IOException {
    Event event = Event.newBuilder()
        .subject("Single Event")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    this.model.addEvent(event);

    String input = "use calendar --name TestCal\n"
        + "edit series subject \"Single Event\" "
        + "from 2025-10-30T10:00\n"
        + "with \"New Subject\"\n"
        + "exit\n";
    runScript(input);

    assertEquals(1, this.model.getAllEvents().size());
    assertEquals("New Subject", this.model.getAllEvents().get(0).getSubject());
    assertTrue(this.out.toString().contains("Updated all 1 events in the series."));
  }

  @Test
  public void testParseEditCalendarInvalidProperty() throws IOException {
    String input = "create calendar --name MyCal --timezone America/New_York\n"
        + "edit calendar --name MyCal --property location \"My House\"\nexit\n";
    runScript(input);

    assertTrue(this.out.toString().contains("Error: Invalid calendar property: location"));
  }

  @Test
  public void testParseCopyEventsOnMissingTarget() throws IOException {
    String input = "copy events on 2025-01-01\nexit\n";
    runScript(input);
    assertTrue(this.out.toString().contains("Error: Expected '--target'"));
  }

  @Test
  public void testParseCopyEventsOnMissingTo() throws IOException {
    String input = "copy events on 2025-01-01 --target MyCal\nexit\n";
    runScript(input);
    assertTrue(this.out.toString().contains("Error: Expected 'to'."));
  }

  @Test
  public void testParseCopyEventsBadKeyword() throws IOException {
    String input = "copy events foobar\nexit\n";
    runScript(input);
    assertTrue(this.out.toString().contains("Error: Expected 'on' or 'between' "
        + "after 'copy events'."));
  }

  @Test
  public void testExportCommandInvalidExtension() throws IOException {
    String input = "use-calendar --name TestCal\n"
        + "export cal my_file.txt\nexit\n";
    runScript(input);
    assertTrue(this.out.toString().contains("Error: Invalid file name. "
        + "Must end with .csv or .ical"));
  }

  @Test
  public void testCopyEventsOnDayNoEvents() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "copy events on 2099-01-01 --target TestCal to 2099-01-02\n"
        + "exit\n";
    runScript(input);
    assertTrue(this.out.toString().contains("No events found on 2099-01-01 to copy."));
  }

  @Test
  public void testCopyEventsOnDayConflict() throws IOException {
    Event sourceEvent = Event.newBuilder()
        .subject("Event 1")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    this.model.addEvent(sourceEvent);

    appModel.createCalendar("TargetCal", testZone);
    Calendar targetCal = appModel.getCalendar("TargetCal");
    Event conflictEvent = Event.newBuilder()
        .subject("Event 1")
        .start(zdt("2025-11-01T10:00"))
        .end(zdt("2025-11-01T11:00"))
        .build();
    targetCal.addEvent(conflictEvent);

    String input = "use calendar --name TestCal\n"
        + "copy events on 2025-10-30 --target TargetCal to 2025-11-01\n"
        + "exit\n";
    runScript(input);

    assertEquals(1, targetCal.getAllEvents().size()); // No event was added
    assertTrue(this.out.toString().contains("Could not copy event 'Event 1' due to conflict"));
  }


  @Test
  public void testCreateCalendarMissingName() throws IOException {
    runController("create calendar");
    assertTrue(log.toString().contains("Expected '--name'"));
  }

  @Test
  public void testCreateCalendarMissingTimezoneFlag() throws IOException {
    runController("create calendar --name Work");
    assertTrue(log.toString().contains("Expected '--timezone'"));
  }

  @Test
  public void testCreateDispatchInvalid() throws IOException {
    runController("create invalid");
    assertTrue(log.toString().contains("Expected 'calendar' or 'event' after 'create'"));
  }

  @Test
  public void testEditCalendarMissingName() throws IOException {
    runController("edit calendar");
    assertTrue(log.toString().contains("Expected '--name'"));
  }

  @Test
  public void testEditCalendarMissingPropertyFlag() throws IOException {
    runController("edit calendar --name Home");
    assertTrue(log.toString().contains("Expected '--property'"));
  }

  @Test
  public void testEditCalendarMissingPropertyName() throws IOException {
    runController("edit calendar --name Home --property");
    assertTrue(log.toString().contains("Missing property name"));
  }

  @Test
  public void testEditCalendarMissingValue() throws IOException {
    runController("edit calendar --name Home --property name");
    assertTrue(log.toString().contains("Missing new property value"));
  }

  @Test
  public void testEditCalendarInvalidProperty() throws IOException {
    runController("edit calendar --name Home --property invalid val\nexit");
    assertTrue(log.toString().contains("Invalid calendar property: invalid"));
  }

  @Test
  public void testUseCalendarMissingName() throws IOException {
    runController("use calendar");
    assertTrue(log.toString().contains("Expected '--name'"));
  }

  @Test
  public void testUseDispatchInvalid() throws IOException {
    runController("use something_else");
    assertTrue(log.toString().contains("Expected 'calendar' after 'use'"));
  }

  @Test
  public void testCopyEventMissingOn() throws IOException {
    runController("copy event MyEvent");
    assertTrue(log.toString().contains("Expected 'on'"));
  }

  @Test
  public void testCopyEventMissingStart() throws IOException {
    runController("copy event MyEvent on");
    assertTrue(log.toString().contains("Missing start time"));
  }

  @Test
  public void testCopyEventMissingTargetFlag() throws IOException {
    runController("copy event MyEvent on 2023-01-01T10:00");
    assertTrue(log.toString().contains("Expected '--target'"));
  }

  @Test
  public void testCopyEventMissingTo() throws IOException {
    runController("copy event MyEvent on 2023-01-01T10:00 --target Home");
    assertTrue(log.toString().contains("Expected 'to'"));
  }

  @Test
  public void testCopyEventMissingTargetStart() throws IOException {
    runController("copy event MyEvent on 2023-01-01T10:00 --target Home to");
    assertTrue(log.toString().contains("Missing target start time"));
  }

  @Test
  public void testCopyEventsMissingType() throws IOException {
    runController("copy events");
    assertTrue(log.toString().contains("Expected 'on' or 'between'"));
  }

  @Test
  public void testCopyEventsInvalidType() throws IOException {
    runController("copy events invalid");
    assertTrue(log.toString().contains("Expected 'on' or 'between' after 'copy events'"));
  }

  @Test
  public void testCopyEventsOnMissingDate() throws IOException {
    runController("copy events on");
    assertTrue(log.toString().contains("Missing source date"));
  }

  @Test
  public void testCopyEventsOnMissingTargetFlag() throws IOException {
    runController("copy events on 2023-01-01");
    assertTrue(log.toString().contains("Expected '--target'"));
  }

  @Test
  public void testCopyEventsOnMissingTo() throws IOException {
    runController("copy events on 2023-01-01 --target Home");
    assertTrue(log.toString().contains("Expected 'to'"));
  }

  @Test
  public void testCopyEventsOnMissingTargetDate() throws IOException {
    runController("copy events on 2023-01-01 --target Home to");
    assertTrue(log.toString().contains("Missing target date"));
  }

  @Test
  public void testCopyEventsBetweenSuccess() throws IOException {
    String cmd = "copy events between 2023-01-01 and 2023-01-31 "
        + "--target Home to 2023-02-01\nexit";
    runController(cmd);
    String output = log.toString();
    assertFalse(output.contains("Error: Unknown command"));
    assertFalse(output.contains("Missing"));
  }

  @Test
  public void testCopyEventsBetweenMissingStartDate() throws IOException {
    runController("copy events between");
    assertTrue(log.toString().contains("Missing start date"));
  }

  @Test
  public void testCopyEventsBetweenMissingAnd() throws IOException {
    runController("copy events between 2023-01-01");
    assertTrue(log.toString().contains("Expected 'and'"));
  }

  @Test
  public void testCopyEventsBetweenMissingEndDate() throws IOException {
    runController("copy events between 2023-01-01 and");
    assertTrue(log.toString().contains("Missing end date"));
  }

  @Test
  public void testCopyEventsBetweenMissingTargetFlag() throws IOException {
    runController("copy events between 2023-01-01 and 2023-01-05");
    assertTrue(log.toString().contains("Expected '--target'"));
  }

  @Test
  public void testCopyEventsBetweenMissingTo() throws IOException {
    runController("copy events between 2023-01-01 and 2023-01-05 --target Home");
    assertTrue(log.toString().contains("Expected 'to'"));
  }

  @Test
  public void testCopyEventsBetweenMissingTargetDate() throws IOException {
    runController("copy events between 2023-01-01 and 2023-01-05 --target Home to");
    assertTrue(log.toString().contains("Missing target date"));
  }

  @Test
  public void testCopyDispatchInvalid() throws IOException {
    runController("copy something_else");
    assertTrue(log.toString().contains("Expected 'event' or 'events' after 'copy'"));
  }

  @Test
  public void testCreateEventMissingEventKeyword() throws IOException {
    runController("create something");
    assertTrue(log.toString().contains("Expected 'calendar' or 'event' after 'create'"));
  }


  @Test
  public void testCreateEventInvalidKeyword() throws IOException {
    runController("create event Subject something");
    assertTrue(log.toString().contains("Expected 'from' or 'on' after subject"));
  }

  @Test
  public void testCreateEventFromMissingStart() throws IOException {
    runController("create event Subject from");
    assertTrue(log.toString().contains("Missing start time"));
  }

  @Test
  public void testCreateEventFromMissingTo() throws IOException {
    runController("create event Subject from 2023-01-01T10:00");
    assertTrue(log.toString().contains("Expected 'to'"));
  }

  @Test
  public void testCreateEventFromMissingEnd() throws IOException {
    runController("create event Subject from 2023-01-01T10:00 to");
    assertTrue(log.toString().contains("Missing end time"));
  }

  @Test
  public void testCreateEventSeriesRecurError() throws IOException {
    runController("create event S from 2023-01-01T10:00 to "
        + "2023-01-02T10:00 repeats M for 1 times\nexit");
    assertTrue(log.toString().contains("Error: A single event in a series cannot span one day"));
  }

  @Test
  public void testCreateEventOnMissingDate() throws IOException {
    runController("create event Subject on");
    assertTrue(log.toString().contains("Missing date"));
  }

  @Test
  public void testRecurrenceMissingWeekdays() throws IOException {
    runController("create event S on 2023-01-01 repeats");
    assertTrue(log.toString().contains("Missing weekdays"));
  }

  @Test
  public void testRecurrenceMissingForUntil() throws IOException {
    runController("create event S on 2023-01-01 repeats M");
    assertTrue(log.toString().contains("Expected 'for' or 'until'"));
  }

  @Test
  public void testRecurrenceMissingNumber() throws IOException {
    runController("create event S on 2023-01-01 repeats M for");
    assertTrue(log.toString().contains("Missing number for 'for'"));
  }

  @Test
  public void testRecurrenceMissingTimes() throws IOException {
    runController("create event S on 2023-01-01 repeats M for 5");
    assertTrue(log.toString().contains("Expected 'times'"));
  }

  @Test
  public void testRecurrenceMissingUntilDate() throws IOException {
    runController("create event S on 2023-01-01 repeats M until");
    assertTrue(log.toString().contains("Missing date for 'until'"));
  }

  @Test
  public void testRecurrenceInvalidKeyword() throws IOException {
    runController("create event S on 2023-01-01 repeats M something");
    assertTrue(log.toString().contains("Expected 'for' or 'until'"));
  }

  @Test
  public void testEditMissingType() throws IOException {
    runController("edit");
    assertTrue(log.toString().contains("Missing 'event'/'events'/'series'"));
  }

  @Test
  public void testEditEventMissingProperty() throws IOException {
    runController("edit event");
    assertTrue(log.toString().contains("Missing property name"));
  }

  @Test
  public void testEditEventInvalidProperty() throws IOException {
    runController("edit event invalidProp\nexit");
    assertTrue(log.toString().contains("Invalid property: invalidProp"));
  }

  @Test
  public void testEditEventMissingFrom() throws IOException {
    runController("edit event subject Subject");
    assertTrue(log.toString().contains("Expected 'from'"));
  }

  @Test
  public void testEditEventMissingStart() throws IOException {
    runController("edit event subject Subject from");
    assertTrue(log.toString().contains("Missing start time"));
  }

  @Test
  public void testEditEventMissingWith() throws IOException {
    runController("edit event subject Subject from 2023-01-01T10:00");
    assertTrue(log.toString().contains("Expected 'with'"));
  }

  @Test
  public void testEditEventMissingValue() throws IOException {
    runController("edit event subject Subject from 2023-01-01T10:00 with");
    assertTrue(log.toString().contains("Missing new value"));
  }

  @Test
  public void testEditUnknownType() throws IOException {
    runController("edit unknownType subject S from 2023-01-01T10:00 with V\nexit");
    assertTrue(log.toString().contains("Unknown edit command: unknownType"));
  }



  @Test
  public void testParseNewValueStatusInvalid() throws IOException {
    runController("edit event status S from 2023-01-01T10:00 with INVALID\nexit");
    assertTrue(log.toString().contains("Status must be 'public' or 'private'"));
  }

  @Test
  public void testParseNewValueStatusPublic() throws IOException {
    runController("edit event status S from 2023-01-01T10:00 with PUBLIC\nexit");
    assertTrue(log.toString().contains("Edit failed: Event not found"));
  }

  @Test
  public void testPrintMissingEvents() throws IOException {
    runController("print");
    assertTrue(log.toString().contains("Expected 'events'"));
  }

  @Test
  public void testPrintMissingOnFrom() throws IOException {
    runController("print events");
    assertTrue(log.toString().contains("Expected 'on' or 'from'"));
  }

  @Test
  public void testPrintOnMissingDate() throws IOException {
    runController("print events on");
    assertTrue(log.toString().contains("Missing date"));
  }

  @Test
  public void testPrintFromMissingStart() throws IOException {
    runController("print events from");
    assertTrue(log.toString().contains("Missing start time"));
  }

  @Test
  public void testPrintFromMissingTo() throws IOException {
    runController("print events from 2023-01-01T10:00");
    assertTrue(log.toString().contains("Expected 'to'"));
  }

  @Test
  public void testPrintFromMissingEnd() throws IOException {
    runController("print events from 2023-01-01T10:00 to");
    assertTrue(log.toString().contains("Missing end time"));
  }

  @Test
  public void testPrintInvalidKeyword() throws IOException {
    runController("print events invalid");
    assertTrue(log.toString().contains("Expected 'on' or 'from'"));
  }


  @Test
  public void testShowMissingOn() throws IOException {
    runController("show status");
    assertTrue(log.toString().contains("Expected 'on'"));
  }

  @Test
  public void testShowMissingTime() throws IOException {
    runController("show status on");
    assertTrue(log.toString().contains("Missing datetime"));
  }

  @Test
  public void testExportMissingCal() throws IOException {
    runController("export");
    assertTrue(log.toString().contains("Missing 'cal'"));
  }

  @Test
  public void testExportMissingFile() throws IOException {
    runController("export cal");
    assertTrue(log.toString().contains("Missing file name"));
  }

  @Test
  public void testShowCalendarDashboardSuccess() throws IOException {
    runController("show calendar dashboard from 2025-01-01 to 2025-01-31\nexit");
    String output = log.toString();
    assertTrue(output.contains("Dashboard for 2025-01-01 to 2025-01-31"));
  }

  @Test
  public void testShowCalendarDashboardMissingDashboard() throws IOException {
    runController("show calendar");
    assertTrue(log.toString().contains("Expected 'dashboard' after 'show calendar'"));
  }

  @Test
  public void testShowCalendarDashboardMissingFrom() throws IOException {
    runController("show calendar dashboard");
    assertTrue(log.toString().contains("Expected 'from'"));
  }

  @Test
  public void testShowCalendarDashboardMissingStartDate() throws IOException {
    runController("show calendar dashboard from");
    assertTrue(log.toString().contains("Missing start date"));
  }

  @Test
  public void testShowCalendarDashboardMissingTo() throws IOException {
    runController("show calendar dashboard from 2025-01-01");
    assertTrue(log.toString().contains("Expected 'to'"));
  }

  @Test
  public void testShowCalendarDashboardMissingEndDate() throws IOException {
    runController("show calendar dashboard from 2025-01-01 to");
    assertTrue(log.toString().contains("Missing end date"));
  }

  @Test
  public void testShowCalendarDashboardWithEvents() throws IOException {
    Event e = Event.newBuilder()
        .subject("Test Event")
        .start(LocalDateTime.parse("2025-01-15T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-01-15T11:00").atZone(testZone))
        .build();
    model.addEvent(e);

    String input = "use calendar --name TestCal\n"
        + "show calendar dashboard from 2025-01-01 to 2025-01-31\nexit\n";
    runScript(input);

    String output = out.toString();
    assertTrue(output.contains("Total events: 1"));
  }
}