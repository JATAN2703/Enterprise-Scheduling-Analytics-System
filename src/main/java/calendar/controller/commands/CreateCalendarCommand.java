package calendar.controller.commands;

import calendar.controller.CalendarController;
import calendar.model.CalendarApplication;
import calendar.view.TextualView;
import java.io.IOException;
import java.time.ZoneId;

/**
 * Command to create a new, named calendar.
 */
public class CreateCalendarCommand implements CalendarCommand {

  private final String name;
  private final ZoneId zone;

  /**
   * Constructs a command to create a calendar.
   *
   * @param name the name of the new calendar
   * @param zone the timezone for the new calendar
   */
  public CreateCalendarCommand(String name, ZoneId zone) {
    this.name = name;
    this.zone = zone;
  }

  @Override
  public void execute(CalendarController controller, TextualView view) throws IOException {
    CalendarApplication app = controller.getAppModel();

    app.createCalendar(name, zone);

    view.displayLine("Calendar '" + name + "' created.");
  }
}