package eu.iris.ms.dao;

import eu.iris.ms.model.Session;
import eu.iris.ms.model.Slide;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SessionDAO {
    private final Connection connection;
    private final SlideDAO slideDAO;

    public SessionDAO(Connection connection) {
        this.connection = connection;
        initializeTable();
        this.slideDAO = new SlideDAO(connection);
    }

    private void initializeTable() {
        String sql = """
            CREATE TABLE IF NOT EXISTS sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE
            )
        """;
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create sessions table: " + e.getMessage(), e);
        }
    }

    public void insert(Session session) {
        String sql = "INSERT INTO sessions (id, name) VALUES (?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, session.getId());
            pstmt.setString(2, session.getName());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert session: " + e.getMessage(), e);
        }
    }

    public void save(Session session) {
        if (session.getId() != 0 && existsById(session.getId())) {
            update(session);
        } else {
            insertGenerated(session);
        }

        slideDAO.deleteBySessionId(session.getId());
        for (Slide slide : session.getSlides()) {
            slideDAO.save(slide, session.getId());
        }
    }

    private boolean existsById(int id) {
        String sql = "SELECT 1 FROM sessions WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Exists check failed: " + e.getMessage(), e);
        }
    }

    private void insertGenerated(Session session) {
        String sql = "INSERT INTO sessions (name) VALUES (?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, session.getName());
            pstmt.executeUpdate();
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    session.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save session: " + e.getMessage(), e);
        }
    }

    private void update(Session session) {
        String sql = "UPDATE sessions SET name = ? WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, session.getName());
            pstmt.setInt(2, session.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update session: " + e.getMessage(), e);
        }
    }

    public Optional<Session> findByName(String name) {
        String sql = "SELECT id, name FROM sessions WHERE name = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Session session = new Session(rs.getInt("id"), rs.getString("name"));
                    for (Slide slide : slideDAO.findBySessionId(session.getId())) {
                        session.addSlide(slide);
                    }
                    return Optional.of(session);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Find failed: " + e.getMessage(), e);
        }
    }

    public List<Session> findAll() {
        List<Session> sessions = new ArrayList<>();
        String sql = "SELECT id, name FROM sessions ORDER BY name";
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                sessions.add(new Session(rs.getInt("id"),rs.getString("name")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Find all failed: " + e.getMessage(), e);
        }
        return sessions;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM sessions WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Delete failed: " + e.getMessage(), e);
        }
    }
}