-- Student Face Recognition System Database Schema
-- IB SL Project
-- MySQL Database Setup

-- Create database
CREATE DATABASE IF NOT EXISTS student_db;
USE student_db;

-- Create students table
CREATE TABLE IF NOT EXISTS students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    dob DATE,
    class VARCHAR(50),
    father_name VARCHAR(100),
    address VARCHAR(255),
    city VARCHAR(100),
    township VARCHAR(100),
    face_path VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create index on name for faster searches
CREATE INDEX idx_student_name ON students(name);

-- Sample data (optional - for testing)
INSERT INTO students (name, dob, class, father_name, address, city, township) VALUES
('John Doe', '2005-03-15', 'Grade 10A', 'Michael Doe', '123 Main Street', 'Yangon', 'Bahan'),
('Jane Smith', '2005-07-22', 'Grade 10B', 'Robert Smith', '456 Oak Avenue', 'Yangon', 'Sanchaung'),
('Alice Johnson', '2005-11-08', 'Grade 10A', 'David Johnson', '789 Pine Road', 'Yangon', 'Kamayut');

-- Verify table creation
SELECT * FROM students;
