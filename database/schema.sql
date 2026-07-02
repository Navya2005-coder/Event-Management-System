-- ============================================================
-- Event Management System - Database Schema
-- ============================================================
-- Run this script in MySQL to set up the database.

CREATE DATABASE IF NOT EXISTS event_management_db;
USE event_management_db;

-- -------------------------------------------------------
-- Users Table
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    user_id     INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100)        NOT NULL,
    email       VARCHAR(150)        NOT NULL UNIQUE,
    password    VARCHAR(255)        NOT NULL,   -- store hashed passwords in production
    phone       VARCHAR(20),
    role        ENUM('user','admin') DEFAULT 'user',
    created_at  TIMESTAMP           DEFAULT CURRENT_TIMESTAMP
);

-- -------------------------------------------------------
-- Events Table
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS events (
    event_id    INT AUTO_INCREMENT PRIMARY KEY,
    event_name  VARCHAR(200)        NOT NULL,
    category    VARCHAR(100)        NOT NULL,
    event_date  DATE                NOT NULL,
    venue       VARCHAR(300)        NOT NULL,
    capacity    INT                 NOT NULL DEFAULT 100,
    description TEXT,
    created_by  INT,                           -- FK to users(user_id) - admin who created
    created_at  TIMESTAMP           DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE SET NULL
);

-- -------------------------------------------------------
-- Bookings Table
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS bookings (
    booking_id   INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT          NOT NULL,
    event_id     INT          NOT NULL,
    booking_date DATE         NOT NULL DEFAULT '2025-01-01',  -- set via application
    status       ENUM('confirmed','cancelled') DEFAULT 'confirmed',
    UNIQUE KEY unique_booking (user_id, event_id),
    FOREIGN KEY (user_id)  REFERENCES users(user_id)   ON DELETE CASCADE,
    FOREIGN KEY (event_id) REFERENCES events(event_id) ON DELETE CASCADE
);

-- ============================================================
-- Sample Test Data
-- ============================================================

-- Admin account (password: admin123)
INSERT INTO users (name, email, password, phone, role) VALUES
('Admin User', 'admin@events.com', 'admin123', '9999999999', 'admin');

-- Regular users (password: password123)
INSERT INTO users (name, email, password, phone, role) VALUES
('Alice Johnson', 'alice@example.com', 'password123', '9876543210', 'user'),
('Bob Smith',    'bob@example.com',   'password123', '9123456789', 'user'),
('Carol White',  'carol@example.com', 'password123', '9988776655', 'user');

-- Sample events
INSERT INTO events (event_name, category, event_date, venue, capacity, description, created_by) VALUES
('Tech Summit 2025',          'Technology', '2025-08-15', 'Hyderabad International Convention Centre', 500, 'Annual technology conference featuring AI, Cloud, and Blockchain sessions.', 1),
('Music Fest Hyderabad',      'Music',      '2025-09-01', 'Lal Bahadur Stadium, Hyderabad',            2000,'Three-day outdoor music festival with top national artists.',               1),
('Startup Pitch Night',       'Business',   '2025-08-25', 'T-Hub, Hyderabad',                          150, 'Startup founders pitch to investors for seed funding.',                     1),
('Photography Workshop',      'Arts',       '2025-08-20', 'Salar Jung Museum, Hyderabad',              50,  'Hands-on workshop covering portrait and landscape photography.',             1),
('Yoga & Wellness Retreat',   'Health',     '2025-09-10', 'Hussain Sagar Lake Front, Hyderabad',       200, 'Full-day wellness event with yoga, meditation, and nutrition sessions.',     1),
('Food & Cuisine Expo',       'Food',       '2025-08-30', 'HITEX Exhibition Centre, Hyderabad',        1000,'Explore cuisines from 20 countries with live cooking demos.',                1);

-- Sample bookings
INSERT INTO bookings (user_id, event_id, booking_date, status) VALUES
(2, 1, CURDATE(), 'confirmed'),
(2, 3, CURDATE(), 'confirmed'),
(3, 1, CURDATE(), 'confirmed'),
(3, 2, CURDATE(), 'confirmed'),
(4, 5, CURDATE(), 'confirmed');
