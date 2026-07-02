package com.eventmanagement.model;

/**
 * Admin – Represents an administrator with elevated privileges.
 *
 * OOP Concept: Inheritance
 *   – Extends Person (and thus reuses all Person fields via super).
 *
 * OOP Concept: Polymorphism
 *   – Overrides getRole() returning "ADMIN"; same method, different behaviour.
 *
 * OOP Concept: Encapsulation
 *   – adminLevel is a private field; accessed only through its getter/setter.
 */
public class Admin extends Person {

    /** Admin privilege level: 1 = standard, 2 = super-admin */
    private int adminLevel;

    // ── Constructors ─────────────────────────────────────────────────────
    public Admin() {
        super();
        this.adminLevel = 1;
    }

    public Admin(int id, String name, String email, String password, String phone, int adminLevel) {
        super(id, name, email, password, phone);
        this.adminLevel = adminLevel;
    }

    // ── Polymorphism: overrides abstract method ───────────────────────────
    @Override
    public String getRole() {
        return "ADMIN";
    }

    // ── Polymorphism: overrides display method ────────────────────────────
    @Override
    public String getDisplayInfo() {
        return String.format("Admin[id=%d, name=%s, email=%s, level=%d]",
            getId(), getName(), getEmail(), adminLevel);
    }

    // ── Encapsulation ─────────────────────────────────────────────────────
    public int  getAdminLevel()              { return adminLevel; }
    public void setAdminLevel(int adminLevel){ this.adminLevel = adminLevel; }
}
