package ru.nsu.tsydenov.markdown;

import java.util.Objects;

/**
 * A block quote in Markdown.
 */
public final class Quote extends Element {
    private final Element content;

    /**
     * Creates a quote from an element.
     *
     * @param content element to quote
     * @throws NullPointerException if the element is null
     */
    public Quote(Element content) {
        this.content = Objects.requireNonNull(content);
    }

    /**
     * Creates a quote from plain text.
     *
     * @param content text to quote
     * @throws NullPointerException if the text is null
     */
    public Quote(String content) {
        this(new Text(content));
    }

    /**
     * Adds a quote mark to each line.
     *
     * <p>For example, {@code new Quote("First\nSecond")} returns
     * <pre>{@code
     * > First
     * > Second}</pre>
     *
     * @return the Markdown quote
     */
    @Override
    public String toString() {
        return "> " + content.toString().replace("\n", "\n> ");
    }

    /**
     * Checks if another object is equal to this element.
     *
     * @param obj object to compare
     * @return true if the other quote contains an equal element
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Quote other)) {
            return false;
        }

        return content.equals(other.content);
    }

    /**
     * Gets a hash code from the quoted element.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return content.hashCode();
    }
}
