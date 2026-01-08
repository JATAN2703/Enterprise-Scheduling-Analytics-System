package calendar.controller.commands;

import calendar.controller.CalendarController;
import calendar.model.Calendar;
import calendar.model.Event;
import calendar.model.EventImpl;
import calendar.model.EventStatus;
import calendar.view.TextualView;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * An abstract base class for all edit commands.
 * Now identifies events by subject and naive start time.
 */
public abstract class AbstractEditCommand implements CalendarCommand {

  protected final String subject;
  protected final LocalDateTime ldtStart;

  protected final String propertyToChange;
  protected final Object newValue;

  /**
   * Constructor for all edit commands.
   *
   */
  public AbstractEditCommand(String subject, LocalDateTime start,
                             String propertyToChange, Object newValue) {
    this.subject = subject;
    this.ldtStart = start;
    this.propertyToChange = propertyToChange;
    this.newValue = newValue;
  }

  /**
   * Helper to find the unique event in the *active* calendar.
   * This method performs the timezone conversion.
   */
  protected Event findUniqueEvent(CalendarController controller) {
    Calendar activeCal = controller.getActiveCalendar();
    ZoneId zone = activeCal.getZoneId();

    ZonedDateTime zdtStart = this.ldtStart.atZone(zone);

    List<Event> foundEvents = activeCal.findEvents(this.subject, zdtStart);

    if (foundEvents.isEmpty()) {
      throw new IllegalArgumentException(
          "Edit failed: Event not found with subject '" + this.subject
              + "' starting at '" + this.ldtStart + "'");
    }
    if (foundEvents.size() > 1) {
      throw new IllegalArgumentException(
          "Edit failed: Multiple events match this subject and start time. "
              + "Cannot uniquely identify event.");
    }
    return foundEvents.get(0);
  }

  /**
   * Helper method to create a new, modified Event.
   * This logic is now timezone-aware.
   */
  protected Event createModifiedEvent(Event original) {
    EventImpl.Builder builder = Event.newBuilder(original);

    switch (this.propertyToChange) {
      case "subject":
        builder.subject((String) this.newValue);
        break;
      case "start":
        LocalDateTime newLdtStart = (LocalDateTime) this.newValue;
        ZonedDateTime newStart = original.getStart()
            .with(newLdtStart.toLocalTime());
        builder.start(newStart);
        break;
      case "end":
        LocalDateTime newLdtEnd = (LocalDateTime) this.newValue;
        ZonedDateTime newEnd = original.getEnd()
            .with(newLdtEnd.toLocalTime());
        builder.end(newEnd);
        break;
      case "description":
        builder.description((String) this.newValue);
        break;
      case "location":
        builder.location((String) this.newValue);
        break;
      case "status":
        builder.status((EventStatus) this.newValue);
        break;
      default:
        throw new IllegalArgumentException("Unknown property: " + this.propertyToChange);
    }
    return builder.build();
  }

  @Override
  public abstract void execute(CalendarController controller, TextualView view) throws IOException;
}