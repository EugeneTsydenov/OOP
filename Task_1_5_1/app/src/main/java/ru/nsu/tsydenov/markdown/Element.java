package ru.nsu.tsydenov.markdown;

/**
 * Base class for Markdown elements.
 */
public abstract class Element {
    /**
     * Turns this element into Markdown.
     *
     * <p>For example, a level 1 heading returns {@code # Title}.
     *
     * @return the Markdown text
     */
    @Override
    public abstract String toString();

    /**
     * Checks if another object is equal to this element.
     *
     * @param obj object to compare
     * @return true if the objects are equal
     */
    @Override
    public abstract boolean equals(Object obj);

    /**
     * Gets the hash code for this element.
     *
     * @return the hash code
     */
    @Override
    public abstract int hashCode();
}
