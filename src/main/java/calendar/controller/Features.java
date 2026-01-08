package calendar.controller;

import calendar.model.Event;
import calendar.model.EventStatus;
import calendar.model.LocationType;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * The contract for features supported by the Calendar GUI Controller.
 * These methods are callbacks invoked by the View.
 */
public interface Features {

  /**
   * Creates a new calendar.
   *
   * @param name The name of the calendar.
   * @param timezone The timezone ID.
   */
  void createNewCalendar(String name, String timezone);

  /**
   * Switches the active calendar context.
   *
   * @param name The name of the calendar to switch to.
   */
  void switchCalendar(String name);

  /**
   * Advances the view to the next month.
   */
  void nextMonth();

  /**
   * Moves the view to the previous month.
   */
  void previousMonth();

  /**
   * Selects a specific day to view details.
   *
   * @param date The date selected.
   */
  void selectDay(LocalDate date);

  /**
   * Creates a single (non-recurring) event.
   *
   * @param subject The subject.
   * @param startDate The start date.
   * @param endDate The end date.
   * @param start The start time.
   * @param end The end time.
   * @param type The location type (Physical/Online).
   * @param location The location.
   * @param description The description.
   * @param status The visibility status.
   */
  void createEvent(String subject, LocalDate startDate, LocalDate endDate, LocalTime start,
                   LocalTime end, LocationType type, String location, String description,
                   EventStatus status);

  /**
   * Creates a recurring event series.
   *
   * @param subject The subject.
   * @param startRecur The start date of the series.
   * @param start The start time.
   * @param end The end time.
   * @param days The days of the week.
   * @param occurrences The count limit (optional).
   * @param until The end date limit (optional).
   * @param type The location type (Physical/Online).
   * @param location The location.
   * @param description The description.
   * @param status The visibility status.
   */
  void createRecurringEvent(String subject, LocalDate startRecur, LocalTime start, LocalTime end,
                            List<DayOfWeek> days, Integer occurrences, LocalDate until,
                            LocationType type, String location, String description,
                            EventStatus status);

  /**
   * Updates an existing event or series.
   *
   * @param original The original event to update.
   * @param subject The new subject.
   * @param startDate The new start date.
   * @param endDate The new end date.
   * @param start The new start time.
   * @param end The new end time.
   * @param type The location type (Physical/Online).
   * @param location The new location.
   * @param description The new description.
   * @param status The new status.
   * @param applyToSeries Whether to apply changes to the entire series.
   */
  void updateEvent(Event original, String subject, LocalDate startDate, LocalDate endDate,
                   LocalTime start, LocalTime end, LocationType type, String location,
                   String description, EventStatus status, boolean applyToSeries);


  /**
   * Deletes an event.
   *
   * @param event The event to delete.
   */
  void deleteEvent(Event event);

  /**
   * Exports the current calendar to a file.
   *
   * @param filename The destination filename.
   */
  void exportCalendar(String filename);

  /**
   * Copies an event to another calendar.
   *
   * @param event The event to copy.
   * @param targetCalendarName The target calendar name.
   * @param targetDate The target date.
   */
  void copyEvent(Event event, String targetCalendarName, LocalDate targetDate);

  /**
   * Checks availability for a specific time.
   *
   * @param date The date to check.
   * @param time The time to check.
   */
  void checkAvailability(LocalDate date, LocalTime time);

  /**
   * Searches for events matching a query.
   *
   * @param query The search string.
   */
  void searchEvents(String query);

  /**
   * Displays the analytics dashboard for a date range.
   *
   * @param startDate The start date of the range.
   * @param endDate The end date of the range.
   */
  void showDashboard(LocalDate startDate, LocalDate endDate);
}