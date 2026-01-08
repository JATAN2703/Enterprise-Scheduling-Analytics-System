import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import calendar.model.Calendar;
import calendar.model.CalendarImpl;
import calendar.model.Event;
import calendar.model.EventStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests class for the CalendarImpl (Model).
 */
public class CalendarImplTest {

  private Calendar calendar;
  private ZoneId testZone;


  private Event createTestEvent(String subject, String start, String end) {
    return Event.newBuilder()
        .subject(subject)
        .start(LocalDateTime.parse(start).atZone(testZone))
        .end(LocalDateTime.parse(end).atZone(testZone))
        .build();
  }

  /**
   * Set up the test fixture before each test method.
   */
  @Before
  public void setUp() {
    this.testZone = ZoneId.of("America/New_York");
    this.calendar = new CalendarImpl("TestCal", testZone);
  }

  @Test
  public void testAddAndGetEvent() {
    Event event1 = createTestEvent("PDP Meeting", "2025-11-01T10:00", "2025-11-01T11:00");
    this.calendar.addEvent(event1);

    assertEquals(1, this.calendar.getEventsOn(LocalDate.parse("2025-11-01")).size());
    assertEquals(event1, this.calendar.getEventsOn(LocalDate.parse("2025-11-01")).get(0));

    assertEquals(0, this.calendar.getEventsOn(LocalDate.parse("2025-11-02")).size());
  }

  @Test
  public void testAddEventConflict() {
    Event event1 = createTestEvent("PDP Meeting", "2025-11-01T10:00", "2025-11-01T11:00");
    Event event2Conflict = createTestEvent("PDP Meeting", "2025-11-01T10:00", "2025-11-01T11:00");

    this.calendar.addEvent(event1);

    try {
      this.calendar.addEvent(event2Conflict);
      fail("Expected an IllegalArgumentException for conflicting event.");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Event conflict"));
    }
    assertEquals(1, this.calendar.getAllEvents().size());
  }

  @Test
  public void testIsBusy() {
    Event event1 = createTestEvent("Busy Time", "2025-11-05T14:00", "2025-11-05T15:00");
    this.calendar.addEvent(event1);

    assertFalse(this.calendar.isBusy(LocalDateTime.parse("2025-11-05T13:59").atZone(testZone)));
    assertTrue(this.calendar.isBusy(LocalDateTime.parse("2025-11-05T14:00").atZone(testZone)));
    assertTrue(this.calendar.isBusy(LocalDateTime.parse("2025-11-05T14:30").atZone(testZone)));
    assertFalse(this.calendar.isBusy(LocalDateTime.parse("2025-11-05T15:00").atZone(testZone)));
    assertFalse(this.calendar.isBusy(LocalDateTime.parse("2025-11-05T15:01").atZone(testZone)));
  }


  @Test
  public void testUpdateEvent() {
    Event event1 = createTestEvent("Event v1", "2025-11-01T10:00", "2025-11-01T11:00");
    this.calendar.addEvent(event1);

    Event event2Updated = Event.newBuilder(event1).subject("Event v2").build();

    this.calendar.updateEvent(event1, event2Updated);

    assertEquals(1, this.calendar.getAllEvents().size());
    assertEquals("Event v2", this.calendar.getAllEvents().get(0).getSubject());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testUpdateEventCausesConflict() {
    Event event1 = createTestEvent("Event A", "2025-11-01T10:00", "2025-11-01T11:00");
    Event event2 = createTestEvent("Event B", "2025-11-01T12:00", "2025-11-01T13:00");
    this.calendar.addEvent(event1);
    this.calendar.addEvent(event2);

    Event event2Updated = Event.newBuilder(event2)
        .subject("Event A")
        .start(LocalDateTime.parse("2025-11-01T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-01T11:00").atZone(testZone))
        .build();

    this.calendar.updateEvent(event2, event2Updated);
  }


  @Test
  public void testFindEvents() {
    Event event1 = createTestEvent("Find Me", "2025-11-01T10:00", "2025-11-01T11:00");
    this.calendar.addEvent(event1);

    List<Event> found = this.calendar.findEvents(
        "Find Me",
        LocalDateTime.parse("2025-11-01T10:00").atZone(testZone));
    assertEquals(1, found.size());
    assertEquals(event1, found.get(0));

    List<Event> notFound = this.calendar.findEvents(
        "Wrong Subject",
        LocalDateTime.parse("2025-11-01T10:00").atZone(testZone));
    assertEquals(0, notFound.size());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testUpdateEventCausesConflictWithSelf() {
    Event event1 = createTestEvent("Event A", "2025-11-01T10:00", "2025-11-01T11:00");
    Event event2 = createTestEvent("Event B", "2025-11-01T12:00", "2025-11-01T13:00");
    this.calendar.addEvent(event1);
    this.calendar.addEvent(event2);

    Event event2Updated = Event.newBuilder(event2)
        .subject("Event A")
        .start(LocalDateTime.parse("2025-11-01T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-01T11:00").atZone(testZone))
        .build();

    this.calendar.updateEvent(event2, event2Updated);
  }

  @Test
  public void testGetEventsInRange() {
    Event event1 = createTestEvent("Event 1", "2025-11-01T10:00", "2025-11-01T11:00");
    this.calendar.addEvent(event1);

    assertEquals(1, this.calendar.getEventsInRange(
        LocalDateTime.parse("2025-11-01T10:15").atZone(testZone),
        LocalDateTime.parse("2025-11-01T10:45").atZone(testZone)).size());

    assertEquals(1, this.calendar.getEventsInRange(
        LocalDateTime.parse("2025-11-01T09:00").atZone(testZone),
        LocalDateTime.parse("2025-11-01T10:30").atZone(testZone)).size());

    assertEquals(1, this.calendar.getEventsInRange(
        LocalDateTime.parse("2025-11-01T10:30").atZone(testZone),
        LocalDateTime.parse("2025-11-01T11:30").atZone(testZone)).size());

    assertEquals(0, this.calendar.getEventsInRange(
        LocalDateTime.parse("2025-11-01T12:00").atZone(testZone),
        LocalDateTime.parse("2025-11-01T13:00").atZone(testZone)).size());
  }

  @Test
  public void testEventBuilderSetters() {
    ZonedDateTime start = LocalDateTime.parse("2025-11-01T10:00").atZone(testZone);
    ZonedDateTime end = LocalDateTime.parse("2025-11-01T11:00").atZone(testZone);

    Event event = Event.newBuilder()
        .subject("Subject")
        .start(start)
        .end(end)
        .location("Location")
        .description("Description")
        .seriesId("Series123")
        .status(EventStatus.PRIVATE)
        .build();

    assertEquals("Subject", event.getSubject());
    assertEquals("Location", event.getLocation());
    assertEquals("Description", event.getDescription());
    assertEquals("Series123", event.getSeriesId());
    assertEquals(EventStatus.PRIVATE, event.getStatus());
  }

  @Test
  public void testEventBuilderAllDay() {
    Event event = Event.newBuilder()
        .subject("All Day")
        .allDayOn(LocalDate.parse("2025-11-01"), testZone)
        .build();

    assertEquals(LocalDateTime.parse("2025-11-01T08:00").atZone(testZone), event.getStart());
    assertEquals(LocalDateTime.parse("2025-11-01T17:00").atZone(testZone), event.getEnd());
  }


  @Test
  public void testAddDuplicateSeriesTc13() {
    Event event1 = Event.newBuilder().subject("Series")
        .start(LocalDateTime.parse("2025-11-03T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-03T11:00").atZone(testZone))
        .seriesId("series1").build();
    this.calendar.addEvent(event1);

    Event event2Conflict = Event.newBuilder().subject("Series")
        .start(LocalDateTime.parse("2025-11-03T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-03T11:00").atZone(testZone))
        .seriesId("series2").build();

    try {
      this.calendar.addEvent(event2Conflict);
      fail("Expected an IllegalArgumentException for conflicting event.");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Event conflict"));
    }
    assertEquals(1, this.calendar.getAllEvents().size());
  }

  @Test
  public void testIsBusyReturnsFalseForGap() {
    Event morning = Event.newBuilder()
        .subject("Morning")
        .start(LocalDateTime.parse("2025-10-30T09:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-10-30T10:00").atZone(testZone))
        .build();
    Event afternoon = Event.newBuilder()
        .subject("Afternoon")
        .start(LocalDateTime.parse("2025-10-30T14:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-10-30T15:00").atZone(testZone))
        .build();
    calendar.addEvent(morning);
    calendar.addEvent(afternoon);

    assertFalse(calendar.isBusy(LocalDateTime.parse("2025-10-30T12:00").atZone(testZone)));
  }

  @Test
  public void testUpdateEventByEqualsNotByReference() {
    Event event1a = Event.newBuilder()
        .subject("Test")
        .start(LocalDateTime.parse("2025-12-01T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-12-01T11:00").atZone(testZone))
        .build();
    Event event1b = Event.newBuilder()
        .subject("Test")
        .start(LocalDateTime.parse("2025-12-01T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-12-01T11:00").atZone(testZone))
        .build();

    Event event2 = Event.newBuilder(event1a).subject("New Subject").build();

    this.calendar.addEvent(event1a);

    this.calendar.updateEvent(event1b, event2);

    assertEquals(1, this.calendar.getAllEvents().size());
    assertEquals("New Subject", this.calendar.getAllEvents().get(0).getSubject());
  }

  //assignment6 test -
  @Test(expected = IllegalArgumentException.class)
  public void testConstructorNullName() {
    new CalendarImpl(null, java.time.ZoneId.systemDefault());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorNullZone() {
    new CalendarImpl("ValidName", null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testUpdateEventNotFound() {
    Calendar cal = new CalendarImpl("Test", java.time.ZoneId.systemDefault());
    Event e1 = Event.newBuilder().subject("E1")
        .start(java.time.ZonedDateTime.now())
        .end(java.time.ZonedDateTime.now().plusHours(1)).build();

    Event e2 = Event.newBuilder().subject("E2")
        .start(java.time.ZonedDateTime.now())
        .end(java.time.ZonedDateTime.now().plusHours(1)).build();

    cal.addEvent(e1);
    cal.updateEvent(e2, e1);
  }

  @Test
  public void testGetEventsInRangeBoundaries() {
    java.time.ZoneId zone = java.time.ZoneId.of("UTC");
    Calendar cal = new CalendarImpl("Test", zone);

    java.time.ZonedDateTime rangeStart = java.time.ZonedDateTime.of(2023, 1, 1, 10, 0, 0, 0, zone);
    java.time.ZonedDateTime rangeEnd = java.time.ZonedDateTime.of(2023, 1, 1, 12, 0, 0, 0, zone);
    Event before = Event.newBuilder().subject("Before")
        .start(rangeStart.minusHours(2)).end(rangeStart.minusMinutes(1)).build();

    Event after = Event.newBuilder().subject("After")
        .start(rangeEnd.plusMinutes(1)).end(rangeEnd.plusHours(2)).build();

    Event inside = Event.newBuilder().subject("Inside")
        .start(rangeStart).end(rangeEnd).build();

    cal.addEvent(before);
    cal.addEvent(after);
    cal.addEvent(inside);
    java.util.List<Event> result = cal.getEventsInRange(rangeStart, rangeEnd);
    org.junit.Assert.assertEquals(1, result.size());
    org.junit.Assert.assertEquals("Inside", result.get(0).getSubject());
  }


}