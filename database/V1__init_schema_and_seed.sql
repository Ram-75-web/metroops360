-- =============================================================================
-- MetroOps360 Database Schema & Seed Data Script
-- Database: PostgreSQL 17+
-- Target: metroops360
-- =============================================================================

-- 1. Create Stations Table
CREATE TABLE IF NOT EXISTS stations (
    id BIGSERIAL PRIMARY KEY,
    station_code VARCHAR(255) NOT NULL UNIQUE,
    station_name VARCHAR(255) NOT NULL
);

-- 2. Create Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL,
    station_code VARCHAR(255)
);

-- 3. Create Metro Records Table
CREATE TABLE IF NOT EXISTS metro_records (
    id BIGSERIAL PRIMARY KEY,
    record_name VARCHAR(255) NOT NULL,
    station_code VARCHAR(255) NOT NULL,
    station_id BIGINT,
    CONSTRAINT fk_metro_records_station 
        FOREIGN KEY (station_id) 
        REFERENCES stations(id) 
        ON DELETE RESTRICT
);

-- Indexes for performance
CREATE INDEX IF NOT EXISTS idx_metro_records_station_code ON metro_records (station_code);
CREATE INDEX IF NOT EXISTS idx_metro_records_station_id ON metro_records (station_id);
CREATE INDEX IF NOT EXISTS idx_users_username ON users (username);

-- =============================================================================
-- SEED DATA
-- =============================================================================

-- Seed Stations (Ameerpet and Miyapur)
INSERT INTO stations (station_code, station_name)
VALUES 
    ('AMEERPET', 'Ameerpet'),
    ('MIYAPUR', 'Miyapur')
ON CONFLICT (station_code) DO NOTHING;

-- Seed Users
-- Password for admin: admin123 (BCrypt hash)
-- Password for operators: operator123 (BCrypt hash)
INSERT INTO users (username, password, role, status, station_code)
VALUES 
    ('admin', '$2a$10$w0eO1mGk.88vA5232iN.dOOvHl.KkJz8aYqP213Oev/t6b7zF7j3S', 'ADMIN', 'ACTIVE', NULL),
    ('operator1', '$2a$10$f3zHj61Fq38FvT8O8l1aDu2h8E783P7y/Yn7P13Oev/t6b7zF7j3S', 'OPERATOR', 'ACTIVE', 'AMEERPET'),
    ('operator2', '$2a$10$f3zHj61Fq38FvT8O8l1aDu2h8E783P7y/Yn7P13Oev/t6b7zF7j3S', 'OPERATOR', 'ACTIVE', 'MIYAPUR')
ON CONFLICT (username) DO NOTHING;

-- Seed Sample Metro Records
INSERT INTO metro_records (record_name, station_code, station_id)
SELECT 'Ameerpet platform inspection', 'AMEERPET', s.id
FROM stations s WHERE s.station_code = 'AMEERPET'
AND NOT EXISTS (SELECT 1 FROM metro_records WHERE record_name = 'Ameerpet platform inspection');

INSERT INTO metro_records (record_name, station_code, station_id)
SELECT 'Miyapur track signaling maintenance', 'MIYAPUR', s.id
FROM stations s WHERE s.station_code = 'MIYAPUR'
AND NOT EXISTS (SELECT 1 FROM metro_records WHERE record_name = 'Miyapur track signaling maintenance');
