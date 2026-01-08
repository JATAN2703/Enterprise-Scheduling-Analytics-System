import calendar.controller.CalendarController;
import calendar.controller.CalendarControllerImpl;
import calendar.controller.CalendarGuiController;
import calendar.model.CalendarApplication;
import calendar.model.CalendarApplicationImpl;
import calendar.view.CalendarGuiView;
import calendar.view.CalendarGuiViewImpl;
import calendar.view.TextualView;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import javax.swing.SwingUtilities;

/**
 * Main entry point class for the Calendar Application.
 * Supports GUI, Interactive, and Headless modes.
 */
public class CalendarRunner {

  /**
   * The main method.
   *
   * @param args Command line arguments.
   */
  public static void main(String[] args) {

    CalendarApplication appModel = new CalendarApplicationImpl();

    if (args.length == 0) {
      launchGui(appModel);
      return;
    }

    Readable inputSource = null;
    TextualView view = new TextualView(System.out);

    try {
      if (!args[0].equalsIgnoreCase("--mode")) {
        throw new IllegalArgumentException(
            "Invalid usage. Use no args for GUI, or --mode interactive / --mode headless <file>");
      }

      String mode = args[1].toLowerCase();

      switch (mode) {
        case "interactive":
          if (args.length != 2) {
            throw new IllegalArgumentException("Interactive mode takes no other arguments.");
          }
          inputSource = new InputStreamReader(System.in);
          break;

        case "headless":
          if (args.length != 3) {
            throw new IllegalArgumentException("Headless mode requires a file path.");
          }
          inputSource = new FileReader(args[2]);
          break;

        default:
          throw new IllegalArgumentException("Unknown mode: " + args[1]);
      }

      CalendarController controller = new CalendarControllerImpl(
          appModel,
          inputSource,
          view);

      controller.run();

    } catch (IOException | IllegalArgumentException | IllegalStateException e) {
      System.err.println("Error: " + e.getMessage());
    } finally {
      if (inputSource instanceof FileReader) {
        try {
          ((FileReader) inputSource).close();
        } catch (IOException e) {
          System.err.println("Failed to close input file.");
        }
      }
    }
  }

  private static void launchGui(CalendarApplication appModel) {
    try {
      SwingUtilities.invokeAndWait(() -> {
        CalendarGuiView view = new CalendarGuiViewImpl();
        new CalendarGuiController(appModel, view);
        view.display();
      });
    } catch (Exception e) {
      System.err.println("Failed to launch GUI: " + e.getMessage());
      e.printStackTrace();
    }
  }
}