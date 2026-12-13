package ru.nsu.tsydenov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.nsu.tsydenov.markdown.Header;
import ru.nsu.tsydenov.markdown.Text;

/**
 * Tests the Header class.
 */
class HeaderTest {

    @Test
    @DisplayName("Test: headings support levels from 1 to 6")
    void testHeadingLevels() {
        assertEquals("# Title", new Header("Title", 1).toString());
        assertEquals("### Title", new Header("Title", 3).toString());
        assertEquals("###### Title", new Header("Title", 6).toString());
    }

    @Test
    @DisplayName("Test: a heading can contain formatted text")
    void testHeadingWithFormattedText() {
        Header heading = new Header(new Text.Bold("Title"), 2);

        assertEquals("## **Title**", heading.toString());
    }

    @Test
    @DisplayName("Test: heading levels outside 1 to 6 throw exception")
    void testInvalidHeadingLevelThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Header("Title", 0));
        assertThrows(IllegalArgumentException.class, () -> new Header("Title", 7));
    }

    @Test
    @DisplayName("Test: null heading text throws exception")
    void testNullHeadingTextThrowsException() {
        assertThrows(NullPointerException.class, () -> new Header((String) null, 1));
        assertThrows(NullPointerException.class, () -> new Header((Text) null, 1));
    }

    @Test
    @DisplayName("Test: heading equality uses the text and level")
    void testHeadingEquality() {
        Header heading = new Header("Title", 2);
        Header sameHeading = new Header(new Text("Title"), 2);

        assertEquals(heading, sameHeading);
        assertEquals(heading.hashCode(), sameHeading.hashCode());
        assertNotEquals(heading, new Header("Other", 2));
        assertNotEquals(heading, new Header("Title", 3));
        assertNotEquals(heading, new Header(new Text.Bold("Title"), 2));
    }
}
