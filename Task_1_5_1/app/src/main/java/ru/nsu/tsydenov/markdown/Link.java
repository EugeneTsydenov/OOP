package ru.nsu.tsydenov.markdown;

import java.util.Objects;

/**
 * A link in Markdown.
 */
public final class Link extends Element {
    private final Text content;
    private final String url;

    /**
     * Creates a link from a text element.
     *
     * @param content link text
     * @param url link URL
     * @throws NullPointerException if the text or URL is null
     */
    public Link(Text content, String url) {
        this.content = Objects.requireNonNull(content);
        this.url = Objects.requireNonNull(url);
    }

    /**
     * Creates a link from plain text.
     *
     * @param content link text
     * @param url link URL
     * @throws NullPointerException if the text or URL is null
     */
    public Link(String content, String url) {
        this(new Text(content), url);
    }

    /**
     * Formats the text and URL as a Markdown link.
     *
     * <p>For example, {@code new Link("Home", "/home")} returns {@code [Home](/home)}.
     *
     * @return the Markdown link
     */
    @Override
    public String toString() {
        return "[" + content + "](" + url + ")";
    }

    /**
     * Checks if another object is equal to this element.
     *
     * @param obj object to compare
     * @return true if the other link has the same text and URL
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Link other)) {
            return false;
        }

        return content.equals(other.content)
            && url.equals(other.url);
    }

    /**
     * Gets a hash code from the link text and URL.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(content, url);
    }
}
