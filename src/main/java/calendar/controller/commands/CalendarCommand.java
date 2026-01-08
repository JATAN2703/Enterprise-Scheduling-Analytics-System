
package calendar.controller.commands;

import calendar.controller.CalendarController;
import calendar.view.TextualView;
import java.io.IOException;

/**
 * Represents a single command to be executed on the calendar.
 * This is the interface for the Command Design Pattern.
 */
public interface CalendarCommand {

  /**
   * Executes this command.
   *
   * @param controller The calendar controller to operate on.
   * @param view   The Appendable (view) to write any results to.
   * @throws IOException              if writing to the output fails.
   * @throws IllegalArgumentException if the command's arguments are invalid
   *     or the model rejects the operation.
   */
  void execute(CalendarController controller, TextualView view) throws IOException;
}