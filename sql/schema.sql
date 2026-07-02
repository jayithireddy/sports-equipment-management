-- Sports Equipment Management System
-- Run this whole file in phpMyAdmin (or mysql CLI) before starting the app.

DROP DATABASE IF EXISTS sports_equipment;
CREATE DATABASE sports_equipment;
USE sports_equipment;

CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(64) NOT NULL,
    role          ENUM('STUDENT','TEACHER') NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(100),
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sports (
    sport_id    INT AUTO_INCREMENT PRIMARY KEY,
    sport_name  VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE inventory (
    item_id             INT AUTO_INCREMENT PRIMARY KEY,
    item_name           VARCHAR(100) NOT NULL,
    sport_id            INT NOT NULL,
    quantity            INT NOT NULL DEFAULT 0,
    condition_status    ENUM('Good','Damaged','Lost') NOT NULL DEFAULT 'Good',
    low_stock_threshold INT NOT NULL DEFAULT 3,
    FOREIGN KEY (sport_id) REFERENCES sports(sport_id)
);

CREATE TABLE requests (
    request_id        INT AUTO_INCREMENT PRIMARY KEY,
    student_id         INT NOT NULL,
    item_id             INT NOT NULL,
    quantity_requested  INT NOT NULL,
    status              ENUM('Issued','Returned') NOT NULL DEFAULT 'Issued',
    request_date        DATETIME DEFAULT CURRENT_TIMESTAMP,
    return_date          DATETIME NULL,
    FOREIGN KEY (student_id) REFERENCES users(user_id),
    FOREIGN KEY (item_id) REFERENCES inventory(item_id)
);

CREATE TABLE damage_log (
    log_id             INT AUTO_INCREMENT PRIMARY KEY,
    request_id         INT NOT NULL,
    item_id            INT NOT NULL,
    condition_on_return ENUM('Good','Damaged','Lost') NOT NULL,
    notes              VARCHAR(255),
    logged_at          DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (request_id) REFERENCES requests(request_id),
    FOREIGN KEY (item_id) REFERENCES inventory(item_id)
);

-- Seed data -------------------------------------------------------------

-- password for teacher1 is: teacher123
-- password for student1 is: student123
INSERT INTO users (username, password_hash, role, full_name, email) VALUES
('teacher1', 'cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416', 'TEACHER', 'Mr. Sharma', 'teacher1@school.edu'),
('student1', '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b', 'STUDENT', 'Aarav Mehta', 'student1@school.edu');

INSERT INTO sports (sport_name, description) VALUES
('Basketball', 'Basketball training and matches'),
('Badminton', 'Badminton training and matches'),
('Cricket', 'Cricket training and matches');

INSERT INTO inventory (item_name, sport_id, quantity, condition_status, low_stock_threshold) VALUES
('Basketball', 1, 10, 'Good', 3),
('Training Mannequin', 1, 4, 'Good', 2),
('Badminton Racket', 2, 20, 'Good', 5),
('Resistance Band', 2, 15, 'Good', 5),
('Cricket Bat', 3, 8, 'Good', 2),
('Cricket Ball', 3, 2, 'Good', 5);
