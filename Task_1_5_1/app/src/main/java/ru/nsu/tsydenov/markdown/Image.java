package ru.nsu.tsydenov.markdown;

import java.util.Objects;

/**
 * An image in Markdown.
 */
public final class Image extends Element {
    private final String alt;
    private final String url;

    /**
     * Creates an image.
     *
     * @param alt text to show when the image is unavailable
     * @param url image URL or path
     * @throws NullPointerException if the alternative text or URL is null
     */
    public Image(String alt, String url) {
        this.alt = Objects.requireNonNull(alt);
        this.url = Objects.requireNonNull(url);
    }

    /**
     * Formats the alternative text and URL as a Markdown image.
     *
     * <p>For example, {@code new Image("Logo", "logo.png")} returns
     * {@code ![Logo](logo.png)}.
     *
     * @return the Markdown image
     */
    @Override
    public String toString() {
        return "![" + alt + "](" + url + ")";
    }

    /**
     * Checks if another object is equal to this element.
     *
     * @param obj object to compare
     * @return true if the other image has the same alternative text and URL
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Image other)) {
            return false;
        }

        return alt.equals(other.alt)
            && url.equals(other.url);
    }

    /**
     * Gets a hash code from the alternative text and URL.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(alt, url);
    }
}
