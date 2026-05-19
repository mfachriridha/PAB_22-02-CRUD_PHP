CREATE DATABASE IF NOT EXISTS pab_2026_crud;

USE pab_2026_crud;

CREATE TABLE IF NOT EXISTS mahasiswa (
    id INT PRIMARY KEY AUTO_INCREMENT,
    nama VARCHAR(100),
    nim VARCHAR(20),
    jurusan VARCHAR(50),
    username VARCHAR(50) UNIQUE,
    password VARCHAR(255),
    profile_photo VARCHAR(255),
    cv_file VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE,
    password VARCHAR(255)
);

INSERT IGNORE INTO users (username, password) VALUES ('admin', 'admin123');
