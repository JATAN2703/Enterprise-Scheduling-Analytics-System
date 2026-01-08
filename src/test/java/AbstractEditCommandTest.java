

import static org.junit.Assert.assertEquals;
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
 * Tests specifically targeting AbstractEditCommand.
 * (Timezones, new Model structure, new parsers).
 */
public class AbstractEditCommandTest {

  private CalendarApplication appModel;
  private Calendar model;
  private ZoneId testZone;

  /**
   * Helper to create ZonedDateTime.
   *
   * @param s the date time string
   * @return the ZonedDateTime object
   */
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

  /**
   * before test.
   */
  @Before
  public void setUp() {
    appModel = new CalendarApplicationImpl();
    testZone = ZoneId.of("America/New_York");
    appModel.createCalendar("TestCal", testZone);
    model = appModel.getCalendar("TestCal");
  }

  @Test
  public void testEditSubjectProperty() throws IOException {
    Event original = Event.newBuilder()
        .subject("Original Subject")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    model.addEvent(original);

    String input = "use calendar --name TestCal\n"
        + "edit event subject \"Original Subject\" from 2025-10-30T10:00 "
        + "with \"New Subject\"\nexit\n";
    runScript(input);

    Event updated = model.getAllEvents().get(0);
    assertEquals("New Subject", updated.getSubject());
  }

  @Test
  public void testEditStartProperty() throws IOException {
    Event original = Event.newBuilder()
        .subject("Time Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    model.addEvent(original);

    String input = "use calendar --name TestCal\n"
        + "edit event start \"Time Test\" from 2025-10-30T10:00 with "
        + "2025-10-30T09:30\nexit\n";
    runScript(input);

    Event updated = model.getAllEvents().get(0);
    assertTrue(updated.getStart().isEqual(zdt("2025-10-30T09:30")));
    assertTrue(updated.getEnd().isEqual(zdt("2025-10-30T11:00")));
  }

  @Test
  public void testEditEndProperty() throws IOException {
    Event original = Event.newBuilder()
        .subject("End Time Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    model.addEvent(original);

    String input = "use calendar --name TestCal\n"
        + "edit event end \"End Time Test\" from 2025-10-30T10:00 "
        + "with 2025-10-30T12:00\nexit\n";
    runScript(input);

    Event updated = model.getAllEvents().get(0);
    assertTrue(updated.getStart().isEqual(zdt("2025-10-30T10:00")));
    assertTrue(updated.getEnd().isEqual(zdt("2025-10-30T12:00")));
  }

  @Test
  public void testEditDescriptionProperty() throws IOException {
    Event original = Event.newBuilder()
        .subject("Desc Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .description("Old description")
        .build();
    model.addEvent(original);

    String input = "use calendar --name TestCal\n"
        + "edit event description \"Desc Test\" from 2025-10-30T10:00 "
        + "with \"New description\"\nexit\n";
    runScript(input);

    Event updated = model.getAllEvents().get(0);
    assertEquals("New description", updated.getDescription());
  }

  @Test
  public void testEditLocationProperty() throws IOException {
    Event original = Event.newBuilder()
        .subject("Location Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .location("Old Location")
        .build();
    model.addEvent(original);

    String input = "use calendar --name TestCal\n"
        + "edit event location \"Location Test\" from 2025-10-30T10:00 "
        + "with \"New Location\"\nexit\n";
    runScript(input);

    Event updated = model.getAllEvents().get(0);
    assertEquals("New Location", updated.getLocation());
  }

  @Test
  public void testEditStatusToPrivate() throws IOException {
    Event original = Event.newBuilder()
        .subject("Status Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .status(EventStatus.PUBLIC)
        .build();
    model.addEvent(original);

    String input = "use calendar --name TestCal\n"
        + "edit event status \"Status Test\" from 2025-10-30T10:00 "
        + "with private\nexit\n";
    runScript(input);

    Event updated = model.getAllEvents().get(0);
    assertEquals(EventStatus.PRIVATE, updated.getStatus());
  }

  @Test
  public void testEditStatusToPublic() throws IOException {
    Event original = Event.newBuilder()
        .subject("Public Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .status(EventStatus.PRIVATE)
        .build();
    model.addEvent(original);

    String input = "use calendar --name TestCal\n"
        + "edit event status \"Public Test\" from 2025-10-30T10:00 "
        + "with public\nexit\n";
    runScript(input);

    Event updated = model.getAllEvents().get(0);
    assertEquals(EventStatus.PUBLIC, updated.getStatus());
  }

  @Test
  public void testEditInvalidPropertyCaughtByParser() throws IOException {
    Event original = Event.newBuilder()
        .subject("Invalid Prop")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    model.addEvent(original);

    String input = "use calendar --name TestCal\n"
        + "edit event invalidprop \"Invalid Prop\" from 2025-10-30T10:00 "
        + "with value\nexit\n";
    String output = runScript(input);

    assertTrue(output.contains("Invalid property"));
  }

  @Test
  public void testFindRootEventNotFound() throws IOException {
    String input = "use calendar --name TestCal\n"
        + "edit event subject Nonexistent from 2025-10-30T10:00 "
        + "with New\nexit\n";
    String output = runScript(input);

    assertTrue(output.contains("Event not found"));
  }

  @Test
  public void testEditEndKeepsSameDate() throws IOException {
    Event original = Event.newBuilder()
        .subject("End Date Keep")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();
    model.addEvent(original);

    String input = "use calendar --name TestCal\n"
        + "edit event end \"End Date Keep\" from 2025-10-30T10:00 "
        + "with 2025-11-01T16:00\nexit\n";
    runScript(input);

    Event updated = model.getAllEvents().get(0);
    assertTrue(updated.getEnd().isEqual(zdt("2025-10-30T16:00")));
  }

  @Test
  public void testEditEventsWithActualSeries() throws IOException {
    String seriesId = "test-series-123";

    Event event1 = Event.newBuilder()
        .subject("Series Event")
        .start(zdt("2025-11-03T10:00"))
        .end(zdt("2025-11-03T11:00"))
        .seriesId(seriesId)
        .build();

    Event event2 = Event.newBuilder()
        .subject("Series Event")
        .start(zdt("2025-11-10T10:00"))
        .end(zdt("2025-11-10T11:00"))
        .seriesId(seriesId)
        .build();

    model.addEvent(event1);
    model.addEvent(event2);

    String input = "use calendar --name TestCal\n"
        + "edit events subject \"Series Event\" from 2025-11-03T10:00 "
        + "with \"Updated Series\"\nexit\n";
    String output = runScript(input);

    assertTrue(output.contains("Updated 2 events"));
    assertEquals("Updated Series", model.getAllEvents().get(0).getSubject());
    assertEquals("Updated Series", model.getAllEvents().get(1).getSubject());
  }
}