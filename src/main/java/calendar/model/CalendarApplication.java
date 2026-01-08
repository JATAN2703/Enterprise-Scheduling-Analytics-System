package calendar.model;

import java.time.ZoneId;
import java.util.Set;

/**
 * Represents the top-level application model.
 * Manages all named calendars, as required by A5.
 */
public interface CalendarApplication {

  /**
   * Creates a new, empty calendar with a unique name and timezone.
   *
   * @param name the unique name for the new calendar
   * @param zone the ZoneId for the new calendar
   * @throws IllegalArgumentException if the name already exists
   */
  void createCalendar(String name, ZoneId zone);

  /**
   * Retrieves a specific calendar by its unique name.
   *
   * @param name the name of the calendar to find
   * @return the Calendar object
   * @throws IllegalArgumentException if no calendar with that name is found
   */
  Calendar getCalendar(String name);

  /**
   * Updates the name of an existing calendar.
   *
   * @param oldName the current unique name of the calendar
   * @param newName the new unique name to set
   * @throws IllegalArgumentException if oldName is not found or newName already exists
   */
  void updateCalendarName(String oldName, String newName);

  /**
   * Returns a set of all calendar names currently in the application.
   * Necessary for the GUI to populate selection lists.
   *
   * @return a Set of calendar names.
   */
  Set<String> getCalendarNames();


}