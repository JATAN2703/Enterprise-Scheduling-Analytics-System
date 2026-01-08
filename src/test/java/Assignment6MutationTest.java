

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import calendar.controller.CalendarController;
import calendar.controller.CalendarControllerImpl;
import calendar.controller.commands.EditEventsCommand;
import calendar.controller.commands.EditSeriesCommand;
import calendar.controller.commands.ExportCalendarCommand;
import calendar.model.Calendar;
import calendar.model.CalendarApplication;
import calendar.model.CalendarApplicationImpl;
import calendar.model.Event;
import calendar.model.EventImpl;
import calendar.model.EventStatus;
import calendar.model.LocationType;
import calendar.view.TextualView;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Targeted test class for Assignment 6.
 * Focuses on EditEventsCommand, EditSeriesCommand, and ExportCalendarCommand.
 */
public class Assignment6MutationTest {

  private CalendarApplication model;
  private Calendar calendar;
  private StringBuilder log;
  private TextualView view;
  private CalendarController controller;
  private File tempFile;

  /**
   * Setup test environment.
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
   * Teardown cleanup.
   */
  @After
  public void tearDown() {
    if (tempFile != null && tempFile.exists()) {
      tempFile.delete();
    }
  }

  @Test
  public void testEditEventsDescriptionPreservesSeriesId() throws IOException {

    String seriesId = UUID.randomUUID().toString();
    createEventInSeries("E1", 10, seriesId);

    Event originalEvent = calendar.getAllEvents().get(0);
    LocalDateTime start = originalEvent.getStart().toLocalDateTime();

    EditEventsCommand cmd = new EditEventsCommand("E1", start, "description", "New Desc");
    cmd.execute(controller, view);
    Event updatedEvent = calendar.getAllEvents().get(0);
    assertEquals("Changing description must preserve Series ID",
        seriesId, updatedEvent.getSeriesId());
  }

  @Test
  public void testExportCsvMessagesAndContent() throws IOException {
    tempFile = File.createTempFile("mutation_test", ".csv");
    createEventInSeries("ExportMe", 10, null);

    ExportCalendarCommand cmd = new ExportCalendarCommand(tempFile.getAbsolutePath());
    cmd.execute(controller, view);

    String output = log.toString();
    assertTrue("Must print start message", output.contains("Exporting calendar 'Home'"));
    assertTrue("Must print absolute path", output.contains(tempFile.getAbsolutePath()));
    String content = Files.readString(tempFile.toPath());
    assertTrue("File content must be CSV", content.contains("Subject,"));
  }

  @Test
  public void testExportIcalMessagesAndContent() throws IOException {
    tempFile = File.createTempFile("mutation_test", ".ical");
    createEventInSeries("ExportMe", 10, null);

    ExportCalendarCommand cmd = new ExportCalendarCommand(tempFile.getAbsolutePath());
    cmd.execute(controller, view);
    String content = Files.readString(tempFile.toPath());
    assertTrue("File content must be iCal", content.contains("BEGIN:VCALENDAR"));
  }


  @Test
  public void testEditSeriesOnNonSeriesEventChangeStart() throws IOException {
    ZonedDateTime startZdt = LocalDate.now().atTime(10, 0)
        .atZone(ZoneId.of("America/New_York"));

    Event mockEvent = new MockNullSeriesEvent("Single", startZdt);
    calendar.addEvent(mockEvent);

    LocalDateTime start = startZdt.toLocalDateTime();
    LocalDateTime newStart = start.plusHours(1);
    EditSeriesCommand cmd = new EditSeriesCommand("Single", start, "start", newStart);
    cmd.execute(controller, view);


    List<Event> results = calendar.findEvents("Single",
        newStart.atZone(ZoneId.of("America/New_York")));

    assertFalse("Event should have been updated to new time", results.isEmpty());

    Event updated = results.get(0);

    assertEquals(newStart, updated.getStart().toLocalDateTime());

    assertTrue(log.toString().contains("Event updated successfully (was not part of a series)"));
  }

  /**
   * Helper to create events quickly for testing.
   *
   * @param name The name of the event
   * @param hour The hour of the event
   * @param seriesId The series ID (or null)
   */
  private void createEventInSeries(String name, int hour, String seriesId) {
    ZonedDateTime start = LocalDate.now().atTime(hour, 0).atZone(ZoneId.of("America/New_York"));
    EventImpl.Builder builder = Event.newBuilder()
        .subject(name)
        .start(start)
        .end(start.plusHours(1))
        .status(EventStatus.PUBLIC);

    if (seriesId != null) {
      builder.seriesId(seriesId);
    }
    calendar.addEvent(builder.build());
  }

  /**
   * A Mock event that forces getSeriesId to return null.
   * Required to test the "if (seriesId == null)" branch in EditSeriesCommand.
   */
  private static class MockNullSeriesEvent implements Event {
    private final String subject;
    private final ZonedDateTime start;

    public MockNullSeriesEvent(String subject, ZonedDateTime start) {
      this.subject = subject;
      this.start = start;
    }

    @Override
    public String getSubject() {
      return subject;
    }

    @Override
    public ZonedDateTime getStart() {
      return start;
    }

    @Override
    public ZonedDateTime getEnd() {
      return start.plusHours(1);
    }

    @Override
    public String getLocation() {
      return "";
    }

    @Override
    public String getDescription() {
      return "";
    }

    @Override
    public EventStatus getStatus() {
      return EventStatus.PUBLIC;
    }

    @Override
    public String getSeriesId() {
      return null;
    }

    @Override
    public LocationType getLocationType() {
      return null;
    }

    @Override
    public boolean isOnDate(LocalDate date) {
      return false;
    }

    @Override
    public boolean overlapsWith(ZonedDateTime dateTime) {
      return false;
    }
  }
}