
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
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.junit.Before;
import org.junit.Test;

/**
 * Comprehensive tests for all  copy commands.
 */
public class A5CoverageGapFixesTest {

  private CalendarApplication appModel;
  private ZoneId estZone;
  private ZoneId pstZone;

  private ZonedDateTime zdt(String s, ZoneId zone) {
    return LocalDateTime.parse(s).atZone(zone);
  }

  /**
   * Runs a script with the given input and returns the output.
   *
   * @param input the input script to run
   * @return the output from running the script
   * @throws IOException if an I/O error occurs
   */
  private String runScript(String input) throws IOException {
    final StringReader reader = new StringReader(input);
    final StringBuffer outputBuffer = new StringBuffer();
    TextualView view = new TextualView(outputBuffer);
    CalendarController controller = new CalendarControllerImpl(appModel, reader, view);
    controller.run();
    return outputBuffer.toString();
  }

  /**
   * before test.
   */
  @Before
  public void setUp() {
    this.appModel = new CalendarApplicationImpl();
    this.estZone = ZoneId.of("America/New_York");
    this.pstZone = ZoneId.of("America/Los_Angeles");

    appModel.createCalendar("Cal", estZone);
    appModel.createCalendar("PST_Cal", pstZone);
  }

  @Test
  public void testEditSeriesSingleEventNotInSeries() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");

    Event event = Event.newBuilder()
        .subject("SingleEvent")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .build();
    cal.addEvent(event);

    String input = "use calendar --name Cal\n"
        + "edit series subject \"SingleEvent\" from 2025-11-10T10:00 with \"Modified\"\n"
        + "exit\n";
    String output = runScript(input);

    Event updated = cal.getAllEvents().get(0);
    assertEquals("Modified", updated.getSubject());
    assertTrue(output.contains("Updated all 1 events"));
  }

  @Test
  public void testEditSeriesStartTimeChangesSeriesId() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");

    String originalSeriesId = "series-1";
    Event event1 = Event.newBuilder()
        .subject("Event")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .seriesId(originalSeriesId)
        .build();
    Event event2 = Event.newBuilder()
        .subject("Event")
        .start(zdt("2025-11-17T10:00", estZone))
        .end(zdt("2025-11-17T11:00", estZone))
        .seriesId(originalSeriesId)
        .build();
    cal.addEvent(event1);
    cal.addEvent(event2);

    String input = "use calendar --name Cal\n"
        + "edit series start \"Event\" from 2025-11-10T10:00 with 2025-11-10T09:00\n"
        + "exit\n";
    runScript(input);

    String newSeriesId = cal.getAllEvents().get(0).getSeriesId();
    assertNotEquals(originalSeriesId, newSeriesId);
    assertEquals(newSeriesId, cal.getAllEvents().get(1).getSeriesId());
  }

  @Test
  public void testEditSeriesModifyDescription() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");

    String seriesId = "desc-series";
    Event event1 = Event.newBuilder()
        .subject("Event")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .description("Old")
        .seriesId(seriesId)
        .build();
    Event event2 = Event.newBuilder()
        .subject("Event")
        .start(zdt("2025-11-17T10:00", estZone))
        .end(zdt("2025-11-17T11:00", estZone))
        .description("Old")
        .seriesId(seriesId)
        .build();
    cal.addEvent(event1);
    cal.addEvent(event2);

    String input = "use calendar --name Cal\n"
        + "edit series description \"Event\" from 2025-11-10T10:00 with \"New\"\n"
        + "exit\n";
    runScript(input);

    assertEquals(seriesId, cal.getAllEvents().get(0).getSeriesId());
    assertEquals(seriesId, cal.getAllEvents().get(1).getSeriesId());
    assertEquals("New", cal.getAllEvents().get(0).getDescription());
    assertEquals("New", cal.getAllEvents().get(1).getDescription());
  }



  @Test
  public void testCreateAllDayEventStartsAt8Am() throws IOException {
    String input = "use calendar --name Cal\n"
        + "create event \"AllDay\" on 2025-11-10\n"
        + "exit\n";
    runScript(input);

    Calendar cal = appModel.getCalendar("Cal");
    Event event = cal.getAllEvents().get(0);
    assertTrue(event.getStart().isEqual(zdt("2025-11-10T08:00", estZone)));
    assertTrue(event.getEnd().isEqual(zdt("2025-11-10T17:00", estZone)));
  }

  @Test
  public void testCreateTimedEventWithDifferentTimezone() throws IOException {
    String input = "use calendar --name PST_Cal\n"
        + "create event \"TimedEvent\" from 2025-11-10T14:30 to 2025-11-10T15:45\n"
        + "exit\n";
    runScript(input);

    Calendar cal = appModel.getCalendar("PST_Cal");
    Event event = cal.getAllEvents().get(0);
    ZonedDateTime expectedStart = LocalDateTime.parse("2025-11-10T14:30").atZone(pstZone);
    assertTrue(event.getStart().isEqual(expectedStart));
  }

  @Test
  public void testExportCalendarWithMultipleEventsCsv() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    for (int i = 1; i <= 3; i++) {
      cal.addEvent(Event.newBuilder()
          .subject("Event" + i)
          .start(zdt("2025-11-1" + i + "T10:00", estZone))
          .end(zdt("2025-11-1" + i + "T11:00", estZone))
          .build());
    }

    String input = "use calendar --name Cal\n"
        + "export cal test_export.csv\n"
        + "exit\n";
    String output = runScript(input);
    assertTrue(output.contains("Successfully exported 3 events"));
  }

  @Test
  public void testExportCalendarWithMultipleEventsIcal() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    for (int i = 1; i <= 2; i++) {
      cal.addEvent(Event.newBuilder()
          .subject("Event" + i)
          .start(zdt("2025-11-1" + i + "T10:00", estZone))
          .end(zdt("2025-11-1" + i + "T11:00", estZone))
          .build());
    }

    String input = "use calendar --name Cal\n"
        + "export cal test_export.ical\n"
        + "exit\n";
    String output = runScript(input);
    assertTrue(output.contains("Successfully exported 2 events"));
  }

  @Test
  public void testPrintEventsInRangeWithMultipleEvents() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    cal.addEvent(Event.newBuilder()
        .subject("Early")
        .start(zdt("2025-11-10T09:00", estZone))
        .end(zdt("2025-11-10T10:00", estZone))
        .location("Office")
        .build());
    cal.addEvent(Event.newBuilder()
        .subject("Middle")
        .start(zdt("2025-11-10T12:00", estZone))
        .end(zdt("2025-11-10T13:00", estZone))
        .location(null)
        .build());
    cal.addEvent(Event.newBuilder()
        .subject("Late")
        .start(zdt("2025-11-10T16:00", estZone))
        .end(zdt("2025-11-10T17:00", estZone))
        .build());

    String input = "use calendar --name Cal\n"
        + "print events from 2025-11-10T09:00 to 2025-11-10T17:00\n"
        + "exit\n";
    String result = runScript(input);

    assertTrue(result.contains("Early"));
    assertTrue(result.contains("Middle"));
    assertTrue(result.contains("Late"));
    assertTrue(result.contains("Office"));
  }

  @Test
  public void testAbstractEditCommandCreateModifiedEventPreservesMetadata() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    Event original = Event.newBuilder()
        .subject("Original")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .description("Desc")
        .location("Loc")
        .status(EventStatus.PRIVATE)
        .build();
    cal.addEvent(original);

    String input = "use calendar --name Cal\n"
        + "edit event subject \"Original\" from 2025-11-10T10:00 with \"Modified\"\n"
        + "exit\n";
    runScript(input);

    Event modified = cal.getAllEvents().get(0);
    assertEquals("Modified", modified.getSubject());
    assertEquals("Desc", modified.getDescription());
    assertEquals("Loc", modified.getLocation());
    assertEquals(EventStatus.PRIVATE, modified.getStatus());
  }

  @Test
  public void testPrintEventsOnWithoutLocation() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    Event event = Event.newBuilder()
        .subject("NoLocation")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .location(null)
        .build();
    cal.addEvent(event);

    String input = "use calendar --name Cal\n"
        + "print events on 2025-11-10\n"
        + "exit\n";
    String result = runScript(input);

    assertTrue(result.contains("NoLocation"));
    assertFalse(result.contains(" at null"));
  }

  @Test
  public void testEditEventLocationProperty() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    Event event = Event.newBuilder()
        .subject("LocationTest")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .location("OldLocation")
        .build();
    cal.addEvent(event);

    String input = "use calendar --name Cal\n"
        + "edit event location \"LocationTest\" from 2025-11-10T10:00 with \"NewLocation\"\n"
        + "exit\n";
    runScript(input);

    Event updated = cal.getAllEvents().get(0);
    assertEquals("NewLocation", updated.getLocation());
  }

  @Test
  public void testEditEventEndTime() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    Event event = Event.newBuilder()
        .subject("EndTest")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .build();
    cal.addEvent(event);

    String input = "use calendar --name Cal\n"
        + "edit event end \"EndTest\" from 2025-11-10T10:00 with 2025-11-10T12:00\n"
        + "exit\n";
    runScript(input);

    Event updated = cal.getAllEvents().get(0);
    assertTrue(updated.getStart().isEqual(zdt("2025-11-10T10:00", estZone)));
    assertTrue(updated.getEnd().isEqual(zdt("2025-11-10T12:00", estZone)));
  }

  @Test
  public void testShowStatusBusy() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    Event event = Event.newBuilder()
        .subject("BusyEvent")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .build();
    cal.addEvent(event);

    String input = "use calendar --name Cal\n"
        + "show status on 2025-11-10T10:30\n"
        + "exit\n";
    String output = runScript(input);
    assertTrue(output.contains("busy"));
  }

  @Test
  public void testShowStatusAvailable() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    Event event = Event.newBuilder()
        .subject("BusyEvent")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .build();
    cal.addEvent(event);

    String input = "use calendar --name Cal\n"
        + "show status on 2025-11-10T14:30\n"
        + "exit\n";
    String output = runScript(input);
    assertTrue(output.contains("available"));
  }

  @Test
  public void testEditEventStatusToPrivate() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    Event event = Event.newBuilder()
        .subject("StatusTest")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .status(EventStatus.PUBLIC)
        .build();
    cal.addEvent(event);

    String input = "use calendar --name Cal\n"
        + "edit event status \"StatusTest\" from 2025-11-10T10:00 with private\n"
        + "exit\n";
    runScript(input);

    Event updated = cal.getAllEvents().get(0);
    assertEquals(EventStatus.PRIVATE, updated.getStatus());
  }

  @Test
  public void testPrintEventsOnWithMultipleEvents() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    cal.addEvent(Event.newBuilder()
        .subject("Morning")
        .start(zdt("2025-11-10T09:00", estZone))
        .end(zdt("2025-11-10T10:00", estZone))
        .build());
    cal.addEvent(Event.newBuilder()
        .subject("Afternoon")
        .start(zdt("2025-11-10T14:00", estZone))
        .end(zdt("2025-11-10T15:00", estZone))
        .build());

    String input = "use calendar --name Cal\n"
        + "print events on 2025-11-10\n"
        + "exit\n";
    String result = runScript(input);
    assertTrue(result.contains("Morning"));
    assertTrue(result.contains("Afternoon"));
  }

  @Test
  public void testParseCreateCommandTimedEventWithFromTo() throws IOException {
    String input = "use calendar --name Cal\n"
        + "create event \"TimedEvent\" from 2025-11-10T10:00 to 2025-11-10T11:00\n"
        + "exit\n";
    String output = runScript(input);

    Calendar cal = appModel.getCalendar("Cal");
    assertEquals(1, cal.getAllEvents().size());
    assertEquals("TimedEvent", cal.getAllEvents().get(0).getSubject());
    assertTrue(output.contains("Event created successfully"));
  }

  @Test
  public void testParseCreateCommandAllDayEventWithOn() throws IOException {
    String input = "use calendar --name Cal\n"
        + "create event \"AllDayEvent\" on 2025-11-10\n"
        + "exit\n";
    String output = runScript(input);

    Calendar cal = appModel.getCalendar("Cal");
    assertEquals(1, cal.getAllEvents().size());
    assertTrue(output.contains("Event created successfully"));
  }

  @Test
  public void testParseRecurrenceWithForKeyword() throws IOException {
    String input = "use calendar --name Cal\n"
        + "create event \"Series\" from 2025-11-03T10:00 to 2025-11-03T11:00 "
        +
        "repeats M for 3 times\n"
        + "exit\n";
    String output = runScript(input);

    Calendar cal = appModel.getCalendar("Cal");
    assertEquals(3, cal.getAllEvents().size());
    assertTrue(output.contains("3 events"));
  }

  @Test
  public void testParseRecurrenceWithUntilKeyword() throws IOException {
    String input = "use calendar --name Cal\n"
        + "create event \"Series\" from 2025-11-03T10:00 to 2025-11-03T11:00 "
        +
        "repeats M until 2025-11-24\n"
        + "exit\n";
    String output = runScript(input);

    Calendar cal = appModel.getCalendar("Cal");
    assertTrue(cal.getAllEvents().size() >= 3);
    assertTrue(output.contains("events"));
  }

  @Test
  public void testParseEditCommandEditEventBySubject() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    cal.addEvent(Event.newBuilder()
        .subject("Original")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .build());

    String input = "use calendar --name Cal\n"
        + "edit event subject \"Original\" from 2025-11-10T10:00 with \"Modified\"\n"
        + "exit\n";
    String output = runScript(input);

    assertEquals("Modified", cal.getAllEvents().get(0).getSubject());
    assertTrue(output.contains("updated successfully"));
  }

  @Test
  public void testParseEditCommandEditEventsBySeries() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    String seriesId = "series-1";
    cal.addEvent(Event.newBuilder()
        .subject("Event")
        .start(zdt("2025-11-03T10:00", estZone))
        .end(zdt("2025-11-03T11:00", estZone))
        .seriesId(seriesId).build());
    cal.addEvent(Event.newBuilder()
        .subject("Event")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .seriesId(seriesId).build());

    String input = "use calendar --name Cal\n"
        + "edit events subject \"Event\" from 2025-11-03T10:00 with \"Updated\"\n"
        + "exit\n";
    String output = runScript(input);
    assertTrue(output.contains("Updated"));
  }

  @Test
  public void testParseEditCommandEditSeriesByCommand() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    String seriesId = "series-2";
    cal.addEvent(Event.newBuilder()
        .subject("Event")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .seriesId(seriesId).build());

    String input = "use calendar --name Cal\n"
        + "edit series subject \"Event\" from 2025-11-10T10:00 with \"SeriesUpdated\"\n"
        + "exit\n";
    runScript(input);
    assertEquals("SeriesUpdated", cal.getAllEvents().get(0).getSubject());
  }

  @Test
  public void testParseNewPropertyValueSubject() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    cal.addEvent(Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .build());

    String input = "use calendar --name Cal\n"
        + "edit event subject \"Test\" from 2025-11-10T10:00 with \"NewSubject\"\n"
        + "exit\n";
    runScript(input);
    assertEquals("NewSubject", cal.getAllEvents().get(0).getSubject());
  }

  @Test
  public void testParseNewPropertyValueDescription() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    cal.addEvent(Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .description("Old")
        .build());

    String input = "use calendar --name Cal\n"
        + "edit event description \"Test\" from 2025-11-10T10:00 with \"NewDesc\"\n"
        + "exit\n";
    runScript(input);
    assertEquals("NewDesc", cal.getAllEvents().get(0).getDescription());
  }

  @Test
  public void testParseNewPropertyValueLocation() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    cal.addEvent(Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .location("OldLocation")
        .build());

    String input = "use calendar --name Cal\n"
        + "edit event location \"Test\" from 2025-11-10T10:00 with \"NewLocation\"\n"
        + "exit\n";
    runScript(input);
    assertEquals("NewLocation", cal.getAllEvents().get(0).getLocation());
  }

  @Test
  public void testParseNewPropertyValueStart() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    cal.addEvent(Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .build());

    String input = "use calendar --name Cal\n"
        + "edit event start \"Test\" from 2025-11-10T10:00 with 2025-11-10T09:00\n"
        + "exit\n";
    runScript(input);
    assertTrue(cal.getAllEvents().get(0).getStart().isEqual(zdt("2025-11-10T09:00", estZone)));
  }

  @Test
  public void testParseNewPropertyValueEnd() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    cal.addEvent(Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .build());

    String input = "use calendar --name Cal\n"
        + "edit event end \"Test\" from 2025-11-10T10:00 with 2025-11-10T12:00\n"
        + "exit\n";
    runScript(input);
    assertTrue(cal.getAllEvents().get(0).getEnd().isEqual(zdt("2025-11-10T12:00", estZone)));
  }

  @Test
  public void testParseNewPropertyValueStatusPublic() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    cal.addEvent(Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .status(EventStatus.PRIVATE)
        .build());

    String input = "use calendar --name Cal\n"
        + "edit event status \"Test\" from 2025-11-10T10:00 with public\n"
        + "exit\n";
    runScript(input);
    assertEquals(EventStatus.PUBLIC, cal.getAllEvents().get(0).getStatus());
  }

  @Test
  public void testParseNewPropertyValueStatusPrivate() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    cal.addEvent(Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .status(EventStatus.PUBLIC)
        .build());

    String input = "use calendar --name Cal\n"
        + "edit event status \"Test\" from 2025-11-10T10:00 with private\n"
        + "exit\n";
    runScript(input);
    assertEquals(EventStatus.PRIVATE, cal.getAllEvents().get(0).getStatus());
  }

  @Test
  public void testParsePrintCommandEventsOn() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    cal.addEvent(Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .build());

    String input = "use calendar --name Cal\n"
        + "print events on 2025-11-10\n"
        + "exit\n";
    String output = runScript(input);
    assertTrue(output.contains("Test"));
  }

  @Test
  public void testParsePrintCommandEventsFrom() throws IOException {
    Calendar cal = appModel.getCalendar("Cal");
    cal.addEvent(Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .build());

    String input = "use calendar --name Cal\n"
        + "print events from 2025-11-10T09:00 to 2025-11-10T12:00\n"
        + "exit\n";
    String output = runScript(input);
    assertTrue(output.contains("Test"));
  }

  @Test
  public void testParseShowCommand() throws IOException {
    String input = "use calendar --name Cal\n"
        + "show status on 2025-11-10T10:00\n"
        + "exit\n";
    String output = runScript(input);
    assertTrue(output.contains("available"));
  }

  @Test
  public void testParseExportCommandCsv() throws IOException {
    String input = "use calendar --name Cal\n"
        + "export cal test_export.csv\n"
        + "exit\n";
    String output = runScript(input);
    assertTrue(output.contains("exported"));
  }

  @Test
  public void testParseExportCommandIcal() throws IOException {
    String input = "use calendar --name Cal\n"
        + "export cal test_export.ical\n"
        + "exit\n";
    String output = runScript(input);
    assertTrue(output.contains("exported"));
  }

  @Test
  public void testParseCreateCalendarCommand() throws IOException {
    String input = "create calendar --name \"TestCal2\" --timezone America/New_York\n"
        + "exit\n";
    String output = runScript(input);
    assertNotNull(appModel.getCalendar("TestCal2"));
    assertTrue(output.contains("created"));
  }

  @Test
  public void testParseUseCalendarCommand() throws IOException {
    String input = "use calendar --name Cal\n"
        + "exit\n";
    String output = runScript(input);
    assertTrue(output.contains("Now using calendar: Cal"));
  }

  @Test
  public void testParseEditCalendarCommandName() throws IOException {
    String input = "edit calendar --name Cal --property name \"NewName\"\n"
        + "exit\n";
    String output = runScript(input);
    assertNotNull(appModel.getCalendar("NewName"));
    assertTrue(output.contains("updated"));
  }

  @Test
  public void testParseEditCalendarCommandTimezone() throws IOException {
    String input = "edit calendar --name Cal --property timezone Europe/London\n"
        + "exit\n";
    runScript(input);
    assertEquals(ZoneId.of("Europe/London"), appModel.getCalendar("Cal").getZoneId());
  }

  @Test
  public void testParseCopyEventCommand() throws IOException {
    appModel.createCalendar("Target", estZone);
    Calendar sourceCal = appModel.getCalendar("Cal");
    sourceCal.addEvent(Event.newBuilder()
        .subject("ToCopy")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .build());

    String input = "use calendar --name Cal\n"
        + "copy event \"ToCopy\" on 2025-11-10T10:00 --target Target to 2025-12-10T10:00\n"
        + "exit\n";
    runScript(input);
    Calendar targetCal = appModel.getCalendar("Target");
    assertEquals(1, targetCal.getAllEvents().size());
  }

  @Test
  public void testParseCopyEventsCommandOn() throws IOException {
    appModel.createCalendar("Target", estZone);
    Calendar sourceCal = appModel.getCalendar("Cal");
    sourceCal.addEvent(Event.newBuilder()
        .subject("ToCopy")
        .start(zdt("2025-11-10T10:00", estZone))
        .end(zdt("2025-11-10T11:00", estZone))
        .build());

    String input = "use calendar --name Cal\n"
        + "copy events on 2025-11-10 --target Target to 2025-12-10\n"
        + "exit\n";
    runScript(input);
    Calendar targetCal = appModel.getCalendar("Target");
    assertEquals(1, targetCal.getAllEvents().size());
  }

  @Test
  public void testParseCreateAllDayEventOnBranch() throws IOException {
    String input = "use calendar --name Cal\n"
        + "create event \"AllDay\" on 2025-11-15 repeats MW for 2 times\n"
        + "exit\n";
    String output = runScript(input);
    Calendar cal = appModel.getCalendar("Cal");
    assertFalse(cal.getAllEvents().isEmpty());
    assertTrue(output.contains("Event series created successfully"));
  }

  @Test
  public void testParsePrintCommandNoEventsInRange() throws IOException {
    String input = "use calendar --name Cal\n"
        + "print events from 2099-01-01T10:00 to 2099-01-01T11:00\n"
        + "exit\n";
    String output = runScript(input);
    assertTrue(output.contains("No events found"));
  }

  @Test
  public void testParsePrintCommandNoEventsOnDay() throws IOException {
    String input = "use calendar --name Cal\n"
        + "print events on 2099-01-01\n"
        + "exit\n";
    String output = runScript(input);
    assertTrue(output.contains("No events"));
  }
}