package calendar.model;

import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Concrete implementation of the CalendarApplication.
 * Uses a HashMap to store and manage multiple Calendar objects.
 */
public class CalendarApplicationImpl implements CalendarApplication {

  /**
   * The main data structure for the app.
   * Stores all calendars, mapped by their unique name.
   */
  private final Map<String, Calendar> calendarsByName;

  /**
   * implementation class.
   */
  public CalendarApplicationImpl() {
    this.calendarsByName = new HashMap<>();
  }

  @Override
  public void createCalendar(String name, ZoneId zone) {
    if (name == null || zone == null) {
      throw new IllegalArgumentException("Name and ZoneId cannot be null.");
    }
    if (this.calendarsByName.containsKey(name)) {
      throw new IllegalArgumentException("A calendar with this name already exists: " + name);
    }

    Calendar newCalendar = new CalendarImpl(name, zone);
    this.calendarsByName.put(name, newCalendar);
  }

  @Override
  public Calendar getCalendar(String name) {
    Calendar cal = this.calendarsByName.get(name);
    if (cal == null) {
      throw new IllegalArgumentException("No calendar found with name: " + name);
    }
    return cal;
  }

  @Override
  public void updateCalendarName(String oldName, String newName) {
    if (newName == null || newName.isBlank()) {
      throw new IllegalArgumentException("New name cannot be null or empty.");
    }
    if (this.calendarsByName.containsKey(newName)) {
      throw new IllegalArgumentException("A calendar with this name already exists: " + newName);
    }

    Calendar cal = getCalendar(oldName);
    cal.setName(newName);
    this.calendarsByName.remove(oldName);
    this.calendarsByName.put(newName, cal);
  }

  @Override
  public Set<String> getCalendarNames() {
    return Set.copyOf(this.calendarsByName.keySet());
  }
}