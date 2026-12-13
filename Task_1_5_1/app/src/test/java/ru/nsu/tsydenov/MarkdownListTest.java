package ru.nsu.tsydenov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.nsu.tsydenov.markdown.Element;
import ru.nsu.tsydenov.markdown.MarkdownList;
import ru.nsu.tsydenov.markdown.Text;

/**
 * Tests the MarkdownList class.
 */
class MarkdownListTest {

    @Test
    @DisplayName("Test: a bulleted list can contain formatted items")
    void testBulletedList() {
        MarkdownList list = new MarkdownList(List.of(new Text("Java"), new Text.Bold("Python")),
                false);

        assertEquals("- Java\n- **Python**", list.toString());
    }

    @Test
    @DisplayName("Test: a numbered list starts at 1 and preserves the item order")
    void testNumberedList() {
        MarkdownList list = new MarkdownList(List.of(new Text("First"), new Text("Second")),
                true);

        assertEquals("1. First\n2. Second", list.toString());
    }

    @Test
    @DisplayName("Test: a list indents wrapped lines and nested items")
    void testMultilineAndNestedListItems() {
        MarkdownList nested = new MarkdownList(List.of(new Text("Child")), false);
        MarkdownList list = new MarkdownList(List.of(new Text("First\nContinued"), nested),
                true);

        assertEquals("1. First\n   Continued\n2. - Child", list.toString());
    }

    @Test
    @DisplayName("Test: an empty list returns an empty string")
    void testEmptyList() {
        assertEquals("", new MarkdownList(List.of(), false).toString());
        assertEquals("", new MarkdownList(List.of(), true).toString());
    }

    @Test
    @DisplayName("Test: a list keeps a copy of the input items")
    void testListKeepsCopy() {
        List<Element> items = new ArrayList<>();
        items.add(new Text("First"));
        MarkdownList list = new MarkdownList(items, false);
        items.add(new Text("Second"));

        assertEquals("- First", list.toString());
    }

    @Test
    @DisplayName("Test: list equality uses the list type, items, and order")
    void testListEquality() {
        List<Element> items = List.of(new Text("First"), new Text("Second"));
        MarkdownList list = new MarkdownList(items, false);
        MarkdownList sameList = new MarkdownList(List.of(new Text("First"), new Text("Second")),
                false);

        assertEquals(list, sameList);
        assertEquals(list.hashCode(), sameList.hashCode());
        assertNotEquals(list, new MarkdownList(items, true));
        assertNotEquals(list, new MarkdownList(List.of(new Text("First")), false));
        assertNotEquals(list, new MarkdownList(items.reversed(), false));
    }

    @Test
    @DisplayName("Test: a null list or item throws exception")
    void testNullListValuesThrowException() {
        List<Element> items = new ArrayList<>();
        items.add(null);

        assertThrows(NullPointerException.class, () -> new MarkdownList(null, false));
        assertThrows(NullPointerException.class, () -> new MarkdownList(items, true));
    }
}
