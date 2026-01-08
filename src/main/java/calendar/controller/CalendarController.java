package calendar.controller;

import calendar.model.Calendar;
import calendar.model.CalendarApplication;
import java.io.IOException;

/**
 * Interface for the Calendar Controller (the "C" in MVC).
 * It abstracts the source of input and destination of output.
 */
public interface CalendarController {

  /**
   * Starts the controller, reading commands from its
   * Readable source and writing output to its Appendable sink.
   *
   * @throws IOException if an I/O error occurs.
   * @throws IllegalStateException if the input source ends
   *     without a required 'exit' command.
   */
  void run() throws IOException;

  /**
   * Gets the main application model (for managing all calendars).
   *
   * @return the CalendarApplication instance.
   */
  CalendarApplication getAppModel();

  /**
   * Sets the currently active calendar by its name.
   *
   * @param name the name of the calendar to switch to.
   */
  void setActiveCalendar(String name);

  /**
   * Gets the currently active calendar.
   *
   * @return the active Calendar object.
   * @throws IllegalStateException if no calendar is currently in use.
   */
  Calendar getActiveCalendar();
}