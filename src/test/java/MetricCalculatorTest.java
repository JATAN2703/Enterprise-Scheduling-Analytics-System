import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import calendar.model.Event;
import calendar.model.LocationType;
import calendar.model.analytics.AverageEventsPerDayCalculator;
import calendar.model.analytics.BusiestDayCalculator;
import calendar.model.analytics.DashboardResult;
import calendar.model.analytics.EventsByMonthCalculator;
import calendar.model.analytics.EventsBySubjectCalculator;
import calendar.model.analytics.EventsByWeekCalculator;
import calendar.model.analytics.EventsByWeekdayCalculator;
import calendar.model.analytics.LeastBusyDayCalculator;
import calendar.model.analytics.MetricType;
import calendar.model.analytics.OnlineVsPhysicalCalculator;
import calendar.model.analytics.TotalEventsCalculator;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for metric calculators used in analytics.
 */
public class MetricCalculatorTest {

  private List<Event> events;
  private ZoneId zone;
  private LocalDate startDate;
  private LocalDate endDate;

  /**
   * Sets up common test data.
   */
  @Before
  public void setUp() {
    zone = ZoneId.of("America/New_York");
    startDate = LocalDate.of(2025, 1, 6);
    endDate = LocalDate.of(2025, 1, 10);
    events = new ArrayList<>();
  }

  private Event createEvent(String subject, LocalDate date, LocalTime start, LocalTime end,
                            LocationType locationType) {
    return Event.newBuilder().subject(subject).start(ZonedDateTime.of(date, start, zone))
        .end(ZonedDateTime.of(date, end, zone)).locationType(locationType).build();
  }

  private void addTestEvents() {
    events.add(
        createEvent("Meeting", LocalDate.of(2025, 1, 6), LocalTime.of(9, 0), LocalTime.of(10, 0),
            LocationType.PHYSICAL));
    events.add(
        createEvent("Meeting", LocalDate.of(2025, 1, 6), LocalTime.of(14, 0), LocalTime.of(15, 0),
            LocationType.ONLINE));
    events.add(
        createEvent("Lunch", LocalDate.of(2025, 1, 7), LocalTime.of(12, 0), LocalTime.of(13, 0),
            LocationType.PHYSICAL));
    events.add(
        createEvent("Review", LocalDate.of(2025, 1, 8), LocalTime.of(10, 0), LocalTime.of(11, 0),
            LocationType.ONLINE));
    events.add(
        createEvent("Planning", LocalDate.of(2025, 1, 8), LocalTime.of(14, 0), LocalTime.of(15, 0),
            LocationType.PHYSICAL));
  }

  @Test
  public void testTotalEventsEmpty() {
    TotalEventsCalculator calc = new TotalEventsCalculator();
    assertEquals(Integer.valueOf(0), calc.getResult());
  }

  @Test
  public void testTotalEventsSingle() {
    TotalEventsCalculator calc = new TotalEventsCalculator();
    events.add(createEvent("Test", startDate, LocalTime.of(9, 0), LocalTime.of(10, 0),
        LocationType.PHYSICAL));

    events.forEach(calc::visit);

    assertEquals(Integer.valueOf(1), calc.getResult());
  }

  @Test
  public void testTotalEventsMultiple() {
    TotalEventsCalculator calc = new TotalEventsCalculator();
    addTestEvents();

    events.forEach(calc::visit);

    assertEquals(Integer.valueOf(5), calc.getResult());
  }

  @Test
  public void testTotalEventsLargeCount() {
    TotalEventsCalculator calc = new TotalEventsCalculator();
    for (int i = 0; i < 100; i++) {
      events.add(createEvent("Event" + i, startDate.plusDays(i % 30), LocalTime.of(9, 0),
          LocalTime.of(10, 0), LocationType.PHYSICAL));
    }

    events.forEach(calc::visit);

    assertEquals(Integer.valueOf(100), calc.getResult());
  }

  @Test
  public void testEventsBySubjectEmpty() {
    EventsBySubjectCalculator calc = new EventsBySubjectCalculator();
    Map<String, Integer> result = calc.getResult();

    assertTrue(result.isEmpty());
  }

  @Test
  public void testEventsBySubjectSingle() {
    EventsBySubjectCalculator calc = new EventsBySubjectCalculator();
    events.add(createEvent("Standup", startDate, LocalTime.of(9, 0), LocalTime.of(9, 30),
        LocationType.ONLINE));

    events.forEach(calc::visit);

    Map<String, Integer> result = calc.getResult();

    assertEquals(1, result.size());
    assertEquals(Integer.valueOf(1), result.get("Standup"));
  }

  @Test
  public void testEventsBySubjectMultipleSameSubject() {
    EventsBySubjectCalculator calc = new EventsBySubjectCalculator();
    addTestEvents();

    events.forEach(calc::visit);

    Map<String, Integer> result = calc.getResult();

    assertEquals(Integer.valueOf(2), result.get("Meeting"));
    assertEquals(Integer.valueOf(1), result.get("Lunch"));
    assertEquals(Integer.valueOf(1), result.get("Review"));
    assertEquals(Integer.valueOf(1), result.get("Planning"));
  }

  @Test
  public void testEventsBySubjectCaseSensitive() {
    EventsBySubjectCalculator calc = new EventsBySubjectCalculator();
    events.add(createEvent("Meeting", startDate, LocalTime.of(9, 0), LocalTime.of(10, 0),
        LocationType.PHYSICAL));
    events.add(createEvent("meeting", startDate, LocalTime.of(11, 0), LocalTime.of(12, 0),
        LocationType.PHYSICAL));

    events.forEach(calc::visit);

    Map<String, Integer> result = calc.getResult();

    assertEquals(2, result.size());
    assertEquals(Integer.valueOf(1), result.get("Meeting"));
    assertEquals(Integer.valueOf(1), result.get("meeting"));
  }

  @Test
  public void testAverageEventsPerDayEmpty() {
    AverageEventsPerDayCalculator calc = new AverageEventsPerDayCalculator(startDate, endDate);

    assertEquals(0.0, calc.getResult(), 0.001);
  }

  @Test
  public void testAverageEventsPerDaySingleDay() {
    LocalDate sameDay = LocalDate.of(2025, 1, 6);
    AverageEventsPerDayCalculator calc = new AverageEventsPerDayCalculator(sameDay, sameDay);
    events.add(createEvent("Test", sameDay, LocalTime.of(9, 0), LocalTime.of(10, 0),
        LocationType.PHYSICAL));

    events.forEach(calc::visit);

    assertEquals(1.0, calc.getResult(), 0.001);
  }

  @Test
  public void testAverageEventsPerDayMultiple() {
    AverageEventsPerDayCalculator calc = new AverageEventsPerDayCalculator(startDate, endDate);
    addTestEvents();

    events.forEach(calc::visit);

    assertEquals(1.0, calc.getResult(), 0.001);
  }

  @Test
  public void testAverageEventsPerDayFractional() {
    LocalDate start = LocalDate.of(2025, 1, 1);
    LocalDate end = LocalDate.of(2025, 1, 10);
    AverageEventsPerDayCalculator calc = new AverageEventsPerDayCalculator(start, end);

    events.add(createEvent("Test1", start, LocalTime.of(9, 0), LocalTime.of(10, 0),
        LocationType.PHYSICAL));
    events.add(createEvent("Test2", start, LocalTime.of(11, 0), LocalTime.of(12, 0),
        LocationType.PHYSICAL));
    events.add(createEvent("Test3", start.plusDays(5), LocalTime.of(9, 0), LocalTime.of(10, 0),
        LocationType.PHYSICAL));

    events.forEach(calc::visit);

    assertEquals(0.3, calc.getResult(), 0.001);
  }

  @Test
  public void testBusiestDayEmpty() {
    BusiestDayCalculator calc = new BusiestDayCalculator();

    Map.Entry<LocalDate, Integer> result = calc.getResult();

    assertNull(result);
  }

  @Test
  public void testBusiestDaySingle() {
    BusiestDayCalculator calc = new BusiestDayCalculator();
    events.add(createEvent("Test", startDate, LocalTime.of(9, 0), LocalTime.of(10, 0),
        LocationType.PHYSICAL));

    events.forEach(calc::visit);

    Map.Entry<LocalDate, Integer> result = calc.getResult();

    assertNotNull(result);
    assertEquals(startDate, result.getKey());
    assertEquals(Integer.valueOf(1), result.getValue());
  }

  @Test
  public void testBusiestDayMultiple() {
    BusiestDayCalculator calc = new BusiestDayCalculator();
    addTestEvents();

    events.forEach(calc::visit);

    Map.Entry<LocalDate, Integer> result = calc.getResult();

    assertNotNull(result);
    assertEquals(Integer.valueOf(2), result.getValue());
    assertTrue(result.getKey().equals(LocalDate.of(2025, 1, 6))
        || result.getKey().equals(LocalDate.of(2025, 1, 8)));
  }

  @Test
  public void testBusiestDayClearWinner() {
    BusiestDayCalculator calc = new BusiestDayCalculator();
    LocalDate busyDay = LocalDate.of(2025, 1, 15);

    events.add(
        createEvent("E1", busyDay, LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));
    events.add(createEvent("E2", busyDay, LocalTime.of(10, 0), LocalTime.of(11, 0),
        LocationType.PHYSICAL));
    events.add(createEvent("E3", busyDay, LocalTime.of(11, 0), LocalTime.of(12, 0),
        LocationType.PHYSICAL));
    events.add(
        createEvent("Other", LocalDate.of(2025, 1, 16), LocalTime.of(9, 0), LocalTime.of(10, 0),
            LocationType.PHYSICAL));

    events.forEach(calc::visit);

    Map.Entry<LocalDate, Integer> result = calc.getResult();

    assertNotNull(result);
    assertEquals(busyDay, result.getKey());
    assertEquals(Integer.valueOf(3), result.getValue());
  }

  @Test
  public void testLeastBusyDayEmpty() {
    LeastBusyDayCalculator calc = new LeastBusyDayCalculator();

    Map.Entry<LocalDate, Integer> result = calc.getResult();

    assertNull(result);
  }

  @Test
  public void testLeastBusyDaySingle() {
    LeastBusyDayCalculator calc = new LeastBusyDayCalculator();
    events.add(createEvent("Test", startDate, LocalTime.of(9, 0), LocalTime.of(10, 0),
        LocationType.PHYSICAL));

    events.forEach(calc::visit);

    Map.Entry<LocalDate, Integer> result = calc.getResult();

    assertNotNull(result);
    assertEquals(startDate, result.getKey());
    assertEquals(Integer.valueOf(1), result.getValue());
  }

  @Test
  public void testLeastBusyDayMultiple() {
    LeastBusyDayCalculator calc = new LeastBusyDayCalculator();
    addTestEvents();

    events.forEach(calc::visit);

    Map.Entry<LocalDate, Integer> result = calc.getResult();

    assertNotNull(result);
    assertEquals(LocalDate.of(2025, 1, 7), result.getKey());
    assertEquals(Integer.valueOf(1), result.getValue());
  }

  @Test
  public void testDashboardResultBuilderBasic() {
    DashboardResult result = DashboardResult.newBuilder().startDate(LocalDate.of(2025, 1, 1))
        .endDate(LocalDate.of(2025, 1, 31)).totalEvents(10).averageEventsPerDay(0.32).build();

    assertNotNull(result);
    assertEquals(LocalDate.of(2025, 1, 1), result.getStartDate());
    assertEquals(LocalDate.of(2025, 1, 31), result.getEndDate());
    assertEquals(10, result.getTotalEvents());
  }

  @Test
  public void testDashboardResultBuilderAllFields() {
    Map<String, Integer> bySubject = new HashMap<>();
    bySubject.put("Meeting", 5);
    bySubject.put("Lunch", 3);

    Map<DayOfWeek, Integer> byWeekday = new EnumMap<>(DayOfWeek.class);
    byWeekday.put(DayOfWeek.MONDAY, 2);
    byWeekday.put(DayOfWeek.FRIDAY, 3);

    Map<String, Integer> byWeek = new HashMap<>();
    byWeek.put("2025-W01", 4);
    byWeek.put("2025-W02", 6);

    Map<YearMonth, Integer> byMonth = new HashMap<>();
    byMonth.put(YearMonth.of(2025, 1), 10);

    Map<String, Double> onlinePhysical = new HashMap<>();
    onlinePhysical.put("online", 40.0);
    onlinePhysical.put("physical", 60.0);

    Map.Entry<LocalDate, Integer> busiest =
        new AbstractMap.SimpleEntry<>(LocalDate.of(2025, 1, 15), 5);
    Map.Entry<LocalDate, Integer> leastBusy =
        new AbstractMap.SimpleEntry<>(LocalDate.of(2025, 1, 20), 1);

    DashboardResult result = DashboardResult.newBuilder().startDate(LocalDate.of(2025, 1, 1))
        .endDate(LocalDate.of(2025, 1, 31)).totalEvents(10).eventsBySubject(bySubject)
        .eventsByWeekday(byWeekday).eventsByWeek(byWeek).eventsByMonth(byMonth)
        .averageEventsPerDay(0.32).busiestDay(busiest).leastBusyDay(leastBusy)
        .onlineVsPhysicalPercentage(onlinePhysical).build();

    assertEquals(10, result.getTotalEvents());
    assertEquals(Integer.valueOf(5), result.getEventsBySubject().get("Meeting"));
    assertEquals(Integer.valueOf(2), result.getEventsByWeekday().get(DayOfWeek.MONDAY));
    assertEquals(Integer.valueOf(4), result.getEventsByWeek().get("2025-W01"));
    assertEquals(Integer.valueOf(10), result.getEventsByMonth().get(YearMonth.of(2025, 1)));
  }

  @Test
  public void testDashboardResultEmptyMaps() {
    DashboardResult result = DashboardResult.newBuilder().startDate(LocalDate.of(2025, 1, 1))
        .endDate(LocalDate.of(2025, 1, 31)).totalEvents(0).eventsBySubject(new HashMap<>())
        .eventsByWeekday(new EnumMap<>(DayOfWeek.class)).eventsByWeek(new HashMap<>())
        .eventsByMonth(new HashMap<>()).build();

    assertNotNull(result.getEventsBySubject());
    assertEquals(0, result.getEventsBySubject().size());
  }

  @Test(expected = IllegalStateException.class)
  public void testDashboardResultMissingStartDate() {
    DashboardResult.newBuilder()
        .endDate(LocalDate.of(2025, 1, 31))
        .totalEvents(10)
        .build();
  }

  @Test(expected = IllegalStateException.class)
  public void testDashboardResultMissingEndDate() {
    DashboardResult.newBuilder()
        .startDate(LocalDate.of(2025, 1, 1))
        .totalEvents(10)
        .build();
  }

  @Test(expected = IllegalStateException.class)
  public void testDashboardResultMissingBothDates() {
    DashboardResult.newBuilder()
        .totalEvents(10)
        .build();
  }

  @Test
  public void testAllMetricTypesFromCalculators() {
    assertEquals(MetricType.TOTAL_EVENTS, new TotalEventsCalculator().getMetricType());
    assertEquals(MetricType.EVENTS_BY_SUBJECT, new EventsBySubjectCalculator().getMetricType());
    assertEquals(MetricType.EVENTS_BY_WEEKDAY, new EventsByWeekdayCalculator().getMetricType());
    assertEquals(MetricType.EVENTS_BY_WEEK, new EventsByWeekCalculator().getMetricType());
    assertEquals(MetricType.EVENTS_BY_MONTH, new EventsByMonthCalculator().getMetricType());
    assertEquals(MetricType.AVERAGE_EVENTS_PER_DAY,
        new AverageEventsPerDayCalculator(LocalDate.now(), LocalDate.now()).getMetricType());
    assertEquals(MetricType.BUSIEST_DAY, new BusiestDayCalculator().getMetricType());
    assertEquals(MetricType.LEAST_BUSY_DAY, new LeastBusyDayCalculator().getMetricType());
    assertEquals(MetricType.ONLINE_VS_PHYSICAL_PERCENTAGE,
        new OnlineVsPhysicalCalculator().getMetricType());
  }

  @Test
  public void testEventsByWeekdayEmpty() {
    EventsByWeekdayCalculator calc = new EventsByWeekdayCalculator();
    Map<DayOfWeek, Integer> result = calc.getResult();

    assertEquals(7, result.size());
    for (DayOfWeek day : DayOfWeek.values()) {
      assertEquals(Integer.valueOf(0), result.get(day));
    }
  }

  @Test
  public void testEventsByWeekdaySingle() {
    EventsByWeekdayCalculator calc = new EventsByWeekdayCalculator();
    events.add(createEvent("Monday Meeting", LocalDate.of(2025, 1, 6),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));

    events.forEach(calc::visit);

    Map<DayOfWeek, Integer> result = calc.getResult();

    assertEquals(Integer.valueOf(1), result.get(DayOfWeek.MONDAY));
    assertEquals(Integer.valueOf(0), result.get(DayOfWeek.TUESDAY));
    assertEquals(Integer.valueOf(0), result.get(DayOfWeek.WEDNESDAY));
    assertEquals(Integer.valueOf(0), result.get(DayOfWeek.THURSDAY));
    assertEquals(Integer.valueOf(0), result.get(DayOfWeek.FRIDAY));
    assertEquals(Integer.valueOf(0), result.get(DayOfWeek.SATURDAY));
    assertEquals(Integer.valueOf(0), result.get(DayOfWeek.SUNDAY));
  }

  @Test
  public void testEventsByWeekdayMultipleSameDay() {
    EventsByWeekdayCalculator calc = new EventsByWeekdayCalculator();
    events.add(createEvent("Meeting 1", LocalDate.of(2025, 1, 6),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));
    events.add(createEvent("Meeting 2", LocalDate.of(2025, 1, 6),
        LocalTime.of(11, 0), LocalTime.of(12, 0), LocationType.PHYSICAL));
    events.add(createEvent("Meeting 3", LocalDate.of(2025, 1, 13),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));

    events.forEach(calc::visit);

    Map<DayOfWeek, Integer> result = calc.getResult();

    assertEquals(7, result.size());
    assertEquals(Integer.valueOf(3), result.get(DayOfWeek.MONDAY));
    assertEquals(Integer.valueOf(0), result.get(DayOfWeek.TUESDAY));
    assertEquals(Integer.valueOf(0), result.get(DayOfWeek.WEDNESDAY));
    assertEquals(Integer.valueOf(0), result.get(DayOfWeek.THURSDAY));
    assertEquals(Integer.valueOf(0), result.get(DayOfWeek.FRIDAY));
    assertEquals(Integer.valueOf(0), result.get(DayOfWeek.SATURDAY));
    assertEquals(Integer.valueOf(0), result.get(DayOfWeek.SUNDAY));
  }

  @Test
  public void testEventsByWeekdayAllDays() {
    EventsByWeekdayCalculator calc = new EventsByWeekdayCalculator();
    LocalDate monday = LocalDate.of(2025, 1, 6);
    for (int i = 0; i < 7; i++) {
      events.add(createEvent("Event " + i, monday.plusDays(i),
          LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));
    }

    events.forEach(calc::visit);

    Map<DayOfWeek, Integer> result = calc.getResult();

    assertEquals(7, result.size());
    assertEquals(Integer.valueOf(1), result.get(DayOfWeek.MONDAY));
    assertEquals(Integer.valueOf(1), result.get(DayOfWeek.TUESDAY));
    assertEquals(Integer.valueOf(1), result.get(DayOfWeek.WEDNESDAY));
    assertEquals(Integer.valueOf(1), result.get(DayOfWeek.THURSDAY));
    assertEquals(Integer.valueOf(1), result.get(DayOfWeek.FRIDAY));
    assertEquals(Integer.valueOf(1), result.get(DayOfWeek.SATURDAY));
    assertEquals(Integer.valueOf(1), result.get(DayOfWeek.SUNDAY));
  }

  @Test
  public void testEventsByWeekdayMetricType() {
    EventsByWeekdayCalculator calc = new EventsByWeekdayCalculator();
    assertEquals(MetricType.EVENTS_BY_WEEKDAY, calc.getMetricType());
  }

  @Test
  public void testEventsByWeekEmpty() {
    EventsByWeekCalculator calc = new EventsByWeekCalculator();
    Map<String, Integer> result = calc.getResult();

    assertTrue(result.isEmpty());
  }

  @Test
  public void testEventsByWeekSingle() {
    EventsByWeekCalculator calc = new EventsByWeekCalculator();
    events.add(createEvent("Week 2 Event", LocalDate.of(2025, 1, 6),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));

    events.forEach(calc::visit);

    Map<String, Integer> result = calc.getResult();

    assertEquals(1, result.size());
    assertEquals(Integer.valueOf(1), result.get("2025-W02"));
  }

  @Test
  public void testEventsByWeekMultipleSameWeek() {
    EventsByWeekCalculator calc = new EventsByWeekCalculator();
    events.add(createEvent("Event 1", LocalDate.of(2025, 1, 6),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));
    events.add(createEvent("Event 2", LocalDate.of(2025, 1, 7),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));
    events.add(createEvent("Event 3", LocalDate.of(2025, 1, 10),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));

    events.forEach(calc::visit);

    Map<String, Integer> result = calc.getResult();

    assertEquals(1, result.size());
    assertEquals(Integer.valueOf(3), result.get("2025-W02"));
  }

  @Test
  public void testEventsByWeekMultipleWeeks() {
    EventsByWeekCalculator calc = new EventsByWeekCalculator();
    events.add(createEvent("Week 1", LocalDate.of(2025, 1, 1),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));
    events.add(createEvent("Week 2", LocalDate.of(2025, 1, 6),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));
    events.add(createEvent("Week 3", LocalDate.of(2025, 1, 13),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));

    events.forEach(calc::visit);

    Map<String, Integer> result = calc.getResult();

    assertEquals(3, result.size());
    assertEquals(Integer.valueOf(1), result.get("2025-W01"));
    assertEquals(Integer.valueOf(1), result.get("2025-W02"));
    assertEquals(Integer.valueOf(1), result.get("2025-W03"));
  }


  @Test
  public void testEventsByWeekMetricType() {
    EventsByWeekCalculator calc = new EventsByWeekCalculator();
    assertEquals(MetricType.EVENTS_BY_WEEK, calc.getMetricType());
  }

  @Test
  public void testEventsByMonthEmpty() {
    EventsByMonthCalculator calc = new EventsByMonthCalculator();
    Map<YearMonth, Integer> result = calc.getResult();

    assertTrue(result.isEmpty());
  }

  @Test
  public void testEventsByMonthSingle() {
    EventsByMonthCalculator calc = new EventsByMonthCalculator();
    events.add(createEvent("January Event", LocalDate.of(2025, 1, 15),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));

    events.forEach(calc::visit);

    Map<YearMonth, Integer> result = calc.getResult();

    assertEquals(1, result.size());
    assertEquals(Integer.valueOf(1), result.get(YearMonth.of(2025, 1)));
  }

  @Test
  public void testEventsByMonthMultipleSameMonth() {
    EventsByMonthCalculator calc = new EventsByMonthCalculator();
    events.add(createEvent("Event 1", LocalDate.of(2025, 1, 5),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));
    events.add(createEvent("Event 2", LocalDate.of(2025, 1, 15),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));
    events.add(createEvent("Event 3", LocalDate.of(2025, 1, 25),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));

    events.forEach(calc::visit);

    Map<YearMonth, Integer> result = calc.getResult();

    assertEquals(1, result.size());
    assertEquals(Integer.valueOf(3), result.get(YearMonth.of(2025, 1)));
  }

  @Test
  public void testEventsByMonthMultipleMonths() {
    EventsByMonthCalculator calc = new EventsByMonthCalculator();
    events.add(createEvent("January", LocalDate.of(2025, 1, 15),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));
    events.add(createEvent("February", LocalDate.of(2025, 2, 15),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));
    events.add(createEvent("March", LocalDate.of(2025, 3, 15),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));

    events.forEach(calc::visit);

    Map<YearMonth, Integer> result = calc.getResult();

    assertEquals(3, result.size());
    assertEquals(Integer.valueOf(1), result.get(YearMonth.of(2025, 1)));
    assertEquals(Integer.valueOf(1), result.get(YearMonth.of(2025, 2)));
    assertEquals(Integer.valueOf(1), result.get(YearMonth.of(2025, 3)));
  }

  @Test
  public void testEventsByMonthCrossYear() {
    EventsByMonthCalculator calc = new EventsByMonthCalculator();
    events.add(createEvent("December 2024", LocalDate.of(2024, 12, 15),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));
    events.add(createEvent("January 2025", LocalDate.of(2025, 1, 15),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));

    events.forEach(calc::visit);

    Map<YearMonth, Integer> result = calc.getResult();

    assertEquals(2, result.size());
    assertEquals(Integer.valueOf(1), result.get(YearMonth.of(2024, 12)));
    assertEquals(Integer.valueOf(1), result.get(YearMonth.of(2025, 1)));
  }

  @Test
  public void testEventsByWeekCrossYear() {
    EventsByWeekCalculator calc = new EventsByWeekCalculator();
    events.add(createEvent("End of 2024", LocalDate.of(2024, 12, 30),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));
    events.add(createEvent("Start of 2025", LocalDate.of(2025, 1, 2),
        LocalTime.of(9, 0), LocalTime.of(10, 0), LocationType.PHYSICAL));

    events.forEach(calc::visit);

    Map<String, Integer> result = calc.getResult();

    assertEquals(1, result.size());
    assertEquals(Integer.valueOf(2), result.get("2025-W01"));
  }

  @Test
  public void testEventsByMonthMetricType() {
    EventsByMonthCalculator calc = new EventsByMonthCalculator();
    assertEquals(MetricType.EVENTS_BY_MONTH, calc.getMetricType());
  }

  @Test
  public void testOnlineVsPhysicalEmpty() {
    OnlineVsPhysicalCalculator calc = new OnlineVsPhysicalCalculator();
    Map<String, Double> result = calc.getResult();

    assertEquals(0.0, result.get("online"), 0.001);
    assertEquals(0.0, result.get("physical"), 0.001);
  }

  @Test
  public void testOnlineVsPhysicalAllOnline() {
    OnlineVsPhysicalCalculator calc = new OnlineVsPhysicalCalculator();
    events.add(createEvent("Online 1", startDate, LocalTime.of(9, 0),
        LocalTime.of(10, 0), LocationType.ONLINE));
    events.add(createEvent("Online 2", startDate, LocalTime.of(11, 0),
        LocalTime.of(12, 0), LocationType.ONLINE));

    events.forEach(calc::visit);

    Map<String, Double> result = calc.getResult();

    assertEquals(100.0, result.get("online"), 0.001);
    assertEquals(0.0, result.get("physical"), 0.001);
  }

  @Test
  public void testOnlineVsPhysicalAllPhysical() {
    OnlineVsPhysicalCalculator calc = new OnlineVsPhysicalCalculator();
    events.add(createEvent("Physical 1", startDate, LocalTime.of(9, 0),
        LocalTime.of(10, 0), LocationType.PHYSICAL));
    events.add(createEvent("Physical 2", startDate, LocalTime.of(11, 0),
        LocalTime.of(12, 0), LocationType.PHYSICAL));

    events.forEach(calc::visit);

    Map<String, Double> result = calc.getResult();

    assertEquals(0.0, result.get("online"), 0.001);
    assertEquals(100.0, result.get("physical"), 0.001);
  }

  @Test
  public void testOnlineVsPhysicalMixed() {
    OnlineVsPhysicalCalculator calc = new OnlineVsPhysicalCalculator();
    events.add(createEvent("Online 1", startDate, LocalTime.of(9, 0),
        LocalTime.of(10, 0), LocationType.ONLINE));
    events.add(createEvent("Physical 1", startDate, LocalTime.of(11, 0),
        LocalTime.of(12, 0), LocationType.PHYSICAL));
    events.add(createEvent("Physical 2", startDate, LocalTime.of(13, 0),
        LocalTime.of(14, 0), LocationType.PHYSICAL));
    events.add(createEvent("Online 2", startDate, LocalTime.of(15, 0),
        LocalTime.of(16, 0), LocationType.ONLINE));

    events.forEach(calc::visit);

    Map<String, Double> result = calc.getResult();

    assertEquals(50.0, result.get("online"), 0.001);
    assertEquals(50.0, result.get("physical"), 0.001);
  }

  @Test
  public void testOnlineVsPhysicalUnevenSplit() {
    OnlineVsPhysicalCalculator calc = new OnlineVsPhysicalCalculator();
    events.add(createEvent("Online 1", startDate, LocalTime.of(9, 0),
        LocalTime.of(10, 0), LocationType.ONLINE));
    events.add(createEvent("Physical 1", startDate, LocalTime.of(11, 0),
        LocalTime.of(12, 0), LocationType.PHYSICAL));
    events.add(createEvent("Physical 2", startDate, LocalTime.of(13, 0),
        LocalTime.of(14, 0), LocationType.PHYSICAL));

    events.forEach(calc::visit);

    Map<String, Double> result = calc.getResult();

    assertEquals(33.333, result.get("online"), 0.001);
    assertEquals(66.666, result.get("physical"), 0.001);
  }

  @Test
  public void testOnlineVsPhysicalNullLocation() {
    OnlineVsPhysicalCalculator calc = new OnlineVsPhysicalCalculator();
    events.add(createEvent("No Location", startDate, LocalTime.of(9, 0),
        LocalTime.of(10, 0), null));
    events.add(createEvent("Physical", startDate, LocalTime.of(11, 0),
        LocalTime.of(12, 0), LocationType.PHYSICAL));

    events.forEach(calc::visit);

    Map<String, Double> result = calc.getResult();

    assertEquals(0.0, result.get("online"), 0.001);
    assertEquals(100.0, result.get("physical"), 0.001);
  }

  @Test
  public void testOnlineVsPhysicalMetricType() {
    OnlineVsPhysicalCalculator calc = new OnlineVsPhysicalCalculator();
    assertEquals(MetricType.ONLINE_VS_PHYSICAL_PERCENTAGE, calc.getMetricType());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testAverageEventsPerDayNullStartDate() {
    new AverageEventsPerDayCalculator(null, LocalDate.of(2025, 1, 31));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testAverageEventsPerDayNullEndDate() {
    new AverageEventsPerDayCalculator(LocalDate.of(2025, 1, 1), null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testAverageEventsPerDayBothNull() {
    new AverageEventsPerDayCalculator(null, null);
  }

  @Test
  public void testAverageEventsPerDayEndBeforeStart() {
    AverageEventsPerDayCalculator calc = new AverageEventsPerDayCalculator(
        LocalDate.of(2025, 1, 31), LocalDate.of(2025, 1, 1));

    assertEquals(0.0, calc.getResult(), 0.001);
  }

  @Test
  public void testDashboardResultGetters() {
    Map.Entry<LocalDate, Integer> busiest =
        new AbstractMap.SimpleEntry<>(LocalDate.of(2025, 1, 15), 5);
    Map.Entry<LocalDate, Integer> leastBusy =
        new AbstractMap.SimpleEntry<>(LocalDate.of(2025, 1, 20), 1);

    Map<String, Double> onlinePhysical = new HashMap<>();
    onlinePhysical.put("online", 40.0);
    onlinePhysical.put("physical", 60.0);

    DashboardResult result = DashboardResult.newBuilder()
        .startDate(LocalDate.of(2025, 1, 1))
        .endDate(LocalDate.of(2025, 1, 31))
        .totalEvents(10)
        .averageEventsPerDay(0.32)
        .busiestDay(busiest)
        .leastBusyDay(leastBusy)
        .onlineVsPhysicalPercentage(onlinePhysical)
        .build();

    assertEquals(0.32, result.getAverageEventsPerDay(), 0.001);
    assertEquals(LocalDate.of(2025, 1, 15), result.getBusiestDay().getKey());
    assertEquals(Integer.valueOf(5), result.getBusiestDay().getValue());
    assertEquals(LocalDate.of(2025, 1, 20), result.getLeastBusyDay().getKey());
    assertEquals(Integer.valueOf(1), result.getLeastBusyDay().getValue());
    assertEquals(Double.valueOf(40.0), result.getOnlineVsPhysicalPercentage().get("online"));
    assertEquals(Double.valueOf(60.0), result.getOnlineVsPhysicalPercentage().get("physical"));
  }

  @Test
  public void testAverageEventsPerDaySameDayBoundary() {
    LocalDate sameDay = LocalDate.of(2025, 1, 15);
    AverageEventsPerDayCalculator calc = new AverageEventsPerDayCalculator(sameDay, sameDay);
    events.add(createEvent("Test", sameDay, LocalTime.of(9, 0),
        LocalTime.of(10, 0), LocationType.PHYSICAL));
    events.forEach(calc::visit);
    assertEquals(1.0, calc.getResult(), 0.001);
  }

  @Test
  public void testAverageEventsPerDayZeroDaysReturnsZero() {
    LocalDate start = LocalDate.of(2025, 1, 10);
    LocalDate end = LocalDate.of(2025, 1, 9);
    AverageEventsPerDayCalculator calc = new AverageEventsPerDayCalculator(start, end);
    events.add(createEvent("Test", start, LocalTime.of(9, 0),
        LocalTime.of(10, 0), LocationType.PHYSICAL));
    events.forEach(calc::visit);
    assertEquals(0.0, calc.getResult(), 0.001);
  }
}