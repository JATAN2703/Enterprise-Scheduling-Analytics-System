

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import calendar.model.Calendar;
import calendar.model.CalendarImpl;
import calendar.model.Event;
import calendar.model.EventStatus;
import calendar.util.CalendarExporter;
import calendar.util.IcsExporter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for the CalendarExporter class.
 */
public class CalendarExporterTest {

  private ZoneId testZone;

  /**
   * Set up test fixture.
   */
  @Before
  public void setUp() {
    this.testZone = ZoneId.of("America/New_York");
  }

  /**
   * Tests exporting events to CSV format.
   *
   * @throws IOException if there's an error during file operations
   */
  @Test
  public void testExportToCsv() throws IOException {
    Event event = Event.newBuilder()
        .subject("Test Event, with \"quotes\"")
        .start(LocalDateTime.parse("2025-10-30T09:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-10-30T10:30").atZone(testZone))
        .location("Main Office \"Room 101\"")
        .build();

    CalendarExporter exporter = new CalendarExporter();
    String fileName = "test_export.csv";

    try {
      exporter.exportToCsv(List.of(event), fileName);

      File f = new File(fileName);
      assertTrue("Exported file does not exist.", f.exists());
      String content = Files.readString(Path.of(fileName));

      assertTrue("CSV Header is missing or incorrect.",
          content.contains("Subject,Start Date,Start Time,End Date,End Time"));

      String expectedSubject = "\"Test Event, with \"\"quotes\"\"\"";
      assertTrue("Quoted subject is not formatted correctly.",
          content.contains(expectedSubject));

    } finally {
      File f = new File(fileName);
      if (f.exists()) {
        f.delete();
      }
    }
  }

  /**
   * Tests exporting all day and private events to CSV.
   *
   * @throws IOException if there's an error during file operations
   */
  @Test
  public void testExportToCsvAllDayAndPrivate() throws IOException {
    Event event = Event.newBuilder()
        .subject("All Day Private")
        .allDayOn(LocalDate.parse("2025-11-05"), testZone)
        .status(EventStatus.PRIVATE)
        .location(null)
        .description(null)
        .build();

    CalendarExporter exporter = new CalendarExporter();
    String fileName = "test_export_allday.csv";

    try {
      exporter.exportToCsv(List.of(event), fileName);

      File f = new File(fileName);
      assertTrue("Exported file does not exist.", f.exists());
      String content = Files.readString(Path.of(fileName));

      assertTrue("CSV did not correctly flag as All Day event.",
          content.contains(",True,"));

      assertTrue("CSV did not correctly flag as Private event.",
          content.trim().endsWith(",True"));

      assertTrue("CSV did not handle null description/location.",
          content.contains(",\"\",\"\",True"));

    } finally {
      File f = new File(fileName);
      if (f.exists()) {
        f.delete();
      }
    }
  }

  /**
   * Tests exporting events to ICS format.
   *
   * @throws IOException if there's an error during file operations
   */
  @Test
  public void testExportToIcs() throws IOException {
    ZoneId testZone = ZoneId.of("America/New_York");
    Calendar cal = new CalendarImpl("TestCal", testZone);

    Event event = Event.newBuilder()
        .subject("iCal Test")
        .start(LocalDateTime.parse("2025-11-20T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-20T11:00").atZone(testZone))
        .location("Office")
        .seriesId("uid-123")
        .build();
    cal.addEvent(event);

    IcsExporter exporter = new IcsExporter();
    String fileName = "test_export.ical";

    try {
      exporter.exportToIcs(cal, fileName);

      File f = new File(fileName);
      assertTrue("Exported .ical file does not exist.", f.exists());
      String content = Files.readString(Path.of(fileName));

      assertTrue(content.contains("BEGIN:VCALENDAR"));
      assertTrue(content.contains("VERSION:2.0"));
      assertTrue(content.contains("TZID:America/New_York"));

      assertTrue(content.contains("BEGIN:VEVENT"));
      assertTrue(content.contains("UID:uid-123"));
      assertTrue(content.contains("SUMMARY:iCal Test"));
      assertTrue(content.contains("LOCATION:Office"));

      assertTrue(content.contains("DTSTART:20251120T150000Z"));
      assertTrue(content.contains("DTEND:20251120T160000Z"));
      assertTrue(content.contains("END:VEVENT"));
      assertTrue(content.contains("END:VCALENDAR"));

    } finally {
      File f = new File(fileName);
      if (f.exists()) {
        f.delete();
      }
    }
  }

  /**
   * Tests exporting to ICS with null and blank optional fields.
   *
   * @throws IOException if there's an error during file operations
   */
  @Test
  public void testExportToIcsNullAndBlankOptionals() throws IOException {
    ZoneId testZone = ZoneId.of("America/New_York");
    Calendar cal = new CalendarImpl("TestCal", testZone);

    Event event = Event.newBuilder()
        .subject("Event with nulls")
        .start(LocalDateTime.parse("2025-11-20T10:00").atZone(testZone))
        .end(LocalDateTime.parse("2025-11-20T11:00").atZone(testZone))
        .location(null)
        .description("   ")
        .seriesId("uid-456")
        .build();
    cal.addEvent(event);

    IcsExporter exporter = new IcsExporter();
    String fileName = "test_export_nulls.ical";

    try {
      exporter.exportToIcs(cal, fileName);

      File f = new File(fileName);
      assertTrue("Exported .ical file does not exist.", f.exists());
      String content = Files.readString(Path.of(fileName));

      assertTrue(content.contains("SUMMARY:Event with nulls"));
      assertFalse("File should not contain a LOCATION tag for a null location",
          content.contains("LOCATION:"));
      assertFalse("File should not contain a DESCRIPTION tag for a blank description",
          content.contains("DESCRIPTION:"));
      assertTrue(content.contains("END:VEVENT"));

    } finally {
      File f = new File(fileName);
      if (f.exists()) {
        f.delete();
      }
    }
  }
}