package ru.nsu.tsydenov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.nsu.tsydenov.markdown.Element;
import ru.nsu.tsydenov.markdown.Header;
import ru.nsu.tsydenov.markdown.Task;
import ru.nsu.tsydenov.markdown.Text;

/**
 * Tests the Element class.
 */
class ElementTest {

    @Test
    @DisplayName("Test: serialize different elements through the same type")
    void testSerializeElements() {
        Element heading = new Header("Title", 1);
        Element task = new Task("Write code", true);

        assertEquals("# Title", heading.toString());
        assertEquals("- [x] Write code", task.toString());
    }

    @Test
    @DisplayName("Test: equal elements follow the equality contract")
    void testEqualityContract() {
        Element first = new Text.Bold("Hello");
        Element second = new Text.Bold("Hello");
        Element third = new Text.Bold("Hello");

        assertEquals(first, first);
        assertEquals(first, second);
        assertEquals(second, third);
        assertEquals(second, first);
        assertEquals(first, third);
        assertEquals(first.hashCode(), second.hashCode());
        assertFalse(first.equals(null));
        assertFalse(first.equals("**Hello**"));
    }

    @Test
    @DisplayName("Test: elements of different types can have the same output")
    void testDifferentTypesWithSameOutput() {
        Element text = new Text("# Title");
        Element heading = new Header("Title", 1);

        assertEquals(text.toString(), heading.toString());
        assertNotEquals(text, heading);
        assertNotEquals(heading, text);
    }
}
