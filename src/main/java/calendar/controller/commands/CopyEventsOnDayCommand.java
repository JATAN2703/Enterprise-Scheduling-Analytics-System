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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * public class Command to copy all events on a specific day to a new day in a target calendar.
 * Command: copy events on &lt;date&gt; --target &lt;calendarName&gt; to &lt;date&gt;
 */
public class CopyEventsOnDayCommand implements CalendarCommand {

  private final LocalDate sourceDate;
  private final String targetCalName;
  private final LocalDate targetStartDate;

  /**
   * Constructs a command to copy all events on a specific day.
   *
   * @param sourceDate      The date to copy events from.
   * @param targetCalName   The name of the target calendar.
   * @param targetStartDate The new date for the copied events.
   */
  public CopyEventsOnDayCommand(LocalDate sourceDate, String targetCalName,
                                LocalDate targetStartDate) {
    this.sourceDate = sourceDate;
    this.targetCalName = targetCalName;
    this.targetStartDate = targetStartDate;
  }

  @Override
  public void execute(CalendarController controller, TextualView view) throws IOException {
    CalendarApplication app = controller.getAppModel();
    Calendar activeCal = controller.getActiveCalendar();
    Calendar targetCal = app.getCalendar(this.targetCalName);
    ZoneId targetZone = targetCal.getZoneId();

    List<Event> eventsToCopy = activeCal.getEventsOn(this.sourceDate);
    if (eventsToCopy.isEmpty()) {
      view.displayLine("No events found on " + sourceDate + " to copy.");
      return;
    }

    Map<String, String> seriesIdMap = new HashMap<>();

    int copyCount = 0;
    for (Event eventToCopy : eventsToCopy) {

      LocalTime originalStartTime = eventToCopy.getStart().toLocalTime();
      LocalTime originalEndTime = eventToCopy.getEnd().toLocalTime();

      ZonedDateTime newEventStart = this.targetStartDate
          .atTime(originalStartTime)
          .atZone(targetZone);

      ZonedDateTime newEventEnd = this.targetStartDate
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