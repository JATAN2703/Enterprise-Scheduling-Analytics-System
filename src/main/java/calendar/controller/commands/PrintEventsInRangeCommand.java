package calendar.controller.commands;

import calendar.controller.CalendarController;
import calendar.model.Calendar;
import calendar.model.Event;
import calendar.view.TextualView;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * PrintEventsInRangeCommand class.
 */
public class PrintEventsInRangeCommand implements CalendarCommand {

  private final LocalDateTime ldtStart;
  private final LocalDateTime ldtEnd;

  private static final DateTimeFormatter DATE_FORMATTER =
      DateTimeFormatter.ISO_LOCAL_DATE;
  private static final DateTimeFormatter TIME_FORMATTER =
      DateTimeFormatter.ofPattern("HH:mm");

  /**
   * Constructor for print in range.
   *
   * @param start the start date and time of the range
   * @param end the end date and time of the range
   */
  public PrintEventsInRangeCommand(LocalDateTime start, LocalDateTime end) {
    this.ldtStart = start;
    this.ldtEnd = end;
  }

  @Override
  public void execute(CalendarController controller, TextualView view) throws IOException {
    Calendar activeCal = controller.getActiveCalendar();
    ZoneId zone = activeCal.getZoneId();

    ZonedDateTime startRange = this.ldtStart.atZone(zone);
    ZonedDateTime endRange = this.ldtEnd.atZone(zone);

    List<Event> events = activeCal.getEventsInRange(startRange, endRange);
    if (events.isEmpty()) {
      view.displayLine("No events found in this range.");
      return;
    }
    view.displayLine("Events from " + startRange + " to " + endRange + ":");

    for (Event e : events) {
      String line = String.format("- %s starting on %s at %s, ending on %s at %s",
          e.getSubject(),
          e.getStart().withZoneSameInstant(zone).format(DATE_FORMATTER),
          e.getStart().withZoneSameInstant(zone).format(TIME_FORMATTER),
          e.getEnd().withZoneSameInstant(zone).format(DATE_FORMATTER),
          e.getEnd().withZoneSameInstant(zone).format(TIME_FORMATTER));

      if (e.getLocation() != null && !e.getLocation().isBlank()) {
        line += " at " + e.getLocation();
      }
      view.displayLine(line);
    }
  }
}