package calendar.controller.commands;

import calendar.controller.CalendarController;
import calendar.model.Calendar;
import calendar.model.Event;
import calendar.model.EventImpl;
import calendar.view.TextualView;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Command to create a single event (both timed and all-day).
 */
public class CreateEventCommand implements CalendarCommand {

  private final String subject;
  private final LocalDateTime ldtStart;
  private final LocalDateTime ldtEnd;
  private final LocalDate allDayDate;

  /**
   * Constructor for a single timed event.
   */
  public CreateEventCommand(String subject, LocalDateTime start, LocalDateTime end) {
    this.subject = subject;
    this.ldtStart = start;
    this.ldtEnd = end;
    this.allDayDate = null;
  }

  /**
   * Constructor for an all-day event.
   */
  public CreateEventCommand(String subject, LocalDate date) {
    this.subject = subject;
    this.allDayDate = date;
    this.ldtStart = null;
    this.ldtEnd = null;
  }

  @Override
  public void execute(CalendarController controller, TextualView view) throws IOException {

    Calendar activeCal = controller.getActiveCalendar();

    ZoneId zone = activeCal.getZoneId();


    EventImpl.Builder builder = Event.newBuilder().subject(this.subject);

    if (this.allDayDate != null) {
      builder.allDayOn(this.allDayDate, zone);
    } else {
      ZonedDateTime zdtStart = this.ldtStart.atZone(zone);
      ZonedDateTime zdtEnd = this.ldtEnd.atZone(zone);
      builder.start(zdtStart).end(zdtEnd);
    }

    activeCal.addEvent(builder.build());
    view.displayLine("Event created successfully.");
  }
}