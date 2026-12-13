package ru.nsu.tsydenov;

import java.util.List;

import ru.nsu.tsydenov.markdown.CodeBlock;
import ru.nsu.tsydenov.markdown.Header;
import ru.nsu.tsydenov.markdown.Image;
import ru.nsu.tsydenov.markdown.Link;
import ru.nsu.tsydenov.markdown.MarkdownList;
import ru.nsu.tsydenov.markdown.Quote;
import ru.nsu.tsydenov.markdown.Table;
import ru.nsu.tsydenov.markdown.Task;
import ru.nsu.tsydenov.markdown.Text;

/**
 * Shows how the Markdown generator works.
 */
public class Main {
    /**
     * Prints examples of Markdown elements.
     *
     * @param args values from the command line, unused here
     */
    public static void main(String[] args) {
        try {
            System.out.println(new Header("Markdown Generator", 1));
            System.out.println();

            // Text
            System.out.println(new Header("Text", 2));
            System.out.println(new Text("Plain text"));
            System.out.println(new Text.Bold("Bold text"));
            System.out.println(new Text.Italic("Italic text"));
            System.out.println(new Text.Strike("Strike text"));
            System.out.println(new Text.Code("int x = 10;"));
            System.out.println();

            // Quote
            System.out.println(new Header("Quote", 2));
            System.out.println(new Quote("First line\nSecond line"));
            System.out.println();

            // Link
            System.out.println(new Header("Link", 2));
            System.out.println(new Link("GitHub", "https://github.com"));
            System.out.println();

            // Image
            System.out.println(new Header("Image", 2));
            System.out.println(new Image("Logo", "logo.png"));
            System.out.println();

            // Tasks
            System.out.println(new Header("Tasks", 2));
            System.out.println(new Task("Write code", true));
            System.out.println(new Task("Write tests", false));
            System.out.println();

            // Lists
            System.out.println(new Header("Unordered list", 2));

            MarkdownList unorderedList = new MarkdownList(
                List.of(
                    new Text("Java"),
                    new Text.Bold("Python"),
                    new Text.Italic("C++")
                ),
                false
            );

            System.out.println(unorderedList);
            System.out.println();

            System.out.println(new Header("Ordered list", 2));

            MarkdownList orderedList = new MarkdownList(
                List.of(new Text("First"), new Text("Second"), new Text("Third")),
                true
            );

            System.out.println(orderedList);
            System.out.println();

            // Code block
            System.out.println(new Header("Code block", 2));

            System.out.println(
                new CodeBlock("int x = 10;\nSystem.out.println(x);", "java")
            );

            System.out.println();

            // Table
            System.out.println(new Header("Table", 2));

            Table.Builder tableBuilder = new Table.Builder()
                .withAlignments(Table.Alignment.RIGHT, Table.Alignment.LEFT)
                .withRowLimit(8)
                .addRow("Index", "Random");

            for (int i = 1; i <= 5; i++) {
                int value = (int) (Math.random() * 10);

                if (value > 5) {
                    tableBuilder.addRow(i, new Text.Bold(String.valueOf(value)));
                } else {
                    tableBuilder.addRow(i, value);
                }
            }

            System.out.println(tableBuilder.build());
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
