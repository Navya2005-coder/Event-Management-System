package com.eventmanagement.model;

/**
 * Person – Abstract base class for all system actors.
 *
 * OOP Concept: Abstraction
 *   – Declares getRole() as abstract; concrete subclasses define their role.
 *
 * OOP Concept: Encapsulation
 *   – Fields are private; exposed only through getters/setters.
 *
 * OOP Concept: Inheritance
 *   – User and Admin extend this class, inheriting common identity fields.
 */
public abstract class Person {

    // ── Encapsulated fields ──────────────────────────────────────────────
    private int    id;
    private String name;
    private String email;
    private String password;
    private String phone;

    // ── Constructors ─────────────────────────────────────────────────────
    public Person() {}

    public Person(int id, String name, String email, String password, String phone) {
        this.id       = id;
        this.name     = name;
        this.email    = email;
        this.password = password;
        this.phone    = phone;
    }

    // ── Abstract method (Abstraction) ────────────────────────────────────
    /**
     * Each concrete subclass declares its own role string.
     * This is the key abstraction: callers do not need to know the concrete type.
     */
    public abstract String getRole();

    // ── Polymorphic display method ────────────────────────────────────────
    /**
     * Subclasses may override this to include role-specific info.
     * Demonstrates run-time polymorphism via method overriding.
     */
    public String getDisplayInfo() {
        return String.format("[%s] %s <%s>", getRole(), name, email);
    }

    // ── Getters and Setters (Encapsulation) ──────────────────────────────
    public int    getId()       { return id; }
    public void   setId(int id) { this.id = id; }

    public String getName()           { return name; }
    public void   setName(String name){ this.name = name; }

    public String getEmail()              { return email; }
    public void   setEmail(String email)  { this.email = email; }

    public String getPassword()                 { return password; }
    public void   setPassword(String password)  { this.password = password; }

    public String getPhone()              { return phone; }
    public void   setPhone(String phone)  { this.phone = phone; }

    @Override
    public String toString() {
        return getDisplayInfo();
    }
}
