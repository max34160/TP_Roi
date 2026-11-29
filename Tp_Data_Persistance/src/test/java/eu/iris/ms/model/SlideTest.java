package eu.iris.ms.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class SlideTest {
    private Slide slide;

    private final String TITLE = "TP ROI";
    private final String TITLE_COLOR = "#00FF00";
    private final String IMAGE_PATH = "/images/intro.jpg";

    @BeforeEach
    void setUp() {
        slide = new Slide( TITLE, TITLE_COLOR, IMAGE_PATH);
    }

    @Test
    void shouldRejectNullTitle() {

        assertThrows(IllegalArgumentException.class,
                () -> new Slide(null, TITLE_COLOR,IMAGE_PATH)
        );
    }

    @Test
    void shouldRejectEmptyTitle() {

        assertThrows(IllegalArgumentException.class,
                () -> new Slide("", TITLE_COLOR,IMAGE_PATH)
        );
    }

    @Test
    void shouldRejectTitleToShort() {

        assertThrows(IllegalArgumentException.class,
                () -> new Slide("nu", TITLE_COLOR,IMAGE_PATH)
        );
    }

    @Test
    void shouldRejectTitleToLong() {

        assertThrows(IllegalArgumentException.class,
                () -> new Slide("abcdefghijklmnopqrstuvwxyzabcdefghijklmnopqrstuvwxybcdefghijklmnopqrstuvwxyzabcdefghijklmnopqrstuvwxy", TITLE_COLOR,IMAGE_PATH)
        );
    }

    @Test
    void shouldRejectBlankTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> new Slide("   ", TITLE_COLOR, IMAGE_PATH));
    }

    @Test
    void shouldRejectTitleTooShortAfterTrim() {
        assertThrows(IllegalArgumentException.class,
                () -> new Slide("  ab  ", TITLE_COLOR, IMAGE_PATH));
    }

    @Test
    void shouldAcceptTitleWithExactly3Characters() {
        assertDoesNotThrow(() -> new Slide("abc", TITLE_COLOR, IMAGE_PATH));
    }

    @Test
    void shouldAcceptTitleWithExactly100Characters() {
        assertDoesNotThrow(() -> new Slide("a".repeat(100), TITLE_COLOR, IMAGE_PATH));
    }

    @Test
    void shouldRejectColorNotOnGoodSize() {

        assertThrows(IllegalArgumentException.class,
                () -> new Slide(TITLE, "FF0000",IMAGE_PATH)
        );
    }

    @Test
    void shouldRejectColorNotOnGoodFormat() {

        assertThrows(IllegalArgumentException.class,
                () -> new Slide(TITLE, "FFF0000",IMAGE_PATH)
        );
    }

    @Test
    void shouldRejectColorNull() {

        assertThrows(IllegalArgumentException.class,
                () -> new Slide(TITLE, null,IMAGE_PATH)
        );
    }

    @Test
    void shouldRejectColorEmpty() {

        assertThrows(IllegalArgumentException.class,
                () -> new Slide(TITLE, "",IMAGE_PATH)
        );
    }

    @Test
    void shouldRejectColorWithInvalidCharacters() {
        assertThrows(IllegalArgumentException.class,
                () -> new Slide(TITLE, "#GGHHII", IMAGE_PATH));
    }

    @ParameterizedTest
    @ValueSource(strings = {"#FF0000", "#00FF00", "#0000FF", "#123ABC", "#ffffff", "#000000"})
    void shouldAcceptValidColors(String color) {
        assertEquals(color, new Slide(TITLE, color, IMAGE_PATH).getTitleColor());
    }

    @Test
    void shouldRejectNullImagePath() {
        assertThrows(IllegalArgumentException.class,
                () -> new Slide(TITLE, TITLE_COLOR, null));
    }

    @Test
    void shouldRejectEmptyImagePath() {
        assertThrows(IllegalArgumentException.class,
                () -> new Slide(TITLE, TITLE_COLOR, ""));
    }

    @Test
    void shouldRejectBlankImagePath() {
        assertThrows(IllegalArgumentException.class,
                () -> new Slide(TITLE, TITLE_COLOR, "     "));
    }

    @ParameterizedTest
    @ValueSource(strings = {"image", "photo.txt", "file.doc", "photo.bmp"})
    void shouldRejectInvalidImageExtension(String path) {
        assertThrows(IllegalArgumentException.class,
                () -> new Slide(TITLE, TITLE_COLOR, path));
    }

    @Test
    void shouldRejectTooShortImagePath() {
        assertThrows(IllegalArgumentException.class,
                () -> new Slide(TITLE, TITLE_COLOR, "a.jp"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"a.jpg", "a.jpeg", "a.png", "a.gif",
            "slide1.PNG", "PHOTO.JPG",
            "/images/intro.jpg", "C:\\photos\\slide1.PNG", "background.gif"})
    void shouldAcceptValidImagePaths(String path) {
        assertEquals(path, new Slide(TITLE, TITLE_COLOR, path).getImagePath());
    }

    @Test
    void shouldHaveIdZeroWhenCreatedWithoutId() {
        assertEquals(0, slide.getId());
    }

    @Test
    void shouldPreserveIdWithFullConstructor() {
        Slide s = new Slide(5, TITLE, TITLE_COLOR, IMAGE_PATH);
        assertEquals(5, s.getId());
        assertEquals(TITLE, s.getTitle());
    }

    @Test
    void shouldValidateDataWithFullConstructor() {
        assertThrows(IllegalArgumentException.class,
                () -> new Slide(1, "ab", TITLE_COLOR, IMAGE_PATH));
    }

    @Test
    void shouldUpdateId() {
        slide.setId(42);
        assertEquals(42, slide.getId());
    }

    @Test
    void shouldReturnAllValuesWithGetters() {
        assertEquals(TITLE, slide.getTitle());
        assertEquals(TITLE_COLOR, slide.getTitleColor());
        assertEquals(IMAGE_PATH, slide.getImagePath());
    }

    @Test
    void shouldUpdateTitleWithValidValue() {
        slide.setTitle("Nouveau titre");
        assertEquals("Nouveau titre", slide.getTitle());
    }

    @Test
    void shouldRejectInvalidTitleOnSet() {
        assertThrows(IllegalArgumentException.class, () -> slide.setTitle("ab"));
        assertEquals(TITLE, slide.getTitle());
    }

    @Test
    void shouldUpdateColorWithValidValue() {
        slide.setTitleColor("#0000FF");
        assertEquals("#0000FF", slide.getTitleColor());
    }

    @Test
    void shouldRejectInvalidColorOnSet() {
        assertThrows(IllegalArgumentException.class, () -> slide.setTitleColor("blue"));
        assertEquals(TITLE_COLOR, slide.getTitleColor());
    }

    @Test
    void shouldUpdateImagePathWithValidValue() {
        slide.setImagePath("new.png");
        assertEquals("new.png", slide.getImagePath());
    }

    @Test
    void shouldRejectInvalidImagePathOnSet() {
        assertThrows(IllegalArgumentException.class, () -> slide.setImagePath("file.doc"));
        assertEquals(IMAGE_PATH, slide.getImagePath());
    }

    @Test
    void shouldDisplaySlideAsString() {
        assertEquals("Slide[title=TP ROI, color=#00FF00, image=/images/intro.jpg]", slide.toString());
    }

}
