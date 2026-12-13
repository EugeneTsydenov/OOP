package ru.nsu.tsydenov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.nsu.tsydenov.markdown.CodeBlock;

/**
 * Tests the CodeBlock class.
 */
class CodeBlockTest {

    @Test
    @DisplayName("Test: a code block keeps its language, lines, and indentation")
    void testCodeBlockWithLanguage() {
        CodeBlock block = new CodeBlock("if (ready) {\n    run();\n}", "java");

        assertEquals("```java\nif (ready) {\n    run();\n}\n```", block.toString());
    }

    @Test
    @DisplayName("Test: a code block can omit the language or contain empty code")
    void testCodeBlockWithoutLanguage() {
        assertEquals("```\nx + 1\n```", new CodeBlock("x + 1").toString());
        assertEquals("```\n\n```", new CodeBlock("").toString());
    }

    @Test
    @DisplayName("Test: backticks inside code do not close the block")
    void testCodeBlockWithBackticks() {
        CodeBlock block = new CodeBlock("before\n```\nafter", "text");
        String markdown = block.toString();

        assertTrue(markdown.matches("(`{4,}|~{3,})text\nbefore\n```\nafter\n\\1"), markdown);
    }

    @Test
    @DisplayName("Test: code block equality uses the code and language")
    void testCodeBlockEquality() {
        CodeBlock block = new CodeBlock("x + 1");
        CodeBlock sameBlock = new CodeBlock("x + 1", "");

        assertEquals(block, sameBlock);
        assertEquals(block.hashCode(), sameBlock.hashCode());
        assertNotEquals(block, new CodeBlock("x + 2"));
        assertNotEquals(block, new CodeBlock("x + 1", "java"));
    }

    @Test
    @DisplayName("Test: null code or language throws exception")
    void testNullCodeBlockValuesThrowException() {
        assertThrows(NullPointerException.class, () -> new CodeBlock(null));
        assertThrows(NullPointerException.class, () -> new CodeBlock(null, "java"));
        assertThrows(NullPointerException.class, () -> new CodeBlock("x + 1", null));
    }
}
