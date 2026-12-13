package ru.nsu.tsydenov.markdown;

import java.util.Objects;

/**
 * A task with a checkbox in Markdown.
 */
public final class Task extends Element {
    private final Text content;
    private final boolean completed;

    /**
     * Creates a task from a text element.
     *
     * @param content task text
     * @param completed true if the task is done
     * @throws NullPointerException if the text is null
     */
    public Task(Text content, boolean completed) {
        this.content = Objects.requireNonNull(content);
        this.completed = completed;
    }

    /**
     * Creates a task from plain text.
     *
     * @param content task text
     * @param completed true if the task is done
     * @throws NullPointerException if the text is null
     */
    public Task(String content, boolean completed) {
        this(new Text(content), completed);
    }

    /**
     * Adds a checkbox that shows if the task is done.
     *
     * <p>For example, a finished task returns {@code - [x] Write code}
     * and an unfinished task returns {@code - [ ] Write code}.
     *
     * @return the Markdown task
     */
    @Override
    public String toString() {
        return (completed ? "- [x] " : "- [ ] ") + content;
    }

    /**
     * Checks if another object is equal to this element.
     *
     * @param obj object to compare
     * @return true if the other task has the same text and completion state
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Task other)) {
            return false;
        }

        return completed == other.completed
            && content.equals(other.content);
    }

    /**
     * Gets a hash code from the task text and completion state.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(content, completed);
    }
}
