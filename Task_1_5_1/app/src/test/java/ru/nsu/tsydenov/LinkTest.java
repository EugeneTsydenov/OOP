package ru.nsu.tsydenov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.nsu.tsydenov.markdown.Link;
import ru.nsu.tsydenov.markdown.Text;

/**
 * Tests the Link class.
 */
class LinkTest {

    @Test
    @DisplayName("Test: a link contains its text and URL")
    void testLinkWithPlainText() {
        Link link = new Link("Home", "https://example.com");

        assertEquals("[Home](https://example.com)", link.toString());
    }

    @Test
    @DisplayName("Test: a link can have formatted text and a relative URL")
    void testLinkWithFormattedText() {
        Link link = new Link(new Text.Italic("Guide"), "guide.md");

        assertEquals("[*Guide*](guide.md)", link.toString());
    }

    @Test
    @DisplayName("Test: a link can point to a page with parentheses in its path")
    void testLinkWithParentheses() {
        Link link = new Link("Guide", "/guide(Java)");

        assertEquals("[Guide](/guide(Java))", link.toString());
    }

    @Test
    @DisplayName("Test: link equality uses the text and URL")
    void testLinkEquality() {
        Link link = new Link("Home", "/home");
        Link sameLink = new Link(new Text("Home"), "/home");

        assertEquals(link, sameLink);
        assertEquals(link.hashCode(), sameLink.hashCode());
        assertNotEquals(link, new Link("Other", "/home"));
        assertNotEquals(link, new Link("Home", "/other"));
        assertNotEquals(link, new Link(new Text.Bold("Home"), "/home"));
    }

    @Test
    @DisplayName("Test: null link text or URL throws exception")
    void testNullLinkValuesThrowException() {
        assertThrows(NullPointerException.class, () -> new Link((String) null, "/home"));
        assertThrows(NullPointerException.class, () -> new Link((Text) null, "/home"));
        assertThrows(NullPointerException.class, () -> new Link("Home", null));
    }
}
