package eu.iris.ms.dao;

import eu.iris.ms.model.Session;
import eu.iris.ms.model.Slide;
import org.junit.jupiter.api.*;
import java.sql.*;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class SlideDAOTest {

    private SessionDAO sessionDAO;
    private SlideDAO slideDAO;
    private Connection testConnection;
    private static final int TEST_SESSION_ID = 1;

    @BeforeEach
    void setUp() throws SQLException {
        this.testConnection = DriverManager.getConnection("jdbc:sqlite::memory:");

        // Activer les FOREIGN KEY constraints (désactivées par défaut en SQLite)
        Statement stmt = this.testConnection.createStatement();
        stmt.execute("PRAGMA foreign_keys = ON");

        // TODO (exercice 4.3)
        this.sessionDAO = new SessionDAO(this.testConnection);
        this.slideDAO = new SlideDAO(this.testConnection);
        this.sessionDAO.insert(new Session(TEST_SESSION_ID, "Test Session"));
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (this.testConnection != null && !this.testConnection.isClosed()) {
            this.testConnection.close();
        }
    }

    @Test
    void shouldSaveSlideWithPosition() {
        Slide slide = new Slide("Introduction", "#FF0000", "intro.jpg");

        this.slideDAO.save(slide, TEST_SESSION_ID);

        assertNotEquals(0, slide.getId());

        try (Statement stmt = this.testConnection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM slides WHERE id = " + slide.getId())) {

            assertTrue(rs.next());
            assertEquals("Introduction", rs.getString("title"));
            assertEquals(0, rs.getInt("position"));
            assertEquals(TEST_SESSION_ID, rs.getInt("session_id"));
        } catch (SQLException e) {
            fail("Erreur SQL : " + e.getMessage());
        }
    }

    // TODO (exercice 4.4): Écrire les autres tests en TDD

    @Test
    void shouldFindSlidesBySessionId() {
        this.slideDAO.save(new Slide("Introduction", "#FF0000", "intro.jpg"), TEST_SESSION_ID);
        this.slideDAO.save(new Slide("Conclusion", "#00FF00", "end.png"), TEST_SESSION_ID);

        ArrayList<Slide> slides = this.slideDAO.findBySessionId(TEST_SESSION_ID);

        assertEquals(2, slides.size());
        assertEquals("Introduction", slides.get(0).getTitle());
        assertEquals("#FF0000", slides.get(0).getTitleColor());
        assertEquals("intro.jpg", slides.get(0).getImagePath());
        assertNotEquals(0, slides.get(0).getId());
    }

    @Test
    void shouldReturnSlidesInOrder() {
        this.slideDAO.save(new Slide("Premier", "#111111", "a.jpg"), TEST_SESSION_ID);
        this.slideDAO.save(new Slide("Deuxieme", "#222222", "b.jpg"), TEST_SESSION_ID);
        this.slideDAO.save(new Slide("Troisieme", "#333333", "c.jpg"), TEST_SESSION_ID);

        ArrayList<Slide> slides = this.slideDAO.findBySessionId(TEST_SESSION_ID);

        assertEquals(3, slides.size());
        assertEquals("Premier", slides.get(0).getTitle());
        assertEquals("Deuxieme", slides.get(1).getTitle());
        assertEquals("Troisieme", slides.get(2).getTitle());
    }

    @Test
    void shouldDeleteSlidesBySessionId() {
        this.slideDAO.save(new Slide("Introduction", "#FF0000", "intro.jpg"), TEST_SESSION_ID);
        this.slideDAO.save(new Slide("Conclusion", "#00FF00", "end.png"), TEST_SESSION_ID);

        this.slideDAO.deleteBySessionId(TEST_SESSION_ID);

        assertTrue(this.slideDAO.findBySessionId(TEST_SESSION_ID).isEmpty());
    }

    @Test
    void shouldReturnEmptyListForNonExistentSession() {
        ArrayList<Slide> slides = this.slideDAO.findBySessionId(999);

        assertNotNull(slides);
        assertTrue(slides.isEmpty());
    }
}

