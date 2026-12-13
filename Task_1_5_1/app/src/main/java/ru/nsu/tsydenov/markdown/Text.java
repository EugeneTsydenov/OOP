package ru.nsu.tsydenov.markdown;

import java.util.Objects;

/**
 * Text in Markdown.
 */
public class Text extends Element {
    private final String content;

    /**
     * Creates plain text.
     *
     * @param content text to use
     * @throws NullPointerException if the text is null
     */
    public Text(String content) {
        this.content = Objects.requireNonNull(content);
    }

    /**
     * Gets the text as given.
     *
     * For example, {@code new Text("Hello")} returns {@code Hello}.
     *
     * @return the original text
     */
    @Override
    public String toString() {
        return content;
    }

    /**
     * Checks if another object is equal to this element.
     *
     * @param obj object to compare
     * @return true if the other object has the same class and text
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Text other = (Text) obj;

        return content.equals(other.content);
    }

    /**
     * Gets a hash code from the text and its class.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), content);
    }

    /**
     * Bold text.
     */
    public static final class Bold extends Text {
        /**
         * Creates bold text.
         *
         * @param content text to format
         * @throws NullPointerException if the text is null
         */
        public Bold(String content) {
            super(content);
        }

        /**
         * Adds Markdown marks for bold text.
         *
         * For example, {@code new Text.Bold("Hello")} returns {@code **Hello**}.
         *
         * @return the bold text in Markdown
         */
        @Override
        public String toString() {
            return "**" + super.toString() + "**";
        }
    }

    /**
     * Italic text.
     */
    public static final class Italic extends Text {
        /**
         * Creates italic text.
         *
         * @param content text to format
         * @throws NullPointerException if the text is null
         */
        public Italic(String content) {
            super(content);
        }

        /**
         * Adds Markdown marks for italic text.
         *
         * For example, {@code new Text.Italic("Hello")} returns {@code *Hello*}.
         *
         * @return the italic text in Markdown
         */
        @Override
        public String toString() {
            return "*" + super.toString() + "*";
        }
    }

    /**
     * Text with a line through it.
     */
    public static final class Strike extends Text {
        /**
         * Creates text with a line through it.
         *
         * @param content text to format
         * @throws NullPointerException if the text is null
         */
        public Strike(String content) {
            super(content);
        }

        /**
         * Adds Markdown marks for strikethrough.
         *
         * For example, {@code new Text.Strike("Hello")} returns {@code ~~Hello~~}.
         *
         * @return the strikethrough text in Markdown
         */
        @Override
        public String toString() {
            return "~~" + super.toString() + "~~";
        }
    }

    /**
     * Inline code.
     */
    public static final class Code extends Text {
        /**
         * Creates inline code.
         *
         * @param content code to show
         * @throws NullPointerException if the text is null
         */
        public Code(String content) {
            super(content);
        }

        /**
         * Wraps the code in backticks.
         *
         * For example, {@code new Text.Code("x")} returns {@code `x`}.
         *
         * @return the inline code in Markdown
         */
        @Override
        public String toString() {
            return "`" + super.toString() + "`";
        }
    }
}
