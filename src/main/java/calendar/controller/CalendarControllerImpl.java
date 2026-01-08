package calendar.controller;

import calendar.controller.commands.CalendarCommand;
import calendar.controller.commands.CopyEventCommand;
import calendar.controller.commands.CopyEventsBetweenCommand;
import calendar.controller.commands.CopyEventsOnDayCommand;
import calendar.controller.commands.CreateCalendarCommand;
import calendar.controller.commands.CreateEventCommand;
import calendar.controller.commands.CreateEventSeriesCommand;
import calendar.controller.commands.EditCalendarCommand;
import calendar.controller.commands.EditEventCommand;
import calendar.controller.commands.EditEventsCommand;
import calendar.controller.commands.EditSeriesCommand;
import calendar.controller.commands.ExportCalendarCommand;
import calendar.controller.commands.PrintEventsInRangeCommand;
import calendar.controller.commands.PrintEventsOnCommand;
import calendar.controller.commands.ShowDashboardCommand;
import calendar.controller.commands.ShowStatusCommand;
import calendar.controller.commands.UseCalendarCommand;
import calendar.model.Calendar;
import calendar.model.CalendarApplication;
import calendar.model.EventStatus;
import calendar.view.TextualView;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.function.Function;

/**
 * Concrete implementation of the CalendarController.
 * Applies I/O Abstraction and Command Design Pattern.
 * Refactored for to use Dispatchers for multi-word commands.
 */
public class CalendarControllerImpl implements CalendarController {

  private final CalendarApplication appModel;
  private Calendar activeCalendar = null;
  private final Readable in;
  private final TextualView view;
  private final Map<String, Function<Scanner, CalendarCommand>> knownCommands;

  private static final Set<String> VALID_PROPERTIES = Set.of(
      "subject", "start", "end", "description", "location", "status");

  /**
   * Constructs a CalendarControllerImpl with the provided model, input and view.
   *
   * @param appModel the calendar application model
   * @param in input source to read commands from
   * @param view textual view for output
   * @throws IllegalArgumentException if any argument is null
   */
  public CalendarControllerImpl(CalendarApplication appModel, Readable in, TextualView view) {
    if (appModel == null || in == null || view == null) {
      throw new IllegalArgumentException("Model, Readable, and TextualView must not be null.");
    }
    this.appModel = appModel;
    this.in = in;
    this.view = view;
    this.knownCommands = new HashMap<>();
    initializeCommands();
  }

  private void initializeCommands() {
    knownCommands.put("print", this::parsePrintCommand);
    knownCommands.put("export", this::parseExportCommand);
    knownCommands.put("show", this::parseShowCommand);
    knownCommands.put("create", this::parseCreateDispatch);
    knownCommands.put("edit", this::parseEditDispatch);
    knownCommands.put("use", this::parseUseDispatch);
    knownCommands.put("copy", this::parseCopyDispatch);
  }

  @Override
  public void run() throws IOException {
    Scanner scanner = new Scanner(this.in);
    boolean exitedCleanly = false;

    while (scanner.hasNext()) {
      String commandKey = scanner.next();

      if (commandKey.equalsIgnoreCase("exit")) {
        view.displayLine("Exiting calendar app.");
        return;
      }

      Function<Scanner, CalendarCommand> parser = knownCommands.get(commandKey);

      if (parser == null) {
        view.displayLine(String.format("Error: Unknown command '%s'", commandKey));
        if (scanner.hasNextLine()) {
          scanner.nextLine();
        }
        continue;
      }

      try {
        CalendarCommand command = parser.apply(scanner);
        command.execute(this, this.view);
      } catch (Exception e) {
        view.displayLine("Error: " + e.getMessage());
      }
    }

    if (!exitedCleanly) {
      throw new IllegalStateException("Input source ended without an 'exit' command.");
    }
  }

  private CalendarCommand parseCreateDispatch(Scanner s) {
    if (s.hasNext("calendar")) {
      s.next();
      return parseCreateCalendarCommand(s);
    } else if (s.hasNext("event")) {
      return parseCreateEventCommand(s);
    } else {
      throw new IllegalArgumentException("Expected 'calendar' or 'event' after 'create'.");
    }
  }

  private CalendarCommand parseEditDispatch(Scanner s) {
    if (s.hasNext("calendar")) {
      s.next();
      return parseEditCalendarCommand(s);
    } else {
      return parseEditEventCommand(s);
    }
  }

  private CalendarCommand parseUseDispatch(Scanner s) {
    if (s.hasNext("calendar")) {
      s.next();
      return parseUseCalendarCommand(s);
    } else {
      throw new IllegalArgumentException("Expected 'calendar' after 'use'.");
    }
  }

  private CalendarCommand parseCopyDispatch(Scanner s) {
    if (s.hasNext("event")) {
      s.next();
      return parseCopyEventCommand(s);
    } else if (s.hasNext("events")) {
      s.next();
      return parseCopyEventsCommand(s);
    } else {
      throw new IllegalArgumentException("Expected 'event' or 'events' after 'copy'.");
    }
  }

  private CalendarCommand parseCreateCalendarCommand(Scanner s) {
    if (!s.hasNext("--name")) {
      throw new IllegalArgumentException("Expected '--name'.");
    }
    s.next();
    final String name = CommandParsingUtils.parseSubject(s);

    if (!s.hasNext("--timezone")) {
      throw new IllegalArgumentException("Expected '--timezone'.");
    }
    s.next();
    final ZoneId zone = CommandParsingUtils.parseZoneId(CommandParsingUtils.parseSubject(s));

    return new CreateCalendarCommand(name, zone);
  }

  private CalendarCommand parseEditCalendarCommand(Scanner s) {
    if (!s.hasNext("--name")) {
      throw new IllegalArgumentException("Expected '--name'.");
    }
    s.next();
    final String name = CommandParsingUtils.parseSubject(s);

    if (!s.hasNext("--property")) {
      throw new IllegalArgumentException("Expected '--property'.");
    }
    s.next();
    if (!s.hasNext()) {
      throw new IllegalArgumentException("Missing property name.");
    }
    final String property = s.next().toLowerCase();

    if (!s.hasNext()) {
      throw new IllegalArgumentException("Missing new property value.");
    }
    final Object newValue;
    switch (property) {
      case "name":
        newValue = CommandParsingUtils.parseSubject(s);
        break;
      case "timezone":
        newValue = CommandParsingUtils.parseZoneId(CommandParsingUtils.parseSubject(s));
        break;
      default:
        throw new IllegalArgumentException("Invalid calendar property: " + property);
    }
    return new EditCalendarCommand(name, property, newValue);
  }

  private CalendarCommand parseUseCalendarCommand(Scanner s) {
    if (!s.hasNext("--name")) {
      throw new IllegalArgumentException("Expected '--name'.");
    }
    s.next();
    final String name = CommandParsingUtils.parseSubject(s);
    return new UseCalendarCommand(name);
  }

  private CalendarCommand parseCopyEventCommand(Scanner s) {
    final String eventName = CommandParsingUtils.parseSubject(s);

    if (!s.hasNext("on")) {
      throw new IllegalArgumentException("Expected 'on'.");
    }
    s.next();
    if (!s.hasNext()) {
      throw new IllegalArgumentException("Missing start time.");
    }
    final LocalDateTime ldtEventStart = CommandParsingUtils.parseDateTime(s.next());

    if (!s.hasNext("--target")) {
      throw new IllegalArgumentException("Expected '--target'.");
    }
    s.next();
    final String targetCalName = CommandParsingUtils.parseSubject(s);

    if (!s.hasNext("to")) {
      throw new IllegalArgumentException("Expected 'to'.");
    }
    s.next();
    if (!s.hasNext()) {
      throw new IllegalArgumentException("Missing target start time.");
    }
    final LocalDateTime ldtTargetStart = CommandParsingUtils.parseDateTime(s.next());

    return new CopyEventCommand(eventName, ldtEventStart, targetCalName, ldtTargetStart);
  }

  private CalendarCommand parseCopyEventsCommand(Scanner s) {
    if (!s.hasNext()) {
      throw new IllegalArgumentException("Expected 'on' or 'between'.");
    }
    final String type = s.next();

    if (type.equals("on")) {
      if (!s.hasNext()) {
        throw new IllegalArgumentException("Missing source date.");
      }
      final LocalDate sourceDate = CommandParsingUtils.parseDate(s.next());

      if (!s.hasNext("--target")) {
        throw new IllegalArgumentException("Expected '--target'.");
      }
      s.next();
      final String targetCalName = CommandParsingUtils.parseSubject(s);

      if (!s.hasNext("to")) {
        throw new IllegalArgumentException("Expected 'to'.");
      }
      s.next();
      if (!s.hasNext()) {
        throw new IllegalArgumentException("Missing target date.");
      }
      final LocalDate targetStartDate = CommandParsingUtils.parseDate(s.next());

      return new CopyEventsOnDayCommand(sourceDate, targetCalName, targetStartDate);

    } else if (type.equals("between")) {
      if (!s.hasNext()) {
        throw new IllegalArgumentException("Missing start date.");
      }
      final LocalDate sourceStartDate = CommandParsingUtils.parseDate(s.next());

      if (!s.hasNext("and")) {
        throw new IllegalArgumentException("Expected 'and'.");
      }
      s.next();
      if (!s.hasNext()) {
        throw new IllegalArgumentException("Missing end date.");
      }
      final LocalDate sourceEndDate = CommandParsingUtils.parseDate(s.next());

      if (!s.hasNext("--target")) {
        throw new IllegalArgumentException("Expected '--target'.");
      }
      s.next();
      final String targetCalName = CommandParsingUtils.parseSubject(s);

      if (!s.hasNext("to")) {
        throw new IllegalArgumentException("Expected 'to'.");
      }
      s.next();
      if (!s.hasNext()) {
        throw new IllegalArgumentException("Missing target date.");
      }
      final LocalDate targetStartDate = CommandParsingUtils.parseDate(s.next());

      return new CopyEventsBetweenCommand(sourceStartDate, sourceEndDate,
          targetCalName, targetStartDate);

    } else {
      throw new IllegalArgumentException("Expected 'on' or 'between' after 'copy events'.");
    }
  }

  private CalendarCommand parseCreateEventCommand(Scanner s) {
    if (!s.hasNext("event")) {
      throw new IllegalArgumentException("Expected 'event'.");
    }
    s.next();

    final String subject = CommandParsingUtils.parseSubject(s);
    if (!s.hasNext()) {
      throw new IllegalArgumentException("Incomplete command.");
    }

    if (s.hasNext("from")) {
      s.next();
      if (!s.hasNext()) {
        throw new IllegalArgumentException("Missing start time.");
      }
      final LocalDateTime start = CommandParsingUtils.parseDateTime(s.next());
      if (!s.hasNext("to")) {
        throw new IllegalArgumentException("Expected 'to'.");
      }
      s.next();
      if (!s.hasNext()) {
        throw new IllegalArgumentException("Missing end time.");
      }
      final LocalDateTime end = CommandParsingUtils.parseDateTime(s.next());

      if (s.hasNext("repeats")) {
        if (!start.toLocalDate().equals(end.toLocalDate())) {
          throw new IllegalArgumentException("Error: A single event in a"
              + " series cannot span one day.");
        }
        s.next();
        return parseRecurrence(s, subject, start.toLocalDate(),
            start.toLocalTime(), end.toLocalTime());
      }

      return new CreateEventCommand(subject, start, end);

    } else if (s.hasNext("on")) {
      s.next();
      if (!s.hasNext()) {
        throw new IllegalArgumentException("Missing date.");
      }
      final LocalDate date = CommandParsingUtils.parseDate(s.next());

      if (s.hasNext("repeats")) {
        s.next();
        return parseRecurrence(s, subject, date, LocalTime.of(8, 0), LocalTime.of(17, 0));
      }

      return new CreateEventCommand(subject, date);

    } else {
      throw new IllegalArgumentException("Expected 'from' or 'on' after subject.");
    }
  }

  private CalendarCommand parseRecurrence(Scanner s, String subject, LocalDate startDate,
                                          LocalTime startTime, LocalTime endTime) {
    if (!s.hasNext()) {
      throw new IllegalArgumentException("Missing weekdays.");
    }
    final List<DayOfWeek> weekdays = CommandParsingUtils.parseWeekdays(s.next());

    if (!s.hasNext()) {
      throw new IllegalArgumentException("Expected 'for' or 'until'.");
    }
    final String nextWord = s.next();

    if (nextWord.equals("for")) {
      if (!s.hasNextInt()) {
        throw new IllegalArgumentException("Missing number for 'for'.");
      }
      final int occurrences = s.nextInt();
      if (!s.hasNext("times")) {
        throw new IllegalArgumentException("Expected 'times'.");
      }
      s.next();
      return new CreateEventSeriesCommand(subject, startDate,
          startTime, endTime, weekdays, occurrences, null);

    } else if (nextWord.equals("until")) {
      if (!s.hasNext()) {
        throw new IllegalArgumentException("Missing date for 'until'.");
      }
      final LocalDate untilDate = CommandParsingUtils.parseDate(s.next());
      return new CreateEventSeriesCommand(subject, startDate,
          startTime, endTime, weekdays, null, untilDate);

    } else {
      throw new IllegalArgumentException("Expected 'for' or 'until'.");
    }
  }

  private CalendarCommand parseEditEventCommand(Scanner s) {
    if (!s.hasNext()) {
      throw new IllegalArgumentException("Missing 'event'/'events'/'series'.");
    }
    final String editType = s.next();
    if (!s.hasNext()) {
      throw new IllegalArgumentException("Missing property name.");
    }
    final String property = s.next();
    if (!VALID_PROPERTIES.contains(property)) {
      throw new IllegalArgumentException("Invalid property: " + property);
    }
    final String subject = CommandParsingUtils.parseSubject(s);
    if (!s.hasNext("from")) {
      throw new IllegalArgumentException("Expected 'from'.");
    }
    s.next();
    if (!s.hasNext()) {
      throw new IllegalArgumentException("Missing start time.");
    }
    final LocalDateTime start = CommandParsingUtils.parseDateTime(s.next());

    if (!s.hasNext("with")) {
      throw new IllegalArgumentException("Expected 'with'.");
    }
    s.next();
    if (!s.hasNext()) {
      throw new IllegalArgumentException("Missing new value.");
    }
    final Object newValue = parseNewPropertyValue(s, property);

    switch (editType) {
      case "event":
        return new EditEventCommand(subject, start, property, newValue);
      case "events":
        return new EditEventsCommand(subject, start, property, newValue);
      case "series":
        return new EditSeriesCommand(subject, start, property, newValue);
      default:
        throw new IllegalArgumentException("Unknown edit command: " + editType);
    }
  }

  private CalendarCommand parsePrintCommand(Scanner s) {
    if (!s.hasNext("events")) {
      throw new IllegalArgumentException("Expected 'events'.");
    }
    s.next();

    if (!s.hasNext()) {
      throw new IllegalArgumentException("Expected 'on' or 'from'.");
    }
    final String nextWord = s.next();
    if (nextWord.equals("on")) {
      if (!s.hasNext()) {
        throw new IllegalArgumentException("Missing date.");
      }
      final LocalDate date = CommandParsingUtils.parseDate(s.next());
      return new PrintEventsOnCommand(date);

    } else if (nextWord.equals("from")) {
      if (!s.hasNext()) {
        throw new IllegalArgumentException("Missing start time.");
      }
      final LocalDateTime start = CommandParsingUtils.parseDateTime(s.next());
      if (!s.hasNext("to")) {
        throw new IllegalArgumentException("Expected 'to'.");
      }
      s.next();
      if (!s.hasNext()) {
        throw new IllegalArgumentException("Missing end time.");
      }
      final LocalDateTime end = CommandParsingUtils.parseDateTime(s.next());
      return new PrintEventsInRangeCommand(start, end);

    } else {
      throw new IllegalArgumentException("Expected 'on' or 'from'.");
    }
  }

  private CalendarCommand parseShowCommand(Scanner s) {
    if (!s.hasNext()) {
      throw new IllegalArgumentException("Expected 'status' or 'calendar' after 'show'.");
    }

    String next = s.next();

    if (next.equals("status")) {
      if (!s.hasNext("on")) {
        throw new IllegalArgumentException("Expected 'on'.");
      }
      s.next();
      if (!s.hasNext()) {
        throw new IllegalArgumentException("Missing datetime.");
      }
      final LocalDateTime dateTime = CommandParsingUtils.parseDateTime(s.next());
      return new ShowStatusCommand(dateTime);

    } else if (next.equals("calendar")) {
      return parseShowCalendarCommand(s);

    } else {
      throw new IllegalArgumentException("Expected 'status' or 'calendar' after 'show'.");
    }
  }

  private CalendarCommand parseShowCalendarCommand(Scanner s) {
    if (!s.hasNext("dashboard")) {
      throw new IllegalArgumentException("Expected 'dashboard' after 'show calendar'.");
    }
    s.next();

    if (!s.hasNext("from")) {
      throw new IllegalArgumentException("Expected 'from'.");
    }
    s.next();

    if (!s.hasNext()) {
      throw new IllegalArgumentException("Missing start date.");
    }
    final LocalDate startDate = CommandParsingUtils.parseDate(s.next());

    if (!s.hasNext("to")) {
      throw new IllegalArgumentException("Expected 'to'.");
    }
    s.next();

    if (!s.hasNext()) {
      throw new IllegalArgumentException("Missing end date.");
    }
    final LocalDate endDate = CommandParsingUtils.parseDate(s.next());

    return new ShowDashboardCommand(startDate, endDate);
  }

  private CalendarCommand parseExportCommand(Scanner s) {
    if (!s.hasNext("cal")) {
      throw new IllegalArgumentException("Missing 'cal'.");
    }
    s.next();
    if (!s.hasNext()) {
      throw new IllegalArgumentException("Missing file name.");
    }
    return new ExportCalendarCommand(s.next());
  }

  private Object parseNewPropertyValue(Scanner s, String property) {
    switch (property) {
      case "subject":
      case "description":
      case "location":
        return CommandParsingUtils.parseSubject(s);
      case "start":
      case "end":
        if (!s.hasNext()) {
          throw new IllegalArgumentException("Missing datetime for property: " + property);
        }
        return CommandParsingUtils.parseDateTime(s.next());
      case "status":
        if (!s.hasNext()) {
          throw new IllegalArgumentException("Missing status value.");
        }
        final String statusStr = s.next().toUpperCase();
        if (statusStr.equals("PUBLIC") || statusStr.equals("PRIVATE")) {
          return EventStatus.valueOf(statusStr);
        } else {
          throw new IllegalArgumentException("Status must be 'public' or 'private'.");
        }
      default:
        throw new IllegalArgumentException("Unhandled property: " + property);
    }
  }

  @Override
  public void setActiveCalendar(String name) {
    this.activeCalendar = this.appModel.getCalendar(name);
  }

  @Override
  public Calendar getActiveCalendar() {
    if (this.activeCalendar == null) {
      throw new IllegalStateException("Error: No calendar is in use. "
          + "Use 'use calendar --name ...' to select one.");
    }
    return this.activeCalendar;
  }

  @Override
  public CalendarApplication getAppModel() {
    return this.appModel;
  }
}
