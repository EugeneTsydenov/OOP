package ru.nsu.tsydenov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.nsu.tsydenov.markdown.Element;
import ru.nsu.tsydenov.markdown.Quote;
import ru.nsu.tsydenov.markdown.Text;

/**
 * Tests the Quote class.
 */
class QuoteTest {

    @Test
    @DisplayName("Test: a quote adds a marker to each line")
    void testQuoteWithMultipleLines() {
        Quote quote = new Quote("First\n\nSecond");

        assertEquals("> First\n> \n> Second", quote.toString());
    }

    @Test
    @DisplayName("Test: a quote can contain formatted text or another quote")
    void testQuoteWithMarkdownElements() {
        assertEquals("> **Hello**", new Quote(new Text.Bold("Hello")).toString());
        assertEquals("> > Hello", new Quote(new Quote("Hello")).toString());
    }

    @Test
    @DisplayName("Test: quote equality uses the quoted element")
    void testQuoteEquality() {
        Quote quote = new Quote("Hello");
        Quote sameQuote = new Quote(new Text("Hello"));

        assertEquals(quote, sameQuote);
        assertEquals(quote.hashCode(), sameQuote.hashCode());
        assertNotEquals(quote, new Quote("World"));
        assertNotEquals(quote, new Quote(new Text.Bold("Hello")));
    }

    @Test
    @DisplayName("Test: null quote content throws exception")
    void testNullQuoteContentThrowsException() {
        assertThrows(NullPointerException.class, () -> new Quote((String) null));
        assertThrows(NullPointerException.class, () -> new Quote((Element) null));
    }
}
