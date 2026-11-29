package eu.iris.ms.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SessionTest {
    private Session session;
    private Slide slide1;
    private Slide slide2;
    private Slide slide3;

    private final String NAME = "Ma Présentation";

    @BeforeEach
    void setUp() {
        session = new Session(NAME);
        slide1 = new Slide("Introduction", "#FF0000", "intro.jpg");
        slide2 = new Slide("Développement", "#00FF00", "dev.png");
        slide3 = new Slide("Conclusion", "#0000FF", "end.gif");
    }

    @Test
    void shouldCreateSessionWithValidName() {
        assertEquals(NAME, session.getName());
        assertEquals(0, session.getId());
        assertEquals(0, session.getSlideCount());
        assertTrue(session.isEmpty());
    }

    @Test
    void shouldPreserveIdWithFullConstructor() {
        Session s = new Session(1, NAME);
        assertEquals(1, s.getId());
        assertEquals(NAME, s.getName());
        assertTrue(s.isEmpty());
    }

    @Test
    void shouldRejectNullName() {
        assertThrows(IllegalArgumentException.class, () -> new Session(null));
    }

    @Test
    void shouldRejectEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> new Session(""));
    }

    @Test
    void shouldRejectBlankName() {
        assertThrows(IllegalArgumentException.class, () -> new Session("   "));
    }

    @Test
    void shouldRejectNameTooShort() {
        assertThrows(IllegalArgumentException.class, () -> new Session("Hi"));
    }

    @Test
    void shouldRejectNameTooLong() {
        assertThrows(IllegalArgumentException.class, () -> new Session("a".repeat(51)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"My$Session", "Test@Home", "Hello!", "a/b/c", "x+y=z"})
    void shouldRejectNameWithInvalidCharacters(String name) {
        assertThrows(IllegalArgumentException.class, () -> new Session(name));
    }

    @Test
    void shouldAcceptNameWithExactly3Characters() {
        assertDoesNotThrow(() -> new Session("abc"));
    }

    @Test
    void shouldAcceptNameWithExactly50Characters() {
        assertDoesNotThrow(() -> new Session("a".repeat(50)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Ma Présentation", "Project_2024", "Formation-Java", "TP 4"})
    void shouldAcceptValidNames(String name) {
        assertEquals(name, new Session(name).getName());
    }

    @Test
    void shouldUpdateNameWithValidValue() {
        session.setName("Nouveau nom");
        assertEquals("Nouveau nom", session.getName());
    }

    @Test
    void shouldRejectInvalidNameOnSet() {
        assertThrows(IllegalArgumentException.class, () -> session.setName("A$"));
        assertEquals(NAME, session.getName());
    }

    @Test
    void shouldUpdateId() {
        session.setId(7);
        assertEquals(7, session.getId());
    }

    @Test
    void shouldAddSlideAtTheEnd() {
        session.addSlide(slide1);
        session.addSlide(slide2);
        session.addSlide(slide3);

        assertEquals(3, session.getSlideCount());
        assertSame(slide1, session.getSlide(0));
        assertSame(slide2, session.getSlide(1));
        assertSame(slide3, session.getSlide(2));
    }

    @Test
    void shouldRejectNullSlideOnAdd() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> session.addSlide(null));
        assertEquals("Slide cannot be null", ex.getMessage());
    }

    @Test
    void shouldAllowDuplicateSlides() {
        session.addSlide(slide1);
        session.addSlide(slide1);
        assertEquals(2, session.getSlideCount());
    }

    @Test
    void shouldRemoveSlide() {
        session.addSlide(slide1);
        session.addSlide(slide2);

        session.removeSlide(slide1);

        assertEquals(1, session.getSlideCount());
        assertSame(slide2, session.getSlide(0));
    }

    @Test
    void shouldDoNothingWhenRemovingAbsentSlide() {
        session.addSlide(slide1);

        assertDoesNotThrow(() -> session.removeSlide(slide2));
        assertEquals(1, session.getSlideCount());
    }

    @Test
    void shouldRejectNullSlideOnRemove() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> session.removeSlide(null));
        assertEquals("Slide cannot be null", ex.getMessage());
    }

    @Test
    void shouldRemoveOnlyFirstOccurrence() {
        session.addSlide(slide1);
        session.addSlide(slide2);
        session.addSlide(slide1);

        session.removeSlide(slide1);

        assertEquals(2, session.getSlideCount());
        assertSame(slide2, session.getSlide(0));
        assertSame(slide1, session.getSlide(1));
    }


    @Test
    void shouldRemoveSlideAtIndex() {
        session.addSlide(slide1);
        session.addSlide(slide2);
        session.addSlide(slide3);

        session.removeSlideAt(0);

        assertEquals(2, session.getSlideCount());
        assertSame(slide2, session.getSlide(0));
    }

    @Test
    void shouldRemoveLastSlideAtIndex() {
        session.addSlide(slide1);
        session.addSlide(slide2);
        session.addSlide(slide3);

        session.removeSlideAt(2);

        assertEquals(2, session.getSlideCount());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 3, 10})
    void shouldRejectInvalidIndexOnRemoveAt(int index) {
        session.addSlide(slide1);
        session.addSlide(slide2);
        session.addSlide(slide3);

        IndexOutOfBoundsException ex = assertThrows(IndexOutOfBoundsException.class,
                () -> session.removeSlideAt(index));
        assertEquals("Invalid slide index: " + index, ex.getMessage());
    }


    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1})
    void shouldRejectInvalidIndexOnGetSlide(int index) {

        IndexOutOfBoundsException ex = assertThrows(IndexOutOfBoundsException.class,
                () -> session.getSlide(index));
        assertEquals("Invalid slide index: " + index, ex.getMessage());
    }

    @Test
    void shouldReturnSlidesInOrder() {
        session.addSlide(slide1);
        session.addSlide(slide2);

        List<Slide> slides = session.getSlides();

        assertEquals(List.of(slide1, slide2), slides);
    }

    @Test
    void shouldReturnDefensiveCopyOfSlides() {
        session.addSlide(slide1);

        List<Slide> slides = session.getSlides();
        slides.clear();

        assertEquals(1, session.getSlideCount());
    }

    @Test
    void shouldBeEmptyOnlyWhenNoSlides() {
        assertTrue(session.isEmpty());
        session.addSlide(slide1);
        assertFalse(session.isEmpty());
    }

    @Test
    void shouldClearAllSlides() {
        session.addSlide(slide1);
        session.addSlide(slide2);

        session.clear();

        assertEquals(0, session.getSlideCount());
        assertTrue(session.isEmpty());
    }

    @Test
    void shouldCheckContainsByIdentity() {
        session.addSlide(slide1);
        Slide sameContent = new Slide("Introduction", "#FF0000", "intro.jpg");

        assertTrue(session.contains(slide1));
        assertFalse(session.contains(slide2));
        assertFalse(session.contains(sameContent));
    }

    @Test
    void shouldReturnIndexOfSlide() {
        session.addSlide(slide1);
        session.addSlide(slide2);

        assertEquals(0, session.indexOf(slide1));
        assertEquals(1, session.indexOf(slide2));
        assertEquals(-1, session.indexOf(slide3));
    }

    @Test
    void shouldReturnFirstIndexOfDuplicatedSlide() {
        session.addSlide(slide1);
        session.addSlide(slide2);
        session.addSlide(slide1);

        assertEquals(0, session.indexOf(slide1));
    }
}