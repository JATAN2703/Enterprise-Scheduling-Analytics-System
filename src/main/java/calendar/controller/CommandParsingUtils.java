package calendar.controller;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * A utility class with static methods for parsing common
 * command-line arguments.
 */
public class CommandParsingUtils {

  private static final DateTimeFormatter DATE_FORMATTER =
      DateTimeFormatter.ISO_LOCAL_DATE;

  private static final DateTimeFormatter TIME_FORMATTER =
      DateTimeFormatter.ofPattern("HH:mm");

  private static final DateTimeFormatter DATETIME_FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

  /**
   * Helper to strip surrounding quotes from a string, if they exist.
   *
   * @param s string.
   */
  private static String stripQuotes(String s) {
    if (s != null && s.length() > 1 && s.startsWith("\"") && s.endsWith("\"")) {
      return s.substring(1, s.length() - 1);
    }
    return s;
  }

  /**
   * Parses a "dateStringTtimeString" .
   * Now handles if the string is quoted.
   */
  public static LocalDateTime parseDateTime(String s) {
    try {
      String unquoted = stripQuotes(s);
      return LocalDateTime.parse(unquoted, DATETIME_FORMATTER);
    } catch (Exception e) {
      throw new IllegalArgumentException("Invalid datetime format. Expected YYYY-MM-DDThh:mm");
    }
  }

  /**
   * Parses a "dateString" .
   * Now handles if the string is quoted.
   */
  public static LocalDate parseDate(String s) {
    try {
      String unquoted = stripQuotes(s);
      return LocalDate.parse(unquoted, DATE_FORMATTER);
    } catch (Exception e) {
      throw new IllegalArgumentException("Invalid date format. Expected YYYY-MM-DD");
    }
  }

  /**
   * Parses a "timeString" .
   */
  public static LocalTime parseTime(String s) {
    try {
      return LocalTime.parse(s, TIME_FORMATTER);
    } catch (Exception e) {
      throw new IllegalArgumentException("Invalid time format. Expected hh:mm");
    }
  }

  /**
   * Reading the next argument from the scanner, handling quotes.
   *
   * @param s the string to parse
   */
  public static String parseSubject(Scanner s) {
    String token = s.next();
    if (token.startsWith("\"")) {
      StringBuilder subjectBuilder = new StringBuilder(token.substring(1));

      if (token.endsWith("\"") && token.length() > 1) {
        return token.substring(1, token.length() - 1);
      }

      while (s.hasNext()) {
        String nextToken = s.next();
        if (nextToken.endsWith("\"")) {
          subjectBuilder.append(" ").append(nextToken, 0, nextToken.length() - 1);
          return subjectBuilder.toString();
        } else {
          subjectBuilder.append(" ").append(nextToken);
        }
      }
      throw new IllegalArgumentException("Unclosed quote in subject.");
    } else {
      return token;
    }
  }

  /**
   * Parses the weekday string  into a List of DayOfWeek.
   */
  public static List<DayOfWeek> parseWeekdays(String s) {
    List<DayOfWeek> days = new ArrayList<>();
    for (char c : s.toCharArray()) {
      switch (c) {
        case 'M':
          days.add(DayOfWeek.MONDAY);
          break;
        case 'T':
          days.add(DayOfWeek.TUESDAY);
          break;
        case 'W':
          days.add(DayOfWeek.WEDNESDAY);
          break;
        case 'R':
          days.add(DayOfWeek.THURSDAY);
          break;
        case 'F':
          days.add(DayOfWeek.FRIDAY);
          break;
        case 'S':
          days.add(DayOfWeek.SATURDAY);
          break;
        case 'U':
          days.add(DayOfWeek.SUNDAY);
          break;
        default:
          throw new IllegalArgumentException("Invalid weekday character: " + c);
      }
    }
    return days;
  }

  /**
   * Parses an IANA Time Zone string (e.g., "America/New_York").
   *
   * @param s the string to parse
   * @return a valid ZoneId
   * @throws IllegalArgumentException if the timezone is invalid
   */
  public static ZoneId parseZoneId(String s) {
    try {
      String unquoted = stripQuotes(s);
      return ZoneId.of(unquoted);
    } catch (Exception e) {

      throw new IllegalArgumentException("Invalid or unsupported timezone: " + s);
    }
  }
}