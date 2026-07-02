package com.eventmanagement.service;

import com.eventmanagement.model.User;
import com.eventmanagement.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * UserService – Business logic and JDBC operations for the User module.
 *
 * OOP Concept: Inheritance
 *   – Extends BaseService to inherit validate() contract.
 *
 * OOP Concept: Polymorphism
 *   – Overrides validate() with User-specific rules.
 *
 * OOP Concept: Encapsulation
 *   – All SQL strings and JDBC logic are private; only the public API is visible.
 */
public class UserService extends BaseService {

    // ── SQL Constants ────────────────────────────────────────────────────
    private static final String SQL_INSERT =
        "INSERT INTO users (name, email, password, phone, role) VALUES (?,?,?,?,?)";
    private static final String SQL_SELECT_BY_ID =
        "SELECT * FROM users WHERE user_id = ?";
    private static final String SQL_SELECT_BY_EMAIL =
        "SELECT * FROM users WHERE email = ?";
    private static final String SQL_SELECT_ALL =
        "SELECT * FROM users WHERE role = 'user' ORDER BY created_at DESC";
    private static final String SQL_UPDATE =
        "UPDATE users SET name=?, phone=? WHERE user_id=?";
    private static final String SQL_DELETE =
        "DELETE FROM users WHERE user_id = ?";
    private static final String SQL_LOGIN =
        "SELECT * FROM users WHERE email=? AND password=? AND role=?";

    // ── Polymorphism: overrides abstract validate() ───────────────────────
    @Override
    public boolean validate(Object data) {
        if (!(data instanceof User)) return false;
        User u = (User) data;
        return !isNullOrEmpty(u.getName())
            && !isNullOrEmpty(u.getEmail())
            && u.getEmail().contains("@")
            && !isNullOrEmpty(u.getPassword())
            && u.getPassword().length() >= 6;
    }

    // ── CRUD Operations ───────────────────────────────────────────────────

    /**
     * Registers a new user.
     * @return generated user_id, or -1 on failure
     */
    public int registerUser(User user) throws SQLException {
        if (!validate(user)) throw new IllegalArgumentException("Invalid user data.");
        if (emailExists(user.getEmail())) throw new IllegalArgumentException("Email already registered.");

        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());   // hash in production
            ps.setString(4, user.getPhone());
            ps.setString(5, "user");
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : -1;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    /** Authenticates a user or admin. */
    public User login(String email, String password, String role) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_LOGIN);
            ps.setString(1, email);
            ps.setString(2, password);
            ps.setString(3, role);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    /** Returns a user by primary key. */
    public User getUserById(int userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_ID);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    /** Returns all non-admin users. */
    public List<User> getAllUsers() throws SQLException {
        List<User> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return list;
    }

    /** Updates name and phone of an existing user. */
    public boolean updateUser(User user) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_UPDATE);
            ps.setString(1, user.getName());
            ps.setString(2, user.getPhone());
            ps.setInt(3, user.getId());
            return ps.executeUpdate() > 0;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    /** Deletes a user by ID. */
    public boolean deleteUser(int userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_DELETE);
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private boolean emailExists(String email) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_EMAIL);
            ps.setString(1, email);
            return ps.executeQuery().next();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    /** Maps a ResultSet row to a User object. */
    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("user_id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password"));
        u.setPhone(rs.getString("phone"));
        return u;
    }
}
