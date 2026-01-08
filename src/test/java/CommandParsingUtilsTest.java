import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import calendar.controller.CommandParsingUtils;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Scanner;
import org.junit.Test;

/**
 * Comprehensive tests class for CommandParsingUtils.
 */
public class CommandParsingUtilsTest {

  @Test
  public void testParseDateTimeValid() {
    LocalDateTime result = CommandParsingUtils.parseDateTime("2025-10-30T14:30");
    assertEquals(LocalDateTime.of(2025, 10, 30, 14, 30), result);
  }

  @Test
  public void testParseDateTimeWithQuotes() {
    LocalDateTime result = CommandParsingUtils.parseDateTime("\"2025-10-30T14:30\"");
    assertEquals(LocalDateTime.of(2025, 10, 30, 14, 30), result);
  }

  @Test
  public void testParseDateTimeInvalid() {
    try {
      CommandParsingUtils.parseDateTime("invalid");
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertEquals("Invalid datetime format. Expected YYYY-MM-DDThh:mm", e.getMessage());
    }
  }

  @Test
  public void testParseDateValid() {
    LocalDate result = CommandParsingUtils.parseDate("2025-10-30");
    assertEquals(LocalDate.of(2025, 10, 30), result);
  }

  @Test
  public void testParseDateWithQuotes() {
    LocalDate result = CommandParsingUtils.parseDate("\"2025-10-30\"");
    assertEquals(LocalDate.of(2025, 10, 30), result);
  }

  @Test
  public void testParseDateInvalid() {
    try {
      CommandParsingUtils.parseDate("bad-date");
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertEquals("Invalid date format. Expected YYYY-MM-DD", e.getMessage());
    }
  }

  @Test
  public void testParseTimeValid() {
    LocalTime result = CommandParsingUtils.parseTime("14:30");
    assertEquals(LocalTime.of(14, 30), result);
  }

  @Test
  public void testParseTimeInvalid() {
    try {
      CommandParsingUtils.parseTime("25:00");
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertEquals("Invalid time format. Expected hh:mm", e.getMessage());
    }
  }

  @Test
  public void testParseSubjectSingleWord() {
    Scanner scanner = new Scanner("Meeting");
    String result = CommandParsingUtils.parseSubject(scanner);
    assertEquals("Meeting", result);
  }

  @Test
  public void testParseSubjectSingleWordQuoted() {
    Scanner scanner = new Scanner("\"Meeting\"");
    String result = CommandParsingUtils.parseSubject(scanner);
    assertEquals("Meeting", result);
  }

  @Test
  public void testParseSubjectMultiWord() {
    Scanner scanner = new Scanner("\"Team Meeting Today\"");
    String result = CommandParsingUtils.parseSubject(scanner);
    assertEquals("Team Meeting Today", result);
  }

  @Test
  public void testParseSubjectUnclosedQuote() {
    Scanner scanner = new Scanner("\"Team Meeting");
    try {
      CommandParsingUtils.parseSubject(scanner);
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertEquals("Unclosed quote in subject.", e.getMessage());
    }
  }

  @Test
  public void testParseWeekdaysAllDays() {
    List<DayOfWeek> result = CommandParsingUtils.parseWeekdays("MTWRFSU");
    assertEquals(7, result.size());
    assertEquals(DayOfWeek.MONDAY, result.get(0));
    assertEquals(DayOfWeek.SUNDAY, result.get(6));
  }

  @Test
  public void testParseWeekdaysSingleDay() {
    List<DayOfWeek> result = CommandParsingUtils.parseWeekdays("M");
    assertEquals(1, result.size());
    assertEquals(DayOfWeek.MONDAY, result.get(0));
  }

  @Test
  public void testParseWeekdaysInvalidCharacter() {
    try {
      CommandParsingUtils.parseWeekdays("MXW");
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertEquals("Invalid weekday character: X", e.getMessage());
    }
  }

  @Test
  public void testParseWeekdaysThursday() {
    List<DayOfWeek> result = CommandParsingUtils.parseWeekdays("R");
    assertEquals(DayOfWeek.THURSDAY, result.get(0));
  }

  @Test
  public void testParseWeekdaysFriday() {
    List<DayOfWeek> result = CommandParsingUtils.parseWeekdays("F");
    assertEquals(DayOfWeek.FRIDAY, result.get(0));
  }

  @Test
  public void testParseWeekdaysSaturday() {
    List<DayOfWeek> result = CommandParsingUtils.parseWeekdays("S");
    assertEquals(DayOfWeek.SATURDAY, result.get(0));
  }

  @Test
  public void testParseWeekdaysTuesday() {
    List<DayOfWeek> result = CommandParsingUtils.parseWeekdays("T");
    assertEquals(DayOfWeek.TUESDAY, result.get(0));
  }

  @Test
  public void testParseWeekdaysWednesday() {
    List<DayOfWeek> result = CommandParsingUtils.parseWeekdays("W");
    assertEquals(DayOfWeek.WEDNESDAY, result.get(0));
  }
}