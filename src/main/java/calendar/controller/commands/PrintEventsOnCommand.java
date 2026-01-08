package calendar.controller.commands;

import calendar.controller.CalendarController;
import calendar.model.Calendar;
import calendar.model.Event;
import calendar.view.TextualView;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Command class of print on command.
 */
public class PrintEventsOnCommand implements CalendarCommand {
  private final LocalDate date;
  private static final DateTimeFormatter TIME_FORMATTER =
      DateTimeFormatter.ofPattern("HH:mm");

  /**
   * Constructor for print command.
   *
   * @param date the date and time to check status for
   */
  public PrintEventsOnCommand(LocalDate date) {
    this.date = date;
  }

  @Override
  public void execute(CalendarController controller, TextualView view) throws IOException {
    Calendar activeCal = controller.getActiveCalendar();

    List<Event> events = activeCal.getEventsOn(this.date);

    if (events.isEmpty()) {
      view.displayLine("No events scheduled on " + this.date.toString() + ".");
      return;
    }
    view.displayLine("Events on " + this.date.toString() + ":");
    for (Event e : events) {
      String line = String.format("- %s from %s to %s",
          e.getSubject(),
          e.getStart().format(TIME_FORMATTER),
          e.getEnd().format(TIME_FORMATTER));

      if (e.getLocation() != null && !e.getLocation().isBlank()) {
        line += " at " + e.getLocation();
      }
      view.displayLine(line);
    }
  }
}