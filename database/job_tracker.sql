CREATE DATABASE IF NOT EXISTS job_tracker_db;
USE job_tracker_db;

CREATE TABLE IF NOT EXISTS applications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    company VARCHAR(150) NOT NULL,
    role VARCHAR(150) NOT NULL,
    applied_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    notes TEXT
);
