package ru.nsu.tsydenov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.nsu.tsydenov.markdown.Text;

/**
 * Tests the Text class.
 */
class TextTest {

    @Test
    @DisplayName("Test: plain text keeps its content")
    void testPlainText() {
        assertEquals("Hello\nworld", new Text("Hello\nworld").toString());
        assertEquals("", new Text("").toString());
    }

    @Test
    @DisplayName("Test: format text as bold, italic, strikethrough, or inline code")
    void testFormattedText() {
        assertEquals("**Hello**", new Text.Bold("Hello").toString());
        assertEquals("*Hello*", new Text.Italic("Hello").toString());
        assertEquals("~~Hello~~", new Text.Strike("Hello").toString());
        assertEquals("`x + 1`", new Text.Code("x + 1").toString());
    }

    @Test
    @DisplayName("Test: inline code can contain a backtick")
    void testInlineCodeWithBacktick() {
        String markdown = new Text.Code("a`b").toString();

        assertTrue(markdown.matches("(`{2,})(?:a`b| a`b )\\1"), markdown);
    }

    @Test
    @DisplayName("Test: text equality uses both content and formatting")
    void testTextEquality() {
        assertEquals(new Text("Hello"), new Text("Hello"));
        assertEquals(new Text.Bold("Hello"), new Text.Bold("Hello"));
        assertEquals(new Text.Italic("Hello"), new Text.Italic("Hello"));
        assertEquals(new Text.Strike("Hello"), new Text.Strike("Hello"));
        assertEquals(new Text.Code("Hello"), new Text.Code("Hello"));

        assertNotEquals(new Text("Hello"), new Text("World"));
        assertNotEquals(new Text.Bold("Hello"), new Text.Bold("World"));
        assertNotEquals(new Text.Italic("Hello"), new Text.Italic("World"));
        assertNotEquals(new Text.Strike("Hello"), new Text.Strike("World"));
        assertNotEquals(new Text.Code("Hello"), new Text.Code("World"));

        assertNotEquals(new Text("Hello"), new Text.Bold("Hello"));
        assertNotEquals(new Text.Bold("Hello"), new Text.Italic("Hello"));
        assertNotEquals(new Text.Italic("Hello"), new Text.Strike("Hello"));
        assertNotEquals(new Text.Strike("Hello"), new Text.Code("Hello"));
    }

    @Test
    @DisplayName("Test: equal text has the same hash code")
    void testTextHashCode() {
        assertEquals(new Text("Hello").hashCode(), new Text("Hello").hashCode());
        assertEquals(new Text.Bold("Hello").hashCode(), new Text.Bold("Hello").hashCode());
        assertEquals(new Text.Italic("Hello").hashCode(), new Text.Italic("Hello").hashCode());
        assertEquals(new Text.Strike("Hello").hashCode(), new Text.Strike("Hello").hashCode());
        assertEquals(new Text.Code("Hello").hashCode(), new Text.Code("Hello").hashCode());
    }

    @Test
    @DisplayName("Test: null text throws exception")
    void testNullTextThrowsException() {
        assertThrows(NullPointerException.class, () -> new Text(null));
        assertThrows(NullPointerException.class, () -> new Text.Bold(null));
        assertThrows(NullPointerException.class, () -> new Text.Italic(null));
        assertThrows(NullPointerException.class, () -> new Text.Strike(null));
        assertThrows(NullPointerException.class, () -> new Text.Code(null));
    }
}
