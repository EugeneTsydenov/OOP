package ru.nsu.tsydenov;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.nsu.tsydenov.markdown.Table;

/**
 * Tests the Table.Alignment enum.
 */
class TableAlignmentTest {

    @Test
    @DisplayName("Test: each alignment has its own Markdown marker")
    void testAlignmentMarkers() {
        assertEquals(":---", Table.Alignment.LEFT.getMarker());
        assertEquals(":---:", Table.Alignment.CENTER.getMarker());
        assertEquals("---:", Table.Alignment.RIGHT.getMarker());
    }

    @Test
    @DisplayName("Test: alignment constants match the values used by the builder")
    void testAlignmentConstants() {
        assertEquals(Table.Alignment.LEFT, Table.ALIGN_LEFT);
        assertEquals(Table.Alignment.CENTER, Table.ALIGN_CENTER);
        assertEquals(Table.Alignment.RIGHT, Table.ALIGN_RIGHT);
    }
}
