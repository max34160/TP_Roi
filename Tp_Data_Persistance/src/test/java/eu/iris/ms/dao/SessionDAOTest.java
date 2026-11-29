package eu.iris.ms.dao;

import eu.iris.ms.model.Session;
import eu.iris.ms.model.Slide;
import org.junit.jupiter.api.*;

import java.sql.*;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SessionDAOTest {

    private SessionDAO sessionDAO;
    private SlideDAO slideDAO;
    private Connection testConnection;

    @BeforeEach
    void setUp() throws SQLException {
        testConnection = DriverManager.getConnection("jdbc:sqlite::memory:");
        try (Statement stmt = testConnection.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
        sessionDAO = new SessionDAO(testConnection);
        slideDAO = new SlideDAO(testConnection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (testConnection != null && !testConnection.isClosed()) {
            testConnection.close();
        }
    }

    @Test
    void shouldInsertSessionWithGivenId() throws SQLException {
        Session session = new Session(1, "Test Session");

        sessionDAO.insert(session);

        try (Statement stmt = testConnection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM sessions WHERE id = 1")) {
            assertTrue(rs.next());
            assertEquals("Test Session", rs.getString("name"));
        }
    }

    @Test
    void shouldFindSessionByName() {
        sessionDAO.insert(new Session(1, "Ma Presentation"));

        Optional<Session> found = sessionDAO.findByName("Ma Presentation");

        assertTrue(found.isPresent());
        assertEquals(1, found.get().getId());
        assertEquals("Ma Presentation", found.get().getName());
    }

    @Test
    void shouldReturnEmptyWhenSessionNotFound() {
        assertTrue(sessionDAO.findByName("Inconnue").isEmpty());
    }

    @Test
    void shouldFindAllSessions() {
        sessionDAO.insert(new Session(1, "Bravo"));
        sessionDAO.insert(new Session(2, "Alpha"));

        List<Session> sessions = sessionDAO.findAll();

        assertEquals(2, sessions.size());
        assertEquals("Alpha", sessions.get(0).getName());
        assertEquals("Bravo", sessions.get(1).getName());
    }

    @Test
    void shouldUpdateExistingSession() {
        Session session = new Session("Ancien nom");
        sessionDAO.save(session);

        session.setName("Nouveau nom");
        sessionDAO.save(session);

        assertTrue(sessionDAO.findByName("Ancien nom").isEmpty());
        assertTrue(sessionDAO.findByName("Nouveau nom").isPresent());
        assertEquals(1, sessionDAO.findAll().size());
    }

    @Test
    void shouldDeleteSessionAndCascadeSlides() {
        Session session = new Session("A supprimer");
        session.addSlide(new Slide("Introduction", "#FF0000", "intro.jpg"));
        sessionDAO.save(session);
        assertEquals(1, slideDAO.findBySessionId(session.getId()).size());

        assertTrue(sessionDAO.delete(session.getId()));

        assertTrue(sessionDAO.findByName("A supprimer").isEmpty());
        assertTrue(slideDAO.findBySessionId(session.getId()).isEmpty());
    }

    @Test
    void shouldSaveSessionWithSlides() {
        Session session = new Session("Demo");
        session.addSlide(new Slide("Premier", "#111111", "a.jpg"));
        session.addSlide(new Slide("Deuxieme", "#222222", "b.png"));
        session.addSlide(new Slide("Troisieme", "#333333", "c.gif"));

        sessionDAO.save(session);

        assertNotEquals(0, session.getId());
        Session loaded = sessionDAO.findByName("Demo").orElseThrow();
        assertEquals(3, loaded.getSlideCount());
        assertEquals("Premier", loaded.getSlide(0).getTitle());
        assertEquals("Deuxieme", loaded.getSlide(1).getTitle());
        assertEquals("Troisieme", loaded.getSlide(2).getTitle());

        sessionDAO.save(session);
        assertEquals(3, sessionDAO.findByName("Demo").orElseThrow().getSlideCount());
    }
}