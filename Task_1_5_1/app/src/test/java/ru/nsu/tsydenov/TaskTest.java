package ru.nsu.tsydenov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.nsu.tsydenov.markdown.Task;
import ru.nsu.tsydenov.markdown.Text;

/**
 * Tests the Task class.
 */
class TaskTest {

    @Test
    @DisplayName("Test: finished and unfinished tasks use different checkboxes")
    void testTaskCheckboxes() {
        assertEquals("- [x] Write code", new Task("Write code", true).toString());
        assertEquals("- [ ] Write tests", new Task("Write tests", false).toString());
    }

    @Test
    @DisplayName("Test: a task can contain formatted text")
    void testTaskWithFormattedText() {
        Task task = new Task(new Text.Bold("Review"), false);

        assertEquals("- [ ] **Review**", task.toString());
    }

    @Test
    @DisplayName("Test: task equality uses text and completion state")
    void testTaskEquality() {
        Task task = new Task("Review", true);
        Task sameTask = new Task(new Text("Review"), true);

        assertEquals(task, sameTask);
        assertEquals(task.hashCode(), sameTask.hashCode());
        assertNotEquals(task, new Task("Write tests", true));
        assertNotEquals(task, new Task("Review", false));
        assertNotEquals(task, new Task(new Text.Bold("Review"), true));
    }

    @Test
    @DisplayName("Test: null task text throws exception")
    void testNullTaskTextThrowsException() {
        assertThrows(NullPointerException.class, () -> new Task((String) null, true));
        assertThrows(NullPointerException.class, () -> new Task((Text) null, false));
    }
}
