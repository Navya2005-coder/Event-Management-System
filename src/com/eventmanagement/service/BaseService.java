package com.eventmanagement.service;

/**
 * BaseService – Abstract contract for all service classes.
 *
 * OOP Concept: Abstraction
 *   – Defines a common interface without exposing implementation.
 *
 * OOP Concept: Polymorphism
 *   – Any BaseService reference can hold an EventService or BookingService
 *     object and invoke validate() without knowing the concrete type.
 */
public abstract class BaseService {

    /**
     * Each service must be able to validate its core entity before persisting.
     * Concrete services override this to apply their own validation rules.
     *
     * @param data  the data object to validate (cast inside each subclass)
     * @return true if valid; false otherwise
     */
    public abstract boolean validate(Object data);

    /**
     * Utility: ensures a string is non-null and non-blank.
     */
    protected boolean isNullOrEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}
