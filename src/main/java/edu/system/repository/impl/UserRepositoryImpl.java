package edu.system.repository.impl;

import edu.system.config.DatabaseConfig;
import edu.system.domain.*;
import edu.system.repository.interfaces.UserRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of UserRepository.
 * Uses: Connection, PreparedStatement, ResultSet
 */
public class UserRepositoryImpl implements UserRepository {

    @Override
    public User save(User user) {
        String sql = """
            INSERT INTO users 
                (full_name, email, password, role, student_id, year, department, admin_code)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING id
        """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getRole());

            // Set role-specific fields
            if (user instanceof Student s) {
                ps.setString(5, s.getStudentId());
                ps.setInt(6, s.getYear());
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.VARCHAR);
            } else if (user instanceof Teacher t) {
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.INTEGER);
                ps.setString(7, t.getDepartment());
                ps.setNull(8, Types.VARCHAR);
            } else if (user instanceof Administrator a) {
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.VARCHAR);
                ps.setString(8, a.getAdminCode());
            }

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                user.setId(rs.getLong("id"));
            }
            return user;

        } catch (SQLException e) {
            throw new RuntimeException("Error saving user: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<User> findById(Long id) {
        String sql = "SELECT * FROM users WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return Optional.of(mapRowToUser(rs));
            }
            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Error finding user by id: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.toLowerCase());
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return Optional.of(mapRowToUser(rs));
            }
            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Error finding user by email: " + e.getMessage(), e);
        }
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT * FROM users ORDER BY id";
        List<User> users = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(mapRowToUser(rs));
            }
            return users;

        } catch (SQLException e) {
            throw new RuntimeException("Error finding all users: " + e.getMessage(), e);
        }
    }

    @Override
    public List<User> findByRole(String role) {
        String sql = "SELECT * FROM users WHERE role = ? ORDER BY id";
        List<User> users = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, role.toUpperCase());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                users.add(mapRowToUser(rs));
            }
            return users;

        } catch (SQLException e) {
            throw new RuntimeException("Error finding users by role: " + e.getMessage(), e);
        }
    }

    @Override
    public User update(User user) {
        String sql = """
            UPDATE users 
            SET full_name=?, email=?, password=?, department=?, student_id=?, year=?, admin_code=?
            WHERE id=?
        """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());

            if (user instanceof Teacher t) {
                ps.setString(4, t.getDepartment());
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.VARCHAR);
            } else if (user instanceof Student s) {
                ps.setNull(4, Types.VARCHAR);
                ps.setString(5, s.getStudentId());
                ps.setInt(6, s.getYear());
                ps.setNull(7, Types.VARCHAR);
            } else if (user instanceof Administrator a) {
                ps.setNull(4, Types.VARCHAR);
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.INTEGER);
                ps.setString(7, a.getAdminCode());
            }

            ps.setLong(8, user.getId());
            ps.executeUpdate();
            return user;

        } catch (SQLException e) {
            throw new RuntimeException("Error updating user: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting user: " + e.getMessage(), e);
        }
    }

    // ── HELPER: Convert ResultSet row → User object ──────────────────
    private User mapRowToUser(ResultSet rs) throws SQLException {
        Long   id       = rs.getLong("id");
        String fullName = rs.getString("full_name");
        String email    = rs.getString("email");
        String password = rs.getString("password");
        String role     = rs.getString("role");

        return switch (role) {
            case "STUDENT" -> new Student(
                    id, fullName, email, password,
                    rs.getString("student_id"),
                    rs.getInt("year")
            );
            case "TEACHER" -> new Teacher(
                    id, fullName, email, password,
                    rs.getString("department")
            );
            case "ADMIN" -> new Administrator(
                    id, fullName, email, password,
                    rs.getString("admin_code")
            );
            default -> throw new SQLException("Unknown role: " + role);
        };
    }
}