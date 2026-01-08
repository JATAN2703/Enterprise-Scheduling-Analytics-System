import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import calendar.view.TextualView;
import java.io.IOException;
import org.junit.Test;

/**
 * Tests for the TextualView class.
 */
public class TextualViewTest {

  /**
   * Tests the display method of TextualView.
   *
   * @throws IOException if an I/O error occurs
   */
  @Test
  public void testDisplay() throws IOException {
    StringBuffer output = new StringBuffer();
    TextualView view = new TextualView(output);

    view.display("Hello");
    assertEquals("Hello", output.toString());

    view.display(" World");
    assertEquals("Hello World", output.toString());
  }

  /**
   * Tests the displayLine method of TextualView.
   *
   * @throws IOException if an I/O error occurs
   */
  @Test
  public void testDisplayLine() throws IOException {
    StringBuffer output = new StringBuffer();
    TextualView view = new TextualView(output);

    view.displayLine("Line 1");
    view.displayLine("Line 2");

    assertEquals("Line 1\nLine 2\n", output.toString());
  }

  @Test
  public void testConstructorThrowsOnNull() {
    assertThrows(IllegalArgumentException.class, () -> new TextualView(null));
  }
}