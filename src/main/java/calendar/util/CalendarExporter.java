package calendar.util;

import calendar.model.Event;
import calendar.model.EventStatus;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Handles the logic of exporting a list of events to a Google-compliant CSV file.
 */
public class CalendarExporter {

  private static final DateTimeFormatter DATE_FORMATTER =
      DateTimeFormatter.ofPattern("MM/dd/yyyy");
  private static final DateTimeFormatter TIME_FORMATTER =
      DateTimeFormatter.ofPattern("hh:mm:ss a");

  private static final String CSV_HEADER =
      "Subject,Start Date,Start Time,End Date,End Time,"
          + "All Day Event,Description,Location,Private";

  /**
   * Exports the given list of events to a CSV file.
   *
   * @param events   The list of events to export.
   * @param fileName The path/name of the file to create.
   * @return The absolute path of the generated file.
   * @throws IOException if writing to the file fails.
   */
  public String exportToCsv(List<Event> events, String fileName) throws IOException {
    File file = new File(fileName);

    try (
        FileWriter fileWriter = new FileWriter(file);
        PrintWriter printWriter = new PrintWriter(fileWriter)
    ) {
      printWriter.println(CSV_HEADER);

      for (Event event : events) {
        printWriter.println(formatEventAsCsvRow(event));
      }
    }

    return file.getAbsolutePath();
  }


  private String formatEventAsCsvRow(Event event) {
    return String.join(",",
        quote(event.getSubject()),
        event.getStart().toLocalDate().format(DATE_FORMATTER),
        event.getStart().toLocalTime().format(TIME_FORMATTER),
        event.getEnd().toLocalDate().format(DATE_FORMATTER),
        event.getEnd().toLocalTime().format(TIME_FORMATTER),
        isAllDayEvent(event) ? "True" : "False",
        quote(event.getDescription()),
        quote(event.getLocation()),
        EventStatus.PRIVATE.equals(event.getStatus()) ? "True" : "False"
    );
  }

  /**
   * Helper to determine if an event is an "All Day Event"
   * (starts at 8am, ends at 5pm on the same day).
   */
  private boolean isAllDayEvent(Event event) {
    return event.getStart().toLocalTime().equals(java.time.LocalTime.of(8, 0))
        && event.getEnd().toLocalTime().equals(java.time.LocalTime.of(17, 0))
        && event.getStart().toLocalDate().equals(event.getEnd().toLocalDate());
  }

  /**
   * Helper to safely format strings for CSV.
   * Wraps in quotes and escapes internal quotes.
   */
  private String quote(String data) {
    if (data == null) {
      return "\"\"";
    }
    String escapedData = data.replace("\"", "\"\"");
    return "\"" + escapedData + "\"";
  }
}