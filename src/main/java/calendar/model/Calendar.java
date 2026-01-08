package calendar.model;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * This interface represents the "Model" of MVC Calendar application.
 * It defines all the business logic and operations, depending only on
 * abstractions (like Event), not concrete classes.
 */
public interface Calendar {

  /**
   * Adds a new event to the calendar.
   *
   * @param event The event to add.
   * @throws IllegalArgumentException if the event conflicts with an existing event.
   */
  void addEvent(Event event) throws IllegalArgumentException;

  /**
   * Finds all events matching a subject and start time.
   *
   * @param subject The event's subject.
   * @param start   The event's start time.
   * @return A list of matching Event objects.
   */
  List<Event> findEvents(String subject, ZonedDateTime start);

  /**
   * Retrieves all events that occur on a specific date.
   *
   * @param date The date to query.
   * @return A list of events for that day.
   */
  List<Event> getEventsOn(LocalDate date);

  /**
   * Retrieves all events that start, end, or are in progress
   * within a given time range.
   *
   * @param startRange The start of the time range.
   * @param endRange   The end of the time range.
   * @return A list of events in that range.
   */
  List<Event> getEventsInRange(ZonedDateTime startRange, ZonedDateTime endRange);

  /**
   * Finds all events belonging to the same recurring series.
   *
   * @param seriesId The unique ID of the event series.
   * @return A list of events in that series.
   */
  List<Event> findEventsBySeries(String seriesId);

  /**
   * Returns a list of all events currently in the calendar.
   *
   * @return A list of all events.
   */
  List<Event> getAllEvents();

  /**
   * Checks if the user is busy at a specific date and time.
   *
   * @param dateTime The date and time to check.
   * @return true if an event is scheduled, false otherwise.
   */
  boolean isBusy(ZonedDateTime dateTime);

  /**
   * Updates an existing event.
   * Replaces oldEvent with newEvent.
   *
   * @param oldEvent The event to be replaced.
   * @param newEvent The new event data.
   * @throws IllegalArgumentException if newEvent conflicts with *another*
   *     existing event.
   */
  void updateEvent(Event oldEvent, Event newEvent) throws IllegalArgumentException;

  /**
   * Gets the name of this calendar.
   *
   * @return the calendar name
   */
  String getName();

  /**
   * Gets the timezone of this calendar.
   *
   * @return the calendar timezone
   */
  ZoneId getZoneId();

  /**
   * Sets the name of this calendar.
   *
   * @param name the new calendar name
   */
  void setName(String name);

  /**
   * Sets the timezone of this calendar.
   *
   * @param zone the new calendar timezone
   */
  void setZoneId(ZoneId zone);
}