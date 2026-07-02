package com.eventmanagement.service;

import com.eventmanagement.model.Booking;
import com.eventmanagement.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * BookingService – Business logic for the Booking module.
 *
 * OOP Concept: Inheritance   – Extends BaseService.
 * OOP Concept: Polymorphism  – Overrides validate() with Booking-specific rules.
 * OOP Concept: Encapsulation – All SQL and JDBC logic is private.
 */
public class BookingService extends BaseService {

    private static final String SQL_INSERT =
        // FIX BUG 1: set booking_date explicitly via CURDATE() in the query
        "INSERT INTO bookings (user_id, event_id, booking_date, status) VALUES (?, ?, CURDATE(), 'confirmed')";

    private static final String SQL_CANCEL =
        "UPDATE bookings SET status='cancelled' WHERE booking_id=? AND user_id=?";

    private static final String SQL_USER_BOOKINGS =
        "SELECT b.booking_id, b.user_id, b.event_id, b.booking_date, b.status, " +
        "u.name AS user_name, e.event_name, e.event_date, e.category " +
        "FROM bookings b " +
        "JOIN users  u ON b.user_id  = u.user_id " +
        "JOIN events e ON b.event_id = e.event_id " +
        "WHERE b.user_id = ? ORDER BY b.booking_date DESC";

    private static final String SQL_ALL_BOOKINGS =
        "SELECT b.booking_id, b.user_id, b.event_id, b.booking_date, b.status, " +
        "u.name AS user_name, e.event_name, e.event_date, e.category " +
        "FROM bookings b " +
        "JOIN users  u ON b.user_id  = u.user_id " +
        "JOIN events e ON b.event_id = e.event_id " +
        "ORDER BY b.booking_date DESC";

    private static final String SQL_CHECK_EXISTING =
        "SELECT booking_id FROM bookings WHERE user_id=? AND event_id=? AND status='confirmed'";

    private static final String SQL_CHECK_CAPACITY =
        "SELECT e.capacity, COUNT(b.booking_id) AS booked " +
        "FROM events e " +
        "LEFT JOIN bookings b ON e.event_id = b.event_id AND b.status='confirmed' " +
        "WHERE e.event_id=? GROUP BY e.event_id";

    // ── Polymorphism: overrides validate() ───────────────────────────────
    @Override
    public boolean validate(Object data) {
        if (!(data instanceof Booking)) return false;
        Booking b = (Booking) data;
        return b.getUserId() > 0 && b.getEventId() > 0;
    }

    // ── Operations ────────────────────────────────────────────────────────

    /**
     * Books a user into an event after checking duplicates and capacity.
     * @return generated booking_id
     */
    public int bookEvent(int userId, int eventId) throws SQLException {
        if (isAlreadyBooked(userId, eventId)) {
            throw new IllegalStateException("You have already registered for this event.");
        }
        if (!hasCapacity(eventId)) {
            throw new IllegalStateException("Sorry, this event is fully booked.");
        }
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, userId);
            ps.setInt(2, eventId);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : -1;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    /** Cancels a booking; only the booking owner may cancel. */
    public boolean cancelBooking(int bookingId, int userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_CANCEL);
            ps.setInt(1, bookingId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    /** Returns all bookings for a specific user. */
    public List<Booking> getUserBookings(int userId) throws SQLException {
        List<Booking> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_USER_BOOKINGS);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs, true));
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return list;
    }

    /** Returns every booking in the system (admin report). */
    public List<Booking> getAllBookings() throws SQLException {
        List<Booking> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            ResultSet rs = conn.prepareStatement(SQL_ALL_BOOKINGS).executeQuery();
            while (rs.next()) list.add(mapRow(rs, true));
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return list;
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private boolean isAlreadyBooked(int userId, int eventId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_CHECK_EXISTING);
            ps.setInt(1, userId);
            ps.setInt(2, eventId);
            return ps.executeQuery().next();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    private boolean hasCapacity(int eventId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_CHECK_CAPACITY);
            ps.setInt(1, eventId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("booked") < rs.getInt("capacity");
            }
            return false;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    /**
     * Maps a ResultSet row to a Booking.
     * FIX BUG 4: withJoinFields controls whether to read JOIN columns.
     * All callers now pass true only when the query actually has those columns.
     */
    private Booking mapRow(ResultSet rs, boolean withJoinFields) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getInt("booking_id"));
        b.setUserId(rs.getInt("user_id"));
        b.setEventId(rs.getInt("event_id"));
        b.setBookingDate(rs.getDate("booking_date").toLocalDate());
        b.setStatus(rs.getString("status"));
        if (withJoinFields) {
            b.setUserName(rs.getString("user_name"));
            b.setEventName(rs.getString("event_name"));
            b.setEventDate(rs.getString("event_date"));
        }
        return b;
    }
}
