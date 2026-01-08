package calendar.controller.commands;

import calendar.controller.CalendarController;
import calendar.view.TextualView;
import java.io.IOException;

/**
 * Command to set the "active" calendar in the controller.
 */
public class UseCalendarCommand implements CalendarCommand {

  private final String name;

  /**
   * Constructs a command to switch the active calendar.
   *
   * @param name the name of the calendar to use
   */
  public UseCalendarCommand(String name) {
    this.name = name;
  }

  @Override
  public void execute(CalendarController controller, TextualView view) throws IOException {
    controller.setActiveCalendar(name);

    view.displayLine("Now using calendar: " + name);
  }
}