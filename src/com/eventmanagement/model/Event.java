package com.eventmanagement.model;

import java.time.LocalDate;

/**
 * Event – Encapsulates all data for a single event.
 *
 * OOP Concept: Encapsulation
 *   – Every field is private; exposed only through public getters/setters.
 */
public class Event {

    private int       eventId;
    private String    eventName;
    private String    category;
    private LocalDate eventDate;
    private String    venue;
    private int       capacity;
    private String    description;
    private int       createdBy;   // FK → users(user_id)

    // ── Constructors ─────────────────────────────────────────────────────
    public Event() {}

    public Event(int eventId, String eventName, String category,
                 LocalDate eventDate, String venue, int capacity,
                 String description, int createdBy) {
        this.eventId     = eventId;
        this.eventName   = eventName;
        this.category    = category;
        this.eventDate   = eventDate;
        this.venue       = venue;
        this.capacity    = capacity;
        this.description = description;
        this.createdBy   = createdBy;
    }

    // ── Business helper ───────────────────────────────────────────────────
    /** Returns true if the event has not yet passed. */
    public boolean isUpcoming() {
        return eventDate != null && !eventDate.isBefore(LocalDate.now());
    }

    // ── Getters and Setters (Encapsulation) ──────────────────────────────
    public int       getEventId()                   { return eventId; }
    public void      setEventId(int eventId)        { this.eventId = eventId; }

    public String    getEventName()                 { return eventName; }
    public void      setEventName(String eventName) { this.eventName = eventName; }

    public String    getCategory()                  { return category; }
    public void      setCategory(String category)   { this.category = category; }

    public LocalDate getEventDate()                 { return eventDate; }
    public void      setEventDate(LocalDate d)      { this.eventDate = d; }

    public String    getVenue()                     { return venue; }
    public void      setVenue(String venue)         { this.venue = venue; }

    public int       getCapacity()                  { return capacity; }
    public void      setCapacity(int capacity)      { this.capacity = capacity; }

    public String    getDescription()               { return description; }
    public void      setDescription(String desc)    { this.description = desc; }

    public int       getCreatedBy()                 { return createdBy; }
    public void      setCreatedBy(int createdBy)    { this.createdBy = createdBy; }

    @Override
    public String toString() {
        return String.format("Event[id=%d, name=%s, date=%s, venue=%s, capacity=%d]",
            eventId, eventName, eventDate, venue, capacity);
    }
}
