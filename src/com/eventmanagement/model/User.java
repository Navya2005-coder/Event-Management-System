package com.eventmanagement.model;

/**
 * User – Represents a registered end-user of the system.
 *
 * OOP Concept: Inheritance
 *   – Extends Person, reusing id/name/email/password/phone.
 *
 * OOP Concept: Polymorphism
 *   – Overrides getRole() and getDisplayInfo() from Person.
 *
 * OOP Concept: Encapsulation
 *   – No public fields; all access through inherited getters/setters.
 */
public class User extends Person {

    // ── Constructors ─────────────────────────────────────────────────────
    public User() {
        super();
    }

    public User(int id, String name, String email, String password, String phone) {
        super(id, name, email, password, phone);
    }

    // ── Polymorphism: overrides abstract method ───────────────────────────
    @Override
    public String getRole() {
        return "USER";
    }

    // ── Polymorphism: overrides display method ────────────────────────────
    @Override
    public String getDisplayInfo() {
        return String.format("User[id=%d, name=%s, email=%s, phone=%s]",
            getId(), getName(), getEmail(), getPhone());
    }
}
