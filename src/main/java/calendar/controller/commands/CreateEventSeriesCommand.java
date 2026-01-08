package calendar.controller.commands;

import calendar.controller.CalendarController;
import calendar.model.Calendar;
import calendar.model.Event;
import calendar.view.TextualView;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Command to create a series of recurring events.
 */
public class CreateEventSeriesCommand implements CalendarCommand {
  private final String subject;
  private final LocalDate startDate;
  private final LocalTime startTime;
  private final LocalTime endTime;
  private final List<DayOfWeek> weekdays;
  private final Integer occurrences;
  private final LocalDate untilDate;

  /**
   * Constructs a CreateEventSeriesCommand.
   *
   * @param subject the event subject
   * @param startDate the start date for the series
   * @param startTime the start time for events
   * @param endTime the end time for events
   * @param weekdays the days of week when events occur
   * @param occurrences the number of occurrences (null if using untilDate)
   * @param untilDate the end date for the series (null if using occurrences)
   */
  public CreateEventSeriesCommand(String subject, LocalDate startDate,
                                  LocalTime startTime, LocalTime endTime,
                                  List<DayOfWeek> weekdays,
                                  Integer occurrences, LocalDate untilDate) {
    this.subject = subject;
    this.startDate = startDate;
    this.startTime = startTime;
    this.endTime = endTime;
    this.weekdays = weekdays;
    this.occurrences = occurrences;
    this.untilDate = untilDate;
    if (this.weekdays.isEmpty()) {
      throw new IllegalArgumentException("Event series must have at least one weekday.");
    }
  }

  @Override
  public void execute(CalendarController controller, TextualView view) throws IOException {
    Calendar activeCal = controller.getActiveCalendar();
    ZoneId zone = activeCal.getZoneId();

    String seriesId = UUID.randomUUID().toString();
    int count = 0;
    LocalDate currentDate = this.startDate;
    while (true) {
      if (this.occurrences != null && count >= this.occurrences) {
        break;
      }
      if (this.untilDate != null && currentDate.isAfter(this.untilDate)) {
        break;
      }

      if (this.weekdays.contains(currentDate.getDayOfWeek())) {
        ZonedDateTime startDateTime = currentDate.atTime(this.startTime).atZone(zone);
        ZonedDateTime endDateTime = currentDate.atTime(this.endTime).atZone(zone);

        Event event = Event.newBuilder()
            .subject(subject)
            .start(startDateTime)
            .end(endDateTime)
            .seriesId(seriesId)
            .build();

        activeCal.addEvent(event);
        count++;
      }
      currentDate = currentDate.plusDays(1);
    }
    if (count == 0) {
      throw new IllegalArgumentException("No events created. Check your start date and weekdays.");
    }
    view.displayLine("Event series created successfully (" + count + " events).");
  }
}