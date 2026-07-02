package com.eventmanagement.model;

import java.time.LocalDate;

/**
 * Booking – Represents a user's registration for an event.
 *
 * OOP Concept: Encapsulation
 *   – All fields private; controlled access via getters/setters.
 *   – status field validated via setStatus() to allow only known values.
 */
public class Booking {

    public static final String STATUS_CONFIRMED  = "confirmed";
    public static final String STATUS_CANCELLED  = "cancelled";

    private int       bookingId;
    private int       userId;
    private int       eventId;
    private LocalDate bookingDate;
    private String    status;

    // ── Denormalised display fields (populated by JOIN queries) ───────────
    private String    userName;
    private String    eventName;
    private String    eventDate;

    // ── Constructors ─────────────────────────────────────────────────────
    public Booking() {}

    public Booking(int userId, int eventId) {
        this.userId      = userId;
        this.eventId     = eventId;
        this.bookingDate = LocalDate.now();
        this.status      = STATUS_CONFIRMED;
    }

    // ── Business helper ───────────────────────────────────────────────────
    public boolean isConfirmed() { return STATUS_CONFIRMED.equals(status); }

    // ── Getters and Setters (Encapsulation) ──────────────────────────────
    public int       getBookingId()                { return bookingId; }
    public void      setBookingId(int bookingId)   { this.bookingId = bookingId; }

    public int       getUserId()                   { return userId; }
    public void      setUserId(int userId)         { this.userId = userId; }

    public int       getEventId()                  { return eventId; }
    public void      setEventId(int eventId)       { this.eventId = eventId; }

    public LocalDate getBookingDate()              { return bookingDate; }
    public void      setBookingDate(LocalDate d)   { this.bookingDate = d; }

    public String    getStatus()                   { return status; }
    public void setStatus(String status) {
        if (STATUS_CONFIRMED.equals(status) || STATUS_CANCELLED.equals(status)) {
            this.status = status;
        } else {
            throw new IllegalArgumentException("Invalid booking status: " + status);
        }
    }

    // Denormalised display fields
    public String getUserName()                { return userName; }
    public void   setUserName(String userName) { this.userName = userName; }

    public String getEventName()                 { return eventName; }
    public void   setEventName(String eventName) { this.eventName = eventName; }

    public String getEventDate()               { return eventDate; }
    public void   setEventDate(String d)       { this.eventDate = d; }

    @Override
    public String toString() {
        return String.format("Booking[id=%d, user=%d, event=%d, date=%s, status=%s]",
            bookingId, userId, eventId, bookingDate, status);
    }
}
