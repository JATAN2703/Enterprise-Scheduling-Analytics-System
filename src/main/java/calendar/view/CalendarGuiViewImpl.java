package calendar.view;

import calendar.controller.Features;
import calendar.model.Event;
import calendar.model.EventStatus;
import calendar.model.LocationType;
import calendar.model.analytics.DashboardResult;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * The concrete Swing implementation class of the Calendar View.
 */
public class CalendarGuiViewImpl extends JFrame implements CalendarGuiView {

  private Features features;
  private final JPanel mainPanel;
  private final JPanel gridPanel;
  private final JLabel monthLabel;
  private final JComboBox<String> calendarSelector;

  private static final DateTimeFormatter MONTH_YEAR_FMT = DateTimeFormatter.ofPattern("MMMM yyyy");
  private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

  /**
   * Constructor initializes the basic frame structure.
   */
  public CalendarGuiViewImpl() {
    super("PDP Calendar Application");
    this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    this.setSize(1150, 850);
    this.setLayout(new BorderLayout(10, 10));

    final JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

    final JButton nextBtn = new JButton(">");
    monthLabel = new JLabel("Month Year");
    monthLabel.setFont(monthLabel.getFont().deriveFont(24.0f));
    JButton prevBtn = new JButton("<");
    monthLabel.setBorder(new EmptyBorder(0, 20, 0, 20));

    prevBtn.addActionListener(e -> features.previousMonth());
    nextBtn.addActionListener(e -> features.nextMonth());

    navPanel.add(prevBtn);
    navPanel.add(monthLabel);
    navPanel.add(nextBtn);
    navPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

    final JPanel sidePanel = new JPanel();
    sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));
    sidePanel.setBorder(new EmptyBorder(10, 10, 10, 10));
    sidePanel.setPreferredSize(new Dimension(250, 800));
    sidePanel.setBackground(new Color(245, 245, 245));

    JLabel calLabel = new JLabel("Current Calendar");
    calLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
    calLabel.setFont(calLabel.getFont().deriveFont(14f));

    calendarSelector = new JComboBox<>();
    calendarSelector.setAlignmentX(Component.LEFT_ALIGNMENT);
    calendarSelector.setMaximumSize(new Dimension(230, 30));
    calendarSelector.addActionListener(e -> {
      String selected = (String) calendarSelector.getSelectedItem();
      if (selected != null && features != null) {
        features.switchCalendar(selected);
      }
    });

    JButton createCalBtn = new JButton("Create New Calendar");
    createCalBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
    createCalBtn.setMaximumSize(new Dimension(230, 35));
    createCalBtn.addActionListener(e -> promptCreateCalendar());

    JButton addEventBtn = new JButton(" +  Add Event");
    addEventBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
    addEventBtn.setMaximumSize(new Dimension(230, 40));
    addEventBtn.setBackground(new Color(220, 230, 255));
    addEventBtn.addActionListener(e -> showCreateEventForm(LocalDate.now()));

    JButton searchBtn = new JButton("Search Events");
    searchBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
    searchBtn.setMaximumSize(new Dimension(230, 35));
    searchBtn.addActionListener(e -> promptSearch());

    JButton availBtn = new JButton("Check Availability");
    availBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
    availBtn.setMaximumSize(new Dimension(230, 35));
    availBtn.addActionListener(e -> promptAvailability());

    JButton exportBtn = new JButton("Export Calendar");
    exportBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
    exportBtn.setMaximumSize(new Dimension(230, 35));
    exportBtn.addActionListener(e -> promptExport());

    JButton dashboardBtn = new JButton("Show Dashboard");
    dashboardBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
    dashboardBtn.setMaximumSize(new Dimension(230, 35));
    dashboardBtn.addActionListener(e -> promptDashboard());

    sidePanel.add(calLabel);
    sidePanel.add(Box.createVerticalStrut(5));
    sidePanel.add(calendarSelector);
    sidePanel.add(Box.createVerticalStrut(10));
    sidePanel.add(createCalBtn);
    sidePanel.add(Box.createVerticalStrut(30));
    sidePanel.add(new JLabel("Actions"));
    sidePanel.add(Box.createVerticalStrut(5));
    sidePanel.add(addEventBtn);
    sidePanel.add(Box.createVerticalStrut(10));
    sidePanel.add(searchBtn);
    sidePanel.add(Box.createVerticalStrut(10));
    sidePanel.add(availBtn);
    sidePanel.add(Box.createVerticalStrut(10));
    sidePanel.add(exportBtn);
    sidePanel.add(Box.createVerticalGlue());
    sidePanel.add(Box.createVerticalStrut(10));
    sidePanel.add(dashboardBtn);

    gridPanel = new JPanel(new GridLayout(0, 7));

    this.add(navPanel, BorderLayout.NORTH);
    this.add(sidePanel, BorderLayout.EAST);
    this.add(new JScrollPane(gridPanel), BorderLayout.CENTER);

    this.mainPanel = navPanel;
  }

  @Override
  public void addFeatures(Features features) {
    this.features = features;
  }

  @Override
  public void display() {
    this.setVisible(true);
  }

  @Override
  public void refresh(LocalDate currentMonth, List<Event> events, String currentCalName) {
    monthLabel.setText(currentMonth.format(MONTH_YEAR_FMT));
    gridPanel.removeAll();

    String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
    for (String day : days) {
      JLabel header = new JLabel(day, SwingConstants.CENTER);
      header.setBorder(BorderFactory.createEtchedBorder());
      header.setOpaque(true);
      header.setBackground(new Color(255, 254, 254, 255));
      header.setPreferredSize(new Dimension(100, 30));
      gridPanel.add(header);
    }

    YearMonth ym = YearMonth.from(currentMonth);
    LocalDate firstOfMonth = ym.atDay(1);
    int dayOfWeek = firstOfMonth.getDayOfWeek().getValue();
    int startOffset = (dayOfWeek == 7) ? 0 : dayOfWeek;

    for (int i = 0; i < startOffset; i++) {
      JPanel empty = new JPanel();
      empty.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
      empty.setBackground(new Color(255, 255, 255));
      gridPanel.add(empty);
    }

    int daysInMonth = ym.lengthOfMonth();
    for (int day = 1; day <= daysInMonth; day++) {
      LocalDate date = ym.atDay(day);
      List<Event> daysEvents = events.stream()
          .filter(e -> e.isOnDate(date))
          .collect(Collectors.toList());
      gridPanel.add(createDayPanel(date, daysEvents));
    }

    gridPanel.revalidate();
    gridPanel.repaint();
  }

  @Override
  public void showErrorMessage(String message) {
    JOptionPane.showMessageDialog(this, message, "Message", JOptionPane.INFORMATION_MESSAGE);
  }

  @Override
  public void displayDashboard(DashboardResult result) {
    JDialog dialog = new JDialog(this, "Analytics Dashboard", true);
    dialog.setSize(550, 650);
    dialog.setLayout(new BorderLayout());

    JPanel contentPanel = createDashboardContent(result);
    JScrollPane scrollPane = new JScrollPane(contentPanel);
    scrollPane.getVerticalScrollBar().setUnitIncrement(16);

    dialog.add(scrollPane, BorderLayout.CENTER);
    dialog.add(createDashboardButtonPanel(dialog), BorderLayout.SOUTH);
    dialog.setLocationRelativeTo(this);
    dialog.setVisible(true);
  }

  @Override
  public void setAvailableCalendars(List<String> calendarNames, String currentSelection) {
    var listeners = calendarSelector.getActionListeners();
    for (var l : listeners) {
      calendarSelector.removeActionListener(l);
    }

    calendarSelector.removeAllItems();
    for (String name : calendarNames) {
      calendarSelector.addItem(name);
    }
    if (currentSelection != null) {
      calendarSelector.setSelectedItem(currentSelection);
    }

    for (var l : listeners) {
      calendarSelector.addActionListener(l);
    }
  }

  @Override
  public void showDayDetails(LocalDate date, List<Event> eventsOnDay) {
    JDialog dialog = new JDialog(this, "Events on " + date, true);
    dialog.setSize(500, 500);
    dialog.setLayout(new BorderLayout());

    String[] eventStrings = eventsOnDay.stream()
        .map(e -> String.format("%s - %s: %s (%s)",
            e.getStart().format(TIME_FMT), e.getEnd().format(TIME_FMT),
            e.getSubject(), e.getLocationType()))
        .toArray(String[]::new);

    JList<String> list = new JList<>(eventStrings);
    dialog.add(new JScrollPane(list), BorderLayout.CENTER);

    final JPanel btnPanel = new JPanel();
    JButton addBtn = new JButton("Add");
    JButton editBtn = new JButton("Edit");
    JButton copyBtn = new JButton("Copy");

    addBtn.addActionListener(e -> {
      dialog.dispose();
      showCreateEventForm(date);
    });

    editBtn.addActionListener(e -> {
      int idx = list.getSelectedIndex();
      if (idx >= 0) {
        dialog.dispose();
        showEditEventForm(eventsOnDay.get(idx));
      }
    });

    copyBtn.addActionListener(e -> {
      int idx = list.getSelectedIndex();
      if (idx >= 0) {
        dialog.dispose();
        promptCopyEvent(eventsOnDay.get(idx));
      }
    });


    btnPanel.add(addBtn);
    btnPanel.add(editBtn);
    btnPanel.add(copyBtn);
    dialog.add(btnPanel, BorderLayout.SOUTH);
    dialog.setLocationRelativeTo(this);
    dialog.setVisible(true);
  }

  private JPanel createDayPanel(LocalDate date, List<Event> events) {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
    panel.setBackground(Color.WHITE);

    JLabel dateLbl = new JLabel(" " + date.getDayOfMonth());
    dateLbl.setFont(dateLbl.getFont().deriveFont(14f));
    dateLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
    panel.add(dateLbl);
    panel.add(Box.createVerticalStrut(5));

    int limit = Math.min(events.size(), 3);
    for (int i = 0; i < limit; i++) {
      JLabel evLbl = new JLabel(" • " + events.get(i).getSubject());
      evLbl.setFont(evLbl.getFont().deriveFont(11.0f));
      evLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
      panel.add(evLbl);
    }
    if (events.size() > 3) {
      JLabel more = new JLabel("  +" + (events.size() - 3) + " more");
      more.setFont(more.getFont().deriveFont(10.0f));
      more.setForeground(Color.BLUE);
      panel.add(more);
    }

    panel.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        features.selectDay(date);
      }

      @Override
      public void mouseEntered(MouseEvent e) {
        panel.setBackground(new Color(240, 248, 255));
      }

      @Override
      public void mouseExited(MouseEvent e) {
        panel.setBackground(Color.WHITE);
      }
    });
    return panel;
  }

  @Override
  public void showCreateEventForm(LocalDate date) {
    showEventForm(null, date);
  }

  @Override
  public void showEditEventForm(Event event) {
    showEventForm(event, event.getStart().toLocalDate());
  }

  private void showEventForm(Event existingEvent, LocalDate defaultDate) {
    JDialog dialog = new JDialog(this,
        existingEvent == null ? "Create Event" : "Edit Event", true);
    dialog.setLayout(new BoxLayout(dialog.getContentPane(), BoxLayout.Y_AXIS));
    dialog.setSize(450, 700);

    final JTextField subjectField = new JTextField(
        existingEvent != null ? existingEvent.getSubject() : "");
    final JTextField startDateField = new JTextField(defaultDate.toString());
    final JTextField endDateField = new JTextField(
        existingEvent != null ? existingEvent.getEnd().toLocalDate().toString()
            : defaultDate.toString());

    final JTextField startField = new JTextField(
        existingEvent != null ? existingEvent.getStart().format(TIME_FMT) : "12:00");
    final JTextField endField = new JTextField(
        existingEvent != null ? existingEvent.getEnd().format(TIME_FMT) : "13:00");
    final JTextField locField = new JTextField(
        existingEvent != null ? existingEvent.getLocation() : "");
    final JTextField descField = new JTextField(
        existingEvent != null ? existingEvent.getDescription() : "");
    JComboBox<EventStatus> statusBox = new JComboBox<>(EventStatus.values());
    if (existingEvent != null) {
      statusBox.setSelectedItem(existingEvent.getStatus());
    }

    JComboBox<LocationType> locTypeBox = new JComboBox<>(LocationType.values());
    if (existingEvent != null) {
      locTypeBox.setSelectedItem(existingEvent.getLocationType());
    }

    dialog.add(createLabelField("Subject:", subjectField));
    dialog.add(createLabelField("Start Date (YYYY-MM-DD):", startDateField));
    dialog.add(createLabelField("End Date (YYYY-MM-DD):", endDateField));
    dialog.add(createLabelField("Start Time (HH:mm):", startField));
    dialog.add(createLabelField("End Time (HH:mm):", endField));
    dialog.add(createLabelField("Location Type:", locTypeBox));
    dialog.add(createLabelField("Location Details:", locField));
    dialog.add(createLabelField("Description:", descField));
    dialog.add(createLabelField("Status:", statusBox));
    dialog.add(Box.createVerticalStrut(10));

    final JCheckBox isRecurring = new JCheckBox("Recurring Series?");


    isRecurring.addActionListener(e -> {
      if (isRecurring.isSelected()) {
        endDateField.setEnabled(false);
        endDateField.setText(startDateField.getText());
      } else {
        endDateField.setEnabled(true);
      }
    });

    final JTextField recurDays = new JTextField("M,W,F");
    JRadioButton useCount = new JRadioButton("Count:", true);
    JRadioButton useUntil = new JRadioButton("Until Date:", false);
    ButtonGroup group = new ButtonGroup();
    group.add(useCount);
    group.add(useUntil);

    final JTextField recurCount = new JTextField("5");
    final JTextField recurUntil = new JTextField(defaultDate.plusMonths(1).toString());

    if (existingEvent == null) {
      JPanel recurPanel = new JPanel();
      recurPanel.setLayout(new BoxLayout(recurPanel, BoxLayout.Y_AXIS));
      recurPanel.setBorder(BorderFactory.createTitledBorder("Recurrence Options"));
      recurPanel.add(isRecurring);
      recurPanel.add(createLabelField("Days (M,T...):", recurDays));

      JPanel endPanel = new JPanel(new GridLayout(2, 2));
      endPanel.add(useCount);
      endPanel.add(recurCount);
      endPanel.add(useUntil);
      endPanel.add(recurUntil);
      recurPanel.add(endPanel);

      dialog.add(recurPanel);
    }

    final JCheckBox applyToSeries = new JCheckBox("Apply changes to entire series?");
    if (existingEvent != null && existingEvent.getSeriesId() != null) {
      applyToSeries.setForeground(Color.RED);
      dialog.add(applyToSeries);
    }

    JButton saveBtn = new JButton("Save");
    saveBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
    saveBtn.addActionListener(e -> {
      try {
        String subject = subjectField.getText();
        LocalDate startDateVal = LocalDate.parse(startDateField.getText());
        LocalDate endDateVal = isRecurring.isSelected()
            ? startDateVal : LocalDate.parse(endDateField.getText());

        LocalTime s = LocalTime.parse(startField.getText());
        LocalTime en = LocalTime.parse(endField.getText());
        LocationType type = (LocationType) locTypeBox.getSelectedItem();
        String loc = locField.getText();
        String desc = descField.getText();
        EventStatus st = (EventStatus) statusBox.getSelectedItem();

        if (existingEvent != null) {
          features.updateEvent(existingEvent, subject, startDateVal, endDateVal, s, en,
              type, loc, desc, st,
              applyToSeries.isSelected());
        } else {
          if (isRecurring.isSelected()) {
            List<DayOfWeek> days = parseDays(recurDays.getText());
            Integer count = useCount.isSelected()
                ? Integer.parseInt(recurCount.getText()) : null;
            LocalDate until = useUntil.isSelected()
                ? LocalDate.parse(recurUntil.getText()) : null;

            features.createRecurringEvent(subject, startDateVal, s, en, days, count,
                until, type, loc, desc, st);
          } else {
            features.createEvent(subject, startDateVal, endDateVal, s, en,
                type, loc, desc, st);
          }
        }
        dialog.dispose();
      } catch (Exception ex) {
        showErrorMessage("Invalid input: " + ex.getMessage());
      }
    });

    dialog.add(Box.createVerticalStrut(10));
    dialog.add(saveBtn);
    dialog.setLocationRelativeTo(this);
    dialog.setVisible(true);
  }


  private void promptSearch() {
    String query = JOptionPane.showInputDialog(this, "Search for event name:");
    if (query != null && !query.isBlank()) {
      features.searchEvents(query);
    }
  }

  private void promptAvailability() {
    JTextField dateField = new JTextField(LocalDate.now().toString());
    JTextField timeField = new JTextField(LocalTime.now().format(TIME_FMT));
    JPanel panel = new JPanel(new GridLayout(0, 1));
    panel.add(new JLabel("Date (YYYY-MM-DD):"));
    panel.add(dateField);
    panel.add(new JLabel("Time (HH:mm):"));
    panel.add(timeField);

    int result = JOptionPane.showConfirmDialog(null, panel, "Check Availability",
        JOptionPane.OK_CANCEL_OPTION);
    if (result == JOptionPane.OK_OPTION) {
      try {
        LocalDate d = LocalDate.parse(dateField.getText());
        LocalTime t = LocalTime.parse(timeField.getText());
        features.checkAvailability(d, t);
      } catch (Exception e) {
        showErrorMessage("Invalid Date/Time format.");
      }
    }
  }

  private void promptCopyEvent(Event event) {
    JTextField targetCalField = new JTextField();
    JTextField targetDateField = new JTextField(event.getStart().toLocalDate().toString());

    JPanel panel = new JPanel(new GridLayout(0, 1));
    panel.add(new JLabel("Target Calendar Name:"));
    panel.add(targetCalField);
    panel.add(new JLabel("Target Date (YYYY-MM-DD):"));
    panel.add(targetDateField);

    int result = JOptionPane.showConfirmDialog(null, panel, "Copy Event",
        JOptionPane.OK_CANCEL_OPTION);
    if (result == JOptionPane.OK_OPTION) {
      try {
        LocalDate d = LocalDate.parse(targetDateField.getText());
        features.copyEvent(event, targetCalField.getText(), d);
      } catch (Exception e) {
        showErrorMessage("Invalid Date format.");
      }
    }
  }


  private JPanel createLabelField(String text, Component field) {
    JPanel p = new JPanel(new BorderLayout());
    p.add(new JLabel(" " + text), BorderLayout.WEST);
    p.add(field, BorderLayout.CENTER);
    p.setMaximumSize(new Dimension(380, 30));
    return p;
  }

  private void promptCreateCalendar() {
    JTextField nameField = new JTextField();
    String[] zones = TimeZone.getAvailableIDs();
    JComboBox<String> zoneBox = new JComboBox<>(zones);
    zoneBox.setSelectedItem(ZoneId.systemDefault().getId());

    JPanel panel = new JPanel(new GridLayout(0, 1));
    panel.add(new JLabel("Name:"));
    panel.add(nameField);
    panel.add(new JLabel("Timezone:"));
    panel.add(zoneBox);

    int result = JOptionPane.showConfirmDialog(null, panel, "Create Calendar",
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (result == JOptionPane.OK_OPTION) {
      features.createNewCalendar(nameField.getText(), (String) zoneBox.getSelectedItem());
    }
  }

  private void promptExport() {
    String filename = JOptionPane.showInputDialog(this,
        "Enter filename (ending in .csv or .ical):");
    if (filename != null && !filename.isBlank()) {
      features.exportCalendar(filename);
    }
  }

  private JPanel createDashboardContent(DashboardResult result) {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBorder(new EmptyBorder(15, 15, 15, 15));
    panel.setBackground(Color.WHITE);

    addDashboardHeader(panel, result);
    addDashboardSummary(panel, result);
    addDashboardBySubject(panel, result);
    addDashboardByWeekday(panel, result);
    addDashboardByWeek(panel, result);
    addDashboardByMonth(panel, result);

    return panel;
  }

  private void addDashboardHeader(JPanel panel, DashboardResult result) {
    JLabel header =
        new JLabel("Dashboard: " + result.getStartDate() + " to " + result.getEndDate());
    header.setFont(header.getFont().deriveFont(18f));
    header.setAlignmentX(Component.LEFT_ALIGNMENT);
    panel.add(header);
    panel.add(Box.createVerticalStrut(15));
  }

  private void addDashboardSummary(JPanel panel, DashboardResult result) {
    panel.add(createDashboardLabel("Total Events: " + result.getTotalEvents(), true));
    panel.add(Box.createVerticalStrut(8));

    panel.add(createDashboardLabel(
        String.format("Average Events Per Day: %.2f", result.getAverageEventsPerDay()), false));
    panel.add(Box.createVerticalStrut(8));

    String busiestText = formatBusyDay(result.getBusiestDay());
    panel.add(createDashboardLabel("Busiest Day: " + busiestText, false));
    panel.add(Box.createVerticalStrut(8));

    String leastBusyText = formatBusyDay(result.getLeastBusyDay());
    panel.add(createDashboardLabel("Least Busy Day: " + leastBusyText, false));
    panel.add(Box.createVerticalStrut(8));

    Map<String, Double> onlinePhysical = result.getOnlineVsPhysicalPercentage();
    panel.add(createDashboardLabel(
        String.format("Online: %.1f%%, Physical: %.1f%%", onlinePhysical.get("online"),
            onlinePhysical.get("physical")), false));
    panel.add(Box.createVerticalStrut(15));
  }

  private String formatBusyDay(Map.Entry<LocalDate, Integer> entry) {
    if (entry == null) {
      return "none";
    }
    return entry.getKey() + " (" + entry.getValue() + " events)";
  }

  private void addDashboardBySubject(JPanel panel, DashboardResult result) {
    panel.add(createDashboardSectionLabel("Events by Subject:"));
    Map<String, Integer> bySubject = result.getEventsBySubject();
    if (bySubject.isEmpty()) {
      panel.add(createDashboardLabel("  (none)", false));
    } else {
      for (Map.Entry<String, Integer> entry : bySubject.entrySet()) {
        panel.add(createDashboardLabel("  " + entry.getKey() + ": " + entry.getValue(), false));
      }
    }
    panel.add(Box.createVerticalStrut(10));
  }

  private void addDashboardByWeekday(JPanel panel, DashboardResult result) {
    panel.add(createDashboardSectionLabel("Events by Weekday:"));
    Map<DayOfWeek, Integer> byWeekday = result.getEventsByWeekday();
    for (DayOfWeek day : DayOfWeek.values()) {
      panel.add(createDashboardLabel("  " + day + ": " + byWeekday.getOrDefault(day, 0), false));
    }
    panel.add(Box.createVerticalStrut(10));
  }

  private void addDashboardByWeek(JPanel panel, DashboardResult result) {
    panel.add(createDashboardSectionLabel("Events by Week:"));
    Map<String, Integer> byWeek = result.getEventsByWeek();
    if (byWeek.isEmpty()) {
      panel.add(createDashboardLabel("  (none)", false));
    } else {
      byWeek.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry -> panel.add(
          createDashboardLabel("  " + entry.getKey() + ": " + entry.getValue(), false)));
    }
    panel.add(Box.createVerticalStrut(10));
  }

  private void addDashboardByMonth(JPanel panel, DashboardResult result) {
    panel.add(createDashboardSectionLabel("Events by Month:"));
    Map<YearMonth, Integer> byMonth = result.getEventsByMonth();
    if (byMonth.isEmpty()) {
      panel.add(createDashboardLabel("  (none)", false));
    } else {
      byMonth.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry -> panel.add(
          createDashboardLabel("  " + entry.getKey() + ": " + entry.getValue(), false)));
    }
  }

  private JLabel createDashboardLabel(String text, boolean isBold) {
    JLabel label = new JLabel(text);
    if (isBold) {
      label.setFont(label.getFont().deriveFont(java.awt.Font.BOLD, 14f));
    } else {
      label.setFont(label.getFont().deriveFont(13f));
    }
    label.setAlignmentX(Component.LEFT_ALIGNMENT);
    return label;
  }

  private JLabel createDashboardSectionLabel(String text) {
    JLabel label = new JLabel(text);
    label.setFont(label.getFont().deriveFont(java.awt.Font.BOLD, 13f));
    label.setForeground(new Color(70, 70, 70));
    label.setAlignmentX(Component.LEFT_ALIGNMENT);
    return label;
  }

  private JPanel createDashboardButtonPanel(JDialog dialog) {
    JPanel btnPanel = new JPanel();
    JButton closeBtn = new JButton("Close");
    closeBtn.addActionListener(e -> dialog.dispose());
    btnPanel.add(closeBtn);
    return btnPanel;
  }

  private List<DayOfWeek> parseDays(String text) {
    List<DayOfWeek> list = new ArrayList<>();
    String upper = text.toUpperCase();
    if (upper.contains("M")) {
      list.add(DayOfWeek.MONDAY);
    }
    if (upper.contains("T")) {
      list.add(DayOfWeek.TUESDAY);
    }
    if (upper.contains("W")) {
      list.add(DayOfWeek.WEDNESDAY);
    }
    if (upper.contains("R")) {
      list.add(DayOfWeek.THURSDAY);
    }
    if (upper.contains("F")) {
      list.add(DayOfWeek.FRIDAY);
    }
    if (upper.contains("S")) {
      list.add(DayOfWeek.SATURDAY);
    }
    if (upper.contains("U")) {
      list.add(DayOfWeek.SUNDAY);
    }
    return list;
  }

  private void promptDashboard() {
    //from first of month to today.
    JTextField startField = new JTextField(LocalDate.now().withDayOfMonth(1).toString());
    JTextField endField = new JTextField(LocalDate.now().toString());

    JPanel panel = new JPanel(new GridLayout(0, 1));
    panel.add(new JLabel("Start Date (YYYY-MM-DD):"));
    panel.add(startField);
    panel.add(new JLabel("End Date (YYYY-MM-DD):"));
    panel.add(endField);

    int result =
        JOptionPane.showConfirmDialog(this, panel, "Show Dashboard", JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

    if (result == JOptionPane.OK_OPTION) {
      try {
        LocalDate start = LocalDate.parse(startField.getText());
        LocalDate end = LocalDate.parse(endField.getText());
        features.showDashboard(start, end);
      } catch (Exception e) {
        showErrorMessage("Invalid date format. Use YYYY-MM-DD.");
      }
    }
  }
}