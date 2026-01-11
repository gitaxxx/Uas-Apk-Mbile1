-- Buat database
CREATE DATABASE IF NOT EXISTS reservasi_kelas;
USE reservasi_kelas;

-- Tabel ruangan
CREATE TABLE IF NOT EXISTS ruangan (
    id INT PRIMARY KEY AUTO_INCREMENT,
    nama_ruangan VARCHAR(50) NOT NULL,
    jenis VARCHAR(20) NOT NULL,
    kapasitas INT NOT NULL
);

-- Tabel reservasi
CREATE TABLE IF NOT EXISTS reservasi (
    id INT PRIMARY KEY AUTO_INCREMENT,
    ruangan_id INT NOT NULL,
    tanggal DATE NOT NULL,
    jam_mulai TIME NOT NULL,
    jam_selesai TIME NOT NULL,
    pemesan VARCHAR(100) NOT NULL,
    nim_nip VARCHAR(20) NOT NULL,
    keperluan TEXT NOT NULL,
    tanggal_dibuat TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (ruangan_id) REFERENCES ruangan(id) ON DELETE CASCADE
);

-- Data contoh
INSERT INTO ruangan (nama_ruangan, jenis, kapasitas) VALUES
('A101', 'Kelas', 40),
('A102', 'Kelas', 35),
('Lab Komputer 1', 'Lab', 30),
('Lab Komputer 2', 'Lab', 25);

INSERT INTO reservasi (ruangan_id, tanggal, jam_mulai, jam_selesai, pemesan, nim_nip, keperluan) VALUES
(1, CURDATE(), '08:00:00', '10:00:00', 'Budi Santoso', '12345678', 'Kuliah Algoritma'),
(3, CURDATE(), '13:00:00', '15:00:00', 'Dr. Ahmad', '87654321', 'Praktikum Pemrograman');