package calendar.util;

import calendar.model.Calendar;
import calendar.model.Event;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Handles exporting a Calendar to the .ics (iCal) file format.
 */
public class IcsExporter {


  private static final DateTimeFormatter ICS_DATE_FORMATTER =
      DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'");

  /**
   * Exports a single calendar to an .ics file.
   *
   * @param calendar the calendar to export (must have name and timezone)
   * @param fileName the file to write to (e.g., "my_events.ics")
   * @return the absolute path of the generated file
   * @throws IOException if writing to the file fails
   */
  public String exportToIcs(Calendar calendar, String fileName) throws IOException {
    File file = new File(fileName);

    try (FileWriter fileWriter = new FileWriter(file);
         PrintWriter writer = new PrintWriter(fileWriter)) {

      writer.println("BEGIN:VCALENDAR");
      writer.println("VERSION:2.0");
      writer.println("PRODID:-//Jatan & Pranav//PDP Calendar App//EN");

      writer.println("BEGIN:VTIMEZONE");
      writer.println("TZID:" + calendar.getZoneId().getId());
      writer.println("END:VTIMEZONE");

      for (Event event : calendar.getAllEvents()) {
        writeValEvent(writer, event);
      }

      writer.println("END:VCALENDAR");
    }

    return file.getAbsolutePath();
  }

  /**
   * Writes a single Event in the VEVENT format.
   */
  private void writeValEvent(PrintWriter writer, Event event) {
    writer.println("BEGIN:VEVENT");

    writer.println("UID:" + event.getSeriesId());

    ZonedDateTime startUtc = event.getStart().withZoneSameInstant(java.time.ZoneOffset.UTC);
    ZonedDateTime endUtc = event.getEnd().withZoneSameInstant(java.time.ZoneOffset.UTC);

    writer.println("DTSTAMP:" + startUtc.format(ICS_DATE_FORMATTER));
    writer.println("DTSTART:" + startUtc.format(ICS_DATE_FORMATTER));
    writer.println("DTEND:" + endUtc.format(ICS_DATE_FORMATTER));

    writer.println("SUMMARY:" + event.getSubject());

    if (event.getLocation() != null && !event.getLocation().isBlank()) {
      writer.println("LOCATION:" + event.getLocation());
    }
    if (event.getDescription() != null && !event.getDescription().isBlank()) {
      writer.println("DESCRIPTION:" + event.getDescription());
    }

    writer.println("END:VEVENT");
  }
}