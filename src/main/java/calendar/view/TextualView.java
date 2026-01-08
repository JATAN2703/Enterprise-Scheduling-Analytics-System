package calendar.view;

import java.io.IOException;

/**
 * Represents the textual view of the application.
 * This class is the "V" in MVC and handles all output
 * by wrapping an Appendable.
 */
public class TextualView {

  private final Appendable out;

  /**
   * Creates a new view that sends output to the given Appendable.
   *
   * @param out the destination for all output.
   */
  public TextualView(Appendable out) {
    if (out == null) {
      throw new IllegalArgumentException("Appendable cannot be null.");
    }
    this.out = out;
  }

  /**
   * Displays a message to the user.
   *
   * @param message the message to display.
   * @throws IOException if writing to the Appendable fails.
   */
  public void display(String message) throws IOException {
    this.out.append(message);
  }

  /**
   * Displays a message to the user, followed by a new line.
   *
   * @param message the message to display.
   * @throws IOException if writing to the Appendable fails.
   */
  public void displayLine(String message) throws IOException {
    this.out.append(message).append("\n");
  }
}