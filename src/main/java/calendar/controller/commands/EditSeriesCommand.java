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
 * Command class for 'edit series': Modifies all events in the entire series.
 */
public class EditSeriesCommand extends AbstractEditCommand {

  /**
   * Constructs an EditSeriesCommand.
   *
   * @param subject   the subject of the event series to edit
   * @param start     the start time of the first event in the series
   * @param property  the property to edit
   * @param newValue  the new value for the property
   */
  public EditSeriesCommand(String subject, LocalDateTime start,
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

    for (Event oldEvent : allSeriesEvents) {
      Event newEvent = createModifiedEvent(oldEvent);
      if (isStartTimeChange) {
        newEvent = Event.newBuilder(newEvent).seriesId(newSeriesId).build();
      }
      activeCal.updateEvent(oldEvent, newEvent);
    }

    view.displayLine(String.format("Updated all %d events in the series.",
        allSeriesEvents.size()));
  }
}