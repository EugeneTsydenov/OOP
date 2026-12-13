package ru.nsu.tsydenov.markdown;

import java.util.List;
import java.util.Objects;

/**
 * A numbered or bulleted list in Markdown.
 */
public final class MarkdownList extends Element {
    private final List<Element> items;
    private final boolean ordered;

    /**
     * Creates a list from a copy of the items.
     *
     * @param items items in the list
     * @param ordered true for a numbered list, false for a bulleted list
     * @throws NullPointerException if the list or any item is null
     */
    public MarkdownList(List<Element> items, boolean ordered) {
        this.items = List.copyOf(items);
        this.ordered = ordered;
    }

    /**
     * Adds numbers or bullets to the items and indents extra lines.
     *
     * <p>For example, a numbered list with two items returns
     * <pre>{@code
     * 1. First
     * 2. Second}</pre>
     *
     * <p>The same items in a bulleted list return
     * <pre>{@code
     * - First
     * - Second}</pre>
     *
     * @return the Markdown list
     */
    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < items.size(); i++) {
            String prefix = ordered ? (i + 1) + ". " : "- ";

            String content = items.get(i).toString();

            result.append(prefix);
            result.append(
                content.replace("\n", "\n" + " ".repeat(prefix.length()))
            );

            if (i < items.size() - 1) {
                result.append("\n");
            }
        }

        return result.toString();
    }

    /**
     * Checks if another object is equal to this element.
     *
     * @param obj object to compare
     * @return true if the other list has the same type and the same items in the same order
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof MarkdownList other)) {
            return false;
        }

        return ordered == other.ordered
            && items.equals(other.items);
    }

    /**
     * Gets a hash code from the items and list type.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(items, ordered);
    }
}
