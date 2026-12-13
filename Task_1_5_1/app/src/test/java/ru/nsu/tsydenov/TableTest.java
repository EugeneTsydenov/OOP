package ru.nsu.tsydenov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.nsu.tsydenov.markdown.Table;
import ru.nsu.tsydenov.markdown.Text;

/**
 * Tests the Table class.
 */
class TableTest {

    @Test
    @DisplayName("Test: build the table from the task example")
    void testTableFromTaskExample() {
        Table table = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT, Table.ALIGN_LEFT)
                .withRowLimit(8)
                .addRow("Index", "Random")
                .addRow(1, new Text.Bold("8"))
                .addRow(2, 2)
                .addRow(3, 3)
                .addRow(4, new Text.Bold("6"))
                .addRow(5, 3)
                .build();

        assertEquals("| Index | Random |\n"
                + "| ---: | :--- |\n"
                + "| 1 | **8** |\n"
                + "| 2 | 2 |\n"
                + "| 3 | 3 |\n"
                + "| 4 | **6** |\n"
                + "| 5 | 3 |", table.toString());
    }

    @Test
    @DisplayName("Test: table columns can be aligned left, center, and right")
    void testColumnAlignments() {
        Table table = new Table.Builder()
                .withAlignments(Table.ALIGN_LEFT, Table.ALIGN_CENTER, Table.ALIGN_RIGHT)
                .addRow("Name", "Group", "Score")
                .addRow("Ada", "A", 5)
                .build();

        assertEquals("| Name | Group | Score |\n| :--- | :---: | ---: |\n| Ada | A | 5 |",
                table.toString());
    }

    @Test
    @DisplayName("Test: a table can have one column and only a header")
    void testHeaderOnlyTable() {
        Table table = new Table.Builder().addRow("Name").build();

        assertEquals("| Name |\n| --- |", table.toString());
    }

    @Test
    @DisplayName("Test: pipes in table cells stay inside their columns")
    void testTableCellsWithPipes() {
        Table table = new Table.Builder()
                .addRow("A | B")
                .addRow(new Text.Code("a | b"))
                .build();

        assertEquals("| A \\| B |\n| --- |\n| `a \\| b` |", table.toString());
    }

    @Test
    @DisplayName("Test: table equality uses cell text, row order, and alignments")
    void testTableEquality() {
        Table table = new Table.Builder().addRow("Index").addRow(1).addRow(2).build();
        Table sameTable = new Table.Builder().addRow("Index").addRow("1").addRow("2").build();
        assertEquals(table, sameTable);
        assertEquals(table.hashCode(), sameTable.hashCode());

        Table reversedRows = new Table.Builder().addRow("Index").addRow(2).addRow(1).build();
        Table fewerRows = new Table.Builder().addRow("Index").addRow(1).build();
        Table alignedTable = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT)
                .addRow("Index").addRow(1).addRow(2).build();

        assertNotEquals(table, reversedRows);
        assertNotEquals(table, fewerRows);
        assertNotEquals(table, alignedTable);
    }
}
