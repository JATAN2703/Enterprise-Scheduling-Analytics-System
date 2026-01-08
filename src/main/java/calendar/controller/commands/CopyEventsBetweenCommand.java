package calendar.controller.commands;

import calendar.controller.CalendarController;
import calendar.model.Calendar;
import calendar.model.CalendarApplication;
import calendar.model.Event;
import calendar.view.TextualView;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Command to copy all events in a date range to a new start date in a target calendar.
 * Command: copy events between &lt;date&gt; and &lt;date&gt;
 * --target &lt;calendarName&gt; to &lt;date&gt;
 */
public class CopyEventsBetweenCommand implements CalendarCommand {

  private final LocalDate sourceStartDate;
  private final LocalDate sourceEndDate;
  private final String targetCalName;
  private final LocalDate targetStartDate;

  /**
   * Constructs a command to copy all events in a date range.
   *
   * @param sourceStartDate the start date of the range to copy from
   * @param sourceEndDate the end date of the range to copy from
   * @param targetCalName the name of the target calendar
   * @param targetStartDate the new start date for the copied events
   */
  public CopyEventsBetweenCommand(LocalDate sourceStartDate, LocalDate sourceEndDate,
                                  String targetCalName, LocalDate targetStartDate) {
    this.sourceStartDate = sourceStartDate;
    this.sourceEndDate = sourceEndDate;
    this.targetCalName = targetCalName;
    this.targetStartDate = targetStartDate;
  }

  @Override
  public void execute(CalendarController controller, TextualView view) throws IOException {
    CalendarApplication app = controller.getAppModel();
    Calendar activeCal = controller.getActiveCalendar();
    Calendar targetCal = app.getCalendar(this.targetCalName);
    ZoneId sourceZone = activeCal.getZoneId();
    ZoneId targetZone = targetCal.getZoneId();

    ZonedDateTime sourceRangeStart = sourceStartDate.atStartOfDay(sourceZone);
    ZonedDateTime sourceRangeEnd = sourceEndDate.plusDays(1).atStartOfDay(sourceZone);

    List<Event> eventsToCopy = activeCal.getEventsInRange(sourceRangeStart, sourceRangeEnd);
    if (eventsToCopy.isEmpty()) {
      view.displayLine("No events found in the specified range to copy.");
      return;
    }

    Map<String, String> seriesIdMap = new HashMap<>();

    int copyCount = 0;
    for (Event eventToCopy : eventsToCopy) {
      long dayOffset = ChronoUnit.DAYS.between(sourceStartDate,
          eventToCopy.getStart().toLocalDate());

      LocalTime originalStartTime = eventToCopy.getStart().toLocalTime();
      LocalTime originalEndTime = eventToCopy.getEnd().toLocalTime();

      LocalDate newEventDate = this.targetStartDate.plusDays(dayOffset);
      ZonedDateTime newEventStart = newEventDate.atTime(originalStartTime).atZone(targetZone);

      long durationDays = ChronoUnit.DAYS.between(
          eventToCopy.getStart().toLocalDate(),
          eventToCopy.getEnd().toLocalDate());
      ZonedDateTime newEventEnd = newEventDate.plusDays(durationDays)
          .atTime(originalEndTime)
          .atZone(targetZone);

      String oldSeriesId = eventToCopy.getSeriesId();
      String newSeriesId = seriesIdMap.computeIfAbsent(oldSeriesId,
          k -> UUID.randomUUID().toString());

      Event newEvent = Event.newBuilder(eventToCopy)
          .start(newEventStart)
          .end(newEventEnd)
          .seriesId(newSeriesId)
          .build();

      try {
        targetCal.addEvent(newEvent);
        copyCount++;
      } catch (IllegalArgumentException e) {
        view.displayLine("Could not copy event '" + newEvent.getSubject()
            + "' due to conflict in target calendar.");
      }
    }
    view.displayLine("Copied " + copyCount + " events to " + targetCalName);
  }
}