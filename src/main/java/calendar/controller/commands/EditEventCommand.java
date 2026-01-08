package calendar.controller.commands;

import calendar.controller.CalendarController;
import calendar.model.Calendar;
import calendar.model.Event;
import calendar.view.TextualView;
import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Command to edit a single event.
 */
public class EditEventCommand extends AbstractEditCommand {

  /**
   * Constructs an EditEventCommand.
   *
   * @param subject the event subject
   * @param start the event start time
   * @param property the property to edit
   * @param newValue the new value for the property
   */
  public EditEventCommand(String subject, LocalDateTime start,
                          String property, Object newValue) {
    super(subject, start, property, newValue);
  }

  @Override
  public void execute(CalendarController controller, TextualView view) throws IOException {
    Calendar activeCal = controller.getActiveCalendar();
    Event oldEvent = findUniqueEvent(controller);
    Event newEvent = createModifiedEvent(oldEvent);

    if (propertyToChange.equals("start")) {
      newEvent = Event.newBuilder(newEvent).seriesId(null).build();
    }

    activeCal.updateEvent(oldEvent, newEvent);
    view.displayLine("Event updated successfully.");
  }
}