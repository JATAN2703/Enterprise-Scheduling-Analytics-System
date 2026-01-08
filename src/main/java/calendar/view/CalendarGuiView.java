package calendar.view;

import calendar.controller.Features;
import calendar.model.Event;
import calendar.model.analytics.DashboardResult;
import java.time.LocalDate;
import java.util.List;

/**
 * The interface for the Graphical User Interface of the Calendar Application.
 * This defines how the Controller interacts with the View.
 */
public interface CalendarGuiView {

  /**
   * Registers the Features (Controller callbacks) with the View.
   * This allows the View to notify the Controller of user actions.
   *
   * @param features The controller actions.
   */
  void addFeatures(Features features);

  /**
   * Makes the GUI visible to the user.
   */
  void display();

  /**
   * Refreshes the main calendar grid.
   *
   * @param currentMonth The month currently being viewed (used for the header label).
   * @param events       The list of all events in the active calendar (the view filters
   *     them for the month/days).
   * @param currentCalName The name of the calendar currently active.
   */
  void refresh(LocalDate currentMonth, List<Event> events, String currentCalName);

  /**
   * Updates the list of calendars available in the UI dropdown.
   *
   * @param calendarNames A list of calendar names.
   * @param currentSelection The name that should be currently selected.
   */
  void setAvailableCalendars(List<String> calendarNames, String currentSelection);

  /**
   * Opens a dialog showing the events for a specific day.
   * Allows the user to create new events or edit existing ones on this day.
   *
   * @param date        The date being viewed.
   * @param eventsOnDay The list of events occurring on this date.
   */
  void showDayDetails(LocalDate date, List<Event> eventsOnDay);

  /**
   * Opens a dialog for the user to input details for a new event.
   *
   * @param date The default date to pre-fill (usually the one clicked).
   */
  void showCreateEventForm(LocalDate date);

  /**
   * Opens a dialog for the user to edit an existing event.
   *
   * @param event The event to edit.
   */
  void showEditEventForm(Event event);

  /**
   * Displays an error message to the user (e.g., via a popup).
   *
   * @param message The error message text.
   */
  void showErrorMessage(String message);

  /**
   * Displays the analytics dashboard with various metrics.
   *
   * @param result The dashboard result containing all metrics to display.
   */
  void displayDashboard(DashboardResult result);
}