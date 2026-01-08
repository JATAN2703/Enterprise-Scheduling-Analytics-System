package calendar.model;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents a single calendar event.
 * This class is a "data class" and holds the state of an event.
 * It uses a Builder pattern for flexible construction.
 */
public class EventImpl implements Event {

  private final String subject;
  private final ZonedDateTime start;
  private final ZonedDateTime end;

  private final String location;
  private final String description;
  private final EventStatus status;

  private final String seriesId;
  private final LocationType locationType;

  /**
   * Private constructor. Only the internal Builder can call this.
   */
  private EventImpl(Builder builder) {
    this.subject = builder.subject;
    this.start = builder.start;
    this.end = builder.end;
    this.location = builder.location;
    this.description = builder.description;
    this.status = (builder.status == null) ? EventStatus.PUBLIC : builder.status;
    this.seriesId = (builder.seriesId == null) ? UUID.randomUUID().toString() : builder.seriesId;
    this.locationType = (builder.locationType == null)
        ? LocationType.PHYSICAL : builder.locationType;
  }


  @Override
  public String getSubject() {
    return subject;
  }

  @Override
  public ZonedDateTime getStart() {
    return start;
  }

  @Override
  public ZonedDateTime getEnd() {
    return end;
  }

  @Override
  public String getLocation() {
    return location;
  }

  @Override
  public String getDescription() {
    return description;
  }

  @Override
  public EventStatus getStatus() {
    return status;
  }

  @Override
  public String getSeriesId() {
    return seriesId;
  }

  @Override
  public LocationType getLocationType() {
    return locationType;
  }


  @Override
  public boolean isOnDate(LocalDate date) {
    LocalDate startDate = start.toLocalDate();
    LocalDate endDate = end.toLocalDate();
    return !date.isBefore(startDate) && (date.isBefore(endDate) || date.equals(endDate));
  }

  @Override
  public boolean overlapsWith(ZonedDateTime dateTime) {
    return !dateTime.isBefore(this.start) && dateTime.isBefore(this.end);
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Event)) {
      return false;
    }
    Event event = (Event) o;
    return subject.equals(event.getSubject())
        && start.isEqual(event.getStart())
        && end.isEqual(event.getEnd());
  }

  @Override
  public int hashCode() {
    return Objects.hash(subject, start, end);
  }

  @Override
  public String toString() {
    return String.format("Event: '%s' from %s to %s", subject, start, end);
  }


  /**
   * Creates a new, empty Builder.
   *
   * @return A new Builder instance.
   */
  public static Builder newBuilder() {
    return new Builder();
  }

  /**
   * Creates a new Builder pre-populated with an existing event's data.
   *
   * @param original The event to copy data from.
   * @return A new Builder instance.
   */
  public static Builder newBuilder(Event original) {
    return new Builder(original);
  }


  /**
   * The static inner Builder class for Event.
   */
  public static class Builder {

    private String subject;
    private ZonedDateTime start;
    private ZonedDateTime end;
    private String location;
    private String description;
    private EventStatus status;
    private String seriesId;
    private LocationType locationType;

    /**
     * Default constructor, sets defaults.
     */
    public Builder() {
      this.status = EventStatus.PUBLIC;
      this.locationType = LocationType.PHYSICAL;
    }

    /**
     * "Copy" constructor, pre-populates from an existing event.
     */
    public Builder(Event original) {
      this.subject = original.getSubject();
      this.start = original.getStart();
      this.end = original.getEnd();
      this.location = original.getLocation();
      this.description = original.getDescription();
      this.status = original.getStatus();
      this.seriesId = original.getSeriesId();
      this.locationType = original.getLocationType();
    }


    /**
     * Sets the subject of the event.
     *
     * @param subject the event subject
     * @return the builder instance
     */
    public Builder subject(String subject) {
      this.subject = subject;
      return this;
    }

    /**
     * Sets the start time of the event.
     *
     * @param start the start time
     * @return the builder instance
     */
    public Builder start(ZonedDateTime start) {
      this.start = start;
      return this;
    }

    /**
     * Sets the end time of the event.
     *
     * @param end the end time
     * @return the builder instance
     */
    public Builder end(ZonedDateTime end) {
      this.end = end;
      return this;
    }

    /**
     * Sets the location of the event.
     *
     * @param location the event location
     * @return the builder instance
     */
    public Builder location(String location) {
      this.location = location;
      return this;
    }

    /**
     * Sets the description of the event.
     *
     * @param description the event description
     * @return the builder instance
     */
    public Builder description(String description) {
      this.description = description;
      return this;
    }

    /**
     * Sets the status of the event.
     *
     * @param status the event status
     * @return the builder instance
     */
    public Builder status(EventStatus status) {
      this.status = status;
      return this;
    }

    /**
     * Sets the series ID for recurring events.
     *
     * @param seriesId the series ID
     * @return the builder instance
     */
    public Builder seriesId(String seriesId) {
      this.seriesId = seriesId;
      return this;
    }

    /**
     * Sets the location type of the event (Physical/Online).
     *
     * @param locationType the location type
     * @return the builder instance
     */
    public Builder locationType(LocationType locationType) {
      this.locationType = locationType;
      return this;
    }

    /**
     * Sets the event as an all-day event on the specified date.
     *
     * @param date the date for the all-day event
     * @return the builder instance
     */
    public Builder allDayOn(LocalDate date, ZoneId zone) {
      this.start = date.atTime(8, 0).atZone(zone);
      this.end = date.atTime(17, 0).atZone(zone);
      return this;
    }

    /**
     * Builds the final Event object.
     *
     * @return A new, immutable Event object.
     */
    public Event build() {
      if (subject == null || subject.isBlank()) {
        throw new IllegalArgumentException("Subject cannot be null or empty.");
      }
      if (start == null || end == null) {
        throw new IllegalArgumentException("Start and end times cannot be null.");
      }
      if (end.isBefore(start)) {
        throw new IllegalArgumentException("Event end time cannot be before start time.");
      }

      return new EventImpl(this);
    }
  }
}