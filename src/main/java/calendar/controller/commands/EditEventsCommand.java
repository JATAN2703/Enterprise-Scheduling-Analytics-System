package calendar.controller.commands;

import calendar.controller.CalendarController;
import calendar.model.Calendar;
import calendar.model.Event;
import calendar.view.TextualView;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Command to edit multiple events in a series starting from a specific event.
 */
public class EditEventsCommand extends AbstractEditCommand {

  /**
   * Constructs an EditEventsCommand.
   *
   * @param subject the event subject
   * @param start the event start time
   * @param property the property to edit
   * @param newValue the new value for the property
   */
  public EditEventsCommand(String subject, LocalDateTime start,
                           String property, Object newValue) {
    super(subject, start, property, newValue);
  }

  @Override
  public void execute(CalendarController controller, TextualView view) throws IOException {
    Calendar activeCal = controller.getActiveCalendar();
    Event rootEvent = findUniqueEvent(controller);

    String seriesId = rootEvent.getSeriesId();
    if (seriesId == null) {
      Event newEvent = createModifiedEvent(rootEvent);
      if (propertyToChange.equals("start")) {
        newEvent = Event.newBuilder(newEvent).seriesId(null).build();
      }
      activeCal.updateEvent(rootEvent, newEvent);
      view.displayLine("Event updated successfully (was not part of a series).");
      return;
    }

    boolean isStartTimeChange = propertyToChange.equals("start");
    String newSeriesId = isStartTimeChange ? UUID.randomUUID().toString() : seriesId;
    List<Event> allSeriesEvents = activeCal.findEventsBySeries(seriesId);
    int eventsChanged = 0;

    for (Event oldEvent : allSeriesEvents) {
      if (oldEvent.getStart().isAfter(rootEvent.getStart())
          || oldEvent.getStart().isEqual(rootEvent.getStart())) {

        Event newEvent = createModifiedEvent(oldEvent);
        if (isStartTimeChange) {
          newEvent = Event.newBuilder(newEvent).seriesId(newSeriesId).build();
        }
        activeCal.updateEvent(oldEvent, newEvent);
        eventsChanged++;
      }
    }

    view.displayLine(String.format("Updated %d events in the series starting from %s.",
        eventsChanged, rootEvent.getStart().toLocalDate()));
  }
}