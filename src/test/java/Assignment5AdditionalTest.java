
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import calendar.controller.CalendarController;
import calendar.controller.CalendarControllerImpl;
import calendar.controller.CommandParsingUtils;
import calendar.model.Calendar;
import calendar.model.CalendarApplication;
import calendar.model.CalendarApplicationImpl;
import calendar.model.CalendarImpl;
import calendar.model.Event;
import calendar.model.EventStatus;
import calendar.util.CalendarExporter;
import calendar.util.IcsExporter;
import calendar.view.TextualView;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Scanner;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class.
 * Tests for:
 * - Copy Event Commands (3 variants)
 * - Parser Edge Cases
 * - CSV and ICS Exporters
 * - Command Parsing Utilities
 */
public class Assignment5AdditionalTest {

  private CalendarApplication appModel;
  private ZoneId estZone;
  private ZoneId pstZone;
  private ZoneId testZone;
  private File testFile;

  private ZonedDateTime zdt(String s, ZoneId zone) {
    return LocalDateTime.parse(s).atZone(zone);
  }

  /**
   * Helper method to run script and assert error.
   *
   * @param input the input script
   * @param expectedError the expected error message
   * @throws IOException if I/O error occurs
   */
  private void runAndAssertError(String input, String expectedError) throws IOException {
    StringReader reader = new StringReader(input);
    StringBuffer output = new StringBuffer();
    TextualView view = new TextualView(output);
    CalendarController controller = new CalendarControllerImpl(appModel, reader, view);
    controller.run();
    assertTrue("Expected error: " + expectedError + "\nActual: " + output,
        output.toString().contains(expectedError) || output.toString().contains("Error"));
  }

  /**
   * before.
   */
  @Before
  public void setUp() {
    this.appModel = new CalendarApplicationImpl();
    this.estZone = ZoneId.of("America/New_York");
    this.pstZone = ZoneId.of("America/Los_Angeles");
    this.testZone = ZoneId.of("America/New_York");

    appModel.createCalendar("SourceEST", estZone);
    appModel.createCalendar("TargetPST", pstZone);
    appModel.createCalendar("TargetEST", estZone);
    appModel.createCalendar("TestCal", testZone);
  }

  /**
   * after.
   */
  @After
  public void tearDown() {
    if (testFile != null && testFile.exists()) {
      testFile.delete();
    }
  }

  @Test
  public void testCopyEventBasic() throws IOException {
    Calendar sourceCal = appModel.getCalendar("SourceEST");
    Event event = Event.newBuilder()
        .subject("Meeting")
        .start(zdt("2025-11-20T10:00", estZone))
        .end(zdt("2025-11-20T11:00", estZone))
        .build();
    sourceCal.addEvent(event);

    String input = "use calendar --name SourceEST\n"
        + "copy event \"Meeting\" on 2025-11-20T10:00 --target TargetEST to 2025-12-20T10:00\n"
        + "exit\n";
    StringReader reader = new StringReader(input);
    StringBuffer output = new StringBuffer();
    TextualView view = new TextualView(output);
    CalendarController controller = new CalendarControllerImpl(appModel, reader, view);
    controller.run();

    Calendar targetCal = appModel.getCalendar("TargetEST");
    assertEquals(1, targetCal.getAllEvents().size());
    assertEquals("Meeting", targetCal.getAllEvents().get(0).getSubject());
    assertTrue(output.toString().contains("Event copied successfully"));
  }

  @Test
  public void testCopyEventAcrossTimezones() throws IOException {
    Calendar sourceCal = appModel.getCalendar("SourceEST");
    Event event = Event.newBuilder()
        .subject("TZTest")
        .start(zdt("2025-11-20T14:00", estZone))
        .end(zdt("2025-11-20T15:00", estZone))
        .build();
    sourceCal.addEvent(event);

    String input = "use calendar --name SourceEST\n"
        + "copy event \"TZTest\" on 2025-11-20T14:00 --target TargetPST to 2025-12-20T10:00\n"
        + "exit\n";
    StringReader reader = new StringReader(input);
    StringBuffer output = new StringBuffer();
    TextualView view = new TextualView(output);
    CalendarController controller = new CalendarControllerImpl(appModel, reader, view);
    controller.run();

    Calendar targetCal = appModel.getCalendar("TargetPST");
    assertEquals(1, targetCal.getAllEvents().size());
    Event copied = targetCal.getAllEvents().get(0);
    ZonedDateTime expectedStart = LocalDateTime.parse("2025-12-20T10:00").atZone(pstZone);
    assertTrue(copied.getStart().isEqual(expectedStart));
    assertEquals(3600, java.time.temporal.ChronoUnit.SECONDS.between(copied.getStart(),
        copied.getEnd()));
  }

  @Test
  public void testCopyEventEventNotFound() throws IOException {
    String input = "use calendar --name SourceEST\n"
        + "copy event \"NonExistent\" on 2025-11-20T10:00 --target TargetEST to 2025-12-20T10:00\n"
        + "exit\n";
    StringReader reader = new StringReader(input);
    StringBuffer output = new StringBuffer();
    TextualView view = new TextualView(output);
    CalendarController controller = new CalendarControllerImpl(appModel, reader, view);
    controller.run();

    assertTrue(output.toString().contains("Error: No event found to copy"));
  }

  @Test
  public void testCopyEventPreservesSeriesIdAsNew() throws IOException {
    Calendar sourceCal = appModel.getCalendar("SourceEST");
    String originalSeriesId = "original-series";
    Event event = Event.newBuilder()
        .subject("SeriesEvent")
        .start(zdt("2025-11-20T10:00", estZone))
        .end(zdt("2025-11-20T11:00", estZone))
        .seriesId(originalSeriesId)
        .build();
    sourceCal.addEvent(event);

    String input = "use calendar --name SourceEST\n"
        + "copy event \"SeriesEvent\" on 2025-11-20T10:00 --target TargetEST to 2025-12-20T10:00\n"
        + "exit\n";
    StringReader reader = new StringReader(input);
    StringBuffer output = new StringBuffer();
    TextualView view = new TextualView(output);
    CalendarController controller = new CalendarControllerImpl(appModel, reader, view);
    controller.run();

    Calendar targetCal = appModel.getCalendar("TargetEST");
    Event copied = targetCal.getAllEvents().get(0);
    assertNotEquals(originalSeriesId, copied.getSeriesId());
    assertNotNull(copied.getSeriesId());
  }

  @Test
  public void testCopyEventWithDescription() throws IOException {
    Calendar sourceCal = appModel.getCalendar("SourceEST");
    Event event = Event.newBuilder()
        .subject("DescEvent")
        .start(zdt("2025-11-20T10:00", estZone))
        .end(zdt("2025-11-20T11:00", estZone))
        .description("Important meeting")
        .location("Conference Room A")
        .status(EventStatus.PRIVATE)
        .build();
    sourceCal.addEvent(event);

    String input = "use calendar --name SourceEST\n"
        + "copy event \"DescEvent\" on 2025-11-20T10:00 --target TargetEST to 2025-12-20T10:00\n"
        + "exit\n";
    StringReader reader = new StringReader(input);
    StringBuffer output = new StringBuffer();
    TextualView view = new TextualView(output);
    CalendarController controller = new CalendarControllerImpl(appModel, reader, view);
    controller.run();

    Calendar targetCal = appModel.getCalendar("TargetEST");
    Event copied = targetCal.getAllEvents().get(0);
    assertEquals("Important meeting", copied.getDescription());
    assertEquals("Conference Room A", copied.getLocation());
    assertEquals(EventStatus.PRIVATE, copied.getStatus());
  }

  @Test
  public void testCopyEventConflictInTarget() throws IOException {
    Calendar sourceCal = appModel.getCalendar("SourceEST");
    Calendar targetCal = appModel.getCalendar("TargetEST");

    Event conflict = Event.newBuilder()
        .subject("ConflictEvent")
        .start(zdt("2025-12-20T10:00", estZone))
        .end(zdt("2025-12-20T11:00", estZone))
        .build();
    targetCal.addEvent(conflict);

    Event source = Event.newBuilder()
        .subject("ConflictEvent")
        .start(zdt("2025-11-20T10:00", estZone))
        .end(zdt("2025-11-20T11:00", estZone))
        .build();
    sourceCal.addEvent(source);

    String input = "use-calendar --name SourceEST\n"
        + "copy-event \"ConflictEvent\" on 2025-11-20T10:00 --target TargetEST"
        +
        " to 2025-12-20T10:00\n"
        + "exit\n";
    StringReader reader = new StringReader(input);
    StringBuffer output = new StringBuffer();
    TextualView view = new TextualView(output);
    CalendarController controller = new CalendarControllerImpl(appModel, reader, view);
    controller.run();

    assertTrue(output.toString().contains("Error:"));
  }

  @Test
  public void testCopyEventsOnDayBasic() throws IOException {
    Calendar sourceCal = appModel.getCalendar("SourceEST");
    Event event1 = Event.newBuilder()
        .subject("Morning")
        .start(zdt("2025-11-20T09:00", estZone))
        .end(zdt("2025-11-20T10:00", estZone))
        .build();
    Event event2 = Event.newBuilder()
        .subject("Afternoon")
        .start(zdt("2025-11-20T14:00", estZone))
        .end(zdt("2025-11-20T15:00", estZone))
        .build();
    sourceCal.addEvent(event1);
    sourceCal.addEvent(event2);

    String input = "use calendar --name SourceEST\n"
        + "copy events on 2025-11-20 --target TargetEST to 2025-12-20\n"
        + "exit\n";
    StringReader reader = new StringReader(input);
    StringBuffer output = new StringBuffer();
    TextualView view = new TextualView(output);
    CalendarController controller = new CalendarControllerImpl(appModel, reader, view);
    controller.run();

    Calendar targetCal = appModel.getCalendar("TargetEST");
    assertEquals(2, targetCal.getAllEvents().size());
    assertTrue(output.toString().contains("Copied 2 events"));
  }

  @Test
  public void testCopyEventsOnDayPreservesTime() throws IOException {
    Calendar sourceCal = appModel.getCalendar("SourceEST");
    Event event = Event.newBuilder()
        .subject("TimeTest")
        .start(zdt("2025-11-20T14:30", estZone))
        .end(zdt("2025-11-20T15:45", estZone))
        .build();
    sourceCal.addEvent(event);

    String input = "use calendar --name SourceEST\n"
        + "copy events on 2025-11-20 --target TargetEST to 2025-12-20\n"
        + "exit\n";
    StringReader reader = new StringReader(input);
    StringBuffer output = new StringBuffer();
    TextualView view = new TextualView(output);
    CalendarController controller = new CalendarControllerImpl(appModel, reader, view);
    controller.run();

    Calendar targetCal = appModel.getCalendar("TargetEST");
    Event copied = targetCal.getAllEvents().get(0);
    ZonedDateTime expectedStart = LocalDateTime.parse("2025-12-20T14:30").atZone(estZone);
    assertTrue(copied.getStart().isEqual(expectedStart));
  }

  @Test
  public void testCopyEventsOnDayNoEvents() throws IOException {
    String input = "use calendar --name SourceEST\n"
        + "copy events on 2025-11-20 --target TargetEST to 2025-12-20\n"
        + "exit\n";
    StringReader reader = new StringReader(input);
    StringBuffer output = new StringBuffer();
    TextualView view = new TextualView(output);
    CalendarController controller = new CalendarControllerImpl(appModel, reader, view);
    controller.run();

    assertTrue(output.toString().contains("No events found on"));
  }

  @Test
  public void testCopyEventsOnDayRetainsSeries() throws IOException {
    Calendar sourceCal = appModel.getCalendar("SourceEST");
    String seriesId = "same-series";
    Event event1 = Event.newBuilder()
        .subject("SeriesEvent")
        .start(zdt("2025-11-20T09:00", estZone))
        .end(zdt("2025-11-20T10:00", estZone))
        .seriesId(seriesId)
        .build();
    Event event2 = Event.newBuilder()
        .subject("SeriesEvent")
        .start(zdt("2025-11-20T14:00", estZone))
        .end(zdt("2025-11-20T15:00", estZone))
        .seriesId(seriesId)
        .build();
    sourceCal.addEvent(event1);
    sourceCal.addEvent(event2);

    String input = "use calendar --name SourceEST\n"
        + "copy events on 2025-11-20 --target TargetEST to 2025-12-20\n"
        + "exit\n";
    StringReader reader = new StringReader(input);
    StringBuffer output = new StringBuffer();
    TextualView view = new TextualView(output);
    CalendarController controller = new CalendarControllerImpl(appModel, reader, view);
    controller.run();

    Calendar targetCal = appModel.getCalendar("TargetEST");
    List<Event> events = targetCal.getAllEvents();
    assertEquals(events.get(0).getSeriesId(), events.get(1).getSeriesId());
    assertNotEquals(seriesId, events.get(0).getSeriesId());
  }

  @Test
  public void testCopyEventsOnDayTimezoneConversion() throws IOException {
    Calendar sourceCal = appModel.getCalendar("SourceEST");
    Event event = Event.newBuilder()
        .subject("TZEvent")
        .start(zdt("2025-11-20T14:00", estZone))
        .end(zdt("2025-11-20T15:00", estZone))
        .build();
    sourceCal.addEvent(event);

    String input = "use calendar --name SourceEST\n"
        + "copy events on 2025-11-20 --target TargetPST to 2025-12-20\n"
        + "exit\n";
    StringReader reader = new StringReader(input);
    StringBuffer output = new StringBuffer();
    TextualView view = new TextualView(output);
    CalendarController controller = new CalendarControllerImpl(appModel, reader, view);
    controller.run();

    Calendar targetCal = appModel.getCalendar("TargetPST");
    Event copied = targetCal.getAllEvents().get(0);
    ZonedDateTime expectedStart = LocalDateTime.parse("2025-12-20T14:00").atZone(pstZone);
    assertTrue(copied.getStart().isEqual(expectedStart));
  }

  @Test
  public void testCreateCalendarMissingName() throws IOException {
    runAndAssertError("create-calendar --timezone America/New_York\nexit\n", "Error");
  }

  @Test
  public void testCreateCalendarMissingTimezoneKeyword() throws IOException {
    runAndAssertError("create-calendar --name Test\nexit\n", "timezone");
  }

  @Test
  public void testCreateCalendarInvalidTimezone() throws IOException {
    runAndAssertError("create-calendar --name Test --timezone Invalid/Zone\nexit\n",
        "Invalid or unsupported timezone");
  }

  @Test
  public void testEditCalendarMissingName() throws IOException {
    runAndAssertError("edit-calendar --property name NewName\nexit\n", "Error");
  }

  @Test
  public void testEditCalendarMissingProperty() throws IOException {
    runAndAssertError("edit-calendar --name TestCal NewName\nexit\n", "Error");
  }

  @Test
  public void testEditCalendarInvalidProperty() throws IOException {
    runAndAssertError("use-calendar --name TestCal\n"
            + "edit-calendar --name TestCal --property invalid NewValue\nexit\n",
        "Invalid calendar property");
  }

  @Test
  public void testEditCalendarInvalidNewTimezone() throws IOException {
    runAndAssertError("use-calendar --name TestCal\n"
            + "edit-calendar --name TestCal --property timezone BadZone\nexit\n",
        "Invalid or unsupported timezone");
  }

  @Test
  public void testCopyEventMissingOn() throws IOException {
    runAndAssertError("copy-event \"Event\"\nexit\n", "Expected 'on'");
  }

  @Test
  public void testCopyEventMissingTarget() throws IOException {
    runAndAssertError("copy-event \"Event\" on 2025-01-01T10:00\nexit\n", "target");
  }

  @Test
  public void testCopyEventMissingTo() throws IOException {
    runAndAssertError("copy-event \"Event\" on 2025-01-01T10:00 --target TargetCal\nexit\n",
        "Expected 'to'");
  }

  @Test
  public void testCopyEventsOnMissingTarget() throws IOException {
    runAndAssertError("copy-events on 2025-01-01\nexit\n", "target");
  }

  @Test
  public void testCopyEventsOnMissingToKeyword() throws IOException {
    runAndAssertError("copy-events on 2025-01-01 --target TargetCal\nexit\n", "Expected 'to'");
  }

  @Test
  public void testCopyEventsOnInvalidDate() throws IOException {
    runAndAssertError("copy-events on invalid --target TargetCal to 2025-01-01\nexit\n", "Error");
  }

  @Test
  public void testCopyEventsBetweenMissingAnd() throws IOException {
    runAndAssertError("copy-events between 2025-01-01\nexit\n", "Expected 'and'");
  }

  @Test
  public void testCopyEventsBetweenMissingTarget() throws IOException {
    runAndAssertError("copy-events between 2025-01-01 and 2025-01-31\nexit\n", "target");
  }

  @Test
  public void testCopyEventsBetweenMissingTo() throws IOException {
    runAndAssertError("copy-events between 2025-01-01 and 2025-01-31 --target TargetCal\nexit\n",
        "Expected 'to'");
  }

  @Test
  public void testCopyEventsBadKeyword() throws IOException {
    runAndAssertError("copy-events something\nexit\n", "Expected 'on' or 'between'");
  }

  @Test
  public void testParseZoneIdValid() {
    ZoneId zone = CommandParsingUtils.parseZoneId("America/New_York");
    assertEquals(ZoneId.of("America/New_York"), zone);
  }

  @Test
  public void testParseZoneIdPst() {
    ZoneId zone = CommandParsingUtils.parseZoneId("America/Los_Angeles");
    assertEquals(ZoneId.of("America/Los_Angeles"), zone);
  }

  @Test
  public void testParseZoneIdEurope() {
    ZoneId zone = CommandParsingUtils.parseZoneId("Europe/London");
    assertEquals(ZoneId.of("Europe/London"), zone);
  }

  @Test
  public void testParseZoneIdAsia() {
    ZoneId zone = CommandParsingUtils.parseZoneId("Asia/Tokyo");
    assertEquals(ZoneId.of("Asia/Tokyo"), zone);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseZoneIdInvalid() {
    CommandParsingUtils.parseZoneId("Invalid/Zone");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseZoneIdEmpty() {
    CommandParsingUtils.parseZoneId("");
  }

  @Test
  public void testParseDateTimeQuotedString() {
    LocalDateTime result = CommandParsingUtils.parseDateTime("\"2025-10-30T14:30\"");
    assertEquals(LocalDateTime.of(2025, 10, 30, 14, 30), result);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseDateTimeMissingT() {
    CommandParsingUtils.parseDateTime("2025-10-30 14:30");
  }

  @Test
  public void testParseDateQuotedString() {
    LocalDate result = CommandParsingUtils.parseDate("\"2025-10-30\"");
    assertEquals(LocalDate.of(2025, 10, 30), result);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseDateInvalidMonth() {
    CommandParsingUtils.parseDate("2025-13-01");
  }

  @Test
  public void testParseTimeValid() {
    LocalTime result = CommandParsingUtils.parseTime("14:30");
    assertEquals(LocalTime.of(14, 30), result);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseTimeInvalidHour() {
    CommandParsingUtils.parseTime("25:00");
  }

  @Test
  public void testParseSubjectQuotedMultiWord() {
    StringReader input = new StringReader("\"Hello World Test\"");
    Scanner scanner = new Scanner(input);
    String result = CommandParsingUtils.parseSubject(scanner);
    assertEquals("Hello World Test", result);
  }

  @Test
  public void testParseSubjectSingleWordUnquoted() {
    StringReader input = new StringReader("SingleWord");
    Scanner scanner = new Scanner(input);
    String result = CommandParsingUtils.parseSubject(scanner);
    assertEquals("SingleWord", result);
  }

  @Test
  public void testParseSubjectQuotedSingleWord() {
    StringReader input = new StringReader("\"Word\"");
    Scanner scanner = new Scanner(input);
    String result = CommandParsingUtils.parseSubject(scanner);
    assertEquals("Word", result);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseSubjectUnclosedQuote() {
    StringReader input = new StringReader("\"Unclosed");
    Scanner scanner = new Scanner(input);
    CommandParsingUtils.parseSubject(scanner);
  }

  @Test
  public void testParseWeekdaysSingleDay() {
    List<DayOfWeek> result = CommandParsingUtils.parseWeekdays("M");
    assertEquals(1, result.size());
    assertEquals(DayOfWeek.MONDAY, result.get(0));
  }

  @Test
  public void testParseWeekdaysMultipleDays() {
    List<DayOfWeek> result = CommandParsingUtils.parseWeekdays("MWF");
    assertEquals(3, result.size());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseWeekdaysInvalidCharacter() {
    CommandParsingUtils.parseWeekdays("MXF");
  }

  @Test
  public void testParseWeekdaysSunday() {
    List<DayOfWeek> result = CommandParsingUtils.parseWeekdays("U");
    assertEquals(DayOfWeek.SUNDAY, result.get(0));
  }

  @Test
  public void testParseWeekdaysAll() {
    List<DayOfWeek> result = CommandParsingUtils.parseWeekdays("MTWRFSU");
    assertEquals(7, result.size());
  }

  @Test
  public void testExportToCsvEmpty() throws IOException {
    CalendarExporter exporter = new CalendarExporter();
    testFile = File.createTempFile("empty", ".csv");
    String path = exporter.exportToCsv(List.of(), testFile.getAbsolutePath());

    assertNotNull(path);
    assertTrue(path.endsWith(".csv"));
    String content = Files.readString(Path.of(path));
    assertTrue(content.contains("Subject,Start Date,Start Time"));
    assertEquals(1, content.split("\n").length);
  }

  @Test
  public void testExportToCsvSingleEvent() throws IOException {
    CalendarExporter exporter = new CalendarExporter();
    testFile = File.createTempFile("single", ".csv");

    Event event = Event.newBuilder()
        .subject("Test Event")
        .start(LocalDateTime.parse("2025-11-20T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-20T11:30").atZone(testZone))
        .description("Test Description")
        .location("Test Location")
        .status(EventStatus.PUBLIC)
        .build();

    String path = exporter.exportToCsv(List.of(event), testFile.getAbsolutePath());
    String content = Files.readString(Path.of(path));

    assertTrue(content.contains("\"Test Event\""));
    assertTrue(content.contains("11/20/2025"));
    assertTrue(content.contains("10:00:00 AM"));
    assertTrue(content.contains("11:30:00 AM"));
    assertTrue(content.contains("\"Test Description\""));
    assertTrue(content.contains("\"Test Location\""));
    assertTrue(content.contains("False"));
  }

  @Test
  public void testExportToCsvPrivateEvent() throws IOException {
    CalendarExporter exporter = new CalendarExporter();
    testFile = File.createTempFile("private", ".csv");

    Event event = Event.newBuilder()
        .subject("Private Event")
        .start(LocalDateTime.parse("2025-11-20T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-20T11:00").atZone(testZone))
        .status(EventStatus.PRIVATE)
        .build();

    String path = exporter.exportToCsv(List.of(event), testFile.getAbsolutePath());
    String content = Files.readString(Path.of(path));

    assertTrue(content.contains("True"));
  }

  @Test
  public void testExportToCsvAllDayEvent() throws IOException {
    CalendarExporter exporter = new CalendarExporter();
    testFile = File.createTempFile("allday", ".csv");

    Event event = Event.newBuilder()
        .subject("All Day")
        .allDayOn(LocalDate.parse("2025-11-20"), testZone)
        .build();

    String path = exporter.exportToCsv(List.of(event), testFile.getAbsolutePath());
    String content = Files.readString(Path.of(path));

    assertTrue(content.contains("True"));
  }

  @Test
  public void testExportToCsvNullDescription() throws IOException {
    CalendarExporter exporter = new CalendarExporter();
    testFile = File.createTempFile("nodesc", ".csv");

    Event event = Event.newBuilder()
        .subject("No Description")
        .start(LocalDateTime.parse("2025-11-20T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-20T11:00").atZone(testZone))
        .description(null)
        .location(null)
        .build();

    String path = exporter.exportToCsv(List.of(event), testFile.getAbsolutePath());
    String content = Files.readString(Path.of(path));

    assertTrue(content.contains("\"\""));
  }

  @Test
  public void testExportToCsvSpecialCharactersInSubject() throws IOException {
    CalendarExporter exporter = new CalendarExporter();
    testFile = File.createTempFile("special", ".csv");

    Event event = Event.newBuilder()
        .subject("Event with \"quotes\" and, commas")
        .start(LocalDateTime.parse("2025-11-20T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-20T11:00").atZone(testZone))
        .build();

    String path = exporter.exportToCsv(List.of(event), testFile.getAbsolutePath());
    String content = Files.readString(Path.of(path));

    assertTrue(content.contains("\"\"quotes\"\""));
  }

  @Test
  public void testExportToCsvMultipleEvents() throws IOException {
    CalendarExporter exporter = new CalendarExporter();
    testFile = File.createTempFile("multi", ".csv");

    Event event1 = Event.newBuilder()
        .subject("Event 1")
        .start(LocalDateTime.parse("2025-11-20T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-20T11:00").atZone(testZone))
        .build();
    Event event2 = Event.newBuilder()
        .subject("Event 2")
        .start(LocalDateTime.parse("2025-11-20T14:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-20T15:00").atZone(testZone))
        .build();

    String path = exporter.exportToCsv(List.of(event1, event2), testFile.getAbsolutePath());
    String content = Files.readString(Path.of(path));

    int lineCount = content.split("\n").length;
    assertEquals(3, lineCount);
    assertTrue(content.contains("\"Event 1\""));
    assertTrue(content.contains("\"Event 2\""));
  }

  @Test
  public void testExportToCsvAbsolutePath() throws IOException {
    CalendarExporter exporter = new CalendarExporter();
    testFile = File.createTempFile("path", ".csv");

    Event event = Event.newBuilder()
        .subject("Path Test")
        .start(LocalDateTime.parse("2025-11-20T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-20T11:00").atZone(testZone))
        .build();

    String path = exporter.exportToCsv(List.of(event), testFile.getAbsolutePath());

    assertTrue(new File(path).isAbsolute());
    assertTrue(new File(path).exists());
  }

  @Test
  public void testExportToIcsEmpty() throws IOException {
    Calendar calendar = new CalendarImpl("EmptyCal", testZone);
    IcsExporter exporter = new IcsExporter();
    testFile = File.createTempFile("empty", ".ical");

    String path = exporter.exportToIcs(calendar, testFile.getAbsolutePath());
    String content = Files.readString(Path.of(path));

    assertTrue(content.contains("BEGIN:VCALENDAR"));
    assertTrue(content.contains("END:VCALENDAR"));
    assertTrue(content.contains("VERSION:2.0"));
    assertFalse(content.contains("BEGIN:VEVENT"));
  }

  @Test
  public void testExportToIcsSingleEvent() throws IOException {
    Calendar calendar = new CalendarImpl("TestCal", testZone);
    Event event = Event.newBuilder()
        .subject("Meeting")
        .start(LocalDateTime.parse("2025-11-20T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-20T11:00").atZone(testZone))
        .location("Conference Room")
        .description("Team sync")
        .seriesId("uid-123")
        .build();
    calendar.addEvent(event);

    IcsExporter exporter = new IcsExporter();
    testFile = File.createTempFile("single", ".ical");
    String path = exporter.exportToIcs(calendar, testFile.getAbsolutePath());
    String content = Files.readString(Path.of(path));

    assertTrue(content.contains("BEGIN:VCALENDAR"));
    assertTrue(content.contains("BEGIN:VEVENT"));
    assertTrue(content.contains("UID:uid-123"));
    assertTrue(content.contains("SUMMARY:Meeting"));
    assertTrue(content.contains("LOCATION:Conference Room"));
    assertTrue(content.contains("DESCRIPTION:Team sync"));
    assertTrue(content.contains("TZID:America/New_York"));
    assertTrue(content.contains("DTSTART:"));
    assertTrue(content.contains("DTEND:"));
    assertTrue(content.contains("END:VEVENT"));
    assertTrue(content.contains("END:VCALENDAR"));
  }

  @Test
  public void testExportToIcsNoLocation() throws IOException {
    Calendar calendar = new CalendarImpl("TestCal", testZone);
    Event event = Event.newBuilder()
        .subject("Event")
        .start(LocalDateTime.parse("2025-11-20T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-20T11:00").atZone(testZone))
        .location(null)
        .build();
    calendar.addEvent(event);

    IcsExporter exporter = new IcsExporter();
    testFile = File.createTempFile("noloc", ".ical");
    String path = exporter.exportToIcs(calendar, testFile.getAbsolutePath());
    String content = Files.readString(Path.of(path));

    assertFalse(content.contains("LOCATION:"));
  }

  @Test
  public void testExportToIcsBlankDescription() throws IOException {
    Calendar calendar = new CalendarImpl("TestCal", testZone);
    Event event = Event.newBuilder()
        .subject("Event")
        .start(LocalDateTime.parse("2025-11-20T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-20T11:00").atZone(testZone))
        .description("   ")
        .build();
    calendar.addEvent(event);

    IcsExporter exporter = new IcsExporter();
    testFile = File.createTempFile("blank", ".ical");
    String path = exporter.exportToIcs(calendar, testFile.getAbsolutePath());
    String content = Files.readString(Path.of(path));

    assertFalse(content.contains("DESCRIPTION:"));
  }

  @Test
  public void testExportToIcsUtcConversion() throws IOException {
    Calendar calendar = new CalendarImpl("TestCal", testZone);
    Event event = Event.newBuilder()
        .subject("TimeTest")
        .start(LocalDateTime.parse("2025-11-20T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-20T11:00").atZone(testZone))
        .build();
    calendar.addEvent(event);

    IcsExporter exporter = new IcsExporter();
    testFile = File.createTempFile("utc", ".ical");
    String path = exporter.exportToIcs(calendar, testFile.getAbsolutePath());
    String content = Files.readString(Path.of(path));

    assertTrue(content.contains("Z"));
    assertTrue(content.contains("20251120T150000Z"));
  }

  @Test
  public void testExportToIcsMultipleEvents() throws IOException {
    Calendar calendar = new CalendarImpl("TestCal", testZone);

    Event event1 = Event.newBuilder()
        .subject("Event 1")
        .start(LocalDateTime.parse("2025-11-20T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-20T11:00").atZone(testZone))
        .seriesId("uid-1")
        .build();
    Event event2 = Event.newBuilder()
        .subject("Event 2")
        .start(LocalDateTime.parse("2025-11-20T14:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-20T15:00").atZone(testZone))
        .seriesId("uid-2")
        .build();

    calendar.addEvent(event1);
    calendar.addEvent(event2);

    IcsExporter exporter = new IcsExporter();
    testFile = File.createTempFile("multi", ".ical");
    String path = exporter.exportToIcs(calendar, testFile.getAbsolutePath());
    String content = Files.readString(Path.of(path));

    int eventCount = content.split("BEGIN:VEVENT").length - 1;
    assertEquals(2, eventCount);
    assertTrue(content.contains("UID:uid-1"));
    assertTrue(content.contains("UID:uid-2"));
  }

  @Test
  public void testExportToIcsDifferentTimezone() throws IOException {
    ZoneId pstZone = ZoneId.of("America/Los_Angeles");
    Calendar calendar = new CalendarImpl("PSTCal", pstZone);

    Event event = Event.newBuilder()
        .subject("PST Event")
        .start(LocalDateTime.parse("2025-11-20T10:00").atZone(pstZone))
        .end(LocalDateTime.parse("2025-11-20T11:00").atZone(pstZone))
        .build();
    calendar.addEvent(event);

    IcsExporter exporter = new IcsExporter();
    testFile = File.createTempFile("pst", ".ical");
    String path = exporter.exportToIcs(calendar, testFile.getAbsolutePath());
    String content = Files.readString(Path.of(path));

    assertTrue(content.contains("TZID:America/Los_Angeles"));
    assertTrue(content.contains("20251120T180000Z"));
  }

  @Test
  public void testExportToIcsAbsolutePath() throws IOException {
    Calendar calendar = new CalendarImpl("TestCal", testZone);
    Event event = Event.newBuilder()
        .subject("Event")
        .start(LocalDateTime.parse("2025-11-20T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-20T11:00").atZone(testZone))
        .build();
    calendar.addEvent(event);

    IcsExporter exporter = new IcsExporter();
    testFile = File.createTempFile("path", ".ical");
    String path = exporter.exportToIcs(calendar, testFile.getAbsolutePath());

    assertTrue(new File(path).isAbsolute());
    assertTrue(new File(path).exists());
  }

  @Test
  public void testExportToIcsValidIcalFormat() throws IOException {
    Calendar calendar = new CalendarImpl("TestCal", testZone);
    Event event = Event.newBuilder()
        .subject("Valid Format")
        .start(LocalDateTime.parse("2025-11-20T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-20T11:00").atZone(testZone))
        .build();
    calendar.addEvent(event);

    IcsExporter exporter = new IcsExporter();
    testFile = File.createTempFile("valid", ".ical");
    String path = exporter.exportToIcs(calendar, testFile.getAbsolutePath());
    String content = Files.readString(Path.of(path));

    assertTrue(content.startsWith("BEGIN:VCALENDAR"));
    assertTrue(content.endsWith("END:VCALENDAR\n"));
    assertTrue(content.contains("VERSION:2.0"));
    assertTrue(content.contains("PRODID"));
    assertTrue(content.contains("BEGIN:VTIMEZONE"));
    assertTrue(content.contains("END:VTIMEZONE"));
  }

  @Test
  public void testExportToCsvNegativeDay() throws IOException {
    CalendarExporter exporter = new CalendarExporter();
    testFile = File.createTempFile("edge", ".csv");

    Event event = Event.newBuilder()
        .subject("December Event")
        .start(LocalDateTime.parse("2025-12-31T23:00").atZone(testZone))
        .end(LocalDateTime.parse("2026-01-01T00:30").atZone(testZone))
        .build();

    String path = exporter.exportToCsv(List.of(event), testFile.getAbsolutePath());
    String content = Files.readString(Path.of(path));

    assertTrue(content.contains("12/31/2025"));
    assertTrue(content.contains("01/01/2026"));
  }

  @Test
  public void testCopyEventWithQuotedSubject() throws IOException {
    appModel.createCalendar("Source", testZone);
    appModel.createCalendar("Target", testZone);

    String input = "use calendar --name Source\n"
        + "create event \"My Special Event\" from 2025-11-20T10:00 to 2025-11-20T11:00\n"
        + "copy event \"My Special Event\" on 2025-11-20T10:00 "
        +
        "--target Target to 2025-12-20T10:00\n"
        + "exit\n";
    StringReader reader = new StringReader(input);
    StringBuffer output = new StringBuffer();
    TextualView view = new TextualView(output);
    CalendarController controller = new CalendarControllerImpl(appModel, reader, view);
    controller.run();

    assertTrue(output.toString().contains("Event copied successfully"));
  }

  @Test
  public void testEditCalendarWithQuotedName() throws IOException {
    String input = "create calendar --name \"My Calendar\" --timezone America/New_York\n"
        + "edit calendar --name \"My Calendar\" --property timezone Europe/London\n"
        + "use calendar --name \"My Calendar\"\n"
        + "exit\n";
    StringReader reader = new StringReader(input);
    StringBuffer output = new StringBuffer();
    TextualView view = new TextualView(output);
    CalendarController controller = new CalendarControllerImpl(appModel, reader, view);
    controller.run();

    assertTrue(output.toString().contains("Calendar timezone updated"));
  }
}