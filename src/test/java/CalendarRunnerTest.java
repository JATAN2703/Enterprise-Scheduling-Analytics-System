import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintStream;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * class for Tests for CalendarRunner  of the main method.
 */
public class CalendarRunnerTest {

  private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
  private final PrintStream originalErr = System.err;
  private File tempFile;

  /**
   * before test setup.
   */
  @Before
  public void setUp() {
    System.setErr(new PrintStream(errContent));
  }

  /**
   * after test setup.
   */
  @After
  public void tearDown() {
    System.setErr(originalErr);
    if (tempFile != null && tempFile.exists()) {
      tempFile.delete();
    }
  }



  @Test
  public void testMainMissingModeFlag() {
    String[] args = {"interactive"};
    CalendarRunner.main(args);
    // Updated to match the new error message in CalendarRunner
    assertTrue(errContent.toString().contains("Invalid usage"));
  }

  @Test
  public void testMainUnknownMode() {
    String[] args = {"--mode", "unknown"};
    CalendarRunner.main(args);
    assertTrue(errContent.toString().contains("Unknown mode"));
  }

  @Test
  public void testMainInteractiveTooManyArgs() {
    String[] args = {"--mode", "interactive", "extra"};
    CalendarRunner.main(args);
    assertTrue(errContent.toString().contains("Interactive mode takes no other arguments"));
  }

  @Test
  public void testMainHeadlessMissingFile() {
    String[] args = {"--mode", "headless"};
    CalendarRunner.main(args);
    assertTrue(errContent.toString().contains("Headless mode requires a file path"));
  }

  @Test
  public void testMainHeadlessFileNotFound() {
    String[] args = {"--mode", "headless", "nonexistent_file.txt"};
    CalendarRunner.main(args);
    assertTrue(errContent.toString().contains("Error:"));
  }

  @Test
  public void testMainHeadlessValidFile() throws Exception {
    tempFile = File.createTempFile("test_commands", ".txt");
    try (FileWriter writer = new FileWriter(tempFile)) {
      writer.write("create-calendar --name Test --timezone America/New_York\n");
      writer.write("use-calendar --name Test\n");
      writer.write("create event \"Test Event\" from 2025-10-30T10:00 to 2025-10-30T11:00\n");
      writer.write("print events on 2025-10-30\n");
      writer.write("exit\n");
    }

    String[] args = {"--mode", "headless", tempFile.getAbsolutePath()};
    CalendarRunner.main(args);

    assertTrue("Headless mode with valid script failed", errContent.toString().isEmpty());
  }

  @Test
  public void testMainHeadlessNoExit() throws Exception {
    tempFile = File.createTempFile("test_commands_no_exit", ".txt");
    try (FileWriter writer = new FileWriter(tempFile)) {
      writer.write("create-calendar --name Test --timezone America/New_York\n");
    }

    String[] args = {"--mode", "headless", tempFile.getAbsolutePath()};
    CalendarRunner.main(args);

    assertTrue(errContent.toString().contains("Input source ended without an 'exit' command."));
  }

  @Test
  public void testMainCaseInsensitiveMode() throws Exception {
    tempFile = File.createTempFile("test_case", ".txt");
    try (FileWriter writer = new FileWriter(tempFile)) {
      writer.write("create-calendar --name Test --timezone America/New_York\n");
      writer.write("exit\n");
    }

    String[] args = {"--MODE", "HEADLESS", tempFile.getAbsolutePath()};
    CalendarRunner.main(args);

    assertTrue("Headless mode with uppercase args failed", errContent.toString().isEmpty());
  }
}