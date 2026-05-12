-- =================================================================================
-- SEED DATA UNTUK APLIKASI PERJALANAN DINAS (PERDIN)
-- =================================================================================

-- 1. Insert Data User
-- Catatan: Password untuk semua user di bawah adalah "password"
-- Hash di bawah adalah hasil Bcrypt dari kata sandi "password".

INSERT IGNORE INTO users (id, username, password, role) VALUES
(1, 'admin', '$2a$12$U3KTPH2V28VxxXMBTiXKvO9RGaNBidTZKSZFZlFfQJEtX/RqWham6', 'ADMIN'),
(2, 'sdm1', '$2a$12$U3KTPH2V28VxxXMBTiXKvO9RGaNBidTZKSZFZlFfQJEtX/RqWham6', 'DIVISI_SDM'),
(3, 'pegawai1', '$2a$12$U3KTPH2V28VxxXMBTiXKvO9RGaNBidTZKSZFZlFfQJEtX/RqWham6', 'PEGAWAI');

-- 2. Insert Master Data Kota

INSERT IGNORE INTO cities (id, name, latitude, longitude, province, island, is_foreign) VALUES
(1, 'Kota Bandung', -6.917500, 107.619100, 'Jawa Barat', 'Jawa', false),
(2, 'Kota Jakarta Pusat', -6.175110, 106.865039, 'DKI Jakarta', 'Jawa', false),
(3, 'Kota Surabaya', -7.250445, 112.768845, 'Jawa Timur', 'Jawa', false),
(4, 'Kota Denpasar', -8.650000, 115.216667, 'Bali', 'Bali', false),
(5, 'Kota Cimahi', -6.872300, 107.545800, 'Jawa Barat', 'Jawa', false),
(6, 'Singapore City', 1.352100, 103.819800, 'Singapore', 'Singapore', true),
(7, 'Kota Medan', 3.595196, 98.672226, 'Sumatera Utara', 'Sumatera', false);