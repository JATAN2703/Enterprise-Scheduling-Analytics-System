package calendar.controller.commands;

import calendar.controller.CalendarController;
import calendar.model.Calendar;
import calendar.util.CalendarExporter;
import calendar.util.IcsExporter;
import calendar.view.TextualView;
import java.io.IOException;

/**
 * Command class to export calendar events to either CSV or iCal format.
 */
public class ExportCalendarCommand implements CalendarCommand {

  private final String fileName;

  /**
   * Constructs an ExportCalendarCommand.
   *
   * @param fileName the name of the file to export to (must end in .csv or .ical)
   */
  public ExportCalendarCommand(String fileName) {
    if (fileName == null || (!fileName.endsWith(".csv") && !fileName.endsWith(".ical"))) {
      throw new IllegalArgumentException("Invalid file name. Must end with .csv or .ical");
    }
    this.fileName = fileName;
  }

  @Override
  public void execute(CalendarController controller, TextualView view) throws IOException {
    Calendar activeCal = controller.getActiveCalendar();
    view.displayLine("Exporting calendar '" + activeCal.getName() + "' to " + fileName + "...");

    String absolutePath = "";

    if (this.fileName.endsWith(".csv")) {
      CalendarExporter exporter = new CalendarExporter();
      absolutePath = exporter.exportToCsv(activeCal.getAllEvents(), this.fileName);

    } else if (this.fileName.endsWith(".ical")) {
      IcsExporter exporter = new IcsExporter();
      absolutePath = exporter.exportToIcs(activeCal, this.fileName);
    }

    view.displayLine("Successfully exported " + activeCal.getAllEvents().size()
        + " events to:");
    view.displayLine(absolutePath);
  }
}