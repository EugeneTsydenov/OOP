package ru.nsu.tsydenov.markdown;

import java.util.Objects;

/**
 * A block of code in Markdown.
 */
public final class CodeBlock extends Element {

    private final String content;
    private final String language;

    /**
     * Creates a code block with a language.
     *
     * @param content code in the block
     * @param language language name, or an empty string to leave it out
     * @throws NullPointerException if the code or language is null
     */
    public CodeBlock(String content, String language) {
        this.content = Objects.requireNonNull(content);
        this.language = Objects.requireNonNull(language);
    }

    /**
     * Creates a code block without a language.
     *
     * @param content code in the block
     * @throws NullPointerException if the code is null
     */
    public CodeBlock(String content) {
        this(content, "");
    }

    /**
     * Adds code fences and the language name.
     *
     * <p>For example, {@code new CodeBlock("int x = 1;", "java")} returns
     * <pre>{@code
     * ```java
     * int x = 1;
     * ```}</pre>
     *
     * @return the fenced code block
     */
    @Override
    public String toString() {
        int max = 0;
        int current = 0;

        for (int i = 0; i < content.length(); i++) {
            if (content.charAt(i) == '`') {
                current++;
                max = Math.max(max, current);
            } else {
                current = 0;
            }
        }

        String delimiter = "`".repeat(Math.max(3, max + 1));

        return delimiter + language + "\n" + content + "\n" + delimiter;
    }

    /**
     * Checks if another object is equal to this element.
     *
     * @param obj object to compare
     * @return true if the other code block has the same code and language
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof CodeBlock other)) {
            return false;
        }

        return content.equals(other.content) && language.equals(other.language);
    }

    /**
     * Gets a hash code from the code and language.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(content, language);
    }
}
