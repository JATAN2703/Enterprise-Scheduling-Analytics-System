import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import calendar.model.Event;
import calendar.model.EventStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.junit.Before;
import org.junit.Test;

/**
 * Comprehensive tests class for Event and Event.Builder.
 */
public class EventImplBuilderTest {

  private ZoneId testZone;

  /**
   * before.
   */
  @Before
  public void setUp() {
    this.testZone = ZoneId.of("America/New_York");
  }

  private ZonedDateTime zdt(String s) {
    return LocalDateTime.parse(s).atZone(testZone);
  }

  @Test
  public void testBuilderValidationNullSubject() {
    try {
      Event.newBuilder()
          .start(zdt("2025-10-30T10:00"))
          .end(zdt("2025-10-30T11:00"))
          .build();
      fail("Should throw IllegalArgumentException for null subject");
    } catch (IllegalArgumentException e) {
      assertEquals("Subject cannot be null or empty.", e.getMessage());
    }
  }

  @Test
  public void testBuilderValidationEmptySubject() {
    try {
      Event.newBuilder()
          .subject("")
          .start(zdt("2025-10-30T10:00"))
          .end(zdt("2025-10-30T11:00"))
          .build();
      fail("Should throw IllegalArgumentException for empty subject");
    } catch (IllegalArgumentException e) {
      assertEquals("Subject cannot be null or empty.", e.getMessage());
    }
  }

  @Test
  public void testBuilderValidationBlankSubject() {
    try {
      Event.newBuilder()
          .subject("   ")
          .start(zdt("2025-10-30T10:00"))
          .end(zdt("2025-10-30T11:00"))
          .build();
      fail("Should throw IllegalArgumentException for blank subject");
    } catch (IllegalArgumentException e) {
      assertEquals("Subject cannot be null or empty.", e.getMessage());
    }
  }

  @Test
  public void testBuilderValidationNullStart() {
    try {
      Event.newBuilder()
          .subject("Test")
          .end(zdt("2025-10-30T11:00"))
          .build();
      fail("Should throw IllegalArgumentException for null start");
    } catch (IllegalArgumentException e) {
      assertEquals("Start and end times cannot be null.", e.getMessage());
    }
  }

  @Test
  public void testBuilderValidationNullEnd() {
    try {
      Event.newBuilder()
          .subject("Test")
          .start(zdt("2025-10-30T10:00"))
          .build();
      fail("Should throw IllegalArgumentException for null end");
    } catch (IllegalArgumentException e) {
      assertEquals("Start and end times cannot be null.", e.getMessage());
    }
  }

  @Test
  public void testBuilderValidationEndBeforeStart() {
    try {
      Event.newBuilder()
          .subject("Test")
          .start(zdt("2025-10-30T11:00"))
          .end(zdt("2025-10-30T10:00"))
          .build();
      fail("Should throw IllegalArgumentException for end before start");
    } catch (IllegalArgumentException e) {
      assertEquals("Event end time cannot be before start time.", e.getMessage());
    }
  }

  @Test
  public void testBuilderCopyConstructor() {
    Event original = Event.newBuilder()
        .subject("Original")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .location("Office")
        .description("Meeting")
        .status(EventStatus.PRIVATE)
        .seriesId("series-123")
        .build();

    Event copy = Event.newBuilder(original).build();

    assertEquals(original.getSubject(), copy.getSubject());
    assertEquals(original.getStart(), copy.getStart());
    assertEquals(original.getEnd(), copy.getEnd());
    assertEquals(original.getLocation(), copy.getLocation());
    assertEquals(original.getDescription(), copy.getDescription());
    assertEquals(original.getStatus(), copy.getStatus());
    assertEquals(original.getSeriesId(), copy.getSeriesId());
  }

  @Test
  public void testBuilderCopyConstructorModify() {
    Event original = Event.newBuilder()
        .subject("Original")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();

    Event modified = Event.newBuilder(original)
        .subject("Modified")
        .build();

    assertEquals("Modified", modified.getSubject());
    assertEquals(original.getStart(), modified.getStart());
  }

  @Test
  public void testDefaultStatus() {
    Event event = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();

    assertEquals(EventStatus.PUBLIC, event.getStatus());
  }

  @Test
  public void testPrivateStatus() {
    Event event = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .status(EventStatus.PRIVATE)
        .build();

    assertEquals(EventStatus.PRIVATE, event.getStatus());
  }

  @Test
  public void testSeriesIdGeneration() {
    Event event1 = Event.newBuilder()
        .subject("Test1")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();

    Event event2 = Event.newBuilder()
        .subject("Test2")
        .start(zdt("2025-10-30T12:00"))
        .end(zdt("2025-10-30T13:00"))
        .build();

    assertNotNull(event1.getSeriesId());
    assertNotNull(event2.getSeriesId());
    assertNotEquals(event1.getSeriesId(), event2.getSeriesId());
  }

  @Test
  public void testIsOnDateSingleDay() {
    Event event = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();

    assertTrue(event.isOnDate(LocalDate.parse("2025-10-30")));
    assertFalse(event.isOnDate(LocalDate.parse("2025-10-31")));
    assertFalse(event.isOnDate(LocalDate.parse("2025-10-29")));
  }

  @Test
  public void testIsOnDateMultiDay() {
    Event event = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-11-01T11:00"))
        .build();

    assertTrue(event.isOnDate(LocalDate.parse("2025-10-30")));
    assertTrue(event.isOnDate(LocalDate.parse("2025-10-31")));
    assertTrue(event.isOnDate(LocalDate.parse("2025-11-01")));
    assertFalse(event.isOnDate(LocalDate.parse("2025-10-29")));
  }

  @Test
  public void testOverlapsWithBefore() {
    Event event = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();

    assertFalse(event.overlapsWith(zdt("2025-10-30T09:00")));
  }

  @Test
  public void testOverlapsWithAtStart() {
    Event event = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();

    assertTrue(event.overlapsWith(zdt("2025-10-30T10:00")));
  }

  @Test
  public void testOverlapsWithDuring() {
    Event event = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();

    assertTrue(event.overlapsWith(zdt("2025-10-30T10:30")));
  }

  @Test
  public void testOverlapsWithAtEnd() {
    Event event = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();

    assertFalse(event.overlapsWith(zdt("2025-10-30T11:00")));
  }

  @Test
  public void testOverlapsWithAfter() {
    Event event = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();

    assertFalse(event.overlapsWith(zdt("2025-10-30T12:00")));
  }

  @Test
  public void testEquals() {
    Event event1 = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();

    Event event2 = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();

    assertEquals(event1, event2);
  }

  @Test
  public void testNotEqualsDifferentSubject() {
    Event event1 = Event.newBuilder()
        .subject("Test1")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();

    Event event2 = Event.newBuilder()
        .subject("Test2")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();

    assertNotEquals(event1, event2);
  }

  @Test
  public void testHashCode() {
    Event event1 = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();

    Event event2 = Event.newBuilder()
        .subject("Test")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();

    assertEquals(event1.hashCode(), event2.hashCode());
  }

  @Test
  public void testToString() {
    Event event = Event.newBuilder()
        .subject("Test Event")
        .start(zdt("2025-10-30T10:00"))
        .end(zdt("2025-10-30T11:00"))
        .build();

    String result = event.toString();
    assertTrue(result.contains("Test Event"));
    assertTrue(result.contains("2025-10-30T10:00"));
    assertTrue(result.contains("2025-10-30T11:00"));
  }
}