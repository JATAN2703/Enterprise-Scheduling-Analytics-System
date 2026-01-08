package calendar.controller.commands;

import calendar.controller.CalendarController;
import calendar.model.Calendar;
import calendar.model.CalendarApplication;
import calendar.model.Event;
import calendar.view.TextualView;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Command to copy a single, specific event to a target calendar.
 * Command: copy event &lt;eventName&gt; on &lt;dateTime&gt;
 * --target &lt;calendarName&gt; to &lt;dateTime&gt;
 */
public class CopyEventCommand implements CalendarCommand {

  private final String eventName;
  private final LocalDateTime ldtEventStart;
  private final String targetCalName;
  private final LocalDateTime ldtTargetStart;

  /**
   * Constructs a command to copy a single event.
   *
   * @param eventName      The name of the event to copy.
   * @param ldtEventStart  The naive start time of the event to copy (from parser).
   * @param targetCalName  The name of the target calendar.
   * @param ldtTargetStart The new naive start time for the copied event (from parser).
   */
  public CopyEventCommand(String eventName, LocalDateTime ldtEventStart,
                          String targetCalName, LocalDateTime ldtTargetStart) {
    this.eventName = eventName;
    this.ldtEventStart = ldtEventStart;
    this.targetCalName = targetCalName;
    this.ldtTargetStart = ldtTargetStart;
  }

  @Override
  public void execute(CalendarController controller, TextualView view) throws IOException {
    CalendarApplication app = controller.getAppModel();
    Calendar activeCal = controller.getActiveCalendar();
    Calendar targetCal = app.getCalendar(this.targetCalName);
    ZoneId sourceZone = activeCal.getZoneId();
    ZoneId targetZone = targetCal.getZoneId();

    ZonedDateTime zdtEventStart = this.ldtEventStart.atZone(sourceZone);
    List<Event> eventsToCopy = activeCal.findEvents(this.eventName, zdtEventStart);
    if (eventsToCopy.isEmpty()) {
      throw new IllegalArgumentException("No event found to copy.");
    }
    Event eventToCopy = eventsToCopy.get(0);

    Duration duration = Duration.between(eventToCopy.getStart(), eventToCopy.getEnd());
    ZonedDateTime newEventStart = this.ldtTargetStart.atZone(targetZone);
    ZonedDateTime newEventEnd = newEventStart.plus(duration);

    Event newEvent = Event.newBuilder(eventToCopy)
        .start(newEventStart)
        .end(newEventEnd)
        .seriesId(UUID.randomUUID().toString())
        .build();

    targetCal.addEvent(newEvent);
    view.displayLine("Event copied successfully to " + targetCalName);
  }
}