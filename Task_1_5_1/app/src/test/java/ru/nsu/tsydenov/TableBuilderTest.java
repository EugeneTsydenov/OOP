package ru.nsu.tsydenov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.nsu.tsydenov.markdown.Table;

/**
 * Tests the Table.Builder class.
 */
class TableBuilderTest {

    @Test
    @DisplayName("Test: builder methods can be chained")
    void testBuilderMethodsReturnSameBuilder() {
        Table.Builder builder = new Table.Builder();

        assertSame(builder, builder.withAlignments(Table.ALIGN_LEFT));
        assertSame(builder, builder.withRowLimit(1));
        assertSame(builder, builder.addRow("Name"));
    }

    @Test
    @DisplayName("Test: empty table throws exception")
    void testEmptyTableThrowsException() {
        Table.Builder builder = new Table.Builder();

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    @DisplayName("Test: row limit must be positive")
    void testInvalidRowLimitThrowsException() {
        Table.Builder builder = new Table.Builder();

        assertThrows(IllegalArgumentException.class, () -> builder.withRowLimit(0));
        assertThrows(IllegalArgumentException.class, () -> builder.withRowLimit(-1));
    }

    @Test
    @DisplayName("Test: row limit counts the header and allows exactly that many rows")
    void testRowLimitIncludesHeader() {
        Table.Builder builder = new Table.Builder().withRowLimit(2);
        builder.addRow("Name").addRow("Ada");

        assertEquals("| Name |\n| --- |\n| Ada |", builder.build().toString());
        assertThrows(IllegalStateException.class, () -> builder.addRow("Grace"));
    }

    @Test
    @DisplayName("Test: building a table checks a row limit set after rows were added")
    void testBuildChecksChangedRowLimit() {
        Table.Builder builder = new Table.Builder().addRow("Name").addRow("Ada");
        builder.withRowLimit(1);

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    @DisplayName("Test: an empty row or wrong column count throws exception")
    void testInvalidRowThrowsException() {
        Table.Builder builder = new Table.Builder();

        assertThrows(IllegalArgumentException.class, builder::addRow);
        builder.addRow("Name", "Score");
        assertThrows(IllegalArgumentException.class, () -> builder.addRow("Ada"));
        assertThrows(IllegalArgumentException.class, () -> builder.addRow("Ada", 5, "extra"));
        assertEquals("| Name | Score |\n| --- | --- |", builder.build().toString());
    }

    @Test
    @DisplayName("Test: a null cell or null row throws exception")
    void testNullRowValuesThrowException() {
        Table.Builder builder = new Table.Builder().addRow("Name", "Score");

        assertThrows(NullPointerException.class, () -> builder.addRow("Ada", null));
        assertThrows(NullPointerException.class, () -> builder.addRow((Object[]) null));
        assertEquals("| Name | Score |\n| --- | --- |", builder.build().toString());
    }

    @Test
    @DisplayName("Test: alignment count must match the column count")
    void testWrongAlignmentCountThrowsException() {
        Table.Builder builder = new Table.Builder().addRow("Name", "Score");

        builder.withAlignments(Table.ALIGN_LEFT);
        assertThrows(IllegalArgumentException.class, builder::build);
        builder.withAlignments(Table.ALIGN_LEFT, Table.ALIGN_RIGHT, Table.ALIGN_CENTER);
        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @Test
    @DisplayName("Test: a null alignment or null alignment array throws exception")
    void testNullAlignmentsThrowException() {
        Table.Builder builder = new Table.Builder();

        assertThrows(NullPointerException.class,
                () -> builder.withAlignments(Table.ALIGN_LEFT, null));
        assertThrows(NullPointerException.class,
                () -> builder.withAlignments((Table.Alignment[]) null));
    }

    @Test
    @DisplayName("Test: an empty alignment list uses the default alignment")
    void testClearAlignments() {
        Table table = new Table.Builder()
                .withAlignments(Table.ALIGN_LEFT)
                .withAlignments()
                .addRow("Name")
                .build();

        assertEquals("| Name |\n| --- |", table.toString());
    }

    @Test
    @DisplayName("Test: built tables keep their rows and alignments")
    void testBuildKeepsCopy() {
        Table.Builder builder = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT)
                .addRow("Score");
        Table first = builder.build();
        builder.addRow(5).withAlignments(Table.ALIGN_LEFT);

        assertEquals("| Score |\n| ---: |", first.toString());
        assertEquals("| Score |\n| :--- |\n| 5 |", builder.build().toString());
    }
}
