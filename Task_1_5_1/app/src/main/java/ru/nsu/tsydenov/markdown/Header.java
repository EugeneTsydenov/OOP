package ru.nsu.tsydenov.markdown;

import java.util.Objects;

/**
 * A heading in Markdown.
 */
public final class Header extends Element {
    private final Text content;
    private final int level;

    /**
     * Creates a heading from a text element.
     *
     * @param content heading text
     * @param level heading level from 1 to 6
     * @throws IllegalArgumentException if the level is outside this range
     * @throws NullPointerException if the text is null
     */
    public Header(Text content, int level) {
        if (level < 1 || level > 6) {
            throw new IllegalArgumentException(
                "Header level must be between 1 and 6"
            );
        }

        this.content = Objects.requireNonNull(content);
        this.level = level;
    }

    /**
     * Creates a heading from plain text.
     *
     * @param content heading text
     * @param level heading level from 1 to 6
     * @throws IllegalArgumentException if the level is outside this range
     * @throws NullPointerException if the text is null
     */
    public Header(String content, int level) {
        this(new Text(content), level);
    }

    /**
     * Adds heading marks for this level.
     *
     * <p>For example, {@code new Header("Title", 2)} returns {@code ## Title}.
     *
     * @return the Markdown heading
     */
    @Override
    public String toString() {
        return "#".repeat(level) + " " + content;
    }

    /**
     * Checks if another object is equal to this element.
     *
     * @param obj object to compare
     * @return true if the other heading has the same text and level
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Header other)) {
            return false;
        }

        return level == other.level
            && content.equals(other.content);
    }

    /**
     * Gets a hash code from the heading text and level.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(content, level);
    }
}
