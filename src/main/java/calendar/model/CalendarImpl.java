package calendar.model;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete implementation of the Calendar model.
 * Manages a list of events and enforces business rules.
 */
public class CalendarImpl implements Calendar {

  private final List<Event> events;
  private String name;
  private ZoneId zone;

  /**
   * Constructs a new calendar with a name and timezone.
   *
   * @param name the name of the calendar
   * @param zone the timezone for this calendar
   */
  public CalendarImpl(String name, ZoneId zone) {
    if (name == null || zone == null) {
      throw new IllegalArgumentException("Name and ZoneId cannot be null.");
    }
    this.name = name;
    this.zone = zone;
    this.events = new ArrayList<>();
  }

  /**
   * Checks if a new event conflicts with any existing event.
   */
  private boolean isConflict(Event newEvent) {
    for (Event existing : this.events) {
      if (existing.getSubject().equals(newEvent.getSubject())
          && existing.getStart().isEqual(newEvent.getStart())
          && existing.getEnd().isEqual(newEvent.getEnd())) {
        return true;
      }
    }
    return false;
  }

  /**
   * Checks if an event (for an update) conflicts with any *other* event.
   *
   * @param newEvent       The new event details.
   * @param oldEventToIgnore The event being updated (to exclude from check).
   */
  private boolean isConflict(Event newEvent, Event oldEventToIgnore) {
    for (Event existing : this.events) {
      if (existing.equals(oldEventToIgnore)) {
        continue;
      }
      if (existing.getSubject().equals(newEvent.getSubject())
          && existing.getStart().isEqual(newEvent.getStart())
          && existing.getEnd().isEqual(newEvent.getEnd())) {
        return true;
      }
    }
    return false;
  }


  @Override
  public void addEvent(Event event) throws IllegalArgumentException {
    if (isConflict(event)) {
      throw new IllegalArgumentException(
          "Event conflict: An event with the same subject, start, and end already exists.");
    }
    this.events.add(event);
  }

  @Override
  public List<Event> findEvents(String subject, ZonedDateTime start) {
    return this.events.stream()
        .filter(e -> e.getSubject().equals(subject) && e.getStart().isEqual(start))
        .collect(Collectors.toList());
  }

  @Override
  public List<Event> getEventsOn(LocalDate date) {
    return this.events.stream()
        .filter(e -> e.isOnDate(date))
        .sorted(java.util.Comparator.comparing(Event::getStart))
        .collect(Collectors.toList());
  }

  @Override
  public List<Event> getEventsInRange(ZonedDateTime startRange, ZonedDateTime endRange) {
    return this.events.stream()
        .filter(e -> {

          boolean eventStartsAfterRangeEnds = e.getStart().isAfter(endRange);
          boolean eventEndsBeforeRangeStarts = e.getEnd().isBefore(startRange);

          return !eventStartsAfterRangeEnds && !eventEndsBeforeRangeStarts;

        })
        .sorted(java.util.Comparator.comparing(Event::getStart))
        .collect(Collectors.toList());
  }

  @Override
  public List<Event> findEventsBySeries(String seriesId) {
    if (seriesId == null) {
      return List.of();
    }
    return this.events.stream()
        .filter(e -> seriesId.equals(e.getSeriesId()))
        .sorted(java.util.Comparator.comparing(Event::getStart))
        .collect(Collectors.toList());
  }

  @Override
  public List<Event> getAllEvents() {
    return new ArrayList<>(this.events);
  }

  @Override
  public boolean isBusy(ZonedDateTime dateTime) {
    return this.events.stream().anyMatch(e -> e.overlapsWith(dateTime));
  }

  @Override
  public void updateEvent(Event oldEvent, Event newEvent) throws IllegalArgumentException {
    int index = -1;
    for (int i = 0; i < this.events.size(); i++) {
      if (this.events.get(i).equals(oldEvent)) {
        index = i;
        break;
      }
    }
    if (index == -1) {
      throw new IllegalArgumentException("Event to update not found.");
    }

    if (isConflict(newEvent, oldEvent)) {
      throw new IllegalArgumentException(
          "Update failed: New event details conflict with another existing event.");
    }

    this.events.set(index, newEvent);
  }



  @Override
  public String getName() {
    return this.name;
  }

  @Override
  public ZoneId getZoneId() {
    return this.zone;
  }

  @Override
  public void setName(String name) {
    this.name = name;
  }

  @Override
  public void setZoneId(ZoneId zone) {
    this.zone = zone;
  }
}