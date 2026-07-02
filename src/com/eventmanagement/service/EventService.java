package com.eventmanagement.service;

import com.eventmanagement.model.Event;
import com.eventmanagement.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * EventService – Business logic for the Event module.
 *
 * OOP Concept: Inheritance
 *   – Extends BaseService.
 *
 * OOP Concept: Polymorphism
 *   – Overrides validate() with Event-specific rules.
 *   – searchEvents() is overloaded (compile-time polymorphism).
 */
public class EventService extends BaseService {

    private static final String SQL_INSERT =
        "INSERT INTO events (event_name,category,event_date,venue,capacity,description,created_by) " +
        "VALUES (?,?,?,?,?,?,?)";
    private static final String SQL_SELECT_ALL =
        "SELECT * FROM events ORDER BY event_date ASC";
    private static final String SQL_SELECT_BY_ID =
        "SELECT * FROM events WHERE event_id = ?";
    private static final String SQL_UPDATE =
        "UPDATE events SET event_name=?,category=?,event_date=?,venue=?,capacity=?,description=? " +
        "WHERE event_id=?";
    private static final String SQL_DELETE =
        "DELETE FROM events WHERE event_id = ?";
    private static final String SQL_SEARCH_NAME =
        "SELECT * FROM events WHERE event_name LIKE ? ORDER BY event_date ASC";
    private static final String SQL_SEARCH_DATE =
        "SELECT * FROM events WHERE event_date = ? ORDER BY event_name ASC";
    private static final String SQL_SEARCH_CATEGORY =
        "SELECT * FROM events WHERE category LIKE ? ORDER BY event_date ASC";
    private static final String SQL_BOOKED_COUNT =
        "SELECT COUNT(*) FROM bookings WHERE event_id=? AND status='confirmed'";

    // ── Polymorphism: overrides validate() ───────────────────────────────
    @Override
    public boolean validate(Object data) {
        if (!(data instanceof Event)) return false;
        Event e = (Event) data;
        return !isNullOrEmpty(e.getEventName())
            && !isNullOrEmpty(e.getCategory())
            && e.getEventDate() != null
            && !isNullOrEmpty(e.getVenue())
            && e.getCapacity() > 0;
    }

    // ── CRUD ─────────────────────────────────────────────────────────────

    public int createEvent(Event event) throws SQLException {
        if (!validate(event)) throw new IllegalArgumentException("Invalid event data.");
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, event.getEventName());
            ps.setString(2, event.getCategory());
            ps.setDate(3, Date.valueOf(event.getEventDate()));
            ps.setString(4, event.getVenue());
            ps.setInt(5, event.getCapacity());
            ps.setString(6, event.getDescription());
            ps.setInt(7, event.getCreatedBy());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : -1;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    public List<Event> getAllEvents() throws SQLException {
        List<Event> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            ResultSet rs = conn.prepareStatement(SQL_SELECT_ALL).executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return list;
    }

    public Event getEventById(int id) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_ID);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    public boolean updateEvent(Event event) throws SQLException {
        if (!validate(event)) throw new IllegalArgumentException("Invalid event data.");
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_UPDATE);
            ps.setString(1, event.getEventName());
            ps.setString(2, event.getCategory());
            ps.setDate(3, Date.valueOf(event.getEventDate()));
            ps.setString(4, event.getVenue());
            ps.setInt(5, event.getCapacity());
            ps.setString(6, event.getDescription());
            ps.setInt(7, event.getEventId());
            return ps.executeUpdate() > 0;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    public boolean deleteEvent(int id) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_DELETE);
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    // ── Search – Compile-time Polymorphism (method overloading) ──────────

    /** Search by event name (partial match). */
    public List<Event> searchEvents(String name) throws SQLException {
        return queryList(SQL_SEARCH_NAME, "%" + name + "%");
    }

    /** Search by exact event date. */
    public List<Event> searchEvents(LocalDate date) throws SQLException {
        Connection conn = null;
        List<Event> list = new ArrayList<>();
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_SEARCH_DATE);
            ps.setDate(1, Date.valueOf(date));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return list;
    }

    /** Search by category (partial match). */
    public List<Event> searchEventsByCategory(String category) throws SQLException {
        return queryList(SQL_SEARCH_CATEGORY, "%" + category + "%");
    }

    /** Returns number of confirmed bookings for an event. */
    public int getBookedCount(int eventId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_BOOKED_COUNT);
            ps.setInt(1, eventId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private List<Event> queryList(String sql, String param) throws SQLException {
        List<Event> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, param);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return list;
    }

    private Event mapRow(ResultSet rs) throws SQLException {
        Event e = new Event();
        e.setEventId(rs.getInt("event_id"));
        e.setEventName(rs.getString("event_name"));
        e.setCategory(rs.getString("category"));
        e.setEventDate(rs.getDate("event_date").toLocalDate());
        e.setVenue(rs.getString("venue"));
        e.setCapacity(rs.getInt("capacity"));
        e.setDescription(rs.getString("description"));
        e.setCreatedBy(rs.getInt("created_by"));
        return e;
    }
}
