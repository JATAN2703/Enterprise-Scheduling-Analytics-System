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
import calendar.model.EventStatus;
import calendar.view.TextualView;
import java.io.IOException;
import java.io.StringReader;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * Additional tests class.
 */
public class AdditionalCoverageTest {

  private CalendarApplication appModel;
  private Calendar calendar;
  private ZoneId testZone;

  /**
   * before test.
   */
  @Before
  public void setUp() {
    appModel = new CalendarApplicationImpl();
    testZone = ZoneId.of("America/New_York");
    appModel.createCalendar("TestCal", testZone);
    calendar = appModel.getCalendar("TestCal");
  }

  private ZonedDateTime zdt(String s) {
    return LocalDateTime.parse(s).atZone(testZone);
  }

  /**
   * Helper to run a script.
   *
   * @param input the input script to run
   * @return the output from running the script
   * @throws IOException if an I/O error occurs
   */
  private String runScript(String input) throws IOException {
    StringReader reader = new StringReader(input);
    StringBuffer output = new StringBuffer();
    TextualView view = new TextualView(output);
    CalendarController controller = new CalendarControllerImpl(appModel, reader, view);
    controller.run();
    return output.toString();
  }

  @Test
  public void testGetEventsOnEmptyCalendar() {
    List<Event> events = calendar.getEventsOn(LocalDate.parse("2025-10-30"));
    assertEquals(0, events.size());
  }

  @Test
  public void testGetEventsInRangeEmptyCalendar() {
    List<Event> events = calendar.getEventsInRange(
        zdt("2025-10-30T10:00"),
        zdt("2025-10-30T11:00"));
    assertEquals(0, events.size());
  }

  @Test
  public void testFindEventsBySeriesNullId() {
    List<Event> events = calendar.findEventsBySeries(null);
    assertEquals(0, events.size());
  }

  @Test
  public void testFindEventsBySeriesNoMatch() {
    Event event = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    calendar.addEvent(event);

    List<Event> events = calendar.findEventsBySeries("nonexistent-id");
    assertEquals(0, events.size());
  }

  @Test
  public void testIsBusyEmptyCalendar() {
    assertFalse(calendar.isBusy(zdt("2025-10-30T10:00")));
  }

  @Test
  public void testGetEventsInRangeOverlappingStart() {
    Event event = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T09:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    calendar.addEvent(event);

    List<Event> events = calendar.getEventsInRange(
        zdt("2025-10-30T10:00"),
        zdt("2025-10-30T12:00"));
    assertEquals(1, events.size());
  }

  @Test
  public void testGetEventsInRangeOverlappingEnd() {
    Event event = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T12:00"))
        .build();
    calendar.addEvent(event);

    List<Event> events = calendar.getEventsInRange(
        zdt("2025-10-30T09:00"),
        zdt("2025-10-30T11:00"));
    assertEquals(1, events.size());
  }

  @Test
  public void testGetEventsInRangeEventContainsRange() {
    Event event = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T09:00"))
        .end(zdt("2025-10-30T13:00"))
        .build();
    calendar.addEvent(event);

    List<Event> events = calendar.getEventsInRange(
        zdt("2025-10-30T10:00"),
        zdt("2025-10-30T12:00"));
    assertEquals(1, events.size());
  }

  @Test
  public void testPrintEventsOnNoEvents() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "print events on 2099-12-31\nexit\n";
    String output = runScript(input);
    assertTrue(output.contains("No events scheduled"));
  }

  @Test
  public void testPrintEventsInRangeNoEvents() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "print events from 2099-12-31T10:00 to 2099-12-31T11:00\nexit\n";
    String output = runScript(input);
    assertTrue(output.contains("No events found in this range."));
  }

  @Test
  public void testEditEventNotFound() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "edit event subject NonExistent from 2025-10-30T10:00 with New\nexit\n";
    String output = runScript(input);
    assertTrue(output.contains("Event not found"));
  }

  @Test
  public void testCreateAllDayEventSeries() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "create event \"All Day Series\" on 2025-11-01 repeats M for 2 times\nexit\n";
    String output = runScript(input);
    assertTrue(output.contains("Event series created successfully"));
    assertEquals(2, calendar.getAllEvents().size());
  }

  @Test
  public void testCreateAllDayEventSeriesUntil() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "create event \"All Day Until\" on 2025-11-01 repeats F "
        + "until 2025-11-15\nexit\n";
    String output = runScript(input);
    assertTrue(output.contains("Event series created successfully"));
    assertEquals(2, calendar.getAllEvents().size()); // Nov 7, Nov 14
  }

  @Test
  public void testPrintEventWithoutLocation() throws IOException {
    Event event = Event.newBuilder()
        .subject("No Location")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    calendar.addEvent(event);

    String input = "use calendar --name TestCal\n"
        + "print events on 2025-10-30\nexit\n";
    String output = runScript(input);
    assertTrue(output.contains("No Location"));
    assertFalse(output.contains(" at null"));
  }

  @Test
  public void testPrintEventInRangeWithoutLocation() throws IOException {
    Event event = Event.newBuilder()
        .subject("No Location Range")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    calendar.addEvent(event);

    String input = "use calendar --name TestCal\n"
        + "print events from 2025-10-30T09:00 to 2025-10-30T12:00\nexit\n";
    String output = runScript(input);
    assertTrue(output.contains("No Location Range"));
  }

  @Test
  public void testMultipleCommandsInSequence() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "create event First from 2025-10-30T10:00 to 2025-10-30T11:00\n"
        + "create event Second from 2025-10-30T12:00 to 2025-10-30T13:00\n"
        + "print events on 2025-10-30\n"
        + "exit\n";
    String output = runScript(input);
    assertTrue(output.contains("First"));
    assertTrue(output.contains("Second"));
  }

  @Test
  public void testEventEqualsWithNull() {
    Event event = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    assertNotEquals(null, event);
  }

  @Test
  public void testEventEqualsWithDifferentClass() {
    Event event = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    assertNotEquals("Not an event", event);
  }

  @Test
  public void testEventEqualsSameObject() {
    Event event = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    assertEquals(event, event);
  }

  @Test
  public void testEventNotEqualsDifferentStart() {
    Event event1 = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    Event event2 = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T09:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    assertNotEquals(event1, event2);
  }

  @Test
  public void testEventNotEqualsDifferentEnd() {
    Event event1 = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    Event event2 = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T12:00"))
        .build();
    assertNotEquals(event1, event2);
  }

  @Test
  public void testExportCalendarWithMultipleEvents() throws IOException {
    calendar.addEvent(Event.newBuilder()
        .subject("Event 1")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00")).build());
    calendar.addEvent(Event.newBuilder()
        .subject("Event 2")
        .start(zdt("2025-10-31T14:00"))
        .end(zdt("2025-10-31T15:00")).build());

    String input = "use calendar --name TestCal\n"
        + "export cal test_multiple.csv\nexit\n";
    String output = runScript(input);
    assertTrue(output.contains("Successfully exported 2 events"));
  }

  @Test
  public void testCreateSeriesEmptyWeekdays() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "create event Test from 2025-10-30T10:00 to 2025-10-30T11:00 "
        + "repeats  for 2 times\nexit\n";
    String output = runScript(input);
    assertTrue(output.contains("Error"));
  }

  @Test
  public void testEventIsOnDateExactlyAtStartBoundary() {
    Event event = Event.newBuilder()
        .subject("Boundary Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    assertTrue(event.isOnDate(LocalDate.parse("2025-10-30")));
    assertFalse(event.isOnDate(LocalDate.parse("2025-10-29")));
  }

  @Test
  public void testEventIsOnDateExactlyAtEndBoundary() {
    Event event = Event.newBuilder()
        .subject("End Boundary")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-31T23:59"))
        .build();
    assertTrue(event.isOnDate(LocalDate.parse("2025-10-31")));
    assertFalse(event.isOnDate(LocalDate.parse("2025-11-01")));
  }

  @Test
  public void testGetEventsInRangeExactBoundaries() {
    Event event = Event.newBuilder()
        .subject("Exact Boundary")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    calendar.addEvent(event);

    assertEquals(1, calendar.getEventsInRange(
        zdt("2025-10-30T10:00"),
        zdt("2025-10-30T11:00")).size());

    assertEquals(1, calendar.getEventsInRange(
        zdt("2025-10-30T09:59"),
        zdt("2025-10-30T11:00")).size());

    assertEquals(1, calendar.getEventsInRange(
        zdt("2025-10-30T11:00"),
        zdt("2025-10-30T12:00")).size());
  }

  @Test
  public void testCreateEventActuallyAddsToModel() throws IOException {
    assertEquals(0, calendar.getAllEvents().size());
    String input = "use calendar --name TestCal\n"
        + "create event TestAdd from 2025-10-30T10:00 to 2025-10-30T11:00\nexit\n";
    runScript(input);
    assertEquals(1, calendar.getAllEvents().size());
    assertEquals("TestAdd", calendar.getAllEvents().get(0).getSubject());
  }

  @Test
  public void testEditEventActuallyModifiesModel() throws IOException {
    Event original = Event.newBuilder()
        .subject("Original")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    calendar.addEvent(original);

    String input = "use calendar --name TestCal\n"
        + "edit event subject Original from 2025-10-30T10:00 with Modified\nexit\n";
    runScript(input);

    assertEquals(1, calendar.getAllEvents().size());
    assertEquals("Modified", calendar.getAllEvents().get(0).getSubject());
  }

  @Test
  public void testEditStartTimeCreatesNewSeriesId() throws IOException {
    Event original = Event.newBuilder()
        .subject("TimeChange")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .seriesId("original-series")
        .build();
    calendar.addEvent(original);
    String originalSeriesId = original.getSeriesId();

    String input = "use calendar --name TestCal\n"
        + "edit event start TimeChange from 2025-10-30T10:00 with "
        + "2025-10-30T09:00\nexit\n";
    runScript(input);

    Event updated = calendar.getAllEvents().get(0);
    assertTrue(updated.getSeriesId() == null || !updated.getSeriesId().equals(originalSeriesId));
  }

  @Test
  public void testPrintEventsOnReturnsEmptyListGracefully() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "print events on 2099-01-01\nexit\n";
    String output = runScript(input);
    assertTrue(output.contains("No events scheduled"));
  }

  @Test
  public void testGetAllEventsEmptyCalendar() {
    assertEquals(0, calendar.getAllEvents().size());
    assertNotNull(calendar.getAllEvents());
  }

  @Test
  public void testFindEventsBySeriesReturnsEmptyList() {
    Event event = Event.newBuilder()
        .subject("Solo")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .seriesId("series-1")
        .build();
    calendar.addEvent(event);

    assertEquals(0, calendar.findEventsBySeries("different-series").size());
  }

  @Test
  public void testIsBusyReturnsFalseForGap() {
    Event morning = Event.newBuilder()
        .subject("Morning")
        .start(zdt("2025-10-30T09:00"))
        .end(zdt("2025-10-30T10:00"))
        .build();
    Event afternoon = Event.newBuilder()
        .subject("Afternoon")
        .start(zdt("2025-10-30T14:00"))
        .end(zdt("2025-10-30T15:00"))
        .build();
    calendar.addEvent(morning);
    calendar.addEvent(afternoon);

    assertFalse(calendar.isBusy(zdt("2025-10-30T12:00")));
    assertTrue(calendar.isBusy(zdt("2025-10-30T09:30")));
    assertTrue(calendar.isBusy(zdt("2025-10-30T14:30")));
  }

  @Test
  public void testEditStatusCaseInsensitive() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "create event Test from 2025-10-30T10:00 to 2025-10-30T11:00\n"
        + "edit event status Test from 2025-10-30T10:00 with PRIVATE\n"
        + "exit\n";
    runScript(input);
    Event event = calendar.getAllEvents().get(0);
    assertEquals(EventStatus.PRIVATE, event.getStatus());
  }

  @Test
  public void testCalendarSizeIncreasesWithAddEvent() {
    assertEquals(0, calendar.getAllEvents().size());
    Event event1 = Event.newBuilder()
        .subject("First")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    calendar.addEvent(event1);
    assertEquals(1, calendar.getAllEvents().size());

    Event event2 = Event.newBuilder()
        .subject("Second")
        .start(zdt("2025-10-30T12:00"))
        .end(zdt("2025-10-30T13:00"))
        .build();
    calendar.addEvent(event2);
    assertEquals(2, calendar.getAllEvents().size());
  }

  @Test
  public void testEventSeriesCreatesCorrectNumberOfOccurrences() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "create event CountTest from 2025-11-03T10:00 to 2025-11-03T11:00 "
        + "repeats M for 3 times\nexit\n";
    String output = runScript(input);
    assertEquals(3, calendar.getAllEvents().size());
    assertTrue(output.contains("3 events"));
  }

  @Test
  public void testEventSeriesUntilDateCreatesCorrectCount() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "create event UntilTest from 2025-11-03T10:00 to 2025-11-03T11:00 "
        + "repeats M until 2025-11-17\nexit\n";
    String output = runScript(input);
    int eventCount = calendar.getAllEvents().size();
    assertEquals(3, eventCount);
    assertTrue(output.contains("3 events"));
  }

  @Test
  public void testViewDisplayLineAppendsBothParts() throws IOException {
    StringBuffer output = new StringBuffer();
    TextualView view = new TextualView(output);
    view.displayLine("Test message");
    String result = output.toString();
    assertTrue(result.contains("Test message"));
    assertTrue(result.endsWith("\n"));
    assertEquals("Test message\n", result);
  }

  @Test
  public void testEventStatusDefaultsToPublic() {
    Event event = Event.newBuilder()
        .subject("Default Status")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    assertEquals(EventStatus.PUBLIC, event.getStatus());
    assertNotEquals(EventStatus.PRIVATE, event.getStatus());
  }

  @Test
  public void testEventWithExplicitPrivateStatus() {
    Event event = Event.newBuilder()
        .subject("Private Event")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .status(EventStatus.PRIVATE)
        .build();
    assertEquals(EventStatus.PRIVATE, event.getStatus());
    assertNotEquals(EventStatus.PUBLIC, event.getStatus());
  }

  @Test
  public void testExportFileNameValidation() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "export cal test.csv\nexit\n";
    String output = runScript(input);
    assertTrue(output.contains("exported")
        || output.contains("Exporting"));
  }

  @Test
  public void testMultipleEventsOnSameDay() {
    Event morning = Event.newBuilder()
        .subject("Morning Meeting")
        .start(zdt("2025-10-30T09:00"))
        .end(zdt("2025-10-30T10:00"))
        .build();
    Event afternoon = Event.newBuilder()
        .subject("Afternoon Meeting")
        .start(zdt("2025-10-30T14:00"))
        .end(zdt("2025-10-30T15:00"))
        .build();
    calendar.addEvent(morning);
    calendar.addEvent(afternoon);
    assertEquals(2, calendar.getEventsOn(LocalDate.parse("2025-10-30")).size());
  }
}