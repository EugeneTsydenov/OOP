package ru.nsu.tsydenov.markdown;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A table in Markdown.
 */
public final class Table extends Element {
    /**
     * Possible alignments for a table column.
     */
    public enum Alignment {
        /** Aligns text to the left. */
        LEFT(":---"),
        /** Centers the text. */
        CENTER(":---:"),
        /** Aligns text to the right. */
        RIGHT("---:");

        private final String marker;

        /**
         * Sets the Markdown marker for this alignment.
         *
         * @param marker marker for the column
         */
        Alignment(String marker) {
            this.marker = marker;
        }

        /**
         * Gets the Markdown marker for this alignment.
         *
         * @return the marker for the column
         */
        public String getMarker() {
            return marker;
        }
    }

    /** Aligns text to the left. */
    public static final Alignment ALIGN_LEFT = Alignment.LEFT;
    /** Centers the text. */
    public static final Alignment ALIGN_CENTER = Alignment.CENTER;
    /** Aligns text to the right. */
    public static final Alignment ALIGN_RIGHT = Alignment.RIGHT;

    private final List<List<String>> rows;
    private final List<Alignment> alignments;

    /**
     * Creates a table from the builder.
     *
     * @param builder builder with the rows and column alignments
     */
    private Table(Builder builder) {
        this.rows = List.copyOf(builder.rows);
        this.alignments = List.copyOf(builder.alignments);
    }

    /**
     * Formats the header, column separator, and rows.
     *
     * <p>For example, a table with a right-aligned index and a left-aligned name returns
     * <pre>{@code
     * | Index | Name |
     * | ---: | :--- |
     * | 1 | Ada |}</pre>
     *
     * @return the Markdown table
     */
    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();

        result.append(formatRow(rows.get(0)));
        result.append("\n");
        result.append(formatSeparator());

        for (int i = 1; i < rows.size(); i++) {
            result.append("\n");
            result.append(formatRow(rows.get(i)));
        }

        return result.toString();
    }

    /**
     * Turns one row into Markdown.
     *
     * @param row text in each cell
     * @return the Markdown row
     */
    private String formatRow(List<String> row) {
        return "| " + String.join(" | ", row) + " |";
    }

    /**
     * Creates the separator between the header and the other rows.
     *
     * @return the separator with the column alignment markers
     */
    private String formatSeparator() {
        List<String> separators = new ArrayList<>();

        int columns = rows.get(0).size();

        for (int i = 0; i < columns; i++) {
            if (alignments.isEmpty()) {
                separators.add("---");
            } else {
                separators.add(alignments.get(i).getMarker());
            }
        }

        return formatRow(separators);
    }

    /**
     * Checks if another object is equal to this element.
     *
     * @param obj object to compare
     * @return true if the other table has the same cell text in the same positions
     *     and the same column alignments
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Table other)) {
            return false;
        }

        return rows.equals(other.rows)
            && alignments.equals(other.alignments);
    }

    /**
     * Gets a hash code from the rows and column alignments.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(rows, alignments);
    }

    /**
     * Builds a Markdown table. The first row is the header.
     */
    public static final class Builder {
        private final List<List<String>> rows = new ArrayList<>();
        private List<Alignment> alignments = List.of();
        private int rowLimit = Integer.MAX_VALUE;

        /**
         * Sets the alignment of each column.
         *
         * @param alignments column alignments from left to right, or none for default alignment
         * @return this builder
         * @throws NullPointerException if the array or any alignment is null
         */
        public Builder withAlignments(Alignment... alignments) {
            this.alignments = List.of(alignments);
            return this;
        }

        /**
         * Sets the maximum number of rows.
         *
         * @param rowLimit maximum number of rows, including the header
         * @return this builder
         * @throws IllegalArgumentException if the limit is below 1
         */
        public Builder withRowLimit(int rowLimit) {
            if (rowLimit <= 0) {
                throw new IllegalArgumentException(
                    "Row limit must be positive"
                );
            }

            this.rowLimit = rowLimit;
            return this;
        }

        /**
         * Adds a row using the string value of each cell.
         *
         * @param cells cell values from left to right
         * @return this builder
         * @throws IllegalArgumentException if the row is empty or its size differs from the header
         * @throws IllegalStateException if the row limit has been reached
         * @throws NullPointerException if the array or any cell is null
         */
        public Builder addRow(Object... cells) {
            if (cells.length == 0) {
                throw new IllegalArgumentException(
                    "Row cannot be empty"
                );
            }

            if (!rows.isEmpty()
                && cells.length != rows.get(0).size()) {

                throw new IllegalArgumentException(
                    "Invalid number of columns"
                );
            }

            if (rows.size() >= rowLimit) {
                throw new IllegalStateException(
                    "Row limit exceeded"
                );
            }

            List<String> row = new ArrayList<>();

            for (Object cell : cells) {
                String content = Objects.requireNonNull(cell).toString();

                row.add(content.replace("|", "\\|"));
            }

            rows.add(List.copyOf(row));
            return this;
        }

        /**
         * Creates a table using the current rows and column alignments.
         *
         * @return the new table
         * @throws IllegalStateException if there are no rows or the row limit is exceeded
         * @throws IllegalArgumentException if the number of alignments given
         *     differs from the number of columns
         */
        public Table build() {
            if (rows.isEmpty()) {
                throw new IllegalStateException(
                    "Table cannot be empty"
                );
            }

            if (rows.size() > rowLimit) {
                throw new IllegalStateException(
                    "Row limit exceeded"
                );
            }

            int columns = rows.get(0).size();

            if (!alignments.isEmpty()
                && alignments.size() != columns) {

                throw new IllegalArgumentException(
                    "Alignment count must match column count"
                );
            }

            return new Table(this);
        }
    }
}
