package calendar.controller.commands;

import calendar.controller.CalendarController;
import calendar.model.Calendar;
import calendar.model.CalendarApplication;
import calendar.view.TextualView;
import java.io.IOException;
import java.time.ZoneId;

/**
 * Command to edit the properties of an existing calendar.
 */
public class EditCalendarCommand implements CalendarCommand {

  private final String calendarName;
  private final String property;
  private final Object newValue;

  /**
   * Constructs a command to edit a calendar.
   *
   * @param name     the name of the calendar to edit
   * @param property the property to change (e.g., "name" or "timezone")
   * @param value    the new value
   */
  public EditCalendarCommand(String name, String property, Object value) {
    this.calendarName = name;
    this.property = property;
    this.newValue = value;
  }

  @Override
  public void execute(CalendarController controller, TextualView view) throws IOException {
    CalendarApplication app = controller.getAppModel();

    switch (this.property) {
      case "name":
        app.updateCalendarName(this.calendarName, (String) this.newValue);
        view.displayLine("Calendar name updated to '" + this.newValue + "'.");
        break;
      case "timezone":

        Calendar cal = app.getCalendar(this.calendarName);
        cal.setZoneId((ZoneId) this.newValue);
        view.displayLine("Calendar timezone updated to '" + this.newValue + "'.");
        break;
      default:

        throw new IllegalArgumentException("Invalid calendar property: " + this.property);
    }
  }
}