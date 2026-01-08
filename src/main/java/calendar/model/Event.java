package calendar.model;

import java.time.LocalDate;
import java.time.ZonedDateTime;

/**
 * This interface represents a single calendar event, hiding the implementation.
 * It provides all the necessary getter methods for the controller and view
 * without exposing how the data is stored.
 *
 * <p>This interface defines the contract for calendar events in the system.
 */
public interface Event {

  /**
   * Returns the subject of the event.
   *
   * @return the event subject
   */
  String getSubject();

  /**
   * Returns the start date and time of the event.
   *
   * @return the event start time
   */
  ZonedDateTime getStart();

  /**
   * Returns the end date and time of the event.
   *
   * @return the event end time
   */
  ZonedDateTime getEnd();

  /**
   * Returns the location of the event.
   *
   * @return the event location
   */
  String getLocation();

  /**
   * Returns the description of the event.
   *
   * @return the event description
   */
  String getDescription();

  /**
   * Returns the status of the event.
   *
   * @return the event status
   */
  EventStatus getStatus();

  /**
   * Returns the series ID for recurring events.
   *
   * @return the series ID
   */
  String getSeriesId();

  /**
   * Gets the type of location (Physical or Online).
   *
   * @return the location type.
   */
  LocationType getLocationType();

  /**
   * Checks if the event occurs on the given date.
   *
   * @param date the date to check
   * @return true if the event occurs on the date
   */
  boolean isOnDate(LocalDate date);

  /**
   * Checks if the event overlaps with the given date and time.
   *
   * @param dateTime the date and time to check
   * @return true if the event overlaps
   */
  boolean overlapsWith(ZonedDateTime dateTime);

  /**
   * Creates a new, empty Builder.
   *
   * @return A new Builder instance.
   */
  static EventImpl.Builder newBuilder() {
    return new EventImpl.Builder();
  }

  /**
   * Creates a new Builder pre-populated with an existing event's data.
   *
   * @param original The event to copy data from.
   * @return A new Builder instance.
   */
  static EventImpl.Builder newBuilder(Event original) {
    return new EventImpl.Builder(original);
  }
}