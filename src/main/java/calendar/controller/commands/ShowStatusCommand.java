package calendar.controller.commands;

import calendar.controller.CalendarController;
import calendar.model.Calendar;
import calendar.view.TextualView;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * ShowStatusCommand class.
 */
public class ShowStatusCommand implements CalendarCommand {

  private final LocalDateTime ldt;

  /**
   * Constructor for ShowStatusCommand.
   *
   * @param dateTime the date and time to check status for
   */
  public ShowStatusCommand(LocalDateTime dateTime) {
    this.ldt = dateTime;
  }

  @Override
  public void execute(CalendarController controller, TextualView view) throws IOException {
    Calendar activeCal = controller.getActiveCalendar();
    ZoneId zone = activeCal.getZoneId();

    ZonedDateTime zdt = this.ldt.atZone(zone);

    if (activeCal.isBusy(zdt)) {
      view.displayLine("busy");
    } else {
      view.displayLine("available");
    }
  }
}