
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import calendar.model.Calendar;
import calendar.model.CalendarApplication;
import calendar.model.CalendarApplicationImpl;
import java.time.ZoneId;
import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for the new A5 master model, CalendarApplicationImpl.
 */
public class CalendarApplicationImplTest {

  private CalendarApplication appModel;
  private ZoneId testZone;

  /**
   * before.
   */
  @Before
  public void setUp() {
    this.appModel = new CalendarApplicationImpl();
    this.testZone = ZoneId.of("America/New_York");
  }

  @Test
  public void testCreateAndGetCalendar() {
    appModel.createCalendar("Work", testZone);
    Calendar workCal = appModel.getCalendar("Work");
    assertNotNull(workCal);
    assertEquals("Work", workCal.getName());
    assertEquals(testZone, workCal.getZoneId());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateCalendarFailsOnDuplicateName() {
    appModel.createCalendar("Personal", testZone);
    appModel.createCalendar("Personal", testZone);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateCalendarFailsOnNulls() {
    appModel.createCalendar(null, testZone);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testGetCalendarFailsNotFound() {
    appModel.createCalendar("Work", testZone);
    appModel.getCalendar("NonExistent");
  }

  @Test
  public void testUpdateCalendarName() {
    appModel.createCalendar("OldName", testZone);
    appModel.updateCalendarName("OldName", "NewName");

    Calendar cal = appModel.getCalendar("NewName");
    assertNotNull(cal);
    assertEquals("NewName", cal.getName());

    try {
      appModel.getCalendar("OldName");
      fail("Should have thrown an exception for the old name.");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("No calendar found"));
    }
  }

  @Test(expected = IllegalArgumentException.class)
  public void testUpdateCalendarNameFailsOnDuplicate() {
    appModel.createCalendar("Work", testZone);
    appModel.createCalendar("Personal", testZone);
    appModel.updateCalendarName("Work", "Personal");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testUpdateCalendarNameFailsOnNull() {
    appModel.createCalendar("Work", testZone);
    appModel.updateCalendarName("Work", null);
  }

  //assignment 6 test
  @Test
  public void testGetCalendarNames() {
    CalendarApplication app = new CalendarApplicationImpl();
    app.createCalendar("Work", java.time.ZoneId.systemDefault());
    app.createCalendar("Home", java.time.ZoneId.systemDefault());

    java.util.Set<String> names = app.getCalendarNames();

    org.junit.Assert.assertEquals(2, names.size());
    org.junit.Assert.assertTrue(names.contains("Work"));
    org.junit.Assert.assertTrue(names.contains("Home"));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateCalendarNulls() {
    CalendarApplication app = new CalendarApplicationImpl();
    app.createCalendar(null, null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testUpdateCalendarNameNullNewName() {
    CalendarApplication app = new CalendarApplicationImpl();
    app.createCalendar("Old", java.time.ZoneId.systemDefault());
    app.updateCalendarName("Old", null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testUpdateCalendarNameTargetExists() {
    CalendarApplication app = new CalendarApplicationImpl();
    app.createCalendar("A", java.time.ZoneId.systemDefault());
    app.createCalendar("B", java.time.ZoneId.systemDefault());
    app.updateCalendarName("A", "B");
  }
}