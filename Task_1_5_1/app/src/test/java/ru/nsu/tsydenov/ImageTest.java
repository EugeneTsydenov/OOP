package ru.nsu.tsydenov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.nsu.tsydenov.markdown.Image;

/**
 * Tests the Image class.
 */
class ImageTest {

    @Test
    @DisplayName("Test: an image contains its alternative text and URL")
    void testImage() {
        Image image = new Image("Logo", "https://example.com/logo.png");

        assertEquals("![Logo](https://example.com/logo.png)", image.toString());
    }

    @Test
    @DisplayName("Test: an image can have empty alternative text and a relative path")
    void testImageWithEmptyAltText() {
        Image image = new Image("", "images/logo.png");

        assertEquals("![](images/logo.png)", image.toString());
    }

    @Test
    @DisplayName("Test: image equality uses the alternative text and URL")
    void testImageEquality() {
        Image image = new Image("Logo", "logo.png");
        Image sameImage = new Image("Logo", "logo.png");

        assertEquals(image, sameImage);
        assertEquals(image.hashCode(), sameImage.hashCode());
        assertNotEquals(image, new Image("Banner", "logo.png"));
        assertNotEquals(image, new Image("Logo", "other.png"));
    }

    @Test
    @DisplayName("Test: null image text or URL throws exception")
    void testNullImageValuesThrowException() {
        assertThrows(NullPointerException.class, () -> new Image(null, "logo.png"));
        assertThrows(NullPointerException.class, () -> new Image("Logo", null));
    }
}
